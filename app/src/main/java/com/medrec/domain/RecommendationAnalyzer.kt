package com.medrec.domain

import com.medrec.model.ConfirmationStatus
import com.medrec.model.ConfirmationStatus
import com.medrec.model.RecommendationCategory

/**
 * Regelbasierte, konservative Analyse erfasster Texte.
 *
 * Leitprinzip (Produktvorgabe): **Zuverlässigkeit vor Automatisierung.**
 * - Es werden nur Informationen übernommen, die wörtlich im Text stehen.
 * - Fehlende Angaben bleiben null – niemals werden Medikamente, Zeitpunkte
 *   oder Handlungen erfunden oder „aufgefüllt“.
 * - Ist eine Handlung nicht eindeutig erkennbar, wird der Entwurf als
 *   [ConfirmationStatus.UNCLEAR] markiert und mit Warnhinweisen versehen.
 *
 * Die Klasse ist absichtlich eine reine Funktion (kein Android-Import),
 * damit sie direkt unit-getestet werden kann.
 */
class RecommendationAnalyzer {

    /**
     * Analysiert den erfassten Text.
     *
     * @param rawText Ursprünglicher, unveränderter Text
     * @param categoryHint Optionale Kategorie-Auswahl des Nutzers (manuelle Eingabe).
     *                     Eine explizite Auswahl des Nutzers hat Vorrang.
     */
    fun analyze(rawText: String, categoryHint: RecommendationCategory? = null): RecommendationDraft {
        val text = rawText.trim()
        val lower = text.lowercase()

        // --- Kategorie -------------------------------------------------------
        val category = when {
            categoryHint != null && categoryHint != RecommendationCategory.GENERAL -> categoryHint
            MEDICATION_KEYWORDS.any { lower.contains(it) } -> RecommendationCategory.MEDICATION
            SURGERY_KEYWORDS.any { lower.contains(it) } -> RecommendationCategory.SURGERY
            AFTERCARE_KEYWORDS.any { lower.contains(it) } -> RecommendationCategory.AFTERCARE
            else -> RecommendationCategory.GENERAL
        }

        // --- Medikament (nur bei explizitem Treffer, sonst null) -------------
        val medication: String? = GENERIC_MEDICATION_TERMS.entries.firstOrNull { lower.contains(it.key) }
            ?.let { it.value }
            ?: BRAND_MEDICATIONS.firstOrNull { lower.contains(it) }

        // --- Handlung --------------------------------------------------------
        val action: String? = ACTION_RULES.firstNotNullOfOrNull { (keywords, label) ->
            if (keywords.any { lower.contains(it) }) label else null
        }

        // --- Zeitpunkt / Bezugspunkt (nur bei direktem Treffer) --------------
        val timeMatch = TIME_REGEX.find(text)
        val timePoint: String?
        val referencePoint: String?
        if (timeMatch != null) {
            val amount = timeMatch.groupValues[1]
            val unit = timeMatch.groupValues[2]
            val direction = timeMatch.groupValues[3]
            val reference = timeMatch.groupValues[4].trim()
            timePoint = "$amount $unit $direction".replaceFirstChar { it.uppercase() }
            referencePoint = reference.replaceFirstChar { it.uppercase() }
        } else {
            timePoint = null
            referencePoint = null
        }

        // --- Weitere Information (wörtlicher Satz mit Rücksprache) ------------
        val additionalInfo: String? = text.split(SENTENCE_SPLIT)
            .map { it.trim() }
            .firstOrNull { sentence ->
                val s = sentence.lowercase()
                (s.contains("rücksprache") || s.contains("ruecksprache") ||
                        s.contains("absprache") || s.contains("rückfrage")) &&
                        sentence.length in 5..200
            }

        // --- Warnhinweise & Unklarheit ---------------------------------------
        val warnings = mutableListOf<String>()
        if (action == null) {
            warnings += "Keine eindeutige Handlung erkannt – bitte mit dem behandelnden Arzt klären."
        }
        if (category == RecommendationCategory.MEDICATION && medication == null) {
            warnings += "Konkretes Medikament nicht erkannt – Bezeichnung und Dosierung mit dem Arzt klären."
        }
        if (medication != null) {
            warnings += "Medikament nur aus dem Text übernommen – nicht verifiziert. Bezeichnung und Dosierung mit Arzt oder Apotheke prüfen."
        }
        if (lower.contains("vor") || lower.contains("nach")) {
            if (timePoint == null) {
                warnings += "Zeitliche Angabe im Text vorhanden, aber nicht eindeutig zugeordnet."
            }
        }
        if (text.length < MIN_TEXT_LENGTH) {
            warnings += "Der erfasste Text ist sehr kurz – möglicherweise unvollständig."
        }

        val isUnclear = action == null || text.length < MIN_TEXT_LENGTH

        // --- Titel -----------------------------------------------------------
        val title = when {
            medication != null && action != null -> "$medication: $action"
            medication != null -> medication
            action != null -> action
            else -> "Ärztliche Empfehlung"
        }

        return RecommendationDraft(
            originalText = text,
            source = "", // wird beim Speichern durch die tatsächliche Quelle ersetzt
            title = title,
            category = category,
            medication = medication,
            action = action,
            timePoint = timePoint,
            referencePoint = referencePoint,
            additionalInfo = additionalInfo,
            status = if (isUnclear) ConfirmationStatus.UNCLEAR else ConfirmationStatus.UNCONFIRMED,
            isUnclear = isUnclear,
            warnings = warnings
        )
    }

