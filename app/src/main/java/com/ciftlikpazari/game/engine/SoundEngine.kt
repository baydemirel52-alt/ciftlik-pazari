package com.ciftlikpazari.game.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight procedural sound synthesizer so the game has crisp, satisfying arcade-idle SFX
 * (pop, stack, cash chime, unlock fanfare, VIP ding) with zero external audio asset dependencies.
 */
class SoundEngine {
    @Volatile
    var enabled: Boolean = true

    private val executor = Executors.newSingleThreadExecutor()
    private val sampleRate = 22050
    private var lastPopTime = 0L

    private val popPcm: ShortArray by lazy { synthTone(520.0, 760.0, 0.065, 0.28) }
    private val dropPcm: ShortArray by lazy { synthTone(360.0, 260.0, 0.06, 0.25) }
    private val cashPcm: ShortArray by lazy { synthChord(doubleArrayOf(880.0, 1174.66, 1567.98), 0.14, 0.26) }
    private val sellPcm: ShortArray by lazy { synthTone(660.0, 990.0, 0.09, 0.26) }
    private val unlockPcm: ShortArray by lazy { synthArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 0.075, 0.30) }
    private val upgradePcm: ShortArray by lazy { synthArpeggio(doubleArrayOf(587.33, 739.99, 880.0), 0.065, 0.28) }
    private val vipPcm: ShortArray by lazy { synthArpeggio(doubleArrayOf(783.99, 987.77, 1174.66, 1567.98), 0.07, 0.32) }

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
                // Gracefully ignore audio errors on headless/muted devices
            }
        }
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
            for (f in freqs) {
                sum += sin(2.0 * PI * f * i / sampleRate)
            }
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
