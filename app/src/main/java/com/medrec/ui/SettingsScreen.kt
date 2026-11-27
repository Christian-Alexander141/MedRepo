package com.medrec.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.medrec.R

/**
 * SettingsScreen - Anwendungseinstellungen.
 */
@Composable
fun SettingsScreen(
    viewModel: MainViewModel = viewModel()
) {
    var notificationEnabled by remember { mutableStateOf(false) }
    var dataEncryptionBy remember { mutableStateOf(true) }
    var autoBackupBy remember { mutableStateOf(false) }

    MedRecTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = "Einstellungen")
                    }
                )
            }
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                // Abschnitt: Datenschutz
                Text(
                    text = "Datenschutz & Sicherheit",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Verschlüsselung
                Surface(
                    shape = androidx.compose.foundation.MaterialTheme.shapes.medium,
                    elevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Verschlüsselung",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        Switch(
                            checked = dataEncryptionBy,
                            onCheckedChange = { dataEncryptionBy = it },
                            modifier = Modifier.width(80.dp)
                        ) {
                            Text("Datenbankverschlüsselung aktivieren")
                        }
                    }
                }

                // Abschnitt: Erinnerungen
                Surface(
                    shape = androidx.compose.foundation.MaterialTheme.shapes.medium,
                    elevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Erinnerungen",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        Switch(
                            checked = autoBackupBy,
                            onCheckedChange = { autoBackupBy = it },
                            modifier = Modifier.width(80.dp)
                        ) {
                            Text("Erinnerungen automatisch aktivieren")
                        }
                    }
                }

                // Abschnitt: Datenschutz-Einwilligungen
                Surface(
                    shape = androidx.compose.foundation.MaterialTheme.shapes.medium,
                    elevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Einwilligungen",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        Text(
                            text = "• Sprachaufnahme-Einwilligung: Erteilt\n• Gesundheitsdaten-Verarbeitung: Erteilt\n• Datenweitergabe: Deaktiviert",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Abschnitt: Datenexport und -löschung
                Text(
                    text = "Datenverwaltung",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
                )

                // Export-Button
                androidx.compose.material3.OutlinedButton(
                    onClick = { /* TODO: Daten exportieren */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eigene Daten exportieren")
                }

                // Löschen-Button
                androidx.compose.material3.OutlinedButton(
                    onClick = { /* TODO: Alle Daten löschen */ },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Alle Daten löschen", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}