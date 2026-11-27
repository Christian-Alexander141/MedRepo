package com.medrec.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberSnapListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Chip
import androidx.compose.material3.ChipGroup
import androidx.compose.material3.Dialog
import androidx.compose.material3.DialogPane
import androidx.compose.material3.Emphasis
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlineButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime getValue remember setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.GraphicsLayerException
import androidx.compose.ui.draw.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawable.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.medrec.model.MedicalRecommendation
import com.medrec.model.MedicalRecommendation.ConfirmationStatus
import com.medrec.viewmodel.MainViewModel
import com.medrec.R

/**
 * ConfirmationScreen - Zeigt die Bestätigungsseite an,
 * bevor eine Empfehlung gespeichert wird.
 * Vergleich ursprünglicher Text vs. strukturierte Erfassung.
 */
@Composable
fun ConfirmationScreen(
    viewModel: MainViewModel = viewModel(),
    medicalText: String,
    onConfirm: (MedicalRecommendation) -> Unit,
    onReject: () -> Unit,
    onBack: () -> Unit
) {
    var selectedStatus by remember { mutableStateOf<ConfirmationStatus?>(null) }
    var editedText by remember { mutableStateOf(medicalText) }

    MedRecTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = "Neue Empfehlung erfassen")
                    },
                    actions = {
                        IconButton(
                            onClick = onBack
                        ) {
                            Icon(
                                iconVector = androidx.compose.material3.icons.filled.Close,
                                contentDescription = "Abbrechen"
                            )
                        }
                    }
                )
            }
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                // Ursprünglicher Text
                Text(
                    text = "Originaltext",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Textfeld für Originaltext (read-only mit Hinweis)
                androidx.compose.material3.OutlinedTextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    readOnly = true,
                    label = { Text("Arztgespräch / Dokument") },
                    placeholder = { Text("Hier wurde keine Text erkannt..."),
                        modifier = Modifier.alpha(0.5f) }
                ) {
                    // Kein Inhalt, aber Rahmen sichtbar
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Strukturierte Empfehlung
                Text(
                    text = "Erkannte Empfehlung",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Strukturierter Text (kann bearbeitet werden)
                androidx.compose.material3.OutlinedTextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    label = { Text("Bearbeitbare Zusammenfassung") },
                    keyboardOptions = androidx.compose.ui.input.keyboard.keyboardActions.copyPasteActions,
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Status-Auswahl
                Text(
                    text = "Bestätigungsstatus",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                ChipGroup(
                    value = selectedStatus,
                    onValueChanged = { selectedStatus = it },
                    interactionSource = remember { androidx.compose.foundation.interaction.InteractionSource }
                ) {
                    item(ConfirmationStatus.UNCONFIRMED) {
                        Chip(
                            label = {
                                Text("Unbestätigt", style = MaterialTheme.typography.bodySmall)
                            },
                            colors = ChipDefaults.colors(
                                backgroundColor = MaterialTheme.colorScheme.warning,
                                selectedBackgroundColor = MaterialTheme.colorScheme.warning
                            )
                        )
                    }
                    item(ConfirmationStatus.CONFIRMED) {
                        Chip(
                            label = {
                                Text("Bestätigt", style = MaterialTheme.typography.bodySmall)
                            },
                            colors = ChipDefaults.colors(
                                backgroundColor = MaterialTheme.colorScheme.primary,
                                selectedBackgroundColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    item(ConfirmationStatus.UNCLEAR) {
                        Chip(
                            label = {
                                Text("Ungeklärt", style = MaterialTheme.typography.bodySmall)
                            },
                            colors = ChipDefaults.colors(
                                backgroundColor = MaterialTheme.colorScheme.error,
                                selectedBackgroundColor = MaterialTheme.colorScheme.error
                            )
                        )
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Aktions-Buttons
                Row(
                    Arrangement.End,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    // Verwerfen-Button
                    androidx.compose.material3.OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Empfehlung verwerfen")
                    }

                    // Bestätigen-Button
                    androidx.compose.material3.ElevatedButton(
                        onClick = {
                            // Neue Empfehlung erstellen und bestätigen
                            val rec = MedicalRecommendation.createDefault(
                                title = "Arztempfehlung",
                                originalText = editedText,
                                source = "Sprachaufnahme"
                            )
                            rec.copy(
                                confirmationStatus = ConfirmationStatus.CONFIRMED
                            )
                            onConfirm(rec)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Bestätigen")
                    }
                }
            }
        }
    }
}