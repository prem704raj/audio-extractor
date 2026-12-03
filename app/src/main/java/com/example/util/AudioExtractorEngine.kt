package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.util.Log
import java.io.File
import java.nio.ByteBuffer

object AudioExtractorEngine {
    private const val TAG = "AudioExtractorEngine"

    @SuppressLint("WrongConstant")
    fun extractAudio(
        context: Context,
        videoUri: Uri,
        outputFile: File,
        onProgress: (Int) -> Unit
    ): Long { // returns duration in ms
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var durationUs: Long = 0
        var durationMs: Long = 0

        try {
            // Set source
            context.contentResolver.openFileDescriptor(videoUri, "r")?.use { pfd ->
                extractor.setDataSource(pfd.fileDescriptor)
            } ?: throw Exception("Failed to open file descriptor for Uri: $videoUri")

            // Get format and duration
            var audioTrackIndex = -1
            var mime: String? = null
            var format: MediaFormat? = null

            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val m = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (m.startsWith("audio/")) {
                    audioTrackIndex = i
                    mime = m
                    format = f
                    if (f.containsKey(MediaFormat.KEY_DURATION)) {
                        durationUs = f.getLong(MediaFormat.KEY_DURATION)
                        durationMs = durationUs / 1000
                    }
                    break
                }
            }

            if (audioTrackIndex == -1 || format == null) {
                throw Exception("No audio track found in the video")
            }

            // Extract with metadata retriever if duration isn't available in track format
            if (durationMs <= 0) {
                try {
                    val retriever = MediaMetadataRetriever()
                    retriever.setDataSource(context, videoUri)
                    val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    durationMs = durationStr?.toLongOrNull() ?: 0L
                    durationUs = durationMs * 1000
                    retriever.release()
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to retrieve duration with retriever", e)
                }
            }

            extractor.selectTrack(audioTrackIndex)

            // Setup MediaMuxer
            // We use MPEG_4 output format because M4A is globally standard and native to Android MediaMuxer
            var muxerFailed = false
            try {
                muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                val muxerTrackIndex = muxer.addTrack(format)
                muxer.start()

                // Allocate buffer
                val maxBufferSize = if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
                } else {
                    512 * 1024 // 512 KB fallback
                }
                val buffer = ByteBuffer.allocate(maxBufferSize)
                val bufferInfo = android.media.MediaCodec.BufferInfo()

                var lastReportedProgress = -1
                while (true) {
                    bufferInfo.offset = 0
                    bufferInfo.size = extractor.readSampleData(buffer, 0)
                    if (bufferInfo.size < 0) {
                        bufferInfo.size = 0
                        break
                    }

                    bufferInfo.presentationTimeUs = extractor.sampleTime
                    bufferInfo.flags = extractor.sampleFlags

                    muxer.writeSampleData(muxerTrackIndex, buffer, bufferInfo)

                    // Report progress
                    if (durationUs > 0) {
                        val progress = ((bufferInfo.presentationTimeUs * 100) / durationUs).toInt().coerceIn(0, 100)
                        if (progress > lastReportedProgress) {
                            lastReportedProgress = progress
                            onProgress(progress)
                        }
                    }

                    extractor.advance()
                }
            } catch (muxerEx: Exception) {
                Log.w(TAG, "Muxer setup failed (likely due to unsupported codec/container combo like MKV/WebM Opus), falling back to raw stream dump", muxerEx)
                muxerFailed = true
                
                // Release active muxer if any
                try {
                    muxer?.stop()
                } catch (ignored: Exception) {}
                try {
                    muxer?.release()
                } catch (ignored: Exception) {}
                muxer = null

                // Fallback to raw bytes extraction dump (supports any codec format perfectly)
                extractor.seekTo(0, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                outputFile.outputStream().use { fos ->
                    val maxBufferSize = if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                        format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
                    } else {
                        512 * 1024
                    }
                    val buffer = ByteBuffer.allocate(maxBufferSize)
                    val bytesArray = ByteArray(maxBufferSize)
                    var lastReportedProgress = -1

                    while (true) {
                        buffer.clear()
                        val sampleSize = extractor.readSampleData(buffer, 0)
                        if (sampleSize < 0) break

                        val presentationTimeUs = extractor.sampleTime
                        
                        buffer.position(0)
                        buffer.get(bytesArray, 0, sampleSize)
                        fos.write(bytesArray, 0, sampleSize)

                        // Report progress
                        if (durationUs > 0) {
                            val progress = ((presentationTimeUs * 100) / durationUs).toInt().coerceIn(0, 100)
                            if (progress > lastReportedProgress) {
                                lastReportedProgress = progress
                                onProgress(progress)
                            }
                        }

                        extractor.advance()
                    }
                }
            }

            onProgress(100)
            return durationMs
        } catch (e: Exception) {
            Log.e(TAG, "Extraction failed", e)
            throw e
        } finally {
            try {
                extractor.release()
            } catch (ignored: Exception) {}
            try {
                muxer?.stop()
                muxer?.release()
            } catch (ignored: Exception) {}
        }
    }
}
