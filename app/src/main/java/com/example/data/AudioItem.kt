package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_items")
data class AudioItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceVideoName: String,
    val sourceVideoUri: String,
    val destinationPath: String,
    val format: String, // "MP3" or "M4A"
    val durationMs: Long,
    val fileSize: Long,
    val timestamp: Long,
    val status: String, // "QUEUED", "PROCESSING", "COMPLETED", "FAILED"
    val progress: Int, // 0 to 100
    val isCloudSynced: Boolean = false,
    val cloudFileId: String? = null
)
