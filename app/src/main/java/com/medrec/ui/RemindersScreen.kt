package com.medrec.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Chip
import androidx.compose.material3.ChipGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.medrec.model.MedicalRecommendation
import com.medrec.viewmodel.MainViewModel
import com.medrec.R

/**
 * RemindersScreen - Übersicht und Verwaltung von Erinnerungen.
 */
@Composable
fun RemindersScreen(
    viewModel: MainViewModel = viewModel()
) {
    val recommendations by viewModel.allRecommendations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    MedRecTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = "Erinnerungen")
                    }
                )
            }
        ) {
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterRight)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = androidx.compose.foundation.core.Arrangement.Top,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Ihre Erinnerungen",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
                    )

                    if (recommendations.isNotEmpty()) {
                        // Filter nach bestätigten Empfehlungen
                        val confirmedRecs = recommendations.filter {
                            it.confirmationStatus == MedicalRecommendation.ConfirmationStatus.CONFIRMED
                        }

                        if (confirmedRecs.isNotEmpty()) {
                            // Erinnerungs-Filter
                            var filterByDate by remember { mutableStateOf<Boolean>(false) }

                            ChipGroup(
                                value = filterByDate,
                                onValueChanged = { filterByDate = it },
                                interactionSource = remember { androidx.compose.foundation.interaction.InteractionSource }
                            ) {
                                item(text = "Alle", value = false) {
                                    Unit
                                }
                                item(text = "Bestätigt nur", value = true) {
                                    Unit
                                }
                            }

                            // Liste der Erinnerungen
                            androidx.compose.foundation LazyColumn(
                                modifier = Modifier.fillMaxSize(Float.MAX_VALUE)
                            ) {
                                items(confirmedRecs) { recommendation ->
                                    CardReminderItem(
                                        recommendation = recommendation,
                                        onEdit = { /* TODO: Bearbeiten */ },
                                        onDelete = { /* TODO: Löschen */ }
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Keine Erinnerungen aktiv.\nErfassen Sie eine Empfehlung und bestätigen Sie diese, um eine Erinnerung zu erstellen.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(32.dp),
                                alpha = 0.6f
                            )
                        }
                    } else {
                        Text(
                            text = "Keine bestätigten Empfehlungen.\nErfassen Sie eine Empfehlung und bestätigen Sie diese, um Erinnerungen zu erstellen.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(32.dp),
                            alpha = 0.6f
                        )
                    }
                }
            }
        }
    }
}

/** Karten-Element für eine Erinnerung */
@Composable
fun CardReminderItem(
    recommendation: MedicalRecommendation,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // Extrahiere das Bezugsdatum und berechne das Erinnerungsdatum
    val referenceDate = recommendation.referencePoint ?: "Unbekannt"
    val timePoint = recommendation.timePoint ?: "Unbekannt"

    androidx.compose.material3.Surface(
        shape = androidx.compose.foundation.MaterialTheme.shapes.medium,
        elevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = androidx.compose.foundation.core.Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.foundation.core.VerticalAlignment.Center
            ) {
                // Status-Badge
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(Color("#C8E6C9"), RoundedCornerShape(4.dp))
                        .padding(start = 8.dp)
                )

                // Hauptinhalte
                Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = androidx.compose.foundation.core.Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = recommendation.title,
                            style = MaterialTheme.typography.bodyLarge,
                            overflow = androidx.compose.foundation.core.Overflow.Ellipsis,
                            maxLines = 1
                        )

                        Text(
                            text = "Hinweis: ${referenceDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            overflow = androidx.compose.foundation.core.Overflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                }

                // Aktions-Buttons
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Icon(
                        iconVector = androidx.compose.material3.icons.filled.Create,
                        contentDescription = "Erinnerung bearbeiten"
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Icon(
                        iconVector = androidx.compose.material3.icons.filled.Delete,
                        contentDescription = "Erinnerung löschen"
                    )
                }
            }

            // Zeitinformation
            Text(
                text = "→ ${timePoint} vorher",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(all = 8.dp)
            )
        }
    }
}