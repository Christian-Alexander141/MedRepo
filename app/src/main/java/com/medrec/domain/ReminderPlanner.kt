package com.medrec.domain

import com.medrec.model.ConfirmationStatus
import com.medrec.model.MedicalRecommendation
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale

/**
 * Plant lokale Erinnerungen aus **bestätigten** Empfehlungen.
 *
 * Sicherheitsregeln (Produktvorgabe):
 * 1. Nur Empfehlungen mit Status [ConfirmationStatus.CONFIRMED] können eine
 *    Erinnerung auslösen.
 * 2. Relative Zeitangaben werden ausschließlich anhand eines vom Nutzer
 *    bestätigten Bezugsdatums berechnet.
 * 3. Fehlt das Bezugsdatum oder ist die Zeitangabe unklar, wird **keine**
 *    Erinnerung geplant (Rückgabe: null).
 *
 * Reine Funktion ohne Android-Abhängigkeiten → direkt unit-getestet.
 */
object ReminderPlanner {

    /** Rechnerischer Versatz einer relativen Zeitangabe. */
    data class ReminderOffset(
        val amount: Int,
        val unit: ChronoUnit,
        val before: Boolean
    )

    enum class ChronoUnit { HOURS, DAYS, WEEKS, MONTHS }

    /**
     * Liest eine Zeitangabe wie „drei Tage vor der Operation“ aus dem Text.
     * Gibt null zurück, wenn nichts Eindeutiges gefunden wird.
     */
    fun parseOffset(text: String?): ReminderOffset? {
        if (text.isNullOrBlank()) return null
        val lower = text.lowercase()
        val match = OFFSET_REGEX.find(lower) ?: return null
        val amount = NUMBER_WORDS[match.groupValues[1]] ?: match.groupValues[1].toIntOrNull() ?: return null
        val unit = when {
            match.groupValues[2].startsWith("stunde") -> ChronoUnit.HOURS
            match.groupValues[2].startsWith("tag") -> ChronoUnit.DAYS
            match.groupValues[2].startsWith("woche") -> ChronoUnit.WEEKS
            match.groupValues[2].startsWith("monat") -> ChronoUnit.MONTHS
            else -> return null
        }
        val before = match.groupValues[3] == "vor"
        return ReminderOffset(amount, unit, before)
    }

    /**
     * Berechnet den Erinnerungszeitpunkt.
     *
     * @param rec Empfehlung (muss bestätigt sein)
     * @param referenceDate Vom Nutzer bestätigtes Bezugsdatum, z. B. Operationstermin
     * @return geplanter Zeitpunkt oder null, wenn keine Erinnerung zulässig ist
     */
    fun planReminder(rec: MedicalRecommendation, referenceDate: LocalDate?): LocalDateTime? {
        // Regel 1: nur bestätigte Empfehlungen
        if (rec.confirmationStatus != ConfirmationStatus.CONFIRMED) return null
        // Regel 2: Bezugsdatum muss vom Nutzer bestätigt sein
        if (referenceDate == null) return null
        // Regel 3: Zeitangabe muss eindeutig interpretierbar sein
        val offset = parseOffset(rec.timePoint) ?: return null

        // Basis: Bezugsdatum um 9:00 Uhr (ruhiger, bestätigbarer Termin)
        val base = referenceDate.atTime(9, 0)
        val target = when (offset.unit) {
            ChronoUnit.HOURS -> if (offset.before) base.minusHours(offset.amount.toLong()) else base.plusHours(offset.amount.toLong())
            ChronoUnit.DAYS -> if (offset.before) base.minusDays(offset.amount.toLong()) else base.plusDays(offset.amount.toLong())
            ChronoUnit.WEEKS -> if (offset.before) base.minusWeeks(offset.amount.toLong()) else base.plusWeeks(offset.amount.toLong())
            ChronoUnit.MONTHS -> if (offset.before) base.minusMonths(offset.amount.toLong()) else base.plusMonths(offset.amount.toLong())
        }
        return target
    }

    /**
     * Prüft, ob aus dieser Empfehlung grundsätzlich eine Erinnerung geplant
     * werden kann (ohne Bezugsdatum – das muss der Nutzer noch liefern).
     */
    fun canPlanReminder(rec: MedicalRecommendation): Boolean =
        rec.confirmationStatus == ConfirmationStatus.CONFIRMED && parseOffset(rec.timePoint) != null

    /** Deutsche Anzeige eines Datums, z. B. „17. Dezember 2026“. */
    fun formatDate(date: LocalDate): String {
        val month = date.month.getDisplayName(TextStyle.FULL, Locale.GERMAN)
        return "${date.dayOfMonth}. $month ${date.year}"
    }

    /** Deutsche Anzeige eines Datums mit Uhrzeit. */
    fun formatDateTime(dateTime: LocalDateTime): String =
        "${formatDate(dateTime.toLocalDate())}, " +
            String.format(Locale.GERMAN, "%02d:%02d", dateTime.hour, dateTime.minute)

    private val OFFSET_REGEX = Regex(
        """(\d{1,3}|eins|zwei|drei|vier|fünf|fuenf|sechs|sieben|acht|neun|zehn|elf|zwölf|zwoelf|zwanzig)\s*""" +
            """(stunden?|tage?|tag|wochen?|woche|monate?|monat)\s*(vor|nach)"""
    )

    private val NUMBER_WORDS = mapOf(
        "eins" to 1, "zwei" to 2, "drei" to 3, "vier" to 4,
        "fünf" to 5, "fuenf" to 5, "sechs" to 6, "sieben" to 7,
        "acht" to 8, "neun" to 9, "zehn" to 10, "elf" to 11,
        "zwölf" to 12, "zwoelf" to 12, "zwanzig" to 20
    )
}
