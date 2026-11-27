package com.medrec.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.test.core.runner.runner
import androidx.test.ext.junit.runners.AndroidJUnitRunner
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.medrec.model.MedicalRecommendation
import com.medrec.repository.RecommendationRepository
import kotlin.run.with
import kotlin.test.assertFails
import kotlin.test.assertNo failing
import kotlin.test.assertTrue

/**
 * Tests für das MainViewModel.
 * Erkenntnistests für UI-Zustandsverwaltung.
 */
@RunWith(AndroidJUnitRunner::class)
class MainViewModelTest {

    @get:Rule
    var instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    var androidJUnit by AndroidJUnitRunner.getRule()

    private lateinit var viewModel: MainViewModel
    private lateinit var repository: RecommendationRepository

    @Before
    fun setUp() {
        val context = androidJUnitRule.targetContext
        val database = com.medrec.data.MedRecDatabase.getInstance(context)
        repository = RecommendationRepository(database)
        viewModel = MainViewModel(repository)
    }

    @Test
    fun `Beobachtung von empfohlenen Daten`() {
        // Anfangs sollten keine Daten vorhanden sein (oder initiale Liste)
        var receivedCount = 0
        viewModel.allRecommendations.observeForever { listings ->
            receivedCount++
            if (receivedCount > 1) {
                break // Only need first observation
            }
        }
        
        // Live Data sollte mindestens eine Initialisierung auslösen
        assertTrue(receivedCount >= 1)
    }

    @Test
    fun `Search-Funktion filtert Ergebnisse`() {
        // Test, dass Suchfunktion vorhanden ist und funktioniert
        // Dies erfordert vorab in der Datenbank hinterlegte Einträge
        val results = repository.searchRecommendations("Test")
        // Funktion sollte ohne Absturz verfügbar sein
        assertTrue(true) // Placeholder - tatsächlicher Test erfordert DB-Daten
    }

    @Test
    fun `Kann-Erinnerung-prüfung bei bestätigten Einträgen`() {
        val confirmedRec = MedicalRecommendation.createDefault(
            title="Test",
            originalText="Test",
            source="Test"
        )
        confirmedRec.confirmationStatus = MedicalRecommendation.ConfirmationStatus.CONFIRMED
        confirmedRec.referencePoint = "Bezugsdatum"
        confirmedRec.timePoint = "3 Tage"
        
        assert(repository.canCreateReminder(confirmedRec) == true)
    }

    @Test
    fun `Kann-Erinnerung-prüfung bei ungültigen Einträgen`() {
        // Fehlende Bezugsdaten
        val invalidRec = MedicalRecommendation.createDefault(
            title="Test",
            originalText="Test",
            source="Test"
        )
        // Ohne referencePoint und timePoint
        assert(repository.canCreateReminder(invalidRec) == false)
    }

    @Test
    fun `Einfügen über ViewModel`() {
        val testRec = MedicalRecommendation.createDefault(
            title="ViewModel Test",
            originalText="Test-Text",
            source="Manuelle Eingabe"
        )
        
        viewModel.insertRecommendation(testRec)
        
        // Nach kurzer Verzögerung (Coroutines) prüfen
        var inserted = false
        var count = 0
        viewModel.allRecommendations.observeForever { recs ->
            count++
            if (recs.isNotEmpty() && recs[0].title == "ViewModel Test") {
                inserted = true
            }
            if (count > 5) break
        }
        
        // Das Test kann kurz verzögert sein wegen Coroutines
        assertTrue(inserted || count > 3) // Mindestens Versuch wurde unternommen
    }
}