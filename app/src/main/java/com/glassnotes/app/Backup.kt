package com.glassnotes.app

import android.content.Context
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Резервная копия: один zip-файл.
 *   data.json      — заметки и папки (защищённые заметки остаются зашифрованными)
 *   settings.json  — настройки, темы, шторка, шрифты (пароль FTP не сохраняется)
  *   media/...      — картинки, аудио, фоны, аватарка, шрифты
 */
object Backup {
    class Result(val notes: Int, val folders: Int)

    fun write(ctx: Context, repo: Repo, settings: SettingsStore, out: OutputStream) {
        val notes = repo.notes.value
        val folders = repo.folders.value
        val st = settings.state.value
        ZipOutputStream(BufferedOutputStream(out)).use { zip ->
            fun text(name: String, body: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(body.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            text("manifest.json", JSONObject().put("app", "GlassNotes").put("format", 1).put("time", System.currentTimeMillis()).toString())
            text("data.json", Repo.toJson(notes, folders).toString())
            text("settings.json", st.toJson(export = true).toString())

            val paths = (notes.flatMap { it.mediaPaths() } + st.filePaths())
                .filter { it.isNotEmpty() }
                .distinctBy { File(it).name }
            for (p in paths) {
                val f = File(p)
                if (!f.exists() || !f.isFile) continue
                zip.putNextEntry(ZipEntry("media/" + f.name))
                f.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    /** [replace] = true — заменить все данные (и настройки), false — слить с имеющимися. */
    fun read(ctx: Context, repo: Repo, settings: SettingsStore, input: InputStream, replace: Boolean): Result {
        var data: String? = null
        var sets: String? = null
        val mediaDir = File(ctx.filesDir, "media").apply { mkdirs() }
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val e = zip.nextEntry ?: break
                if (e.isDirectory) continue
                when {
                    e.name == "data.json" -> data = zip.readBytes().toString(Charsets.UTF_8)
                    e.name == "settings.json" -> sets = zip.readBytes().toString(Charsets.UTF_8)
                    e.name.startsWith("media/") -> {
                        // берём только имя файла — защита от «../» в архиве
                        val name = File(e.name).name
                        if (name.isNotEmpty()) {
                            val dst = File(mediaDir, name)
                            if (!dst.exists() || replace) dst.outputStream().use { zip.copyTo(it) }
                        }
                    }
                }
            }
        }
        val dataText = data ?: throw IllegalArgumentException("Это не резервная копия Glass Notes")
        Media.init(ctx)
        val (notes, folders) = Repo.parse(dataText)
        repo.importData(notes, folders, replace)
        if (replace) {
            sets?.let { s ->
                runCatching {
                    val o = JSONObject(s)
                    settings.update { cur -> settingsFromJson(o, cur).copy(ftpPass = cur.ftpPass) }
                }
            }
            cleanupMedia(ctx, repo, settings)
        }
        return Result(notes.size, folders.size)
    }

    /** Удаляет файлы media, на которые больше никто не ссылается. */
    private fun cleanupMedia(ctx: Context, repo: Repo, settings: SettingsStore) {
        val keep = (repo.notes.value.flatMap { it.mediaPaths() } + settings.state.value.filePaths()).toSet()
        File(ctx.filesDir, "media").listFiles()?.forEach { f ->
            if (f.isFile && f.absolutePath !in keep) runCatching { f.delete() }
        }
    }
}
