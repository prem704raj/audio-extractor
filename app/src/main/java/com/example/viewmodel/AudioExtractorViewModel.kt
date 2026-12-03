package com.example.viewmodel

import android.app.Application
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AudioItem
import com.example.util.AudioExtractorEngine
import com.example.util.FileUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class PendingVideo(
    val uri: Uri,
    val name: String,
    val size: Long,
    val sizeText: String
)

class AudioExtractorViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "AudioExtractorViewModel"
    private val database = AppDatabase.getDatabase(application)
    private val repository = com.example.data.AudioRepository(database.audioDao())

    val allAudioItems: StateFlow<List<AudioItem>> = repository.allAudioItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedVideos = MutableStateFlow<List<PendingVideo>>(emptyList())
    val selectedVideos: StateFlow<List<PendingVideo>> = _selectedVideos.asStateFlow()

    private val _targetFormat = MutableStateFlow("MP3")
    val targetFormat: StateFlow<String> = _targetFormat.asStateFlow()

    private val _activeConversions = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val activeConversions: StateFlow<Map<Long, Int>> = _activeConversions.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _extractionCompletedEvent = MutableSharedFlow<Unit>()
    val extractionCompletedEvent: SharedFlow<Unit> = _extractionCompletedEvent.asSharedFlow()

    // Media Player resources
    private var mediaPlayer: MediaPlayer? = null
    private val _currentPlayingItem = MutableStateFlow<AudioItem?>(null)
    val currentPlayingItem: StateFlow<AudioItem?> = _currentPlayingItem.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackPosition = MutableStateFlow(0)
    val playbackPosition: StateFlow<Int> = _playbackPosition.asStateFlow()

    private val _playbackDuration = MutableStateFlow(0)
    val playbackDuration: StateFlow<Int> = _playbackDuration.asStateFlow()

    // Persistent User Preferences
    private val prefs = application.getSharedPreferences("app_settings", android.content.Context.MODE_PRIVATE)

    private val _settingsBitrate = MutableStateFlow(prefs.getString("settings_bitrate", "320 kbps") ?: "320 kbps")
    val settingsBitrate = _settingsBitrate.asStateFlow()

    private val _settingsNotifications = MutableStateFlow(prefs.getBoolean("settings_notifications", true))
    val settingsNotifications = _settingsNotifications.asStateFlow()

    private val _settingsKeepScreenOn = MutableStateFlow(prefs.getBoolean("settings_keepscreenon", true))
    val settingsKeepScreenOn = _settingsKeepScreenOn.asStateFlow()

    fun updateBitrate(bitrate: String) {
        _settingsBitrate.value = bitrate
        prefs.edit().putString("settings_bitrate", bitrate).apply()
    }

    fun updateNotifications(enabled: Boolean) {
        _settingsNotifications.value = enabled
        prefs.edit().putBoolean("settings_notifications", enabled).apply()
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        _settingsKeepScreenOn.value = enabled
        prefs.edit().putBoolean("settings_keepscreenon", enabled).apply()
    }

    init {
        // Playback progress updater coroutine
        viewModelScope.launch {
            while (true) {
                if (_isPlaying.value && mediaPlayer != null) {
                    try {
                        _playbackPosition.value = mediaPlayer?.currentPosition ?: 0
                    } catch (e: Exception) {
                        Log.e(TAG, "Error seeking player position", e)
                    }
                }
                delay(300)
            }
        }
    }

    fun addVideo(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Instantly copy Uri content to private cache to persist access and avoid SecurityExceptions
                val cachedUri = FileUtil.copyUriToCache(getApplication(), uri)
                val resolved = FileUtil.getFileNameAndSize(getApplication(), cachedUri)
                val pendingVideo = PendingVideo(
                    uri = cachedUri,
                    name = resolved.first,
                    size = resolved.second,
                    sizeText = FileUtil.formatSize(resolved.second)
                )
                withContext(Dispatchers.Main) {
                    // Prevent duplicates
                    if (!_selectedVideos.value.any { it.uri == cachedUri }) {
                        _selectedVideos.value = _selectedVideos.value + pendingVideo
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error resolving video details", e)
            }
        }
    }

    fun removeVideo(index: Int) {
        val currentList = _selectedVideos.value.toMutableList()
        if (index in currentList.indices) {
            val removedItem = currentList.removeAt(index)
            // Delete the temporary file if it resides in our cache directory
            try {
                if (removedItem.uri.scheme == "file") {
                    val file = File(removedItem.uri.path ?: "")
                    val cachePath = getApplication<Application>().cacheDir.absolutePath
                    if (file.exists() && file.absolutePath.contains(cachePath)) {
                        file.delete()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error cleaning up removed video file from cache", e)
            }
            _selectedVideos.value = currentList
        }
    }

    fun setTargetFormat(format: String) {
        _targetFormat.value = format
    }

    fun clearSelection() {
        val currentList = _selectedVideos.value
        currentList.forEach { video ->
            try {
                if (video.uri.scheme == "file") {
                    val file = File(video.uri.path ?: "")
                    val cachePath = getApplication<Application>().cacheDir.absolutePath
                    if (file.exists() && file.absolutePath.contains(cachePath)) {
                        file.delete()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error cleaning up cleared video file from cache", e)
            }
        }
        _selectedVideos.value = emptyList()
    }

    fun startBatchProcessing() {
        val videosToProcess = _selectedVideos.value
        if (videosToProcess.isEmpty()) return

        _isProcessing.value = true
        _selectedVideos.value = emptyList() // clear active queue from selector

        viewModelScope.launch {
            videosToProcess.forEach { video ->
                val audioItem = AudioItem(
                    sourceVideoName = video.name,
                    sourceVideoUri = video.uri.toString(),
                    destinationPath = "",
                    format = _targetFormat.value,
                    durationMs = 0,
                    fileSize = 0,
                    timestamp = System.currentTimeMillis(),
                    status = "QUEUED",
                    progress = 0
                )

                // Insert into Room
                val insertedId = withContext(Dispatchers.IO) {
                    repository.insert(audioItem)
                }

                // Process item as FIFO (sequentially)
                processVideoExtraction(insertedId, video.uri)
            }
            _isProcessing.value = false
            _extractionCompletedEvent.emit(Unit)
        }
    }

    private suspend fun processVideoExtraction(itemId: Long, videoUri: Uri) = withContext(Dispatchers.Default) {
        val app = getApplication<Application>()
        val outputFolder = File(app.filesDir, "extracted_audio").apply {
            if (!exists()) mkdirs()
        }

        // Retrieve fresh copy of item
        var item = repository.getItemById(itemId) ?: return@withContext
        item = item.copy(status = "PROCESSING", progress = 0)
        repository.update(item)

        val ext = item.format.lowercase()
        val sanitizedName = item.sourceVideoName.substringBeforeLast(".")
        
        var candidate = File(outputFolder, "$sanitizedName.$ext")
        var counter = 1
        while (candidate.exists()) {
            candidate = File(outputFolder, "$sanitizedName ($counter).$ext")
            counter++
        }
        val destFile = candidate

        try {
            // Perform real native extraction
            val durationMs = withContext(Dispatchers.IO) {
                AudioExtractorEngine.extractAudio(
                    context = app,
                    videoUri = videoUri,
                    outputFile = destFile
                ) { progress ->
                    _activeConversions.value = _activeConversions.value.toMutableMap().apply {
                        put(itemId, progress)
                    }
                }
            }

            val finalSize = destFile.length()

            // Mark completed
            item = item.copy(
                destinationPath = destFile.absolutePath,
                durationMs = durationMs,
                fileSize = finalSize,
                status = "COMPLETED",
                progress = 100
            )
            repository.update(item)

        } catch (e: Exception) {
            Log.e(TAG, "Fail extracting audio from $videoUri", e)
            item = item.copy(
                status = "FAILED",
                progress = 0
            )
            repository.update(item)
            try {
                if (destFile.exists()) destFile.delete()
            } catch (ignored: Exception) {}
        } finally {
            _activeConversions.value = _activeConversions.value.toMutableMap().apply {
                remove(itemId)
            }
            // Once processed, clean up the source video if it's cached in our app space
            try {
                if (videoUri.scheme == "file") {
                    val file = File(videoUri.path ?: "")
                    val cachePath = app.cacheDir.absolutePath
                    if (file.exists() && file.absolutePath.contains(cachePath)) {
                        file.delete()
                        Log.d(TAG, "Deleted cached input file: ${file.name}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error cleaning up cached source video in finally block", e)
            }
        }
    }

    // Media Player Operations
    fun playAudio(item: AudioItem) {
        if (item.status != "COMPLETED") return

        viewModelScope.launch {
            if (_currentPlayingItem.value?.id == item.id) {
                // Same file, toggle state
                if (_isPlaying.value) {
                    pauseAudio()
                } else {
                    resumeAudio()
                }
                return@launch
            }

            // Stop existing playback
            stopAudio()

            val file = File(item.destinationPath)
            if (!file.exists()) {
                Log.e(TAG, "Audio file not found: ${item.destinationPath}")
                return@launch
            }

            try {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(item.destinationPath)
                    prepare()
                    setOnCompletionListener {
                        _isPlaying.value = false
                        _playbackPosition.value = 0
                    }
                    start()
                }
                _currentPlayingItem.value = item
                _isPlaying.value = true
                _playbackDuration.value = mediaPlayer?.duration ?: 0
                _playbackPosition.value = 0
            } catch (e: Exception) {
                Log.e(TAG, "Error playing audio file", e)
            }
        }
    }

    fun pauseAudio() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _isPlaying.value = false
            }
        }
    }

    fun resumeAudio() {
        mediaPlayer?.let {
            it.start()
            _isPlaying.value = true
        }
    }

    fun seekTo(position: Int) {
        mediaPlayer?.let {
            try {
                it.seekTo(position)
                _playbackPosition.value = position
            } catch (e: Exception) {
                Log.e(TAG, "Error seeking player", e)
            }
        }
    }

    fun stopAudio() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            } catch (ignored: Exception) {}
        }
        mediaPlayer = null
        _currentPlayingItem.value = null
        _isPlaying.value = false
        _playbackPosition.value = 0
        _playbackDuration.value = 0
    }

    fun deleteAudio(item: AudioItem) {
        viewModelScope.launch {
            if (_currentPlayingItem.value?.id == item.id) {
                stopAudio()
            }
            withContext(Dispatchers.IO) {
                repository.deleteById(item.id)
                try {
                    val file = File(item.destinationPath)
                    if (file.exists()) file.delete()
                } catch (ignored: Exception) {}
            }
        }
    }

    fun downloadToDevice(item: AudioItem, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val sourceFile = File(item.destinationPath)
                if (!sourceFile.exists()) {
                    withContext(Dispatchers.Main) {
                        onFailure("Source file not found")
                    }
                    return@launch
                }

                // Prepare filename
                val fileName = sourceFile.name

                val resolver = getApplication<Application>().contentResolver
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    val contentValues = android.content.ContentValues().apply {
                        put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        val mime = when (item.format.lowercase()) {
                            "mp3" -> "audio/mpeg"
                            "m4a" -> "audio/mp4"
                            "flac" -> "audio/flac"
                            else -> "audio/*"
                        }
                        put(android.provider.MediaStore.MediaColumns.MIME_TYPE, mime)
                        put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
                    }

                    val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    if (uri != null) {
                        resolver.openOutputStream(uri)?.use { outStream ->
                            java.io.FileInputStream(sourceFile).use { inStream ->
                                inStream.copyTo(outStream)
                            }
                        }
                        withContext(Dispatchers.Main) {
                            onSuccess("Successfully downloaded/saved: $fileName")
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            onFailure("Failed to write to Downloads directory")
                        }
                    }
                } else {
                    val publicDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                    if (!publicDir.exists()) {
                        publicDir.mkdirs()
                    }
                    val targetFile = File(publicDir, fileName)
                    java.io.FileInputStream(sourceFile).use { inStream ->
                        java.io.FileOutputStream(targetFile).use { outStream ->
                            inStream.copyTo(outStream)
                        }
                    }
                    val mediaScanIntent = android.content.Intent(android.content.Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                    mediaScanIntent.data = Uri.fromFile(targetFile)
                    getApplication<Application>().sendBroadcast(mediaScanIntent)

                    withContext(Dispatchers.Main) {
                        onSuccess("Saved to Downloads: $fileName")
                    }
                }
            } catch (e: Exception) {
                Log.e("AudioExtractorViewModel", "Failed to save file", e)
                withContext(Dispatchers.Main) {
                    onFailure("Download failed: ${e.localizedMessage}")
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }
}
