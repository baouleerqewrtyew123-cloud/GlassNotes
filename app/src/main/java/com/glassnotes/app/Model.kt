package com.glassnotes.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.UUID

/**
 * Пути к медиафайлам хранятся абсолютными. После переустановки / восстановления из копии путь
 * может измениться — тогда ищем файл с тем же именем в папке media текущей установки.
 */
object Media {
    @Volatile private var dir: File? = null

    fun init(ctx: Context) {
        dir = File(ctx.filesDir, "media").apply { mkdirs() }
    }

    fun dir(): File? = dir

    fun fix(p: String?): String? {
        if (p.isNullOrEmpty()) return p
        val d = dir ?: return p
        val f = File(p)
        if (f.exists()) return p
        val alt = File(d, f.name)
        return if (alt.exists()) alt.absolutePath else p
    }
}

fun newId(): String = UUID.randomUUID().toString()

fun sha256(s: String): String =
    MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

enum class InitialAction { NONE, TEXT, CHECKLIST, IMAGE, AUDIO }

/** Стиль одного символа: биты флагов + уровень размера (биты 4..6). */
object St {
    const val BOLD = 1
    const val ITALIC = 2
    const val UNDER = 4
    const val STRIKE = 8
    const val SIZE_MASK = 0x70

    fun size(code: Int) = (code and SIZE_MASK) shr 4
    fun withSize(code: Int, level: Int) = (code and SIZE_MASK.inv()) or (level shl 4)
}

sealed class Block { abstract val id: String }
data class TextBlock(override val id: String, val text: String, val styles: List<Int>) : Block()
data class CheckItem(val id: String, val text: String, val checked: Boolean)
data class CheckBlock(override val id: String, val items: List<CheckItem>) : Block()
data class ImageBlock(override val id: String, val path: String) : Block()
data class AudioBlock(override val id: String, val path: String, val durationMs: Long) : Block()

/** Вложенный файл. На диске [path] — зашифрованный (см. [FileCrypto]); [key] — его ключ (Base64, 32 байта). */
data class FileBlock(
    override val id: String, val path: String, val name: String, val size: Long,
    val mime: String, val key: String,
) : Block()

data class Folder(val id: String, val name: String)

data class Note(
    val id: String,
    val title: String = "",
    val blocks: List<Block> = emptyList(),
    val bgColor: Int? = null,       // индекс в NoteColors
    val bgImage: String? = null,    // путь к файлу
    val folderId: String? = null,
    val pinned: Boolean = false,
    val reminderAt: Long? = null,
    val archived: Boolean = false,           // архив: скрыто из основной выдачи
    val deletedAt: Long? = null,             // корзина: время перемещения в корзину
    val enc: String? = null,                 // зашифрованные заголовок и блоки (AES-256-GCM)
    val salt: String? = null,                // соль PBKDF2
    val lockedMedia: List<String> = emptyList(), // пути файлов защищённой заметки (для очистки)
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val pos: Long = 0L,                      // ручной порядок (меньше — выше)
) {
    companion object {
        fun empty(id: String, folderId: String? = null) = Note(id = id, folderId = folderId)
    }

    fun isBlank(): Boolean = title.isBlank() && blocks.all {
        when (it) {
            is TextBlock -> it.text.isBlank()
            is CheckBlock -> it.items.all { i -> i.text.isBlank() }
            else -> false
        }
    }

    val locked: Boolean get() = enc != null
    val inTrash: Boolean get() = deletedAt != null
    val inArchive: Boolean get() = archived && deletedAt == null

    fun mediaPaths(): List<String> = if (enc != null) lockedMedia + listOfNotNull(bgImage) else
        blocks.mapNotNull {
            when (it) {
                is ImageBlock -> it.path
                is AudioBlock -> it.path
                is FileBlock -> it.path
                else -> null
            }
        } + listOfNotNull(bgImage)

    fun searchableText(): String = buildString {
        append(title).append('\n')
        blocks.forEach {
            when (it) {
                is TextBlock -> append(it.text).append('\n')
                is CheckBlock -> it.items.forEach { i -> append(i.text).append('\n') }
                is FileBlock -> append(it.name).append('\n')
                else -> {}
            }
        }
    }
}

// ---------- JSON ----------

fun encodeStyles(s: List<Int>): String {
    if (s.isEmpty()) return ""
    val sb = StringBuilder()
    var i = 0
    while (i < s.size) {
        var j = i + 1
        while (j < s.size && s[j] == s[i]) j++
        if (sb.isNotEmpty()) sb.append(',')
        sb.append(j - i).append(':').append(s[i])
        i = j
    }
    return sb.toString()
}

fun decodeStyles(str: String, len: Int): List<Int> {
    val out = ArrayList<Int>(len)
    if (str.isNotEmpty()) {
        for (r in str.split(',')) {
            val p = r.split(':')
            if (p.size == 2) repeat(p[0].toInt()) { out.add(p[1].toInt()) }
        }
    }
    while (out.size < len) out.add(0)
    return if (out.size > len) out.subList(0, len).toList() else out
}

