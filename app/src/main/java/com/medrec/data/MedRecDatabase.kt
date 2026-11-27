package com.medrec.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Lokale Room-Datenbank.
 *
 * Die Inhalte der Textfelder liegen verschlüsselt vor (AES-GCM über Android
 * Keystore, siehe Repository-Schicht). Die Datenbank selbst wird nicht an
 * externe Systeme weitergegeben – Speicherung ausschließlich auf dem Gerät.
 */
@Database(
    entities = [RecommendationEntity::class, ReminderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MedRecDatabase : RoomDatabase() {

    abstract fun recommendationDao(): RecommendationDao

    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: MedRecDatabase? = null

        fun getInstance(context: Context): MedRecDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MedRecDatabase::class.java,
                    "medrec-database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun destroyInstance() {
            INSTANCE = null
        }
    }
}
