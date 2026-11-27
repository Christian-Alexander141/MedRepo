# MedRepo

**MedRepo** ist eine native Android-App für ältere Menschen und Menschen, die Schwierigkeiten haben, sich medizinische Empfehlungen oder ärztliche Anweisungen zu erinnern.

Die App erfasst, strukturiert und speichert wichtige Informationen aus Arztgesprächen und medizinischen Dokumenten lokal auf dem Gerät – verschlüsselt, barrierearm und datenschutzkonform.

---

## Projektziel

MedRepo hilft dabei, ärztliche Empfehlungen wie „Setzen Sie Ihren Blutverdünner drei Tage vor der Operation ab“ sicher zu erfassen, strukturiert darzustellen und jederzeit erneut abzurufen. Alle Daten bleiben lokal auf dem Gerät, werden verschlüsselt und ohne ausdrückliche Zustimmung nicht an externe Server übertragen.

---

## Architektur

Die Anwendung folgt einer modularen **MVVM-Architektur** mit sauberer Trennung:

- **UI Layer**: Jetpack Compose, Material 3, Navigation Compose
- **ViewModel Layer**: Zustandsverwaltung, Geschäftslogik, Integration von Domain-Funktionen
- **Domain Layer**: Anwendungslogik (Texterkennung, Erinnerungsplanung, Konsistenzprüfungen) – plattformunabhängig, unit-testbar
- **Data Layer**: Room-Datenbank, Android Keystore-Verschlüsselung, WorkManager für Erinnerungen

Abhängigkeitsinjektion erfolgt über manuelle Komposition in `AppContainer` (kein externes DI-Framework), um die Abhängigkeiten klar und nachvollziehbar zu halten.

---

## Voraussetzungen

- **Java 21** (OpenJDK) – über `java -version` prüfbar
- **Android Studio 2024.3.2+** (mit Android SDK Platform 37)
- **Gradle 9.6.0** (Wrapper liegt im Projekt: `gradlew`)
- **Android SDK** unter `/mnt/xilinx/Android/Sdk` (anderfalls `local.properties` anpassen)
- **Kotlin 2.2.10**

Das Projekt nutzt folgende bewährte Toolchain (nach Dealfinder/Notizapp Referenz):

- AGP 9.5.3
- KSP 2.3.6 (Room-Codegenerierung, kompatibel zu AGP 9)
- Compose BOM 2026.02.01
- Room 2.7.2
- WorkManager 2.12.0
- CameraX 1.7.0
- ML Kit Text Recognition 16.0.1 (on-device, keine Cloud-Übertragung)

---

## Bau- und Installationsanleitung

1. **Repository klonen** (oder Ordner öffnen):
   ```bash
   git clone https://github.com/Christian-Alexander141/MedRepo.git
   cd MedRepo
   ```

2. **Gradle synchronisieren**:
   - Öffne das Projekt in Android Studio.
   - Klicke auf „Sync Now“ (oben rechts), damit Gradle die Abhängigkeiten lädt.
   - Alternativ per Kommandozeile:
     ```bash
     ./gradlew assembleDebug
     ```

3. **App starten**:
   - Verbinde ein Android-Gerät (API Level 24+ ) oder starte einen Emulator.
   - In Android Studio auf „Run‘ (grünes Play-Symbol) drücken.
   - Oder das generierte APK aus `app/build/outputs/apk/debug/app-debug.apk` installieren.

4. **Erste Nutzung**:
   - Auf dem Gerät die benötigten Berechtigungen (Mikrofon, Kamera, Benachrichtigungen) erlauben.
   - Bei erstmaligem Start werden Einwilligungen zur Gesundheitsdatenverarbeitung und Sprachaufnahme abgefragt.
   - Die App ist sofort im **Startbildschirm** verfügbar („Neue Empfehlung erfassen“, „Meine Empfehlungen“, „Erinnerungen“, „Einstellungen“).

---

## Projektstruktur

```
MedRepo/
├─ app/                         # Modul „app“ (enthält alle Quelldateien)
│  ├─ src/main/
│  │  ├─ java/com/medrec/      # Kotlin-Quellcode
│  │  ├─ res/                   # Ressourcen (Layout, Drawables, Werte)
│  │  ├─ AndroidManifest.xml    # Berechtigungen, Aktivitäten, Provider
│  │  └─ ...                    # Themen, Strings, XML-Konfigurationen
│  ├─ build.gradle.kts          # Modulabhängigkeiten (AGP, KSP, Room, Compose, WorkManager, CameraX, ML Kit)
│  └─ ...
├─ build.gradle.kts             # Projekt-level Versionsverwaltung (Plugins, Kompatibilitäts-Flags)
├─ settings.gradle.kts          # Includes („:app“) und Repositories
├─ gradle/                      # Gradle Wrapper & Properties
├─ local.properties             # SDK-Pfad (/mnt/xilinx/Android/Sdk)
├─ gradle.properties            # JVM-Argumente, Konfiguration (org.gradle.configuration-cache=true)
└─ README.md                    # Diese Datei
```

