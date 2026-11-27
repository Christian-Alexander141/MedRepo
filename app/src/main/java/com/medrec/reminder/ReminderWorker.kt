package com.medrec.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.medrec.R
import com.medrec.ui.MainActivity

/**
 * Zeigt die lokale Benachrichtigung für eine geplante Erinnerung.
 *
 * Die Erinnerung ist ausdrücklich als **Hinweis auf eine dokumentierte
 * ärztliche Anweisung** gekennzeichnet und enthält keine eigene
 * Handlungsempfehlung der App.
 */
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val recId = inputData.getInt(KEY_REC_ID, -1)
        val title = inputData.getString(KEY_TITLE) ?: "Dokumentierte Empfehlung"
        val text = inputData.getString(KEY_TEXT) ?: ""

        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Kanal defensiv anlegen (auch wenn die App neu gestartet wurde)
        val channel = NotificationChannel(
            CHANNEL_ID,
            applicationContext.getString(R.string.notification_channel_reminders),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = applicationContext.getString(R.string.notification_channel_reminders_desc)
        }
        notificationManager.createNotificationChannel(channel)

        val openApp = PendingIntent.getActivity(
            applicationContext,
            recId,
            Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Erinnerung: $title")
            .setContentText("Hinweis auf eine dokumentierte ärztliche Empfehlung.")
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "Hinweis auf eine dokumentierte ärztliche Empfehlung:\n$text"
            ))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        // recId als eindeutige Benachrichtigungs-ID verwenden
        notificationManager.notify(recId + 10000, notification)
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "medrec_reminders"
        const val KEY_REC_ID = "recId"
        const val KEY_TITLE = "title"
        const val KEY_TEXT = "text"
    }
}
