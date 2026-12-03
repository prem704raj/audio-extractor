package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioDao {
    @Query("SELECT * FROM audio_items ORDER BY timestamp DESC")
    fun getAllAudio(): Flow<List<AudioItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(audioItem: AudioItem): Long

    @Update
    suspend fun update(audioItem: AudioItem)

    @Query("DELETE FROM audio_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM audio_items WHERE id = :id")
    suspend fun getItemById(id: Long): AudioItem?

    @Query("SELECT * FROM audio_items WHERE status = 'QUEUED' ORDER BY timestamp ASC")
    suspend fun getQueuedItems(): List<AudioItem>
}
