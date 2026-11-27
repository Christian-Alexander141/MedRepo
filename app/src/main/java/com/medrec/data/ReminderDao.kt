package com.medrec.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    /** Legt eine Erinnerung an bzw. ersetzt die vorhandene der Empfehlung. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders ORDER BY trigger_at ASC")
    fun getAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE rec_id = :recId LIMIT 1")
    suspend fun getByRecId(recId: Int): ReminderEntity?

    @Query("DELETE FROM reminders WHERE rec_id = :recId")
    suspend fun deleteByRecId(recId: Int)

    @Query("DELETE FROM reminders")
    suspend fun deleteAll()
}
