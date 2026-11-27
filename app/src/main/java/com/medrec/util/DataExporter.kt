package com.medrec.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.medrec.model.MedicalRecommendation
import com.google.gson.GsonBuilder
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lokaler Export der eigenen Daten als JSON-Datei.
 * Die Datei wird ausschließlich lokal im App-Cache erzeugt und über einen
 * Geteil-Dialog an einen vom Nutzer gewählten Ort übergeben – es gibt
 * keinen automatischen Upload.
 */
object DataExporter {

    /**
     * Schreibt alle Empfehlungen (im Klartext, wie der Nutzer sie sieht)
     * in eine JSON-Datei.
     */
    fun exportToJson(context: Context, recommendations: List<MedicalRecommendation>): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.GERMAN).format(Date())
        val file = File(dir, "medrepo_export_$stamp.json")

        val payload = mapOf(
            "app" to "MedRepo",
            "exportiert_am" to SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.GERMAN).format(Date()),
            "hinweis" to "Lokaler Export Ihrer eigenen Daten. Enthält Gesundheitsdaten – Umsicht beim Teilen.",
            "empfehlungen" to recommendations
        )

        val gson = GsonBuilder().setPrettyPrinting().create()
        file.writeText(gson.toJson(payload))
        return file
    }

    /** Teilt die Exportdatei über einen System-Dialog. */
    fun shareIntent(context: Context, file: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TITLE, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
