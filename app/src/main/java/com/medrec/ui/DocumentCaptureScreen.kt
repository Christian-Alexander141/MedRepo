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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * DocumentCaptureScreen - Bildschirm für Erfassung von Dokumenten/Fotos.
 * Ermöglicht Kamerazugriff und lokale OCR-Textextraktion.
 */
@Composable
fun DocumentCaptureScreen(
    viewModel: MainViewModel = viewModel(),
    onCaptureComplete: (capturedText: String?, imageUri: String?) -> Unit,
    onCancel: () -> Unit
) {
    var isCameraAvailable by remember { mutableStateOf(true) }
    var selectedImagePath by remember { mutableStateOf<String?>(null) }
    var extractedText by remember { mutableStateOf("") }
    var showOCRResult by remember { mutableStateOf(false) }
    
    // Activity Result Launcher für Kamera-Berechtigung
    val launcherPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            MaterialTheme {
                AlertDialog(
                    title = { Text("Kamera-Berechtigung verweigert") },
                    text = { Text("MedRepo benötigt Kamerazugriff für die Dokumentenerfassung. Bitte aktivieren Sie dies in den Einstellungen.") },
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
    
    // Activity Result Launcher für Bildauswahl aus Galerie
    val launcherGallery = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(
            mimeType = android.graphics.Bitmap.Companion.MIME_TYPE
        )
    ) { uri ->
        if (uri != null) {
            processSelectedImage(uri)
        }
    }

    MedRecTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = "Dokument erfassen")
                    },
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                // Berechtigungs-Check Bereich
                if (!isCameraAvailable) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFF3F3), RoundedCornerShape(8.dp))
                            .padding(bottom = 8.dp),
                        contentAlignment = Alignment.Center,
                        content = {
                            Text(
                                text = "Kamera-Zugang nicht verfügbar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCF6679)
                            )
                            Text(
                                text = "Bitte aktivieren Sie den Kamerazugriff in den App-Einstellungen",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCF6679),
                                alpha = 0.7f
                            )
                        }
                    )
                }
                
                // Aufnahme-Optionen
                if (isCameraAvailable) {
                    BoxWithConstraints {
                        // Option 1: Kamera nutzen
                        androidx.compose.material3.OutlinedButton(
                            onClick = { launcherPermission.launch(android.Manifest.permission.CAMERA) },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            HStack {
                                Icon(
                                    iconVector = androidx.compose.material3.icons.filled.CameraAlt,
                                    contentDescription = "Kamera nutzen"
                                )
                                Text("Kamera nutzen")
                            }
                        }
                        
                        // Option 2: Galerie wählen
                        androidx.compose.material3.OutlinedButton(
                            onClick = { launcherGallery.launch("") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                        ) {
                            HStack {
                                Icon(
                                    iconVector = androidx.compose.material3.icons.filled.Image,
                                    contentDescription = "Aus Galerie wählen"
                                )
                                Text("Aus Galerie wählen")
                            }
                        }
                    }
                    
                    // OCR-Ergebnis anzeigen, falls vorhanden
                    if (showOCRResult && extractedText.isNotEmpty()) {
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        Text(
                            text = "Erkannter Text (OCR)",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        OutlinedTextField(
                            value = extractedText,
                            onValueChange = { extractedText = it },
                            label = { Text("Text bearbeiten") },
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            keyboardOptions = androidx.compose.ui.input.keyboard.keyboardActions.copyPasteActions
                        )
                        
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        Row(
                            arrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        ) {
                            // Bearbeiten-Button
                           OutlinedButton(
                                onClick = { /* Text bearbeiten */ },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Text bearbeiten")
                            }
                            
                            // Bestätigen-Button
                           ElevatedButton(
                                onClick = {
                                    onCaptureComplete(extractedText, selectedImagePath)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Bestätigen und speichern")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun processSelectedImage(imageUri: android.net.Uri) {
    // In echter Implementation würde hier:
    // 1. Bild von URI laden
    // 2. OCR-Bibliothek (Tesseract, ML Kit) verwenden
    // 3. Text extrahieren
    
    // Mock: OCR simulieren
    val mockOCRText = "Bitte setzen Sie Ihren Blutverdünner drei Tage vor der Operation ab.\nnehmen Sie ihn erst nach Rücksprache wieder ein."
    
    extractedText.value = mockOCRText
    selectedImagePath = imageUri.toString()
    showOCRResult.value = true
}