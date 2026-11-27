package com.medrec.repository

import com.medrec.data.MedRecDatabase
import com.medrec.data.RecommendationEntity
import com.medrec.domain.AnalysisResult
import com.medrec.domain.RecommendationAnalyzer
import com.medrec.domain.RecommendationDraft
import com.medrec.domain.ReminderPlanner
import com.medrec.model.ConfirmationStatus
import com.medrec.model.MedicalRecommendation
import com.medrec.model.RecommendationCategory
import com.medrec.util.KeystoreEncryptionUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository kapselt den gesamten Datenzugriff.
 *
 * - Alle Textinhalte werden vor dem Speichern mit dem Android-Keystore
 *   verschlüsselt und beim Lesen wieder entschlüsselt.
 * - Die UI arbeitet ausschließlich mit Klartext-Objekten des Domänenmodells.
 * - Analyse und Erinnerungsplanung liegen als reine Funktionen in der
 *   Domain-Schicht und werden hier nur durchgereicht.
 */
class RecommendationRepository(private val database: MedRecDatabase) {

    private val analyzer = RecommendationAnalyzer()

    private val dao get() = database.recommendationDao()

    /** Alle Empfehlungen (entschlüsselt), neueste zuerst. */
    val allRecommendations: Flow<List<MedicalRecommendation>> =
        dao.getAllSortedByDate().map { list -> list.map { it.toDomain() } }

    /** Anzahl gespeicherter Empfehlungen. */
    val count: Flow<Int> = dao.count()

    // ---------------------------------------------------------------- Erfassung

    /** Analysiert einen erfassten Text zu einem Erkennungsvorschlag. */
    fun analyze(rawText: String, categoryHint: RecommendationCategory? = null): AnalysisResult =
        AnalysisResult(analyzer.analyze(rawText, categoryHint))

    /**
     * Baut aus einem (ggf. vom Nutzer bearbeiteten) Entwurf den finalen
     * Datensatz. Existiert bereits ein Datensatz, werden ID und
     * Erstellungsdatum beibehalten.
     */
    fun buildRecommendation(draft: RecommendationDraft): MedicalRecommendation {
        val now = System.currentTimeMillis()
        return MedicalRecommendation(
            id = draft.existingId ?: 0,
            title = draft.title.ifBlank { "Ärztliche Empfehlung" },
            originalText = draft.originalText,
            recognizedRecommendation = draft.structuredSummary(),
            category = draft.category,
            medication = draft.medication,
            action = draft.action,
            timePoint = draft.timePoint,
            referencePoint = draft.referencePoint,
            source = draft.source,
            creationDate = draft.creationDate ?: now,
            confirmationStatus = draft.status,
            notes = draft.notes
        )
    }

    // ------------------------------------------------------------------- CRUD

    /** Speichert eine neue Empfehlung (verschlüsselt). */
    suspend fun insert(rec: MedicalRecommendation): Long {
        return dao.insert(rec.toEntity())
    }

    /** Aktualisiert eine bestehende Empfehlung (verschlüsselt). */
    suspend fun update(rec: MedicalRecommendation) {
        dao.update(rec.toEntity())
    }

    suspend fun delete(rec: MedicalRecommendation) {
        dao.delete(rec.toEntity())
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }

    suspend fun getById(id: Int): MedicalRecommendation? = dao.getById(id)?.toDomain()

    // ----------------------------------------------------------- Suchen/Filtern

    /** Sucht im Klartext (nach dem Entschlüsseln) nach einem Stichwort. */
    fun search(list: List<MedicalRecommendation>, keyword: String): List<MedicalRecommendation> {
        if (keyword.isBlank()) return list
        val k = keyword.trim().lowercase()
        return list.filter {
            it.title.lowercase().contains(k) || it.originalText.lowercase().contains(k)
        }
    }

    /** Filtert nach Kategorie. */
    fun filterByCategory(
        list: List<MedicalRecommendation>,
        category: RecommendationCategory?
    ): List<MedicalRecommendation> =
        if (category == null) list else list.filter { it.category == category }

    // ------------------------------------------------------- Erinnerungsprüfung

    /**
     * Sicherheitsprüfung: Eine Erinnerung darf nur aus einer bestätigten
     * Empfehlung mit eindeutiger Zeitangabe erstellt werden.
     */
    fun canCreateReminder(rec: MedicalRecommendation): Boolean =
        ReminderPlanner.canPlanReminder(rec)

    // ------------------------------------------------------------- Übersetzung

    private fun MedicalRecommendation.toEntity(): RecommendationEntity {
        // Verschlüsselung darf niemals stillschweigend ins Leere laufen:
        // bei Fehler wird eine Exception geworfen (kein Klartext-Speichern).
        return RecommendationEntity(
            id = id,
            titel = KeystoreEncryptionUtil.encrypt(title),
            originaltext = KeystoreEncryptionUtil.encrypt(originalText),
            erkannteEmpfehlung = KeystoreEncryptionUtil.encrypt(recognizedRecommendation),
            kategorie = KeystoreEncryptionUtil.encrypt(category.name),
            medikament = KeystoreEncryptionUtil.encryptOrNull(medication),
            handlung = KeystoreEncryptionUtil.encryptOrNull(action),
            zeitpunkt = KeystoreEncryptionUtil.encryptOrNull(timePoint),
            bezugspunkt = KeystoreEncryptionUtil.encryptOrNull(referencePoint),
            quelle = KeystoreEncryptionUtil.encrypt(source),
            erstellungsdatum = creationDate,
            bestaetigungsstatus = confirmationStatus.name,
            notizen = KeystoreEncryptionUtil.encryptOrNull(notes)
        )
    }

    private fun RecommendationEntity.toDomain(): MedicalRecommendation {
        // Bei fehlerhafter Entschlüsselung wird ein sichtbarer Platzhalter
        // statt einer Crash-Exception angezeigt.
        return MedicalRecommendation(
            id = id,
            title = KeystoreEncryptionUtil.decryptOrNull(titel) ?: DECRYPT_ERROR,
            originalText = KeystoreEncryptionUtil.decryptOrNull(originaltext) ?: DECRYPT_ERROR,
            recognizedRecommendation = KeystoreEncryptionUtil.decryptOrNull(erkannteEmpfehlung) ?: DECRYPT_ERROR,
            category = RecommendationCategory.fromName(
                KeystoreEncryptionUtil.decryptOrNull(kategorie)
            ),
            medication = KeystoreEncryptionUtil.decryptOrNull(medikament),
            action = KeystoreEncryptionUtil.decryptOrNull(handlung),
            timePoint = KeystoreEncryptionUtil.decryptOrNull(zeitpunkt),
            referencePoint = KeystoreEncryptionUtil.decryptOrNull(bezugspunkt),
            source = KeystoreEncryptionUtil.decryptOrNull(quelle) ?: "Unbekannt",
            creationDate = erstellungsdatum,
            confirmationStatus = ConfirmationStatus.fromName(bestaetigungsstatus),
            notes = KeystoreEncryptionUtil.decryptOrNull(notizen)
        )
    }

    companion object {
        const val DECRYPT_ERROR = "[Nicht entschlüsselbar]"
    }
}