fun Block.toJson(): JSONObject {
    val o = JSONObject()
    o.put("id", id)
    when (this) {
        is TextBlock -> { o.put("t", "text"); o.put("text", text); o.put("styles", encodeStyles(styles)) }
        is CheckBlock -> {
            o.put("t", "check")
            o.put("items", JSONArray().also { arr ->
                items.forEach { arr.put(JSONObject().put("id", it.id).put("text", it.text).put("done", it.checked)) }
            })
        }
        is ImageBlock -> { o.put("t", "image"); o.put("path", path) }
        is AudioBlock -> { o.put("t", "audio"); o.put("path", path); o.put("dur", durationMs) }
        is FileBlock -> {
            o.put("t", "file"); o.put("path", path); o.put("name", name)
            o.put("size", size); o.put("mime", mime); o.put("key", key)
        }
    }
    return o
}

fun blockFromJson(o: JSONObject): Block? {
    val id = o.optString("id", newId())
    return when (o.optString("t")) {
        "text" -> {
            val text = o.optString("text")
            TextBlock(id, text, decodeStyles(o.optString("styles"), text.length))
        }
        "check" -> {
            val arr = o.optJSONArray("items") ?: JSONArray()
            CheckBlock(id, (0 until arr.length()).map {
                val i = arr.getJSONObject(it)
                CheckItem(i.optString("id", newId()), i.optString("text"), i.optBoolean("done"))
            })
        }
        "image" -> ImageBlock(id, Media.fix(o.optString("path")) ?: "")
        "audio" -> AudioBlock(id, Media.fix(o.optString("path")) ?: "", o.optLong("dur"))
        "file" -> FileBlock(
            id, Media.fix(o.optString("path")) ?: "", o.optString("name", "файл"), o.optLong("size"),
            o.optString("mime"), o.optString("key")
        )
        else -> null
    }
}

fun Note.toJson(): JSONObject {
    val o = JSONObject()
    o.put("id", id).put("title", title).put("pinned", pinned)
        .put("createdAt", createdAt).put("updatedAt", updatedAt).put("pos", pos)
    o.put("blocks", JSONArray().also { a -> blocks.forEach { a.put(it.toJson()) } })
    bgColor?.let { o.put("bgColor", it) }
    bgImage?.let { o.put("bgImage", it) }
    folderId?.let { o.put("folderId", it) }
    reminderAt?.let { o.put("reminderAt", it) }
    if (archived) o.put("archived", true)
    deletedAt?.let { o.put("deletedAt", it) }
    enc?.let { o.put("enc", it) }
    salt?.let { o.put("salt", it) }
    if (lockedMedia.isNotEmpty()) o.put("media", JSONArray().also { a -> lockedMedia.forEach { a.put(it) } })
    return o
}

fun noteFromJson(o: JSONObject): Note {
    val arr = o.optJSONArray("blocks") ?: JSONArray()
    return Note(
        id = o.getString("id"),
        title = o.optString("title"),
        blocks = (0 until arr.length()).mapNotNull { blockFromJson(arr.getJSONObject(it)) },
        bgColor = if (o.has("bgColor")) o.getInt("bgColor") else null,
        bgImage = if (o.has("bgImage")) Media.fix(o.getString("bgImage")) else null,
        folderId = if (o.has("folderId")) o.getString("folderId") else null,
        pinned = o.optBoolean("pinned"),
        reminderAt = if (o.has("reminderAt")) o.getLong("reminderAt") else null,
        archived = o.optBoolean("archived"),
        deletedAt = if (o.has("deletedAt") && !o.isNull("deletedAt")) o.getLong("deletedAt") else null,
        enc = if (o.has("enc")) o.getString("enc") else null,
        salt = if (o.has("salt")) o.getString("salt") else null,
        lockedMedia = o.optJSONArray("media")?.let { a -> (0 until a.length()).map { Media.fix(a.getString(it)) ?: "" } } ?: emptyList(),
        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        pos = if (o.has("pos")) o.getLong("pos") else Long.MIN_VALUE,
    )
}

/** Заметкам без ручной позиции (старые данные) выдаёт позиции по дате изменения: свежие — выше. */
fun normalizePositions(notes: List<Note>): List<Note> {
    val missing = notes.filter { it.pos == Long.MIN_VALUE }.sortedByDescending { it.updatedAt }
    if (missing.isEmpty()) return notes
    val presentMin = notes.filter { it.pos != Long.MIN_VALUE }.minOfOrNull { it.pos } ?: 0L
    val base = presentMin - missing.size
    val assigned = missing.mapIndexed { i, n -> n.id to base + i }.toMap()
    return notes.map { n -> assigned[n.id]?.let { n.copy(pos = it) } ?: n }
}

// ---------- шифрование содержимого ----------

fun Note.payload(): String = JSONObject().also { o ->
    o.put("title", title)
    o.put("blocks", JSONArray().also { a -> blocks.forEach { a.put(it.toJson()) } })
}.toString()

fun Note.withPayload(json: String): Note {
    val o = JSONObject(json)
    val arr = o.optJSONArray("blocks") ?: JSONArray()
    return copy(
        title = o.optString("title"),
        blocks = (0 until arr.length()).mapNotNull { blockFromJson(arr.getJSONObject(it)) },
        enc = null, lockedMedia = emptyList()
    )
}
