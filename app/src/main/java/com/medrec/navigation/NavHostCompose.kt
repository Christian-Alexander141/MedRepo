package com.medrec.navigation

import androidx.navigation.NavController
import androidx.navigation.compose.NavHostNavigatorReceiver
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.navigation.topAppNavBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.medrec.ui.StartScreen
import com.medrec.ui.RecommendationsScreen
import com.medrec.ui.ConfirmationScreen
import com.medrec.ui.SettingsScreen
import com.medrec.ui.RemindersScreen
import com.medrec.ui.SpeechRecordingScreen
import com.medrec.ui.DocumentCaptureScreen
import com.medrec.ui.ManualInputScreen
import com.medrec.ui.theme.MedRecTheme

@Composable
fun MedRecNavigation() {
    val navController = rememberNavController()

    Scaffold(
        topBar = {
            topAppNavBar(
                navigator = navController,
                enabled = true,
                backButtonContent = {
                    androidx.compose.material3.BackButton(
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            )
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = "start_screen",
            modifier = Modifier.fillMaxSize()
        ) {
            // Startbildschirm
            composable("start_screen") {
                StartScreen(
                    onRecordAudio = { navController.navigate("speech_recording_screen") },
                    onCaptureDocument = { navController.navigate("document_capture_screen") },
                    onManualInput = { navController.navigate("manual_input_screen") }
                )
            }

            // Sprachaufnahme
            composable("speech_recording_screen") {
                SpeechRecordingScreen(
                    onRecordingComplete = { audioPath ->
                        // Hier würde der erkannte Text verarbeitet und zur Bestätigung weitergeleitet
                        navController.popBackStack()
                    },
                    onCancel = { navController.popBackStack() }
                )
            }

            // Dokument erfassen
            composable("document_capture_screen") {
                DocumentCaptureScreen(
                    onCaptureComplete = { capturedText, imageUri ->
                        // Text zur weiteren Verarbeitung/use übergeben
                        navController.popBack_stack()
                    },
                    onCancel = { navController.popBack_stack() }
                )
            }

            // Manuelle Eingabe
            composable("manual_input_screen") {
                ManualInputScreen(
                    onSave = { rec ->
                        // Zur Bestätigung weiterleiten
                        navController.navigate("confirmation_screen") {
                            // Empfehlung als Argument übergeben (vereinfacht)
                        }
                    },
                    onCancel = { navController.popBack_stack() }
                )
            }

            // Meine Empfehlungen
            composable("recommendations_screen") {
                RecommendationsScreen(
                    onRecommendationSelected = { rec ->
                        navController.navigate("confirmation_screen") {
                            // Daten an ConfirmationScreen übergeben
                        }
                    }
                )
            }

            // Bestätigungsseite
            composable("confirmation_screen") {
                ConfirmationScreen(
                    onConfirm = { rec ->
                        // In Datenbank speichern
                        viewModel.insertRecommendation(rec)
                        navController.popBack_stack()
                    },
                    onReject = {
                        navController.popBack_stack()
                    },
                    onBack = { navController.popBack_stack() }
                )
            }

            // Einstellungen
            composable("settings_screen") {
                SettingsScreen()
            }

            // Erinnerungen
            composable("reminders_screen") {
                RemindersScreen()
            }
        }
    }
}