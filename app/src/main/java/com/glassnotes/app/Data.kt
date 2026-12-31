package com.glassnotes.app

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import javax.crypto.SecretKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

// ---------------------------------------------------------------- Repo

class Repo(private val ctx: Context) {
    val notes = MutableStateFlow<List<Note>>(emptyList())
    val folders = MutableStateFlow<List<Folder>>(emptyList())

    /** Индекс id → заметка, чтобы get() не сканировал весь список. */
    @Volatile private var index: Map<String, Note> = emptyMap()

    private val writer = CoroutineScope(SupervisorJob() + Executors.newSingleThreadExecutor().asCoroutineDispatcher())
    private val writeSignal = Channel<Unit>(Channel.CONFLATED)
    @Volatile private var version = 0L
    private var writtenVersion = 0L

    init {
        val (n, f) = load(ctx)
        setNotes(n)
        folders.value = f
        writer.launch {
            for (ignored in writeSignal) {
                // Склеиваем серию быстрых изменений в одну запись на диск.
                delay(120)
                val v = version
                if (v != writtenVersion) {
                    write(ctx, notes.value, folders.value)
                    writtenVersion = v
                }
            }
        }
        purgeOldTrash()
    }

    private fun setNotes(list: List<Note>) {
        notes.value = list
        index = list.associateBy { it.id }
    }

    fun get(id: String): Note? = index[id]

    /** Новая заметка встаёт в начало списка, существующая сохраняет своё место. */
    fun upsert(n: Note) {
        val l = notes.value
        val old = index[n.id]
        val updated = if (old != null) {
            l.map { if (it.id == n.id) n.copy(pos = old.pos) else it }
        } else {
            l + n.copy(pos = (l.minOfOrNull { it.pos } ?: 1L) - 1)
        }
        setNotes(updated)
        persist()
    }

    /** [ids] — новый порядок видимой группы заметок; занимают те же «слоты», что и раньше. */
    fun applyOrder(ids: List<String>) {
        val cur = notes.value
        val byId = index
        val slots = ids.mapNotNull { byId[it]?.pos }.sorted()
        if (slots.size != ids.size) return
        val newPos = ids.zip(slots).toMap()
        setNotes(cur.map { n -> newPos[n.id]?.let { n.copy(pos = it) } ?: n })
        persist()
    }

    /** Перемещает заметку в корзину (обратимо). */
    fun trash(id: String) {
        val n = get(id) ?: return
        if (n.deletedAt != null) return
        val now = System.currentTimeMillis()
        setNotes(notes.value.map {
            if (it.id == id) it.copy(deletedAt = now, reminderAt = null) else it
        })
        persist()
        Reminders.cancel(ctx, id)
    }

    /** Возвращает заметку из корзины (в архив, если она была в архиве). */
    fun restore(id: String) {
        val n = get(id) ?: return
        if (n.deletedAt == null) return
        setNotes(notes.value.map { if (it.id == id) it.copy(deletedAt = null) else it })
        persist()
        val r = get(id) ?: n.copy(deletedAt = null)
        if (!r.archived) Reminders.schedule(ctx, r)
    }

    /** Удаляет заметку безвозвратно вместе с её вложениями. */
    fun deleteForever(id: String) {
        val n = get(id) ?: return
        setNotes(notes.value.filter { it.id != id })
        persist()
        cleanupMedia(listOf(n))
        Reminders.cancel(ctx, id)
    }

    fun emptyTrash() {
        val gone = notes.value.filter { it.deletedAt != null }
        if (gone.isEmpty()) return
        setNotes(notes.value.filter { it.deletedAt == null })
        persist()
        cleanupMedia(gone)
        gone.forEach { Reminders.cancel(ctx, it.id) }
    }