    companion object {
        private const val MIN_TEXT_LENGTH = 10

        private val MEDICATION_KEYWORDS = listOf(
            "medikament", "tablette", "einnehmen", "einnahme", "dosierung", "dosis",
            "blutverdünner", "blutverduenner", "antibiotikum", "insulin", "spritze",
            "injizieren", "kapsel", "tropfen", "apotheker", "rezept"
        )

        private val SURGERY_KEYWORDS = listOf(
            "operation", "operativ", "einschnitt", "eingriff", "narkose",
            "narkosemittel", "opsbereich", "vor dem eingriff", "planungstermin"
        )

        private val AFTERCARE_KEYWORDS = listOf(
            "nachsorge", "nachkontrolle", "nachbehandlung", "verband", "wunde",
            "wundheilung", "krankschreibung", "heilungsverlauf", "kontrolltermin",
            "nach dem krankenhausaufenthalt"
        )

        /**
         * Generische Medikamentbegriffe → was angezeigt wird.
         * Der genaue Wirkstoff ist unbekannt und wird kenntlich gemacht.
         */
        private val GENERIC_MEDICATION_TERMS = linkedMapOf(
            "blutverdünner" to "Blutverdünner (genaue Bezeichnung unbekannt)",
            "blutverduenner" to "Blutverdünner (genaue Bezeichnung unbekannt)",
            "schmerzmittel" to "Schmerzmittel (genaue Bezeichnung unbekannt)",
            "blutdruckmittel" to "Blutdruckmittel (genaue Bezeichnung unbekannt)",
            "cholesterinmedikament" to "Cholesterinmedikament (genaue Bezeichnung unbekannt)",
            "antibiotikum" to "Antibiotikum (genaue Bezeichnung unbekannt)"
        )

        /** Markennamen, die wörtlich übernommen werden dürfen. */
        private val BRAND_MEDICATIONS = listOf(
            "marcumar", "aspirin", "insulin", "ibuprofen", "metformin", "ramipril",
            "atorvastatin", "omeprazol", "cortison"
        )

        /** Handlungsregeln: erstes Trefferpaar gewinnt (Reihenfolge = Priorität). */
        private val ACTION_RULES: List<Pair<List<String>, String>> = listOf(
            listOf("absetzen", "unterbrechen", "weglassen", "pause machen", "nicht mehr einnehmen") to "Einnahme unterbrechen/absetzen",
            listOf("reduzieren", "dosis senken", "weniger einnehmen") to "Dosierung reduzieren",
            listOf("erhöhen", "erhoehen", "höhere dosis") to "Dosierung erhöhen",
            listOf("wieder einnehmen", "wiederaufnahme", "fortsetzen", "weiternehmen", "wieder nehmen") to "Einnahme fortsetzen/wiederaufnehmen",
            listOf("einnehmen", "nehmen sie", "einnahme") to "Einnahme wie besprochen",
            listOf("verband wechseln", "verband", "wunde pflegen", "wundversorgung") to "Wundversorgung/Verband",
            listOf("nachkontrolle", "kontrolltermin wahrnehmen", "vorstellen") to "Nachkontrolle wahrnehmen",
            listOf("nicht essen", "nüchtern", "fasten") to "Nüchtern bleiben (keine Nahrungsaufnahme)",
            listOf("krankschreibung", "arztbescheinigung") to "Krankschreibung/Ausfallzeit klären"
        )

        /**
         * Zeitangaben wie „drei Tage vor der Operation“ oder „5 Tage nach dem Eingriff“.
         * Gruppe 1 = Anzahl (Ziffer oder Zahlwort), 2 = Einheit, 3 = vor/nach, 4 = Bezug.
         */
        private val TIME_REGEX = Regex(
            """(?i)\b(\d{1,3}|eins|zwei|drei|vier|fünf|fuenf|sechs|sieben|acht|neun|zehn|elf|zwölf|zwoelf|zwanzig)\s*""" +
                """(stunden?|tage?|tag|wochen?|woche|monate?|monat)\s*""" +
                """(vor|nach)\s+(?:der|dem|des|einer|einem|ihres|ihrem)\s+([\p{L}][\p{L}\s-]{2,40}?)"""
        )

        private val SENTENCE_SPLIT = Regex("""[.!?\n]+""")
    }
}