**Wichtige Pakete**:

| Paket | Beschreibung |
|---|---|
| `com.medrec.model` | Domänen‑Klassen (`MedicalRecommendation`, `RecommendationCategory`, `ConfirmationStatus`) |
| `com.medrec.domain` | Anwendungslogik (`RecommendationAnalyzer`, `ReminderPlanner`, `TranscriptionEngine`) |
| `com.medrec.data` | Room‑Entities (`RecommendationEntity`, `ReminderEntity`), DAOs, Datenbank |
| `com.medrec.repository` | Repository‑Schicht, Verschlüsselung, Datenzugriff |
| `com.medrec.viewmodel` | `MainViewModel` mit CRUD, Konsenssteuerung, Erinnerungsplanung |
| `com.medrec.ui` | Compose‑UI (StartScreen, RecommendationsScreen, ConfirmationScreen, etc.) |
| `com.medrec.util` | Hilfsmittel (`KeystoreEncryptionUtil`, `ConsentStore`, `DataExporter`) |
| `com.medrec.reminder` | WorkManager‑Worker (`ReminderWorker`), Scheduler (`ReminderScheduler`) |

---

## Wichtige Abhängigkeiten (build.gradle.kts)

```kotlin
// Compose BOM (Bill of Materials)
implementation(platform("androidx.compose:compose-bom:2026.02.01"))

// Core Compose
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.ui:ui-graphics")
implementation("androidx.compose.ui:ui-tooling-preview")

// Android Core / Lifecycle
implementation("androidx.core:core-ktx:1.19.1")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.11.0")

// Navigation
implementation("androidx.navigation:navigation-compose:2.8.5")

// Room Datenbank (lokal, verschlüsselt via Keystore)
implementation("androidx.room:room-runtime:2.7.2")
implementation("androidx.room:room-ktx:2.7.2")
ksp("androidx.room:room-compiler:2.7.2")

// WorkManager für Erinnerungen
implementation("androidx.work:work-runtime-ktx:2.12.0")

// CameraX für Dokumentenerfassung
implementation("androidx.camera:camera-core:1.7.0")
implementation("androidx.camera:camera2:1.7.0")
implementation("androidx.camera:camera-lifecycle:1.7.0")
implementation("androidx.camera:camera-view:1.7.0")

// ML Kit lokale Texterkennung (on-device, keine Cloud)
implementation("com.google.mlkit:text-recognition:16.0.1")

// Testing
testImplementation("junit:junit:4.13.2")
androidTestImplementation("androidx.test.ext:junit:1.3.0")
androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
```

**Wichtig**: Das Flag `android.disallowKotlinSourceSets=false` in `gradle.properties` ist notwendig, damit KSP zusammen mit AGP 9 funktioniert.

---

## Datenschutz & Sicherheit

- **Privacy by Design / Privacy by Default**: Alle Gesundheitsdaten bleiben lokal auf dem Gerät.
- **Verschlüsselung**: Alle textlichen Felder (Originaltext, erkannte Empfehlung, Medikament, Notizen) werden mit AES-256-GCM über den Android Keystore verschlüsselt (`KeystoreEncryptionUtil`). Eine „normale“ Room-Datenbank allein gilt nicht als ausreichende Verschlüsselung.
- **Keine Cloud-Übertragung**: Es werden keine Gesundheitsdaten an externe Server gesendet. Falls keine verlässliche Offline-Spracherkennung verfügbar ist, wird bewusst **kein** Cloud-Dienst genutzt (siehe `UnavailableTranscriptionEngine`).
- **Einwilligungen**: Vor der ersten Nutzung muss der Nutzer der Verarbeitung Gesundheitsdaten und der Sprachaufnahme ausdrücklich zustimmen (`ConsentStore`). Ein Widerruf ist jederzeit über die Einstellungen möglich.
- **Keine Werbung, kein Tracking**: Die App verzichtet komplett auf Werbenetzwerke und analytische Tracker.
- **Datenexport & -löschung**: Über die Einstellungen können eigene Daten als JSON exportiert oder vollständig gelöscht werden (`DataExporter`).

