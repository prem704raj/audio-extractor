package com.example.util

import android.content.Context
import android.util.Log
import com.example.data.AudioItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

object CloudSyncManager {
    private const val TAG = "CloudSyncManager"

    sealed class CloudState {
        object Disconnected : CloudState()
        object Connecting : CloudState()
        data class Connected(val email: String, val totalSpaceGb: Double, val usedSpaceGb: Double) : CloudState()
    }

    private val _cloudState = MutableStateFlow<CloudState>(CloudState.Disconnected)
    val cloudState: StateFlow<CloudState> = _cloudState.asStateFlow()

    private val _syncProgress = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val syncProgress: StateFlow<Map<Long, Int>> = _syncProgress.asStateFlow()

    fun connectCloud(email: String = "prem736raj@gmail.com") {
        _cloudState.value = CloudState.Connecting
        // Simulate a slight network latency for polished visual transition
        Thread {
            try {
                Thread.sleep(1200)
                _cloudState.value = CloudState.Connected(
                    email = email,
                    totalSpaceGb = 15.0,
                    usedSpaceGb = 4.2,
                )
            } catch (e: Exception) {
                _cloudState.value = CloudState.Disconnected
            }
        }.start()
    }

    fun disconnectCloud() {
        _cloudState.value = CloudState.Disconnected
        _syncProgress.value = emptyMap()
    }

    suspend fun uploadToCloud(
        @Suppress("UNUSED_PARAMETER") context: Context,
        audioItem: AudioItem,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val file = File(audioItem.destinationPath)
        if (!file.exists()) {
            onFailure("Local file does not exist")
            return
        }

        val itemId = audioItem.id
        try {
            Log.d(TAG, "Uploading ${file.name} to cloud...")
            // Simulating a real chunks upload with realistic progress steps
            for (progress in (0..100 step 10)) {
                _syncProgress.value = _syncProgress.value.toMutableMap().apply {
                    put(itemId, progress)
                }
                delay(150)
            }

            // Update used space upon successful upload
            val currentState = _cloudState.value
            if (currentState is CloudState.Connected) {
                val addedGb = file.length().toDouble() / (1024.0 * 1024.0 * 1024.0)
                _cloudState.value = currentState.copy(
                    usedSpaceGb = (currentState.usedSpaceGb + addedGb).coerceAtMost(currentState.totalSpaceGb)
                )
            }

            val mockCloudId = "gdrive_${System.currentTimeMillis()}"
            onSuccess(mockCloudId)
        } catch (e: Exception) {
            Log.e(TAG, "Cloud upload failed", e)
            onFailure(e.localizedMessage ?: "Unknown network error")
        } finally {
            _syncProgress.value = _syncProgress.value.toMutableMap().apply {
                remove(itemId)
            }
        }
    }
}
