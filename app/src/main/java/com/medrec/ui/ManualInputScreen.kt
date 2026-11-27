package com.medrec.ui

import androidx.compose.foundation.text.stringKt
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.keyboard.keyboardActions
import androidx.compose.ui.input.keyboard.KeyboardType
import androidx.compose.ui.unit.dp
import com.medrec.model.MedicalRecommendation
import com.medrec.viewmodel.MainViewModel
import com.medrec.R

/**
 * ManualInputScreen - Bildschirm für manuelle Text-Eingabe.
 * Ermöglicht dem Benutzer, ärztliche Empfehlungen selbst einzugeben.
 */
@Composable
fun ManualInputScreen(
    viewModel: MainViewModel = viewModel(),
    onSave: (rec: MedicalRecommendation) -> Unit,
    onCancel: () -> Unit
) {
    var enteredText by remember { mutableStateOf("") }
    var titleText by remember { mutableStateOf("Arztempfehlung") }
    var category by remember { mutableStateOf("Allgemein") }
    
    var selectedCategory by remember { mutableStateOf("Medikamente") }
    val categories = listOf("Medikamente", "Operationen", "Nachsorge", "Allgemein")

    MedRecTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Neue Empfehlung erfassen) }),
                    actions = {
                        IconButton(onClick = onCancel) {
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
                // Titel-Eingabe
                Text(
                    text = "Titel der Empfehlung",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Titel") },
                    keyboardType = KeyboardType.Text,
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                )
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Kategorie-Auswahl
                Text(
                    text = "Kategorie",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                ChipGroup(
                    value = selectedCategory,
                    onValueChanged = { selectedCategory = it },
                    interactionSource = remember { androidx.compose.foundation.interaction.InteractionSource }
                ) {
                    for (cat in categories) {
                        item(text = cat) {
                            Chip(
                                label = { Text(cat) },
                                colors = ChipDefaults.colors(
                                    backgroundColor = if (selectedCategory == cat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    selectedBackgroundColor = if (selectedCategory == cat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Text-Eingabebereich (länger)
                Text(
                    text = "ärztliche Empfehlung / Originaltext",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                OutlinedTextField(
                    value = enteredText,
                    onValueChange = { enteredText = it },
                    label = { Text("EingabeText") },
                    keyboardType = KeyboardType.MultiLine,
                    keyboardOptions = keyboardActions.copyPasteActions,
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    // Zeilenanpassung
                    = { maxLines -> maxLines + 3 }
                )
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Aktions-Buttons
                Row(
                    arrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    // Abbrechen
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Abbrechen")
                    }
                    
                    // Speichern
                    ElevatedButton(
                        onClick = {
                            // Empfehlung erstellen und speichern
                            val rec = MedicalRecommendation.createDefault(
                                title = titleText,
                                originalText = enteredText,
                                source = "Manuelle Eingabe"
                            )
                            
                            // Kategorie setzen
                            when (selectedCategory) {
                                "Medikamente" -> rec.category = MedicalRecommendation.RecommendationCategory.MEDICATION
                                "Operationen" -> rec.category = MedicalRecommendation.RecommendationCategory.SURGERY
                                "Nachsorge" -> rec.category = MedicalRecommendation.RecommendationCategory.AFTERCARE
                                else -> rec.category = MedicalRecommendation.RecommendationCategory.GENERAL
                            }
                            
                            // Speichern
                            onSave(rec)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Speichern")
                    }
                }
            }
        }
    }
}