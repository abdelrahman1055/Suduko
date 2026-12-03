package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    private var musicPlayingDesired: Boolean = false

    private val tapSamples: ShortArray by lazy { generatePluck(660.0, 0.055, 0.28) }
    private val noteSamples: ShortArray by lazy { generatePluck(920.0, 0.035, 0.20) }
    private val eraseSamples: ShortArray by lazy { generatePluck(420.0, 0.045, 0.18) }
    private val errorSamples: ShortArray by lazy { generateErrorTone() }
    private val hintSamples: ShortArray by lazy { generateArpeggio(listOf(587.33, 880.0), 0.08, 0.24) }
    private val winSamples: ShortArray by lazy { generateArpeggio(listOf(523.25, 659.25, 783.99, 987.77, 1046.5), 0.11, 0.28) }

    fun playTap() {
        if (soundEnabled) playPcm(tapSamples)
    }

    fun playNote() {
        if (soundEnabled) playPcm(noteSamples)
    }

    fun playErase() {
        if (soundEnabled) playPcm(eraseSamples)
    }

    fun playError() {
        if (soundEnabled) playPcm(errorSamples)
    }

    fun playHint() {
        if (soundEnabled) playPcm(hintSamples)
    }

    fun playWin() {
        if (soundEnabled) playPcm(winSamples)
    }

    fun setMusicEnabled(enabled: Boolean) {
        musicPlayingDesired = enabled
        if (enabled) {
            startAmbientMusic()
        } else {
            stopAmbientMusic()
        }
    }

    fun onAppPause() {
        stopAmbientMusic()
    }

    fun onAppResume() {
        if (musicPlayingDesired) {
            startAmbientMusic()
        }
    }

    private fun startAmbientMusic() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate / 2)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.play()
                // Calm pentatonic pad chords (Cmaj7 -> Am7 -> Fmaj7 -> G6)
                val chords = listOf(
                    listOf(261.63, 329.63, 392.00),
                    listOf(220.00, 261.63, 329.63),
                    listOf(174.61, 220.00, 261.63),
                    listOf(196.00, 246.94, 293.66)
                )
                val chordDurationSec = 3.2
                val totalChordSamples = (sampleRate * chordDurationSec).toInt()
                val chunk = ShortArray(2048)
                var chordIdx = 0
                var samplePos = 0

                while (isActive && musicPlayingDesired) {
                    val chord = chords[chordIdx]
                    for (i in chunk.indices) {
                        val t = samplePos.toDouble() / sampleRate
                        val progress = samplePos.toDouble() / totalChordSamples
                        // Smooth raised-cosine envelope so chords swell gently with zero clicks
                        val env = sin(PI * progress).let { it * it }
                        var sum = 0.0
                        for (freq in chord) {
                            sum += sin(2.0 * PI * freq * t)
                        }
                        val sample = (sum / chord.size) * env * 0.055 * Short.MAX_VALUE
                        chunk[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        samplePos++
                        if (samplePos >= totalChordSamples) {
                            samplePos = 0
                            chordIdx = (chordIdx + 1) % chords.size
                        }
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Throwable) {
                // Ignore audio hardware interruption gracefully
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playPcm(samples: ShortArray) {
        scope.launch {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay((samples.size * 1000L / sampleRate) + 40L)
                track.stop()
                track.release()
            }
        }
    }

    private fun generatePluck(freq: Double, durationSec: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 45.0) * (1.0 - exp(-t * 400.0))
            val wave = sin(2.0 * PI * freq * t) * 0.75 + sin(2.0 * PI * freq * 2.0 * t) * 0.25
            (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun generateErrorTone(): ShortArray {
        val part = generatePluck(220.0, 0.08, 0.24)
        val part2 = generatePluck(165.0, 0.12, 0.24)
        return part + part2
    }

    private fun generateArpeggio(freqs: List<Double>, noteDur: Double, volume: Double): ShortArray {
        val noteSamplesCount = (sampleRate * noteDur).toInt()
        val tailSamples = (sampleRate * 0.22).toInt()
        val total = freqs.size * noteSamplesCount + tailSamples
        val buffer = DoubleArray(total)

        freqs.forEachIndexed { idx, freq ->
            val offset = idx * noteSamplesCount
            val len = noteSamplesCount + tailSamples
            for (i in 0 until len) {
                if (offset + i >= total) break
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 14.0) * (1.0 - exp(-t * 350.0))
                buffer[offset + i] += sin(2.0 * PI * freq * t) * env * volume
            }
        }

        return ShortArray(total) { i ->
            (buffer[i] * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    fun release() {
        stopAmbientMusic()
        scope.cancel()
    }
}
