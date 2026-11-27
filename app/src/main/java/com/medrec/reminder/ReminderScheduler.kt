package com.medrec.reminder

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.medrec.data.MedRecDatabase
import com.medrec.data.ReminderEntity
import com.medrec.model.MedicalRecommendation
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Plant lokale Erinnerungen mit WorkManager und hält die Metadaten
 * (Titel, Auslösezeitpunkt) zusätzlich in Room vor.
 *
 * Jede Empfehlung kann genau eine ausstehende Erinnerung haben
 * (Unique Work Name „reminder_<id>“). Erinnerungen werden ausschließlich
 * aus vom Nutzer bestätigten Terminen geplant – die Berechnung erfolgt
 * vorher in [com.medrec.domain.ReminderPlanner].
 */
class ReminderScheduler(
    private val context: Context,
    private val database: MedRecDatabase
) {

    private val workManager: WorkManager get() = WorkManager.getInstance(context)
    private val reminderDao get() = database.reminderDao()

    /**
     * Plant (oder ersetzt) die Erinnerung für eine Empfehlung.
     * @param triggerAt berechneter Erinnerungszeitpunkt
     * @return eindeutiger Arbeitname
     */
    suspend fun schedule(rec: MedicalRecommendation, triggerAt: LocalDateTime): String {
        val triggerMillis = triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val delay = (triggerMillis - System.currentTimeMillis()).coerceAtLeast(0L)

        val input = Data.Builder()
            .putInt(ReminderWorker.KEY_REC_ID, rec.id)
            .putString(ReminderWorker.KEY_TITLE, rec.title.take(200))
            .putString(ReminderWorker.KEY_TEXT, rec.originalText.take(500))
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(input)
            .addTag(TAG)
            .setConstraints(Constraints.NONE)
            .build()

        workManager.enqueueUniqueWork(uniqueName(rec.id), ExistingWorkPolicy.REPLACE, request)
        reminderDao.upsert(
            ReminderEntity(recId = rec.id, title = rec.title, triggerAt = triggerMillis)
        )
        return uniqueName(rec.id)
    }

    /** Storniert die Erinnerung einer Empfehlung. */
    suspend fun cancel(recId: Int) {
        workManager.cancelUniqueWork(uniqueName(recId))
        reminderDao.deleteByRecId(recId)
    }

    /** Stopppt alle Erinnerungen (z. B. beim Löschen aller Daten). */
    suspend fun cancelAll() {
        workManager.cancelAllWorkByTag(TAG)
        reminderDao.deleteAll()
    }

    /** Alle geplanten Erinnerungen (beobachtbar, sortiert nach Auslösezeit). */
    fun observeScheduled(): Flow<List<ReminderEntity>> = reminderDao.getAll()

    companion object {
        const val TAG = "medrec_reminder"

        fun uniqueName(recId: Int): String = "reminder_$recId"
    }
}
