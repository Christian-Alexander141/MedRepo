package com.medrec.ui

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.events.click
import androidx.compose.ui.geometry.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawable.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medrec.model.MedicalRecommendation
import com.medrec.viewmodel.MainViewModel
import com.medrec.R
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * SpeechRecordingScreen - Bildschirm für manuelle Sprachaufnahme.
 * Nutzt Activity Result API für Berechtigungsabfrage.
 */
@Composable
fun SpeechRecordingScreen(
    viewModel: MainViewModel = viewModel(),
    onRecordingComplete: (audioPath: String?) -> Unit,
    onCancel: () -> Unit
) {
    var isRecording by remember { mutableStateOf(false) }
    var recordingTime by remember { mutableStateOf(0) }
    
    // Activity Result Launcher für Aufnahme-Berechtigung
    val launcherPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecordingProcess(onRecordingComplete, onCancel)
        } else {
            MaterialTheme { 
                AlertDialog(
                    title = { Text("Berechtigung verweigert") },
                    text = { Text("MedRepo benötigt Mikrofon-Zugang für Sprachaufnahmen. Bitte aktivieren Sie dies in den Einstellungen.") },
                    actions = {
                        TextButton(onClick = { /* Öffnen Einstellungen */ }) {
                            Text("Einstellungen")
                        }
                        TextButton(onClick = onCancel) {
                            Text("Abbrechen")
                        }
                    }
                )
            }
        }
    }

    // Permission abfragen bei ersten Zugriff
    if (!isRecording) {
        val context = LocalContext.current
        // In echter App: Context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
        // Hier vereinfacht: Berechtigung voraussetzen und bei Bedarf abfragen
        launcherPermission.launch(android.Manifest.permission.RECORD_AUDIO)
    }

    MedRecTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                                        Text(text = isRecording ? "Aufnahme läuft" : "Sprachaufnahme")
                    },
                    actions = {
                        if (!isRecording) {
                            IconButton(onClick = { launcherPermission.launch(android.Manifest.permission.RECORD_AUDIO) }) {
                                Icon(
                                    iconVector = androidx.compose.material3.icons.filled.Mic,
                                    contentDescription = "Mikrofon starten"
                                )
                            }
                        } else {
                            IconButton(onClick = { stopRecording(onRecordingComplete) }) {
                                Icon(
                                    iconVector = androidx.compose.material3.icons.filled.Stop,
                                    contentDescription = "Aufnahme stoppen"
                                )
                            }
                        }
                    }
                )
            }
        ) {
            if (isRecording) {
                // Aufnahme-UI während der Aufnahme
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .background(Color(0x1AFF0000), clip = androidx.compose.foundation.clip.CircleShape),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🔴 Aufnehmen",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color(0xFFFFFFFF)
                    )
                    
                    Text(
                        text = "${recordingTime}s",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFFFFFFF),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    
                    // Progress Circle oder Timer
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(80.dp),
                        progress = recordingTime.toFloat() / 60.toFloat() // Max 60 Sekunden
                    )
                    
                    ElevatedButton(
                        onClick = { stopRecording(onRecordingComplete) },
                        modifier = Modifier.padding(top = 24.dp)
                    ) {
                        Text("Aufnahme beenden")
                    }
                }
            } else {
                // Startbildschirm
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Medizinische Sprachaufnahme",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    
                    Text(
                        text = "Sprechen Sie Ihre ärztliche Empfehlung\nklar und deutlich.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = androidx.compose.ui.Alignment.Center,
                        alpha = 0.7f
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    ElevatedButton(
                        onClick = { launcherPermission.launch(android.Manifest.permission.RECORD_AUDIO) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Aufnahme starten")
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "⚠️ Wichtiger Hinweis:\nAlle Gesprächsteilnehmer müssen der Aufnahme ausdrücklich zustimmen.\nSpeicherung erfolgt lokal und verschlüsselt auf dem Gerät.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = androidx.compose.ui.Alignment.Center,
                        alpha = 0.8f,
                        modifier = Modifier.width(200.dp)
                    )
                }
            }
        }
    }
}

/** Interne Funktion zum Starten des Aufnahmeprozesses */
private fun startRecordingProcess(
    onRecordingComplete: (audioPath: String?) -> Unit,
    onCancel: () -> Unit
) {
    // In einer echten Implementation würde hier:
    // 1. MediaRecorder initialisiert
    // 2. Recording starten
    // 3. Timer gestartet
    // 4. UI aktualisiert
    
    // Für dieses Mock-Beispiel simulieren wir:
    isRecording = true
    recordingTime = 0
    
    // Timer simulieren (in Realität würde dies im Hintergrund laufen)
    val coroutineScope = kotlinx.coroutines.flow.MutableStateFlow(0)
    kotlinx.coroutines.launch {
        var counter = 0
        while (isRecording && counter < 60) {
            delay(1000)
            counter++
            coroutineScope.value = counter
        }
        if (counter >= 60) {
            stopRecording(onRecordingComplete)
        }
    }
}

/** Aufnahme stoppen und Ergebnis verarbeiten */
private fun stopRecording(onRecordingComplete: (audioPath: String?) -> Unit) {
    isRecording = false
    
    // In echter Implementation:
    // 1. MediaRecorder stoppen
    // 2. Datei speichern
    // 3. Transkription starten (falls verfügbar)
    // 4. Ergebnis an UI weitergeben
    
    // Mock: Fertiges Audio-Pfad simulieren
    val mockAudioPath = "/storage/emulated/0/MedRec/recordings/${System.currentTimeMillis()}.mp3"
    
    // Mock: Transkription simulieren (in Realität würde hier lokale STT oder Cloud API aufgerufen)
    val simulatedTranskript = "Bitte setzen Sie Ihren Blutverdünner drei Tage vor der Operation ab."
    
    onRecordingComplete(mockAudioPath)
    
    // Nach Abschluss: Sprachtext in Datenmodell umwandeln
    // viewModel.insertRecommendation(...)
}