package com.glassnotes.app

import android.content.Context
import org.apache.commons.net.ftp.FTP
import org.apache.commons.net.ftp.FTPClient
import org.apache.commons.net.ftp.FTPReply
import org.apache.commons.net.ftp.FTPSClient
import java.io.File

/** Синхронизация с FTP/FTPS-сервером: на сервере лежит один файл-копия [REMOTE_NAME] в заданной папке. */
object FtpSync {
    const val REMOTE_NAME = "glassnotes_backup.zip"

    class FtpException(msg: String) : Exception(msg)

    private fun connect(st: Settings): FTPClient {
        if (st.ftpHost.isBlank()) throw FtpException("Укажите адрес сервера")
        val c: FTPClient = if (st.ftpTls) FTPSClient("TLS", false) else FTPClient()
        c.connectTimeout = 15000
        c.defaultTimeout = 30000
        try {
            c.connect(st.ftpHost.trim(), st.ftpPort)
        } catch (e: Exception) {
            throw FtpException("Не удалось подключиться: ${e.message ?: e.javaClass.simpleName}")
        }
        if (!FTPReply.isPositiveCompletion(c.replyCode)) {
            runCatching { c.disconnect() }
            throw FtpException("Сервер отклонил соединение")
        }
        val user = st.ftpUser.ifBlank { "anonymous" }
        if (!c.login(user, st.ftpPass)) {
            runCatching { c.disconnect() }
            throw FtpException("Неверный логин или пароль")
        }
        if (c is FTPSClient) {
            c.execPBSZ(0)
            c.execPROT("P")
        }
        c.enterLocalPassiveMode()
        c.setFileType(FTP.BINARY_FILE_TYPE)
        c.controlEncoding = "UTF-8"
        c.setDataTimeout(60000)
        return c
    }

    private fun close(c: FTPClient) {
        runCatching { c.logout() }
        runCatching { c.disconnect() }
    }

    private fun gotoDir(c: FTPClient, dir: String, create: Boolean): Boolean {
        val parts = dir.split('/').filter { it.isNotBlank() }
        if (dir.trim().startsWith("/")) c.changeWorkingDirectory("/")
        for (p in parts) {
            if (!c.changeWorkingDirectory(p)) {
                if (!create) return false
                if (!c.makeDirectory(p) || !c.changeWorkingDirectory(p)) {
                    throw FtpException("Не удалось создать папку «$p» на сервере")
                }
            }
        }
        return true
    }

    /** Проверка соединения и доступа к папке. */
    fun test(st: Settings): String {
        val c = connect(st)
        try {
            val ok = gotoDir(c, st.ftpDir, create = false)
            val exists = ok && c.listNames(REMOTE_NAME)?.isNotEmpty() == true
            return when {
                !ok -> "Подключение успешно. Папки ${st.ftpDir} пока нет — будет создана при отправке."
                exists -> "Подключение успешно. Копия на сервере найдена."
                else -> "Подключение успешно. Папка есть, копии пока нет."
            }
        } finally {
            close(c)
        }
    }

    fun upload(st: Settings, file: File) {
        val c = connect(st)
        try {
            gotoDir(c, st.ftpDir, create = true)
            val tmp = "$REMOTE_NAME.part"
            val ok = file.inputStream().use { c.storeFile(tmp, it) }
            if (!ok) throw FtpException("Сервер не принял файл: ${c.replyString.trim()}")
            c.deleteFile(REMOTE_NAME)
            if (!c.rename(tmp, REMOTE_NAME)) throw FtpException("Не удалось переименовать файл на сервере")
        } finally {
            close(c)
        }
    }

    /** true — файл скачан, false — копии на сервере нет. */
    fun download(st: Settings, target: File): Boolean {
        val c = connect(st)
        try {
            if (!gotoDir(c, st.ftpDir, create = false)) return false
            if (c.listNames(REMOTE_NAME)?.isNotEmpty() != true) return false
            val ok = target.outputStream().use { c.retrieveFile(REMOTE_NAME, it) }
            if (!ok) throw FtpException("Не удалось скачать файл: ${c.replyString.trim()}")
            return true
        } finally {
            close(c)
        }
    }

    // ---- высокоуровневые операции (вызывать не на главном потоке)

    private fun tmpFile(ctx: Context) = File(ctx.cacheDir, "sync_${System.currentTimeMillis()}.zip")

    fun push(ctx: Context, repo: Repo, settings: SettingsStore): String {
        val f = tmpFile(ctx)
        try {
            f.outputStream().use { Backup.write(ctx, repo, settings, it) }
            upload(settings.state.value, f)
            return "Отправлено на сервер: ${repo.notes.value.size} заметок"
        } finally {
            f.delete()
        }
    }

    fun pull(ctx: Context, repo: Repo, settings: SettingsStore, replace: Boolean): String {
        val f = tmpFile(ctx)
        try {
            if (!download(settings.state.value, f)) return "На сервере ещё нет копии"
            val r = f.inputStream().use { Backup.read(ctx, repo, settings, it, replace) }
            return "Загружено с сервера: ${r.notes} заметок"
        } finally {
            f.delete()
        }
    }

    /** Слияние: скачать → объединить (новее побеждает) → отправить результат. */
    fun sync(ctx: Context, repo: Repo, settings: SettingsStore): String {
        val f = tmpFile(ctx)
        try {
            val had = download(settings.state.value, f)
            if (had) f.inputStream().use { Backup.read(ctx, repo, settings, it, replace = false) }
            f.delete()
            f.outputStream().use { Backup.write(ctx, repo, settings, it) }
            upload(settings.state.value, f)
            return "Синхронизировано: теперь ${repo.notes.value.size} заметок"
        } finally {
            f.delete()
        }
    }
}
