package com.medrec.ui

import androidx.compose.foundation.ListItem
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingArrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Chip
import androidx.compose.material3.ChipGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarBadge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.events.click
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawable.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.isConfigurationNight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sizeIn
import androidx.compose.ui.unit.textUnit
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medrec.model.MedicalRecommendation
import com.medrec.viewmodel.MainViewModel
import com.medrec.R

/**
 * RecommendationsScreen - Zeigt die Liste aller gespeicherten Empfehlungen.
 */
@Composable
fun RecommendationsScreen(
    viewModel: MainViewModel = viewModel(),
    onRecommendationSelected: (MedicalRecommendation) -> Unit,
    onFilterChanged: (RecommendationCategory?) -> Unit
) {
    var filter by remember { mutableStateOf<RecommendationCategory?>(null) }

    val recommendations by viewModel.allRecommendations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    MedRecTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "MedRepo",
                            style = MaterialTheme.typography.h6
                        )
                    },
                    actions = {
                        androidx.compose.material3.IconButton(
                            onClick = { /* Filter-Menü öffnen */ }
                        ) {
                            Icon(
                                iconVector = androidx.compose.material3.icons.filled.FilterOutline,
                                contentDescription = "Filter"
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { /* Neue Empfehlung erfassen */ }
                ) {
                    Icon(
                        iconVector = androidx.compose.material3.icons.filled.Add,
                        contentDescription = "Neue Empfhlung"
                    )
                }
            }
        ) {
            if (isLoading) {
                // Ladeindikator
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterRight)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start
                ) {
                    // Filter-Bereich
                    if (recommendations.isNotEmpty()) {
                        BoxWithConstraints {
                            ChipGroup(
                                value = filter,
                                onValueChanged = { filter = it },
                                interactionSource = remember { androidx.compose.foundation.interaction.InteractionSource }
                            ) {
                                item(RecommendationCategory.MEDICATION) {
                                    Text("Medikamente")
                                }
                                item(RecommendationCategory.SURGERY) {
                                    Text("Operationen")
                                }
                                item(RecommendationCategory.AFTERCARE) {
                                    Text("Nachsorge")
                                }
                                item(RecommendationCategory.GENERAL) {
                                    Text("Allgemein")
                                }
                            }
                        }
                    }

                    // Liste der Empfehlungen
                    if (recommendations.isNotEmpty()) {
                        // Filter anwenden
                        val filteredRecs = when {
                            filter != null -> recommendations.filter { it.category.name == filter.name }
                            else -> recommendations
                        }

                        // Liste anzeigen
                        androidx.compose.foundation LazyColumn(
                            modifier = Modifier.fillMaxSize(Float.MAX_VALUE)
                        ) {
                            items(filteredRecs) { recommendation ->
                                RecommendationListItem(
                                    recommendation = recommendation,
                                    onSelect = { onRecommendationSelected(it) }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Keine Empfindnisse gefunden.\nProbieren Sie einen anderen Filter oder erfassen Sie eine neue Empfehlung.",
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

/** Liste-Eintrag für eine Empfehlung */
@Composable
fun RecommendationListItem(
    recommendation: MedicalRecommendation,
    onSelect: () -> Unit
) {
    val statusColor = recommendation.getStatusColor()

    androidx.compose.material3.Surface(
        shape = androidx.compose.foundation.MaterialTheme.shapes.medium,
        elevation = 1.dp,
        color = androidx.compose.ui.color(0xFFFFFFFF),
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.foundation.core.VerticalAlignment.Center
        ) {
            // Status-Indikator (links)
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(Color(statusColor), RoundedCornerShape(2.dp))
                    .padding(start = 8.dp)
            )

            // Inhalt
            Modifier
                .weight(1f)
                .padding(horizontal = 8.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = androidx.compose.foundation.core.Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    // Titel
                    Text(
                        text = recommendation.title,
                        style = MaterialTheme.typography.bodyLarge,
                        overflow = androidx.compose.foundation.core.Overflow.Ellipsis,
                        maxLines = 1
                    )

                    // Kurzinfo
                    Text(
                        text = "${recommendation.creationDate?.let { formatDate(it) } ?: "Unbekannt"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        overflow = androidx.compose.foundation.core.Overflow.Ellipsis,
                        maxLines = 1
                    )
                }
            }

            // Aktions-Button (rechts)
            IconButton(
                onClick = onSelect,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Icon(
                    iconVector = androidx.compose.material3.icons.filled.Visibility,
                    contentDescription = "Details anzeigen"
                )
            }
        }
    }
}

private fun formatDate(millis: Long): String {
    val calendar = java.util.Calendar.getInstance()
    calendar.timeInMillis = millis
    return "${calendar.get(java.util.Calendar.DATE)}.${calendar.get(java.util.Calendar.MONTH) + 1}.${calendar.get(java.util.Calendar.YEAR)}"
}