    /** Удаляет из корзины заметки, пролежавшие дольше [maxAgeMs]. */
    fun purgeOldTrash(maxAgeMs: Long = KEEP_MS) {
        val cutoff = System.currentTimeMillis() - maxAgeMs
        val gone = notes.value.filter { it.deletedAt?.let { t -> t < cutoff } == true }
        if (gone.isEmpty()) return
        val ids = gone.mapTo(HashSet()) { it.id }
        setNotes(notes.value.filter { it.id !in ids })
        persist()
        cleanupMedia(gone)
        gone.forEach { Reminders.cancel(ctx, it.id) }
    }

    /** Архивирует или возвращает из архива; архив снимает закрепление и напоминание. */
    fun setArchived(id: String, archived: Boolean) {
        val n = get(id) ?: return
        if (n.deletedAt != null) return
        setNotes(notes.value.map {
            if (it.id != id) it
            else it.copy(
                archived = archived,
                pinned = if (archived) false else it.pinned,
                reminderAt = if (archived) null else it.reminderAt,
            )
        })
        persist()
        if (archived) Reminders.cancel(ctx, id) else Reminders.schedule(ctx, get(id) ?: n)
    }

    private fun cleanupMedia(removed: List<Note>) {
        if (removed.isEmpty()) return
        val used = notes.value.flatMap { it.mediaPaths() }.toSet()
        removed.flatMap { it.mediaPaths() }.filter { it !in used }.distinct()
            .forEach { runCatching { File(it).delete() } }
    }

    fun addFolder(name: String): String {
        val f = Folder(newId(), name.trim())
        folders.update { it + f }
        persist()
        return f.id
    }

    fun renameFolder(id: String, name: String) {
        folders.update { l -> l.map { if (it.id == id) it.copy(name = name.trim()) else it } }
        persist()
    }

    fun deleteFolder(id: String) {
        folders.value = folders.value.filter { it.id != id }
        setNotes(notes.value.map { if (it.folderId == id) it.copy(folderId = null) else it })
        persist()
    }

    /** Импорт: [replace] — заменить всё, иначе слияние (побеждает более свежая версия заметки). */
    fun importData(newNotes: List<Note>, newFolders: List<Folder>, replace: Boolean) {
        if (replace) {
            notes.value.forEach { Reminders.cancel(ctx, it.id) }
            setNotes(normalizePositions(newNotes))
            folders.value = newFolders
        } else {
            val byId = LinkedHashMap<String, Note>()
            notes.value.forEach { byId[it.id] = it }
            normalizePositions(newNotes).forEach { x ->
                val e = byId[x.id]
                if (e == null || x.updatedAt > e.updatedAt) byId[x.id] = x
            }
            setNotes(byId.values.toList())
            val fById = LinkedHashMap<String, Folder>()
            folders.value.forEach { fById[it.id] = it }
            newFolders.forEach { if (it.id !in fById) fById[it.id] = it }
            folders.value = fById.values.toList()
        }
        persist()
        notes.value.forEach { runCatching { Reminders.schedule(ctx, it) } }
    }

    fun mediaDir() = File(ctx.filesDir, "media").apply { mkdirs() }

    fun newMediaFile(ext: String) = File(mediaDir(), "m_${System.currentTimeMillis()}_${(0..9999).random()}.$ext")

    fun copyToMedia(uri: Uri, ext: String = "jpg"): String? = try {
        val f = newMediaFile(ext)
        ctx.contentResolver.openInputStream(uri)?.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
        f.absolutePath
    } catch (e: Exception) {
        null
    }

