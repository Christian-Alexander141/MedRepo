package com.medrec.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persistente Form der Empfehlung.
 *
 * Alle medizinisch relevanten Textfelder werden als **Verschlüsselungsciphertext**
 * gespeichert (AES-256-GCM über den Android-Keystore, siehe
 * [com.medrec.util.KeystoreEncryptionUtil]). Im Klartext bleiben nur:
 * - [id] und [erstellungsdatum] (technisch, kein Gesundheitsinhalt)
 * - [bestaetigungsstatus] (wird für die Erinnerungs-Sicherheitsprüfung gebraucht)
 *
 * Die Übersetzung zum Domänenmodell [com.medrec.model.MedicalRecommendation]
 * erfolgt im Repository.
 */
@Entity(tableName = "recommendations")
data class RecommendationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "titel")
    val titel: String,

    @ColumnInfo(name = "originaltext")
    val originaltext: String,

    @ColumnInfo(name = "erkannte_empfehlung")
    val erkannteEmpfehlung: String,

    @ColumnInfo(name = "kategorie")
    val kategorie: String,

    @ColumnInfo(name = "medikament")
    val medikament: String?,

    @ColumnInfo(name = "handlung")
    val handlung: String?,

    @ColumnInfo(name = "zeitpunkt")
    val zeitpunkt: String?,

    @ColumnInfo(name = "bezugspunkt")
    val bezugspunkt: String?,

    @ColumnInfo(name = "quelle")
    val quelle: String,

    @ColumnInfo(name = "erstellungsdatum")
    val erstellungsdatum: Long,

    @ColumnInfo(name = "bestaetigungsstatus")
    val bestaetigungsstatus: String,

    @ColumnInfo(name = "notizen")
    val notizen: String?
)
