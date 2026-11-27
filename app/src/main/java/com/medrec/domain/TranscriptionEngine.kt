package com.medrec.domain

import java.io.File

/**
 * Ergebnis einer (möglichen) Transkription.
 */
sealed interface TranscriptionResult {
    data class Success(val text: String) : TranscriptionResult

    /** Keine zuverlässige Offline-Transkription verfügbar. */
    data object Unavailable : TranscriptionResult
}

/**
 * Schnittstelle für die lokale Sprach-zu-Text-Transkription.
 *
 * Architekturentscheidung (Produktvorgabe): Es darf **niemals** unbemerkt auf
 * einen Cloud-Dienst ausgewichen werden. Solange keine verlässliche
 * Offline-Transkription auf dem Gerät vorliegt, liefert die Implementierung
 * [UnavailableTranscriptionEngine] – der Nutzer gibt den Text manuell ein.
 * Eine spätere on-device-Integration (z. B. ein lokales STT-Modul) kann diese
 * Schnittstelle ohne Änderungen an der UI umsetzen.
 */
interface TranscriptionEngine {
    suspend fun transcribe(audioFile: File): TranscriptionResult
}

/** Platzhalter: bewusst keine Cloud- und keine verdeckte Transkription. */
class UnavailableTranscriptionEngine : TranscriptionEngine {
    override suspend fun transcribe(audioFile: File): TranscriptionResult =
        TranscriptionResult.Unavailable
}
