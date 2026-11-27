package com.medrec.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Geplante lokale Erinnerung.
 *
 * Metadaten der Erinnerung werden in Room gespeichert (der WorkManager
 * selbst hält keine anzeigbaren Titel vor). Es gibt höchstens eine
 * Erinnerung pro Empfehlung ([recId] ist eindeutig).
 */
@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    /** ID der zugehörigen Empfehlung */
    @ColumnInfo(name = "rec_id")
    val recId: Int,

    /** Kurztitel der Empfehlung (Anzeige) */
    @ColumnInfo(name = "title")
    val title: String,

    /** Geplanter Auslösezeitpunkt (Epoch-Millis) */
    @ColumnInfo(name = "trigger_at")
    val triggerAt: Long
)