    /**
     * Копирует выбранный файл в media/ сразу в зашифрованном виде (свой ключ у каждого файла, см. [FileCrypto]).
     * Тяжёлое — вызывать из Dispatchers.IO. null — не удалось прочитать/записать.
     */
    fun importFile(uri: Uri): FileBlock? {
        val f = newMediaFile("enc")
        return try {
            val cr = ctx.contentResolver
            var name = "файл"
            cr.query(uri, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (i >= 0) c.getString(i)?.let { name = it }
                }
            }
            val key = FileCrypto.newKey()
            val size = cr.openInputStream(uri)?.use { FileCrypto.encrypt(it, f, key) }
            if (size == null) { f.delete(); null }
            else FileBlock(newId(), f.absolutePath, name, size, cr.getType(uri) ?: "", key)
        } catch (e: Exception) {
            runCatching { f.delete() }
            null
        }
    }

    private fun persist() {
        version++
        writeSignal.trySend(Unit)
    }

    companion object {
        const val KEEP_MS = 7L * 24 * 60 * 60 * 1000 // корзина хранится 7 дней, как в Google Keep

        private fun file(ctx: Context) = File(ctx.filesDir, "data.json")
        private fun backupFile(ctx: Context) = File(ctx.filesDir, "data.json.bak")
        private fun tmpFile(ctx: Context) = File(ctx.filesDir, "data.json.tmp")

        fun toJson(notes: List<Note>, folders: List<Folder>): JSONObject {
            val o = JSONObject()
            o.put("notes", JSONArray().also { a -> notes.forEach { a.put(it.toJson()) } })
            o.put("folders", JSONArray().also { a ->
                folders.forEach { a.put(JSONObject().put("id", it.id).put("name", it.name)) }
            })
            return o
        }

        fun parse(text: String): Pair<List<Note>, List<Folder>> {
            val o = JSONObject(text)
            val na = o.optJSONArray("notes") ?: JSONArray()
            val fa = o.optJSONArray("folders") ?: JSONArray()
            val notes = ArrayList<Note>(na.length())
            for (i in 0 until na.length()) notes.add(noteFromJson(na.getJSONObject(i)))
            val folders = ArrayList<Folder>(fa.length())
            for (i in 0 until fa.length()) {
                val x = fa.getJSONObject(i)
                folders.add(Folder(x.getString("id"), x.optString("name")))
            }
            return normalizePositions(notes) to folders
        }

        private fun parseFile(f: File): Pair<List<Note>, List<Folder>>? {
            if (!f.exists() || f.length() == 0L) return null
            return runCatching { parse(f.readText()) }.getOrNull()
        }

        /**
         * Чтение с защитой от повреждения: сначала data.json, затем страховочная копия
         * data.json.bak и недописанный data.json.tmp. Повреждённый файл сохраняется рядом
         * (data.json.corrupt-…), чтобы данные не пропали молча.
         */
        fun load(ctx: Context): Pair<List<Note>, List<Folder>> {
            Media.init(ctx)
            val main = file(ctx)
            parseFile(main)?.let { return it }
            if (main.exists() && main.length() > 0L) {
                runCatching {
                    val keep = File(ctx.filesDir, "data.json.corrupt-${System.currentTimeMillis()}")
                    main.copyTo(keep, overwrite = true)
                }
            }
            parseFile(backupFile(ctx))?.let { return it }
            parseFile(tmpFile(ctx))?.let { return it }
            return emptyList<Note>() to emptyList()
        }

        fun write(ctx: Context, notes: List<Note>, folders: List<Folder>) {
            try {
                val text = toJson(notes, folders).toString()
                val tmp = tmpFile(ctx)
                FileOutputStream(tmp).use { out ->
                    val w = out.bufferedWriter(Charsets.UTF_8)
                    w.write(text)
                    w.flush()
                    runCatching { out.fd.sync() }
                }
                val dst = file(ctx)
                val bak = backupFile(ctx)
                if (dst.exists()) {
                    if (bak.exists()) bak.delete()
                    dst.renameTo(bak)
                }
                if (!tmp.renameTo(dst)) {
                    tmp.copyTo(dst, overwrite = true)
                    tmp.delete()
                }
            } catch (_: Exception) {
            }
        }
    }
}

// ---------------------------------------------------------------- Settings

data class FontEntry(val name: String, val path: String)

