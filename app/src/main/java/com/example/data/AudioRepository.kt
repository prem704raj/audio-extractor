package com.example.data

import kotlinx.coroutines.flow.Flow

class AudioRepository(private val audioDao: AudioDao) {
    val allAudioItems: Flow<List<AudioItem>> = audioDao.getAllAudio()

    suspend fun insert(audioItem: AudioItem): Long = audioDao.insert(audioItem)

    suspend fun update(audioItem: AudioItem) = audioDao.update(audioItem)

    suspend fun deleteById(id: Long) = audioDao.deleteById(id)

    suspend fun getItemById(id: Long): AudioItem? = audioDao.getItemById(id)

    suspend fun getQueuedItems(): List<AudioItem> = audioDao.getQueuedItems()
}
