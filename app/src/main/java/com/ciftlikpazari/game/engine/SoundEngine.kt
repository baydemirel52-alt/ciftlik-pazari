package com.ciftlikpazari.game.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural audio synthesizer providing crisp arcade-idle SFX AND a gentle, warm
 * acoustic marimba/guitar farm background melody (zero external audio asset dependencies).
 */
class SoundEngine {
    @Volatile
    var enabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (value) startMusic() else stopMusic()
        }

    private val executor = Executors.newSingleThreadExecutor()
    private val sampleRate = 22050
    private var lastPopTime = 0L

    @Volatile
    private var musicPlaying = false
    private var musicTrack: AudioTrack? = null

    private val popPcm: ShortArray by lazy { synthTone(520.0, 760.0, 0.065, 0.28) }
    private val dropPcm: ShortArray by lazy { synthTone(360.0, 260.0, 0.06, 0.25) }
    private val cashPcm: ShortArray by lazy { synthChord(doubleArrayOf(880.0, 1174.66, 1567.98), 0.14, 0.26) }
    private val sellPcm: ShortArray by lazy { synthTone(660.0, 990.0, 0.09, 0.26) }
    private val unlockPcm: ShortArray by lazy { synthArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 0.075, 0.30) }
    private val upgradePcm: ShortArray by lazy { synthArpeggio(doubleArrayOf(587.33, 739.99, 880.0), 0.065, 0.28) }
    private val vipPcm: ShortArray by lazy { synthArpeggio(doubleArrayOf(783.99, 987.77, 1174.66, 1567.98), 0.07, 0.32) }
    private val bgMusicLoop: ShortArray by lazy { synthCozyFarmLoop() }

    fun playPickup() {
        val now = System.currentTimeMillis()
        if (now - lastPopTime < 55L) return
        lastPopTime = now
        playAsync(popPcm)
    }

    fun playDrop() = playAsync(dropPcm)
    fun playCash() = playAsync(cashPcm)
    fun playSell() = playAsync(sellPcm)
    fun playUnlock() = playAsync(unlockPcm)
    fun playUpgrade() = playAsync(upgradePcm)
    fun playVip() = playAsync(vipPcm)

    fun startMusic() {
        if (!musicEnabled || musicPlaying) return
        musicPlaying = true
        executor.execute {
            try {
                val pcm = bgMusicLoop
                val track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setLoopPoints(0, pcm.size, -1)
                track.play()
                musicTrack = track
            } catch (_: Exception) {
                musicPlaying = false
            }
        }
    }

    fun stopMusic() {
        musicPlaying = false
        try {
            musicTrack?.stop()
            musicTrack?.release()
        } catch (_: Exception) {
        }
        musicTrack = null
    }

    private fun playAsync(pcm: ShortArray) {
        if (!enabled) return
        executor.execute {
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val byteLen = maxOf(minBuf, pcm.size * 2)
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
                    .setBufferSizeInBytes(byteLen)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L / sampleRate) + 40L
                Thread.sleep(durationMs)
                track.stop()
                track.release()
            } catch (_: Exception) {
            }
        }
    }

    /**
     * Synthesizes a cheerful, relaxing 8-bar cozy plucked farm melody loop (C-major / G-major / Am / F).
     */
    private fun synthCozyFarmLoop(): ShortArray {
        val melody = doubleArrayOf(
            // Bar 1-2 (C major)
            523.25, 659.25, 783.99, 659.25, 880.00, 783.99, 659.25, 523.25,
            // Bar 3-4 (F major)
            698.46, 880.00, 1046.50, 880.00, 783.99, 698.46, 659.25, 587.33,
            // Bar 5-6 (G major)
            587.33, 783.99, 987.77, 783.99, 880.00, 783.99, 659.25, 587.33,
            // Bar 7-8 (C major resolve)
            523.25, 659.25, 783.99, 1046.50, 783.99, 659.25, 523.25, 523.25
        )
        val bass = doubleArrayOf(
            130.81, 196.00, 130.81, 196.00, 174.61, 220.00, 174.61, 220.00,
            196.00, 246.94, 196.00, 246.94, 130.81, 196.00, 130.81, 196.00
        )
        val stepSec = 0.28
        val stepSamples = (sampleRate * stepSec).toInt()
        val totalSamples = stepSamples * melody.size
        val out = ShortArray(totalSamples)

        for (step in melody.indices) {
            val mf = melody[step]
            val bf = bass[step / 2]
            for (i in 0 until stepSamples) {
                val t = i.toDouble() / stepSamples
                val envM = exp(-t * 4.5) * (1.0 - exp(-t * 60.0))
                val envB = exp(-t * 3.0) * (1.0 - exp(-t * 40.0))
                val idx = step * stepSamples + i
                val time = idx.toDouble() / sampleRate
                // Warm marimba-like plucked tone (fundamental + soft 2nd harmonic)
                val mSig = (sin(2.0 * PI * mf * time) + 0.22 * sin(4.0 * PI * mf * time)) * envM * 0.085
                val bSig = sin(2.0 * PI * bf * time) * envB * 0.065
                val sample = mSig + bSig
                out[idx] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun synthTone(startHz: Double, endHz: Double, durationSec: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val data = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 5.0) * (1.0 - exp(-t * 45.0))
            val sample = sin(phase) * env * volume
            data[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return data
    }

    private fun synthChord(freqs: DoubleArray, durationSec: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val data = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val env = exp(-t * 6.5) * (1.0 - exp(-t * 60.0))
            var sum = 0.0
            for (f in freqs) sum += sin(2.0 * PI * f * i / sampleRate)
            val sample = (sum / freqs.size) * env * volume
            data[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return data
    }

    private fun synthArpeggio(notes: DoubleArray, noteSec: Double, volume: Double): ShortArray {
        val perNote = (sampleRate * noteSec).toInt()
        val data = ShortArray(perNote * notes.size)
        for (n in notes.indices) {
            val f = notes[n]
            for (i in 0 until perNote) {
                val t = i.toDouble() / perNote
                val env = exp(-t * 3.8) * (1.0 - exp(-t * 50.0))
                val sample = (sin(2.0 * PI * f * i / sampleRate) + 0.35 * sin(4.0 * PI * f * i / sampleRate)) * env * volume
                data[n * perNote + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return data
    }
}