data class Settings(
    // оформление
    val uiStyle: String = UiStyle.OLD.key,          // old | liquid | frosted
    val glassPalette: String = GlassPalette.CRIMSON.key,
    val onboarded: Boolean = false,                 // пройден ли экран знакомства
    val themeId: String = "glass",
    val themes: List<ThemeSpec> = emptyList(),   // пользовательские темы
    val theme: Int = 0,            // 0 — системная, 1 — светлая, 2 — тёмная (для встроенных адаптивных тем)
    val grid: Boolean = true,
    val sortManual: Boolean = true,
    val showLockedTitles: Boolean = true,
    val bgPath: String? = null,
    val dim: Float = 0.35f,
    val blur: Float = 14f,
    // шторка
    val drawerColor: Int? = null,
    val drawerImage: String? = null,
    val drawerOpacity: Float = 0.94f,
    val drawerBlur: Float = 12f,
    val drawerDim: Float = 0.35f,
    val drawerWidth: Int = 320,
    val drawerCorner: Int = 32,
    val drawerGlass: Boolean = true,
    // шрифты
    val fonts: List<FontEntry> = emptyList(),
    val fontPath: String? = null,
    // защита заметок
    val minPwd: Int = 4,            // минимальная длина пароля при создании
    val pinMode: Boolean = false,   // false — текстовый пароль, true — цифровая клавиатура
    val lockBgPath: String? = null, // фон экрана ввода пароля
    val lockDim: Float = 0.4f,
    val lockBlur: Float = 20f,
    // профиль
    val avatarPath: String? = null,
    val profileName: String = "",
    // FTP
    val ftpHost: String = "",
    val ftpPort: Int = 21,
    val ftpUser: String = "",
    val ftpPass: String = "",       // хранится отдельно, в экспорт не попадает
    val ftpDir: String = "/GlassNotes",
    val ftpTls: Boolean = false,
) {
    /** Пути всех файлов, на которые ссылаются настройки. */
    fun filePaths(): List<String> = listOfNotNull(bgPath, drawerImage, lockBgPath, avatarPath, fontPath) + fonts.map { it.path }
}

private fun mapPath(p: String?, export: Boolean): String? = if (export && p != null) File(p).name else p

fun Settings.toJson(export: Boolean = false): JSONObject {
    val o = JSONObject()
    o.put("uiStyle", uiStyle).put("glassPalette", glassPalette).put("onboarded", onboarded)
    o.put("themeId", themeId)
    o.put("themes", JSONArray().also { a -> themes.forEach { a.put(it.toJson()) } })
    o.put("theme", theme).put("grid", grid).put("sortManual", sortManual).put("showLockedTitles", showLockedTitles)
    o.put("dim", dim.toDouble()).put("blur", blur.toDouble())
    mapPath(bgPath, export)?.let { o.put("bgPath", it) }
    drawerColor?.let { o.put("drawerColor", it) }
    mapPath(drawerImage, export)?.let { o.put("drawerImage", it) }
    o.put("drawerOpacity", drawerOpacity.toDouble()).put("drawerBlur", drawerBlur.toDouble())
    o.put("drawerDim", drawerDim.toDouble()).put("drawerWidth", drawerWidth)
    o.put("drawerCorner", drawerCorner).put("drawerGlass", drawerGlass)
    o.put("fonts", JSONArray().also { a ->
        fonts.forEach { a.put(JSONObject().put("name", it.name).put("path", mapPath(it.path, export))) }
    })
    mapPath(fontPath, export)?.let { o.put("fontPath", it) }
    o.put("minPwd", minPwd).put("pinMode", pinMode)
    mapPath(lockBgPath, export)?.let { o.put("lockBgPath", it) }
    o.put("lockDim", lockDim.toDouble()).put("lockBlur", lockBlur.toDouble())
    mapPath(avatarPath, export)?.let { o.put("avatarPath", it) }
    o.put("profileName", profileName)
    o.put("ftpHost", ftpHost).put("ftpPort", ftpPort).put("ftpUser", ftpUser)
    o.put("ftpDir", ftpDir).put("ftpTls", ftpTls)
    return o
}

