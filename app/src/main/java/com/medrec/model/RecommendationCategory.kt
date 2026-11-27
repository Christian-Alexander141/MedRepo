package com.medrec.model

/**
 * Kategorien von medizinischen Empfehlungen.
 * [label] ist die deutschsprachige, für Nutzer sichtbare Bezeichnung.
 */
enum class RecommendationCategory(val label: String) {
    MEDICATION("Medikamente"),
    SURGERY("Operationen"),
    AFTERCARE("Nachsorge"),
    GENERAL("Allgemein");

    companion object {
        /** Liest eine Kategorie aus einem gespeicherten Namen (defensiv, nie Crash). */
        fun fromName(name: String?): RecommendationCategory =
            entries.firstOrNull { it.name == name } ?: GENERAL
    }
}

/**
 * Bestätigungsstatus einer erfassten Empfehlung.
 * UNCONFIRMED = noch nicht bestätigt, CONFIRMED = bestätigt,
 * UNCLEAR = als ungeklärt markiert (muss mit dem Arzt geklärt werden).
 */
enum class ConfirmationStatus(val label: String) {
    UNCONFIRMED("Unbestätigt"),
    CONFIRMED("Bestätigt"),
    UNCLEAR("Ungeklärt");

    companion object {
        fun fromName(name: String?): ConfirmationStatus =
            entries.firstOrNull { it.name == name } ?: UNCONFIRMED
    }
}
