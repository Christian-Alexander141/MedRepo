package com.medrec

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.medrec.data.MedRecDatabase
import com.medrec.domain.TranscriptionEngine
import com.medrec.domain.UnavailableTranscriptionEngine
import com.medrec.reminder.ReminderScheduler
import com.medrec.reminder.ReminderWorker
import com.medrec.repository.RecommendationRepository
import com.medrec.util.ConsentStore

/**
 * Anwendungsweiter Einstiegspunkt.
 * Hält den einfachen Abhängigkeitscontainer ([AppContainer]) – ohne
 * zusätzliche DI-Frameworks, aber klar getrennt und austauschbar.
 */
class MedRecApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            ReminderWorker.CHANNEL_ID,
            getString(R.string.notification_channel_reminders),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = getString(R.string.notification_channel_reminders_desc)
        }
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}

/** Zentrale Abhängigkeiten der App (Datenbank, Repositories, Services). */
class AppContainer(context: Context) {

    val database: MedRecDatabase = MedRecDatabase.getInstance(context)

    val repository: RecommendationRepository = RecommendationRepository(database)

    val consentStore: ConsentStore = ConsentStore(context)

    val reminderScheduler: ReminderScheduler = ReminderScheduler(context, database)

    /**
     * Architektur-Platzhalter für Offline-Sprach-zu-Text:
     * solange keine verlässliche lokale Erkennung vorliegt, wird bewusst
     * keine Transkription ausgeführt (und niemals eine Cloud genutzt).
     */
    val transcriptionEngine: TranscriptionEngine = UnavailableTranscriptionEngine()
}
