package com.medrec.util

import android.content.Context

/**
 * Speichert die Einwilligungen des Nutzers (Privacy by Design/Default).
 * - Gesundheitsdaten-Verarbeitung: Pflicht vor der ersten Nutzung
 * - Sprachaufnahme: separate Einwilligung
 *
 * Widerruf jederzeit möglich (siehe Einstellungen).
 */
class ConsentStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("medrec_consent", Context.MODE_PRIVATE)

    /** Einwilligung zur Verarbeitung der Gesundheitsdaten (lokal). */
    var healthDataConsent: Boolean
        get() = prefs.getBoolean(KEY_HEALTH, false)
        set(value) = prefs.edit().putBoolean(KEY_HEALTH, value).apply()

    /** Einwilligung zur Sprachaufnahme. */
    var recordingConsent: Boolean
        get() = prefs.getBoolean(KEY_RECORDING, false)
        set(value) = prefs.edit().putBoolean(KEY_RECORDING, value).apply()

    /** Widerruft alle Einwilligungen. */
    fun revokeAll() {
        prefs.edit()
            .putBoolean(KEY_HEALTH, false)
            .putBoolean(KEY_RECORDING, false)
            .apply()
    }

    private companion object {
        const val KEY_HEALTH = "health_data_consent"
        const val KEY_RECORDING = "recording_consent"
    }
}
