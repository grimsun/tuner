package com.fundev.tuner.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import kotlin.math.max
import kotlin.math.sqrt

// Reads audio from the microphone and detects pitch using normalized autocorrelation.
class DefaultAudioEngine : IAudioEngine {

    private val sampleRate = 22050
    // ~93ms of audio: long enough to hold several periods of low E (82 Hz).
    private val windowSize = 2048
    private val minFrequency = 60.0
    private val maxFrequency = 1000.0
    // Frames quieter than this RMS (16-bit PCM units) are treated as silence.
    private val silenceRms = 200.0

    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile private var running = false
    private var thread: Thread? = null

    override var callback: IAudioEngine.Callback? = null

    // Callers must hold RECORD_AUDIO permission before calling start().
    @SuppressLint("MissingPermission")
    override fun start() {
        if (running) return
        val channel = AudioFormat.CHANNEL_IN_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = max(AudioRecord.getMinBufferSize(sampleRate, channel, encoding), windowSize * 2)
        val record = AudioRecord(MediaRecorder.AudioSource.MIC, sampleRate, channel, encoding, bufferSize)
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            return
        }

        running = true
        thread = Thread {
            val buffer = ShortArray(windowSize)
            record.startRecording()
            while (running) {
                val read = record.read(buffer, 0, windowSize)
                if (read <= 0) break
                val frequency = detectFrequency(buffer, read) ?: continue
                mainHandler.post { if (running) callback?.onAnalyze(frequency) }
            }
            record.stop()
            record.release()
        }.apply { start() }
    }

    override fun halt() {
        running = false
        thread?.join()
        thread = null
    }

    private fun detectFrequency(data: ShortArray, size: Int): Double? {
        var energy = 0.0
        for (i in 0 until size) energy += data[i].toDouble() * data[i]
        if (sqrt(energy / size) < silenceRms) return null

        val minLag = (sampleRate / maxFrequency).toInt()
        val maxLag = minOf((sampleRate / minFrequency).toInt(), size / 2)
        // Normalized square difference function (McLeod pitch method).
        val nsdf = DoubleArray(maxLag + 2)
        for (lag in minLag..maxLag + 1) {
            var acf = 0.0
            var norm = 0.0
            for (i in 0 until size - lag) {
                val a = data[i].toDouble()
                val b = data[i + lag].toDouble()
                acf += a * b
                norm += a * a + b * b
            }
            nsdf[lag] = if (norm > 0) 2 * acf / norm else 0.0
        }

        var best = minLag
        for (lag in minLag..maxLag) if (nsdf[lag] > nsdf[best]) best = lag
        if (nsdf[best] < 0.5) return null
        // Pick the first peak close to the global maximum to avoid octave errors.
        for (lag in minLag + 1..maxLag) {
            if (nsdf[lag] >= 0.9 * nsdf[best] && nsdf[lag] >= nsdf[lag - 1] && nsdf[lag] >= nsdf[lag + 1]) {
                best = lag
                break
            }
        }

        // Parabolic interpolation around the peak for sub-sample accuracy.
        val y0 = nsdf[best - 1]
        val y1 = nsdf[best]
        val y2 = nsdf[best + 1]
        val denominator = y0 - 2 * y1 + y2
        val shift = if (denominator != 0.0) 0.5 * (y0 - y2) / denominator else 0.0
        return sampleRate / (best + shift)
    }
}
