package com.glassnotes.app

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.io.File

object Reminders {
    const val CHANNEL = "reminders"

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Напоминания", NotificationManager.IMPORTANCE_HIGH)
            )
        }
    }

    private fun pending(ctx: Context, id: String): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, id.hashCode(),
            Intent(ctx, ReminderReceiver::class.java).putExtra("noteId", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun schedule(ctx: Context, note: Note) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val t = note.reminderAt
        if (t == null || t <= System.currentTimeMillis()) {
            am.cancel(pending(ctx, note.id))
            return
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pending(ctx, note.id))
    }

    fun cancel(ctx: Context, id: String) {
        ctx.getSystemService(AlarmManager::class.java).cancel(pending(ctx, id))
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra("noteId") ?: return
        val note = Repo.load(context).first.firstOrNull { it.id == id } ?: return
        if (note.deletedAt != null || note.archived) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return
        Reminders.ensureChannel(context)

        val open = PendingIntent.getActivity(
            context, id.hashCode(),
            Intent(context, MainActivity::class.java)
                .putExtra("noteId", id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val locked = note.locked
        val title = note.title.ifBlank { "Напоминание" }
        val body = if (locked) "Заметка защищена паролем"
        else note.searchableText().lines().drop(1).firstOrNull { it.isNotBlank() } ?: ""

        val n = NotificationCompat.Builder(context, Reminders.CHANNEL)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(open)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id.hashCode(), n)
        } catch (_: SecurityException) {
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Repo.load(context).first.forEach { Reminders.schedule(context, it) }
        }
    }
}

// ---------------------------------------------------------------- Audio

class AudioRecorder(private val ctx: Context) {
    private var rec: MediaRecorder? = null
    private var file: File? = null
    private var startTs = 0L

    fun start(target: File): Boolean = try {
        @Suppress("DEPRECATION")
        val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(ctx) else MediaRecorder()
        r.setAudioSource(MediaRecorder.AudioSource.MIC)
        r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        r.setAudioEncodingBitRate(96_000)
        r.setAudioSamplingRate(44_100)
        r.setOutputFile(target.absolutePath)
        r.prepare()
        r.start()
        rec = r
        file = target
        startTs = System.currentTimeMillis()
        true
    } catch (e: Exception) {
        cancel()
        false
    }

    fun elapsed(): Long = if (rec == null) 0 else System.currentTimeMillis() - startTs

    /**
     * Возвращает путь и длительность, либо null при ошибке.
     * Файл после успешной остановки принадлежит вызывающему: повторный [cancel] (например, при закрытии
     * диалога) его больше не удаляет. Раньше именно это удаляло только что записанный файл,
     * поэтому аудиозаметку нельзя было прослушать.
     */
    fun stop(): Pair<String, Long>? {
        val r = rec ?: return null
        val f = file
        val dur = elapsed()
        rec = null
        file = null
        return try {
            r.stop()
            r.release()
            if (f != null && f.exists() && f.length() > 0) f.absolutePath to dur else null
        } catch (e: Exception) {
            runCatching { r.release() }
            f?.delete()
            null
        }
    }

    fun cancel() {
        val r = rec
        rec = null
        runCatching { r?.stop() }
        runCatching { r?.release() }
        file?.let { runCatching { it.delete() } }
        file = null
    }
}

fun newPlayer(path: String): MediaPlayer? = try {
    MediaPlayer().apply { setDataSource(path); prepare() }
} catch (e: Exception) {
    null
}
