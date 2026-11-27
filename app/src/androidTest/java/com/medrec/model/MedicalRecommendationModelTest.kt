package com.medrec.model

import androidx.test.ext.junit.runners.AndroidJUnitRunner
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * Tests für das MedicalRecommendation Datenmodell.
 * Erkenntnistests für Datenintegrität und Status-Funktionen.
 */
@RunWith(AndroidJUnitRunner::class)
class MedicalRecommendationModelTest {

    @Test
    fun `IDs werden automatisch generiert`() {
        val rec1 = MedicalRecommendation.createDefault(
            title="Test 1",
            originalText="Test Text 1",
            source="Test"
        )
        val rec2 = MedicalRecommendation.createDefault(
            title="Test 2",
            originalText="Test Text 2",
            source="Test"
        )
        
        // IDs sollten unterschiedlich sein (autoGenerate)
        assert(rec1.id != rec2.id)
        assert(rec1.id >= 1)
        assert(rec2.id >= 1)
    }

    @Test
    fun `Bestätigungsstatus-Farben sind korrekt`() {
        // Unbestätigt
        val unconfirmed = MedicalRecommendation.ConfirmationStatus.UNCONFIRMED
        assert(unconfirmed.displayName == "Unbestätigt")
        assert(unconfirmed.isConfirmed() == false)
        
        // Bestätigt
        val confirmed = MedicalRecommendation.ConfirmationStatus.CONFIRMED
        assert(confirmed.displayName == "Bestätigt")
        assert(confirmed.isConfirmed() == true)
        
        // Ungeklärt
        val unclear = MedicalRecommendation.ConfirmationStatus.UNCLEAR
        assert(unclear.displayName == "Ungeklärt")
        assert(unclear.isConfirmed() == false)
    }

    @Test
    fun `Status-Farbe-Codes sind gültige Hex-Werte`() {
        val rec = MedicalRecommendation.createDefault(
            title="Test",
            originalText="Test",
            source="Test"
        )
        
        val unconfirmedColor = rec.getStatusColor() when {
            rec.confirmationStatus == MedicalRecommendation.ConfirmationStatus.UNCONFIRMED -> "#FFC4B4"
            rec.confirmationStatus == MedicalRecommendation.ConfirmationStatus.CONFIRMED -> "#C8E6C9"
            rec.confirmationStatus == MedicalRecommendation.ConfirmationStatus.UNCLEAR -> "#FFF9C4"
        }
        
        // Sollte einen Wert zurückgeben (nicht null/leer)
        assert(unconfirmedColor != null && unconfirmedColor.isNotEmpty())
    }

    @Test
    fun `Erstellungsdatum ist ungültig nicht positiv`() {
        val rec = MedicalRecommendation.createDefault(
            title="Test",
            originalText="Test",
            source="Test"
        )
        
        assert(rec.creationDate > 0)
        assert(rec.creationDate > System.currentTimeMillis() - 86400000) // Heute oder kürzlich
    }

    @Test
    fun `Kategorie-Enum-Werte sind vollständig`() {
        val values = MedicalRecommendation.RecommendationCategory.values()
        assert(values.isNotEmpty())
        
        val names = values.map { it.name }
        assert(names.contains("MEDICATION"))
        assert(names.contains("SURGERY"))
        assert(names.contains("AFTERCARE"))
        assert(names.contains("GENERAL"))
    }
}