package com.glassnotes.app

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.font.FontFamily
import java.io.File

/** Пользовательские шрифты (.ttf / .otf). Файлы лежат в папке media и попадают в резервную копию. */
object Fonts {
    /** Копирует шрифт из [uri] и проверяет, что он читается. Возвращает запись или null. */
    fun import(ctx: Context, repo: Repo, uri: Uri): FontEntry? {
        val display = runCatching {
            ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: "Шрифт"
        val ext = if (display.endsWith(".otf", ignoreCase = true)) "otf" else "ttf"
        val path = repo.copyToMedia(uri, ext) ?: return null
        val ok = runCatching { Typeface.Builder(File(path)).build() != null }.getOrDefault(false)
        if (!ok) {
            File(path).delete()
            return null
        }
        return FontEntry(display.substringBeforeLast('.'), path)
    }

    fun family(path: String?): FontFamily? {
        if (path == null) return null
        val f = File(path)
        if (!f.exists()) return null
        val tf = runCatching { Typeface.Builder(f).build() }.getOrNull() ?: return null
        return FontFamily(tf)
    }
}
