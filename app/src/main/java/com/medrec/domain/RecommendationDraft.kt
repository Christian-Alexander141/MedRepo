package com.medrec.domain

import com.medrec.model.RecommendationCategory

/**
 * Zwischenstand der Erfassung: roher Text plus strukturierter Erkennungsvorschlag.
 * Wird auf der Bestätigungsseite angezeigt und dort bearbeitet,
 * bevor etwas in der Datenbank gespeichert wird.
 */
data class RecommendationDraft(
    /** Ursprüngliche Aussage, wörtlich */
    val originalText: String,
    /** Quelle der Erfassung */
    val source: String,
    /** Kurztitel */
    val title: String,
    val category: RecommendationCategory,
    val medication: String?,
    val action: String?,
    val timePoint: String?,
    val referencePoint: String?,
    /** Weitere Information, z. B. „erst nach Rücksprache“ */
    val additionalInfo: String?,
    /** Notizen des Nutzers */
    val notes: String? = null,
    /** Statusvorschlag: UNCONFIRMED, bei Unsicherheit UNCLEAR */
    val status: ConfirmationStatus = ConfirmationStatus.UNCONFIRMED,
    /** true, wenn die Erkennung unsicher/unvollständig ist */
    val isUnclear: Boolean = false,
    /** Hinweise, die der Nutzer beachten sollte */
    val warnings: List<String> = emptyList(),
    /** Bei Bearbeitung: ID des bestehenden Datensatzes */
    val existingId: Int? = null,
    /** Bei Bearbeitung: ursprüngliches Erstellungsdatum */
    val creationDate: Long? = null
) {
    /** Kurze Zusammenfassung der strukturierten Erkennung (für die Anzeige). */
    fun structuredSummary(): String = buildString {
        appendLine("Handlung: ${action ?: "nicht erkannt"}")
        appendLine("Zeitpunkt: ${timePoint ?: "nicht angegeben"}")
        appendLine("Bezugspunkt: ${referencePoint ?: "nicht angegeben"}")
        appendLine("Medikament: ${medication ?: "nicht erkannt"}")
        append("Weitere Information: ${additionalInfo ?: "keine"}")
    }
}

/** Ergebnis der Analyse: reine Funktion, ohne Seiteneffekte. */
data class AnalysisResult(
    val draft: RecommendationDraft
)