fun settingsFromJson(o: JSONObject, d: Settings = Settings()): Settings {
    fun path(k: String): String? = if (o.has(k)) Media.fix(o.getString(k)) else null
    val themes = o.optJSONArray("themes")?.let { a ->
        (0 until a.length()).mapNotNull { runCatching { themeFromJson(a.getJSONObject(it)) }.getOrNull() }
    } ?: emptyList()
    val fonts = o.optJSONArray("fonts")?.let { a ->
        (0 until a.length()).mapNotNull {
            val x = a.getJSONObject(it)
            val p = Media.fix(x.optString("path")) ?: return@mapNotNull null
            FontEntry(x.optString("name", "Шрифт"), p)
        }
    } ?: emptyList()
    val onboarded = if (o.has("onboarded")) o.optBoolean("onboarded", true) else true
    return d.copy(
        uiStyle = o.optString("uiStyle", d.uiStyle),
        glassPalette = o.optString("glassPalette", d.glassPalette),
        onboarded = onboarded,
        themeId = o.optString("themeId", d.themeId),
        themes = themes,
        theme = o.optInt("theme", d.theme),
        grid = o.optBoolean("grid", d.grid),
        sortManual = o.optBoolean("sortManual", d.sortManual),
        showLockedTitles = o.optBoolean("showLockedTitles", d.showLockedTitles),
        bgPath = path("bgPath"),
        dim = o.optDouble("dim", d.dim.toDouble()).toFloat(),
        blur = o.optDouble("blur", d.blur.toDouble()).toFloat(),
        drawerColor = if (o.has("drawerColor")) o.getInt("drawerColor") else null,
        drawerImage = path("drawerImage"),
        drawerOpacity = o.optDouble("drawerOpacity", d.drawerOpacity.toDouble()).toFloat(),
        drawerBlur = o.optDouble("drawerBlur", d.drawerBlur.toDouble()).toFloat(),
        drawerDim = o.optDouble("drawerDim", d.drawerDim.toDouble()).toFloat(),
        drawerWidth = o.optInt("drawerWidth", d.drawerWidth),
        drawerCorner = o.optInt("drawerCorner", d.drawerCorner),
        drawerGlass = o.optBoolean("drawerGlass", d.drawerGlass),
        fonts = fonts,
        fontPath = path("fontPath"),
        minPwd = o.optInt("minPwd", d.minPwd),
        pinMode = o.optBoolean("pinMode", d.pinMode),
        lockBgPath = path("lockBgPath"),
        lockDim = o.optDouble("lockDim", d.lockDim.toDouble()).toFloat(),
        lockBlur = o.optDouble("lockBlur", d.lockBlur.toDouble()).toFloat(),
        avatarPath = path("avatarPath"),
        profileName = o.optString("profileName", d.profileName),
        ftpHost = o.optString("ftpHost", d.ftpHost),
        ftpPort = o.optInt("ftpPort", d.ftpPort),
        ftpUser = o.optString("ftpUser", d.ftpUser),
        ftpDir = o.optString("ftpDir", d.ftpDir),
        ftpTls = o.optBoolean("ftpTls", d.ftpTls),
    )
}

