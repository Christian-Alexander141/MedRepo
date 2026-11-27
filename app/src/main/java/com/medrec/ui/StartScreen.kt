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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarBadge
import androidx.compose.material3.NavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.events.click
import androidx.compose.ui.geometry.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawable.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.isConfigurationNight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medrec.model.MedicalRecommendation
import com.medrec.viewmodel.MainViewModel
import com.medrec.R
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager

/**
 * StartScreen - Der Hauptbildschirm der Anwendung.
 * Bietet die Möglichkeiten zur Erfassung ärztlicher Empfehlungen.
 */
@Composable
fun StartScreen(
    viewModel: MainViewModel = viewModel(),
    onRecordAudio: () -> Unit,
    onCaptureDocument: () -> Unit,
    onManualInput: () -> Unit
) {
    // Permission Status
    var micPermission by remember { mutableStateOf(false) }
    var cameraPermission by remember { mutableStateOf(false) }

    // Permission Launcher
    val launcherMicPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> micPermission = granted }

    val launcherCamPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> cameraPermission = granted }

    // Permission abfragen bei UI-Initialisierung
    if (!micPermission && !cameraPermission) {
        // Berechtigungen abfragen
        launcherMicPermission.launch(android.Manifest.permission.RECORD_AUDIO)
        launcherCamPermission.launch(android.Manifest.permission.CAMERA)
    }

    MedRecTheme {
        Scaffold(
            drawerContent = {
                NavigationDrawer {
                    NavigationDrawerItem(
                        onClick = { /* TODO */ },
                        title = { Text("Start") },
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_baseline_local_hospital_24),
                                contentDescription = null
                            )
                        }
                    )
                    NavigationDrawerItem(
                        onClick = { /* TODO */ },
                        title = { Text("Dokument erfassen") },
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_baseline_camera_alt_24),
                                contentDescription = null
                            )
                        }
                    )
                    NavigationDrawerItem(
                        onClick = { /* TODO */ },
                        title = { Text("Manuelle Eingabe") },
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_baseline_text_snippet_24),
                                contentDescription = null
                            )
                        }
                    )
                    NavigationDrawerItem(
                        onClick = { /* TODO */ },
                        title = { Text("Einstellungen") },
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_baseline_settings_24),
                                contentDescription = null
                            )
                        }
                    )
                }
            },
            bottomBar = {
                NavigationBar {
                    val selectedItem = remember { mutableStateOf(0) }
                    NavigationBarItem(
                        selected = selectedItem.value == 0,
                        onClick = { selectedItem.value = 0 }
                    ) {
                        Icon(
                            iconVector = androidx.compose.material3.icons.filled.Home,
                            contentDescription = "Start"
                        )
                        Text("Start")
                    }
                    NavigationBarItem(
                        selected = selectedItem.value == 1,
                        onClick = { selectedItem.value = 1 }
                    ) {
                        Icon(
                            iconVector = androidx.compose.material3.icons.filled.Hospital,
                            contentDescription = "Empfehlungen"
                        )
                        Text("Empfehlungen")
                    }
                    NavigationBarItem(
                        selected = selectedItem.value == 2,
                        onClick = { selectedItem.value = 2 }
                    ) {
                        Icon(
                            iconVector = androidx.compose.material3.icons.filled.Settings,
                            contentDescription = "Einstellungen"
                        )
                        Text("Einstellungen")
                    }
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                // Titel
                Text(
                    text = "MedRepo",
                    style = MaterialTheme.typography.h4,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                // Willkommensnachricht
                Text(
                    text = "Willkommen in MedRepo\nIhre medizinischen Empfehlungen sicher speichern",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 48.dp)
                )

                // Aufnahme-Buttons - nur wenn Berechtigungen erteilt
                if (micPermission && !cameraPermission) {
                    // Nur Mikrofon verfügbar
                    ElevatedButton(
                        onClick = onRecordAudio,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Text("Sprachaufnahme starten")
                    }
                } else if (cameraPermission && !micPermission) {
                    // Nur Kamera verfügbar
                    OutlinedButton(
                        onClick = onCaptureDocument,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Text("Dokument fotografieren")
                    }
                } else if (micPermission && cameraPermission) {
                    // Beide verfügbar - Row anzeigen
                    Row(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        ElevatedButton(
                            onClick = onRecordAudio,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sprachaufnahme starten")
                        }
                        
                        OutlinedButton(
                            onClick = onCaptureDocument,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Dokument fotografieren")
                        }
                    }
                } else {
                    // Berechtigungen wurden verweigert
                    Text(
                        text = "⚠️ Berechtigungen erforderlich\nFür die volle Funktionalität bitte Mikrofon und Kamera erlauben.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        alpha = 0.8f,
                        textAlign = Alignment.Center
                    )
                }

                // Manuelle Eingabe (immer verfügbar, keine besonderen Permissions nötig)
                OutlinedButton(
                    onClick = onManualInput,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp)
                ) {
                    Text("Text manuell eingeben")
                }

                // Hinweis unten
                Text(
                    text = "⚠️ Wichtiger Hinweis:\nAlle Gesprächsteilnehmer müssen der Aufnahme ausdrücklich zustimmen.\nAlle Daten werden lokal und verschlüsselt auf Ihrem Gerät gespeichert.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 24.dp),
                    alpha = 0.8f
                )
            }
        }
    }
}