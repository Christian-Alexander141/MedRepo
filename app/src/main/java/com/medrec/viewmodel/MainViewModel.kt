package com.medrec.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.medrec.MedRecApplication
import com.medrec.data.ReminderEntity
import com.medrec.domain.RecommendationDraft
import com.medrec.domain.ReminderPlanner
import com.medrec.model.MedicalRecommendation
import com.medrec.model.RecommendationCategory
import com.medrec.reminder.ReminderScheduler
import com.medrec.repository.RecommendationRepository
import com.medrec.util.ConsentStore
import com.medrec.util.DataExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Zentrales ViewModel: verbindet UI mit Repository, Einwilligungen und
 * Erinnerungsplanung. Hält den Erfassungs-Pipeline-Zustand (roher Text →
 * Erkennungsvorschlag → Bestätigung → Speicherung).
 */
class MainViewModel(
    private val appContext: Context,
    private val repository: RecommendationRepository,
    private val consentStore: ConsentStore,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    // ------------------------------------------------------------ Listen/Status

    val allRecommendations: StateFlow<List<MedicalRecommendation>> =
        repository.allRecommendations
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recommendationCount: StateFlow<Int> =
        repository.count.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    /** Geplante Erinnerungen (Room + WorkManager). */
    val reminders: StateFlow<List<ReminderEntity>> =
        reminderScheduler.observeScheduled()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Fehlermeldungen, die der Nutzer sehen soll (z. B. Verschlüsselung). */
    val operationError = MutableStateFlow<String?>(null)

    // ---------------------------------------------------------- Einwilligungen

    val healthConsent = MutableStateFlow(consentStore.healthDataConsent)
    val recordingConsent = MutableStateFlow(consentStore.recordingConsent)

    fun grantConsents(health: Boolean, recording: Boolean) {
        consentStore.healthDataConsent = health
        consentStore.recordingConsent = recording
        healthConsent.value = health
        recordingConsent.value = recording
    }

    fun revokeConsents() {
        consentStore.revokeAll()
        healthConsent.value = false
        recordingConsent.value = false
    }

    // ------------------------------------------------- Erfassungs-Pipeline

    /** Der aktuelle, noch nicht gespeicherte Entwurf (für die Bestätigungsseite). */
    val pendingDraft = MutableStateFlow<RecommendationDraft?>(null)

    /**
     * Analysiert einen erfassten Text und bereitet die Bestätigung vor.
     * Es wird noch nichts gespeichert.
     */
    fun submitForConfirmation(
        rawText: String,
        source: String,
        categoryHint: RecommendationCategory? = null
    ) {
        val draft = repository.analyze(rawText, categoryHint).draft
        pendingDraft.value = draft.copy(source = source)
    }

    /** Bereitet das Bearbeiten eines bestehenden Datensatzes vor. */
    fun startEdit(rec: MedicalRecommendation) {
        pendingDraft.value = RecommendationDraft(
            originalText = rec.originalText,
            source = rec.source,
            title = rec.title,
            category = rec.category,
            medication = rec.medication,
            action = rec.action,
            timePoint = rec.timePoint,
            referencePoint = rec.referencePoint,
            additionalInfo = extractSummaryField(rec.recognizedRecommendation, "Weitere Information:"),
            notes = rec.notes,
            status = rec.confirmationStatus,
            isUnclear = rec.confirmationStatus == com.medrec.model.ConfirmationStatus.UNCLEAR,
            warnings = emptyList(),
            existingId = rec.id,
            creationDate = rec.creationDate
        )
    }

    /**
     * Speichert den (möglicherweise bearbeiteten) Entwurf in der verschlüsselten
     * Datenbank. Bei Verschlüsselungsfehlern wird nichts gespeichert.
     */
    fun confirmPending(draft: RecommendationDraft) {
        viewModelScope.launch {
            try {
                val rec = repository.buildRecommendation(draft)
                if (draft.existingId != null) {
                    repository.update(rec)
                } else {
                    repository.insert(rec)
                }
                pendingDraft.value = null
            } catch (e: IllegalStateException) {
                operationError.value =
                    "Speichern fehlgeschlagen: die Daten konnten nicht verschlüsselt werden. " +
                    "Es wurden keine Daten im Klartext gespeichert."
            }
        }
    }

    /** Verwirft den aktuellen Entwurf (ohne Speichern). */
    fun rejectPending() {
        pendingDraft.value = null
    }

    fun clearError() {
        operationError.value = null
    }

    // ------------------------------------------------------------------- CRUD

    suspend fun getById(id: Int): MedicalRecommendation? = repository.getById(id)

    fun delete(rec: MedicalRecommendation) {
        viewModelScope.launch {
            reminderScheduler.cancel(rec.id)
            repository.delete(rec)
        }
    }

    fun filterByCategory(
        list: List<MedicalRecommendation>,
        category: RecommendationCategory?
    ): List<MedicalRecommendation> = repository.filterByCategory(list, category)

    // -------------------------------------------------------- Datenverwaltung

    /** Erstellt eine lokale JSON-Exportdatei. */
    fun exportData(): File =
        DataExporter.exportToJson(appContext, allRecommendations.value)

    /** Share-Intent für die Exportdatei. */
    fun shareExport(file: File) = DataExporter.shareIntent(appContext, file)

    /** Löscht alle Daten: Empfehlungen, Erinnerungen und aufgenommene Audios. */
    fun deleteAllData() {
        viewModelScope.launch {
            reminderScheduler.cancelAll()
            repository.deleteAll()
            runCatching {
                File(appContext.filesDir, "recordings").deleteRecursively()
            }
        }
    }

    // ------------------------------------------------------------ Erinnerungen

    /** Prüft die Sicherheitsregeln: nur bestätigte Empfehlungen mit Zeitangabe. */
    fun canCreateReminder(rec: MedicalRecommendation): Boolean =
        repository.canCreateReminder(rec)

    /**
     * Plant eine Erinnerung anhand des vom Nutzer bestätigten Bezugsdatums.
     * @return der berechnete Zeitpunkt oder null, wenn keine Erinnerung
     *         zulässig ist (dann wurde auch nichts geplant).
     */
    fun scheduleReminder(rec: MedicalRecommendation, referenceDate: LocalDate): LocalDateTime? {
        val triggerAt = ReminderPlanner.planReminder(rec, referenceDate) ?: return null
        viewModelScope.launch {
            try {
                reminderScheduler.schedule(rec, triggerAt)
            } catch (e: Exception) {
                operationError.value = "Erinnerung konnte nicht geplant werden."
            }
        }
        return triggerAt
    }

    /** Storniert die Erinnerung einer Empfehlung. */
    fun cancelReminder(recId: Int) {
        viewModelScope.launch { reminderScheduler.cancel(recId) }
    }

    // --------------------------------------------------------------- Factory

    companion object {
        fun factory(application: MedRecApplication): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val container = application.container
                    MainViewModel(
                        appContext = application.applicationContext,
                        repository = container.repository,
                        consentStore = container.consentStore,
                        reminderScheduler = container.reminderScheduler
                    )
                }
            }
    }

    // --------------------------------------------------------------- Helpers

    private fun extractSummaryField(summary: String, prefix: String): String? =
        summary.lineSequence()
            .firstOrNull { it.startsWith(prefix) }
            ?.removePrefix(prefix)
            ?.trim()
            ?.takeIf { it.isNotBlank() && it !in setOf("keine", "nicht erkannt", "nicht angegeben") }
}
