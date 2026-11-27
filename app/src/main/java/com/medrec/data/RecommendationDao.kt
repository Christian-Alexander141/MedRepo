package com.medrec.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecommendationDao {

    /** Fügt eine Empfehlung ein (ersetzt bei Konflikt) */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recommendation: RecommendationEntity)

    /** Aktualisiert eine bestehende Empfehlung */
    @Update
    suspend fun update(recommendation: RecommendationEntity)

    /** Löscht eine Empfehlung */
    @Delete
    suspend fun delete(recommendation: RecommendationEntity)

    /** Löscht alle Empfehlungen */
    @Query("DELETE FROM recommendations")
    suspend fun deleteAll()

    /** Alle Empfehlungen, sortiert nach Erstellungsdatum (neueste zuerst) */
    @Query("SELECT * FROM recommendations ORDER BY erstellungsdatum DESC")
    fun getAllSortedByDate(): Flow<List<RecommendationEntity>>

    /** Liest eine Empfehlung anhand der ID */
    @Query("SELECT * FROM recommendations WHERE id = :id")
    suspend fun getById(id: Int): RecommendationEntity?

    /** Anzahl der gespeicherten Empfehlungen (für die Anzeige) */
    @Query("SELECT COUNT(*) FROM recommendations")
    fun count(): Flow<Int>
}