class SettingsStore(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val secret = ctx.getSharedPreferences("secret", Context.MODE_PRIVATE) // исключён из бэкапа

    val state = MutableStateFlow(load())

    private fun load(): Settings {
        val json = prefs.getString("json", null)
        val base = if (json != null) {
            runCatching { settingsFromJson(JSONObject(json)) }.getOrDefault(Settings())
        } else {
            // миграция со старой версии (отдельные ключи)
            val hasExisting = prefs.all.isNotEmpty() || File(ctx.filesDir, "data.json").exists()
            Settings(
                onboarded = hasExisting,
                themeId = if (prefs.getBoolean("glass", true)) "glass" else "classic",
                theme = prefs.getInt("theme", 0),
                grid = prefs.getBoolean("grid", true),
                bgPath = Media.fix(prefs.getString("bgPath", null)),
                dim = prefs.getFloat("dim", 0.35f),
                blur = prefs.getFloat("blur", 14f),
                minPwd = prefs.getInt("minPwd", 4),
                pinMode = prefs.getBoolean("pinMode", false),
                lockBgPath = Media.fix(prefs.getString("lockBgPath", null)),
                lockDim = prefs.getFloat("lockDim", 0.4f),
                lockBlur = prefs.getFloat("lockBlur", 20f),
                avatarPath = Media.fix(prefs.getString("avatarPath", null)),
                profileName = prefs.getString("profileName", "") ?: "",
            )
        }
        return base.copy(ftpPass = secret.getString("ftpPass", "") ?: "")
    }

    fun update(f: (Settings) -> Settings) {
        val cur = state.value
        val s = f(cur)
        if (s == cur) return
        state.value = s
        prefs.edit().putString("json", s.toJson().toString()).apply()
        if (s.ftpPass != cur.ftpPass) secret.edit().putString("ftpPass", s.ftpPass).apply()
    }

    // --- темы
    fun saveTheme(t: ThemeSpec) = update { s ->
        val exists = s.themes.any { it.id == t.id }
        s.copy(themes = if (exists) s.themes.map { if (it.id == t.id) t else it } else s.themes + t)
    }

    fun deleteTheme(id: String) = update { s ->
        s.copy(themes = s.themes.filter { it.id != id }, themeId = if (s.themeId == id) "glass" else s.themeId)
    }
}

// ---------------------------------------------------------------- ViewModel

/**
 * Кэш поискового текста заметок: нижний регистр и склейка блоков не пересчитываются
 * на каждое нажатие клавиши, пока заметка не изменилась (updatedAt служит версией).
 */
private object SearchIndex {
    private val cache = object : LinkedHashMap<String, Pair<Long, String>>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<Long, String>>?): Boolean = size > 512
    }

    @Synchronized
    fun text(n: Note): String {
        val hit = cache[n.id]
        if (hit != null && hit.first == n.updatedAt) return hit.second
        val t = n.searchableText().lowercase()
        cache[n.id] = n.updatedAt to t
        return t
    }
}

fun filterNotes(notes: List<Note>, folders: List<Folder>, q: String, filter: String, manual: Boolean = true): List<Note> {
    val query = q.trim().lowercase()
    val trash = filter == "trash"
    val archive = filter == "archive"
    val fm = if (query.isNotEmpty()) {
        val m = HashMap<String, String>(folders.size)
        for (f in folders) m[f.id] = f.name.lowercase()
        m
    } else {
        emptyMap()
    }
    // корзина показывает только удалённые, остальные разделы — только неудалённые
    val matched = ArrayList<Note>(notes.size)
    for (n in notes) {
        if (if (trash) n.deletedAt != null else n.deletedAt == null) matched.add(n)
    }
    val out = ArrayList<Note>(matched.size)
    for (n in matched) {
        val okFilter = when (filter) {
            "all" -> !n.archived
            "archive" -> n.archived
            "trash" -> true
            "reminders" -> !n.archived && n.reminderAt != null
            "none" -> !n.archived && n.folderId == null
            else -> !n.archived && n.folderId == filter
        }
        if (!okFilter) continue
        if (query.isNotEmpty()) {
            val folderMatch = fm[n.folderId]?.contains(query) == true
            // содержимое защищённых заметок в поиске не участвует (только открытый заголовок)
            if (!folderMatch && !SearchIndex.text(n).contains(query)) continue
        }
        out.add(n)
    }
    val cmp: Comparator<Note> = when {
        trash -> compareByDescending { it.deletedAt ?: 0L }
        archive && manual -> compareBy<Note> { it.pos }.thenByDescending { it.updatedAt }
        else -> compareByDescending { it.updatedAt }
    }
    val normalCmp = if (manual) compareByDescending<Note> { it.pinned }.thenBy { it.pos }.thenByDescending { it.updatedAt }
    else compareByDescending<Note> { it.pinned }.thenByDescending { it.updatedAt }
    return out.sortedWith(if (trash || archive) cmp else normalCmp)
}

