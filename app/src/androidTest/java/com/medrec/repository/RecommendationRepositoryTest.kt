package com.medrec.repository

import androidx.test.core.runner.runner
import androidx.test.ext.junit.runners.AndroidJUnitRunner
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Tests für das RecommendationRepository.
 * Erkenntnistests für Datenbank-Operationen und Verschlüsselung.
 */
@RunWith(AndroidJUnitRunner::class)
class RecommendationRepositoryTest {

    private lateinit var repository: RecommendationRepository
    private lateinit var testDatabase: MedRecDatabase

    @Test
    fun `Einfügen und Lesen von Empfehlungen`() = runner {
        // Datenbank für Test initialisieren
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        testDatabase = MedRecDatabase.getInstance(context)
        repository = RecommendationRepository(testDatabase)
        
        // Test-Empfehlung erstellen
        val testRec = MedicalRecommendation.createDefault(
            title="Test-Empfehlung",
            originalText="Test-Arzttext",
            source="Test-Quelle"
        )
        
        // In Datenbank speichern
        repository.insertRecommendation(testRec)
        
        // Aus Datenbank lesen
        val allRecs = repository.allRecommendations
        assert(allRecs.isNotEmpty())
        assert(allRecs.size >= 1)
        
        // Gelesener Eintrag sollte unseren Test-Eintrag enthalten
        val savedRec = allRecs[0]
        assert(savedRec.title == "Test-Empfehlung")
        assert(savedRec.source == "Test-Quelle")
        assert(savedRec.confirmationStatus == MedicalRecommendation.ConfirmationStatus.UNCONFIRMED)
    }

    @Test
    fun `Filtern nach Kategorie`() = runner {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        testDatabase = MedRecDatabase.getInstance(context)
        repository = RecommendationRepository(testDatabase)
        
        // Mehrere Test-Empfehlungen mit unterschiedlichen Kategorien
        val medRec = MedicalRecommendation.createDefault(
            title="Medikamente",
            originalText="Test",
            source="Test"
        )
        medRec.category = MedicalRecommendation.RecommendationCategory.MEDICATION
        repository.insertRecommendation(medRec)
        
        val surRec = MedicalRecommendation.createDefault(
            title="Operation",
            originalText="Test",
            source="Test"
        )
        surRec.category = MedicalRecommendation.RecommendationCategory.SURGERY
        repository.insertRecommendation(surRec)
        
        // Nach Medikamenten filtern
        val medFiltered = repository.filterByCategory("Medikamente")
        assert(medFiltered.size == 1)
        assert(medFiltered[0].title == "Medikamente")
        
        // Nach Operationen filtern
        val surFiltered = repository.filterByCategory("Operationen")
        assert(surFiltered.size == 1)
        assert(surFiltered[0].title == "Operation")
    }

    @Test
    fun `Setzen des Bestätigungsstatus`() = runner {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        testDatabase = MedRecDatabase.getInstance(context)
        repository = RecommendationRepository(testDatabase)
        
        // Test-Empfehlung erstellen und speichern
        val testRec = MedicalRecommendation.createDefault(
            title="Test",
            originalText="Test",
            source="Test"
        )
        repository.insertRecommendation(testRec)
        
        // Status auf "Bestätigt" setzen
        repository.setConfirmationStatus(testRec.id, "Bestätigt")
        
        // Datenbank aktualisierten Status lesen
        val updatedRec = repository.allRecommendations.firstOrNull { it.id == testRec.id }
        assert(updatedRec != null)
        assert(updatedRec?.confirmationStatus?.displayName == "Bestätigt")
    }

    @Test
    fun `Löschen einer Empfehlung`() = runner {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        testDatabase = MedRecDatabase.getInstance(context)
        repository = RecommendationRepository(testDatabase)
        
        // Test-Empfehlung erstellen
        val testRec = MedicalRecommendation.createDefault(
            title="Zum Löschen",
            originalText="Test",
            source="Test"
        )
        repository.insertRecommendation(testRec)
        
        // Anzahl vor dem Löschen prüfen
        val beforeDelete = repository.allRecommendations.size
        assert(beforeDelete >= 1)
        
        // Löschen
        repository.deleteRecommendation(testRec)
        
        // Anzahl nach dem Löschen prüfen
        val afterDelete = repository.allRecommendations.size
        assert(afterDelete < beforeDelete)
    }

    @Test
    fun `Kann-Erinnerung-erstellen-Prüfung`() = runner {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        testDatabase = MedRecDatabase.getInstance(context)
        repository = RecommendationRepository(testDatabase)
        
        // Test 1: Unbestätigte Empfehlung sollte keine Erinnerung erzeugen
        val unconfirmedRec = MedicalRecommendation.createDefault(
            title="Unbestätigt",
            originalText="Test",
            source="Test"
        )
        assert(repository.canCreateReminder(unconfirmedRec) == false)
        
        // Test 2: Bestätigte Empfehlung mit Bezugspunkt und Zeitpunkt
        val confirmedRec = MedicalRecommendation.createDefault(
            title="Bestätigt",
            originalText="Test",
            source="Test"
        )
        confirmedRec.referencePoint = "Operationstermin 20.12.2024"
        confirmedRec.timePoint = "3 Tage"
        assert(repository.canCreateReminder(confirmedRec) == true)
        
        // Test 3: Bestätigt aber fehlender Bezugspunkt
        val confirmedNoPointRec = MedicalRecommendation.createDefault(
            title="Bestätigt aber kein Punkt",
            originalText="Test",
            source="Test"
        )
        confirmedNoPointRec.confirmationStatus = MedicalRecommendation.ConfirmationStatus.CONFIRMED
        // referencePoint ist null
        assert(repository.canCreateReminder(confirmedNoPointRec) == false)
    }
}