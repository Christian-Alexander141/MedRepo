package com.medrec.model

/**
 * Domänenmodell einer ärztlichen Empfehlung.
 *
 * Reine Datenklasse ohne Android-/Room-Abhängigkeiten.
 * Die persistente Form (verschlüsselt) bildet [com.medrec.data.RecommendationEntity] ab;
 * die Übersetzung übernimmt das Repository.
 *
 * Wichtige Regel der App: Felder, die nicht erkannt wurden, bleiben null.
 * Es werden niemals Informationen ergänzt oder erfunden.
 */
data class MedicalRecommendation(
    /** Eindeutige Datensatz-ID */
    val id: Int = 0,

    /** Kurze Bezeichnung der Empfehlung */
    val title: String,

    /** Ursprüngliche ärztliche Aussage (wörtlich, unverändert) */
    val originalText: String,

    /** Strukturierte Darstellung der Erkennung */
    val recognizedRecommendation: String,

    /** Kategorie */
    val category: RecommendationCategory,

    /** Medikament, sofern im Text eindeutig genannt (sonst null) */
    val medication: String?,

    /** Erkannte Handlung */
    val action: String?,

    /** Zeitpunkt, wann die Handlung auszuführen ist */
    val timePoint: String?,

    /** Bezugspunkt, z. B. geplanter Operationstermin */
    val referencePoint: String?,

    /** Quelle: Sprachaufnahme, Dokument oder manuelle Eingabe */
    val source: String,

    /** Erstellungsdatum (Epoch-Millis) */
    val creationDate: Long,

    /** Bestätigungsstatus */
    val confirmationStatus: ConfirmationStatus,

    /** Notizen */
    val notes: String?
)
