package com.nusantara.gojekclone.data.device

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Captures a bounded in-screen cabin audio clip (default 10s) into app-private cache,
 * reads the raw bytes, and deletes the plaintext temp file immediately.
 * shortcut: bounded 10s in-screen capture instead of ForegroundService(microphone), upgrade if continuous background recording while in dialer is required
 */
class CabinAudioRecorder(private val context: Context) {

    suspend fun recordBoundedClip(
        maxDurationSeconds: Int = 10,
        shouldStopEarly: () -> Boolean,
        onSecondElapsed: (remainingSeconds: Int) -> Unit,
    ): ByteArray? = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "gosafe_tmp_${System.currentTimeMillis()}.m4a")
        val recorder = createRecorder()
        var started = false

        try {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(16_000)
                setAudioEncodingBitRate(32_000)
                setOutputFile(tempFile.absolutePath)
                prepare()
                start()
            }
            started = true

            for (sec in maxDurationSeconds downTo 1) {
                onSecondElapsed(sec)
                if (shouldStopEarly()) break
                delay(1_000L)
                if (shouldStopEarly()) break
            }
            onSecondElapsed(0)

            runCatching { recorder.stop() }
            if (tempFile.exists() && tempFile.length() > 0L) {
                tempFile.readBytes()
            } else {
                null
            }
        } catch (ce: CancellationException) {
            if (started) runCatching { recorder.stop() }
            throw ce
        } catch (_: Exception) {
            if (started) runCatching { recorder.stop() }
            null
        } finally {
            runCatching { recorder.reset() }
            runCatching { recorder.release() }
            if (tempFile.exists()) {
                tempFile.delete()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun createRecorder(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }
    }
}