class MainVm(app: Application) : AndroidViewModel(app) {
    init {
        Media.init(app)
        FileCrypto.clearCache(app) // расшифрованные временные копии не переживают перезапуск
    }

    val settings = SettingsStore(app)
    val repo = Repo(app)

    var query by mutableStateOf("")
    var filter by mutableStateOf("all")
    var pendingUnlock by mutableStateOf<String?>(null)
    var externalOpen by mutableStateOf<String?>(null)

    private val drafts = HashMap<String, Note>()

    fun newDraft(): String {
        val folder = filter.takeIf { it != "all" && it != "none" && it != "reminders" && it != "archive" && it != "trash" }
        val n = Note.empty(newId(), folder)
        drafts[n.id] = n
        return n.id
    }

    /** Ключи расшифрованных в этой сессии заметок (только в памяти). */
    val keys = HashMap<String, SecretKey>()

    /** Заметка в открытом виде (если ключ известен), иначе как хранится. */
    fun noteFor(id: String): Note {
        val n = repo.get(id) ?: return drafts[id] ?: Note.empty(id)
        val k = keys[id]
        if (n.enc != null && k != null) {
            val json = Crypto.decrypt(n.enc, k)
            if (json != null) return n.withPayload(json)
        }
        return n
    }

    /** Проверка пароля; при успехе ключ запоминается до закрытия заметки. */
    fun unlock(n: Note, pwd: String): Boolean {
        val salt = n.salt ?: return false
        val enc = n.enc ?: return false
        val k = Crypto.deriveKey(pwd, salt)
        if (Crypto.decrypt(enc, k) == null) return false
        keys[n.id] = k
        return true
    }

    /** [n] — заметка в открытом виде; при заданном [key] на диск пишется шифротекст. */
    fun save(n: Note, key: SecretKey? = null) {
        val old = repo.get(n.id)
        val plain = (if (key != null) n else n.copy(enc = null, salt = null, lockedMedia = emptyList()))
            .copy(pos = old?.pos ?: n.pos)
        if (old != null) {
            val oldPlain = if (old.enc != null) keys[n.id]?.let { k ->
                Crypto.decrypt(old.enc, k)?.let { old.withPayload(it) }
            } else old
            if (oldPlain == plain) return
        }
        val now = plain.copy(updatedAt = System.currentTimeMillis())
        val saved = if (key != null && now.salt != null) now.copy(
            // заголовок защищённой заметки можно оставить открытым, чтобы видеть его в списке
            title = if (settings.state.value.showLockedTitles) now.title else "",
            blocks = emptyList(),
            enc = Crypto.encrypt(now.payload(), key),
            lockedMedia = now.mediaPaths().filter { it != now.bgImage }
        ) else now
        repo.upsert(saved)
        drafts.remove(n.id)
        if (saved.deletedAt == null && !saved.archived) Reminders.schedule(getApplication(), saved)
        else Reminders.cancel(getApplication(), saved.id)
    }

    /** Убирает пустую заметку/черновик (например, если пользователь стёр всё содержимое). */
    fun discard(id: String) {
        drafts.remove(id)
        keys.remove(id)
        repo.deleteForever(id)
    }

    /** Перемещает заметку в корзину. */
    fun trash(id: String) {
        drafts.remove(id)
        keys.remove(id)
        repo.trash(id)
    }

    fun restore(id: String) = repo.restore(id)

    fun deleteForever(id: String) {
        drafts.remove(id)
        keys.remove(id)
        repo.deleteForever(id)
    }

    fun emptyTrash() {
        repo.emptyTrash()
    }

    fun setArchived(id: String, archived: Boolean) = repo.setArchived(id, archived)

    fun togglePin(id: String) {
        repo.get(id)?.let { repo.upsert(it.copy(pinned = !it.pinned)) }
    }
}