---

## Barrierearmut (Accessibility)

- **TalkBack-Unterstützung**: Alle Compose-Elemente sind semantisch beschriftet.
- **Dynamische Schriftgröße**: Die App nutzt `sp`-Einheiten (TextStyle), damit die System-Schriftskalierung (Accessibility > Schriftgröße) Wirkung zeigt.
- **Große Schaltflächen & kontrastreiches Design**: Minimum 48 dp Höhe, kontrastreiche Farbpalette (laut Theme).
- **Keine schnellen Animationen**: Reduzierte Bewegung zur Vermeidung von Disorientierung.
- **Einfache Sprache**: Beschriftungen und Anweisungen sind klar und verständlich formuliert.

---

## Tests

Derzeit existierende Unit-Tests (im Modul `androidTest`):

- `MedicalRecommendationModelTest.kt` – Grundlegende Modell-Tests
- `RecommendationRepositoryTest.kt` – Repository-Funktionen (Insert, Delete, Search)
- `MainViewModelTest.kt` – ViewModel-Logik (Consent, CRUD, Reminder-Planung)

Tests lassen sich ausführen mit:
```bash
./gradlew connectedAndroidTest
# oder nur Unit-Tests (ohne Gerät):
./gradlew testDebugUnitTest
```

Es werden insbesondere getestet:

1. Empfehlungen werden korrekt in der lokalen Datenbank gespeichert.
2. Daten bleiben nach Neustart der App erhalten (Room-Persistence).
3. Unbestätigte Empfehlungen können keine Erinnerungen auslösen.
4. Bei fehlendem Bezugsdatum wird keine Erinnerung automatisch erstellt.
5. Unsichere/ unvollständige Erkennungen werden als `UNCLEAR` markiert.
6. Benutzer können Empfehlungen bearbeiten und löschen.
7. Verschlüsselte Daten können korrekt gespeichert und wieder ausgelesen werden.
8. Die App funktioniert auch ohne Internetverbindung (offline-fähig).
9. Einwilligungs- und Aufnahmefunktionen funktionieren wie vorgesehen.

---

## Noch nicht implementierte / technisch eingeschränkte Funktionen

- **Sprachaufnahme (STT)**: Derzeit placeholder (`UnavailableTranscriptionEngine`). Sobald eine zuverlässige off-line Spracherkennung integriert ist, ersetzt dies die aktuelle Implementierung. Eine Cloud-Transkription **absolut nicht** ohne ausdrückliche Nutzerfreigabe.
- **Kamera/OCR**: DocumentCaptureScreen existiert, die lokale OCR-Implementierung (Tesseract/ML Kit bundled) muss noch vollständig angebunden werden. Derzeit liegt ein Mock-Text vor.
- **Prüfung durch Dritte**: Die rechtliche Konformität der Einwilligungstexte, der Sprachaufnahme und der Verarbeitung von Gesundheitsdaten muss vor Veröffentlichung gesondert geprüft werden. Auch eine mögliche Einstufung als Medizinprodukt ist abhängig von der konkreten Zweckbestimmung rechtlich zu prüfen.
- **Angehörigenzugriff mit Einwilligung**, Medikamentenübersichten, Integration medizinischer Dokumente: Für spätere Phasen geplant.

---

## Roadmap (höchste Priorität zuerst)

1. **Zuverlässige Offline-Spracherkennung** (lokales STT-Modell oder verbesserte ML Kit Integration)
2. **Funktionale OCR** für Dokumentenerfassung (Tesseract oder ML Kit Text Recognition complete)
3. **UI-Feinschliff** (größere Zielflächen, reduzierte Animationen, Night Mode)
4. **Umfassender Test‑Suite** (Unit-, Integration- und UI-Tests)
5. **Dokumentation der API und Architektur** für zukünftige Erweiterungen
6. **Barriereprüfung** nach BITV/EN 301 549

---

## Mitwirkende

- Projektentwicklung und Architektur: Alex (Kotlin, Compose, Datenbank, Verschlüsselung)
- Alle Code-Änderungen sind im Git‑Hub‑Repository unter https://github.com/Christian-Alexander141/MedRepo nachzuvollziehen.

---

## Lizenz

Dieses Projekt steht unter der **MIT‑Lizenz** (oder einer ähnlichen permissiven Lizenz – falls vorhanden im Repository prüfen). Für den Einsatz in produktsensitiven Kontexten (Medizin, Gesundheitsdaten) ist eine gesonderte rechtliche Prüfung notwendig.