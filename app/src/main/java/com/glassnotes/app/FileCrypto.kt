package com.glassnotes.app

import android.content.Context
import android.util.Base64
import android.webkit.MimeTypeMap
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Потоковое шифрование вложенных файлов: AES-256-GCM, у каждого файла свой случайный ключ.
 *
 * Формат на диске: `"GNE1" ‖ nonce[8] ‖ чанк₀ ‖ чанк₁ …`, где чанк — до 64 КиБ открытого текста + 16 байт тега.
 * IV чанка = nonce ‖ номер чанка (4 байта); в AAD лежит флаг «последний чанк», поэтому обрезанный
 * или переставленный файл не пройдёт проверку. Файл читается и пишется кусками — большие файлы не занимают память.
 *
 * Ключ файла хранится в [FileBlock.key], то есть внутри JSON заметки: у защищённой паролем заметки он лежит
 * в зашифрованном payload (файл без пароля не открыть), у обычной — рядом с остальными данными.
 */
object FileCrypto {
    private const val MAGIC = "GNE1"
    private const val CHUNK = 64 * 1024
    private const val TAG = 16
    private val rnd = SecureRandom()

    fun newKey(): String = Base64.encodeToString(ByteArray(32).also { rnd.nextBytes(it) }, Base64.NO_WRAP)

    private fun keyOf(b64: String): SecretKey = SecretKeySpec(Base64.decode(b64, Base64.NO_WRAP), "AES")

    private fun cipher(mode: Int, key: SecretKey, prefix: ByteArray, index: Int, last: Boolean): Cipher {
        val iv = ByteBuffer.allocate(12).put(prefix).putInt(index).array()
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(mode, key, GCMParameterSpec(128, iv))
        c.updateAAD(byteArrayOf(if (last) 1 else 0))
        return c
    }

    private fun readFull(i: InputStream, buf: ByteArray): Int {
        var n = 0
        while (n < buf.size) {
            val r = i.read(buf, n, buf.size - n)
            if (r < 0) break
            n += r
        }
        return n
    }

    /** Шифрует [input] в файл [out]; возвращает размер исходных данных. Тяжёлое — не на главном потоке. */
    fun encrypt(input: InputStream, out: File, keyB64: String): Long {
        val key = keyOf(keyB64)
        val prefix = ByteArray(8).also { rnd.nextBytes(it) }
        var total = 0L
        out.outputStream().buffered().use { o ->
            o.write(MAGIC.toByteArray(Charsets.US_ASCII))
            o.write(prefix)
            var cur = ByteArray(CHUNK)
            var curLen = readFull(input, cur)
            var idx = 0
            while (true) {
                val next = ByteArray(CHUNK)
                val nextLen = if (curLen == CHUNK) readFull(input, next) else 0
                val last = nextLen == 0
                o.write(cipher(Cipher.ENCRYPT_MODE, key, prefix, idx, last).doFinal(cur, 0, curLen))
                total += curLen
                if (last) break
                cur = next
                curLen = nextLen
                idx++
            }
        }
        return total
    }

    /** Расшифровывает [file] в [out]. Бросает исключение при неверном ключе, порче или обрезке файла. */
    fun decrypt(file: File, out: OutputStream, keyB64: String) {
        val key = keyOf(keyB64)
        file.inputStream().buffered().use { i ->
            val head = ByteArray(12)
            if (readFull(i, head) != 12 || String(head, 0, 4, Charsets.US_ASCII) != MAGIC) throw IOException("Не зашифрованный файл")
            val prefix = head.copyOfRange(4, 12)
            val size = CHUNK + TAG
            var cur = ByteArray(size)
            var curLen = readFull(i, cur)
            var idx = 0
            while (true) {
                if (curLen < TAG) throw IOException("Файл повреждён")
                val next = ByteArray(size)
                val nextLen = if (curLen == size) readFull(i, next) else 0
                val last = nextLen == 0
                out.write(cipher(Cipher.DECRYPT_MODE, key, prefix, idx, last).doFinal(cur, 0, curLen))
                if (last) break
                cur = next
                curLen = nextLen
                idx++
            }
        }
    }

    private fun safeName(name: String): String {
        val s = name.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()
        return if (s.isEmpty()) "file" else s
    }

    /** Расшифрованная временная копия в cacheDir/open (для открытия во внешнем приложении). */
    fun openCopy(ctx: Context, path: String, keyB64: String, name: String): File? = try {
        val dir = File(File(ctx.cacheDir, "open"), newId().take(8)).apply { mkdirs() }
        val f = File(dir, safeName(name))
        try {
            f.outputStream().buffered().use { decrypt(File(path), it, keyB64) }
            f
        } catch (e: Exception) {
            dir.deleteRecursively()
            null
        }
    } catch (e: Exception) {
        null
    }

    /** Удаляет все расшифрованные временные копии. */
    fun clearCache(ctx: Context) {
        runCatching { File(ctx.cacheDir, "open").deleteRecursively() }
    }

    fun mimeOf(mime: String, name: String): String {
        if (mime.isNotEmpty() && mime != "application/octet-stream") return mime
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    }
}

fun formatSize(bytes: Long): String {
    val ru = Locale("ru")
    return when {
        bytes < 1024 -> "$bytes Б"
        bytes < 1024 * 1024 -> String.format(ru, "%.1f КБ", bytes / 1024.0)
        bytes < 1024L * 1024 * 1024 -> String.format(ru, "%.1f МБ", bytes / 1048576.0)
        else -> String.format(ru, "%.2f ГБ", bytes / 1073741824.0)
    }
}
