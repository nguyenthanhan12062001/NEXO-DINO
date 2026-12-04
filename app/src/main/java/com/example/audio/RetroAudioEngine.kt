package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class SoundEvent {
    JUMP,
    DUCK,
    LAND,
    HIT,
    MILESTONE,
    NEW_RECORD,
    UI_TAP,
    SKIN_SELECT,
    GAME_OVER
}

/**
 * Lightweight 8-bit chiptune procedural synthesizer (zero external audio files needed, tiny APK size).
 * Plays only when enabled, respects master volume, and never emits audio during Splash Screen.
 */
class RetroAudioEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var bgmJob: Job? = null

    @Volatile private var sfxEnabled: Boolean = true
    @Volatile private var bgmEnabled: Boolean = true
    @Volatile private var vibrationEnabled: Boolean = true
    @Volatile private var masterVolume: Float = 0.8f
    @Volatile private var isForeground: Boolean = true
    @Volatile private var isInSplash: Boolean = true

    private val sampleRate = 22050
    private val cachedSfxBuffers: Map<SoundEvent, ShortArray> = mapOf(
        SoundEvent.JUMP to synthesizeSweep(320f, 680f, 95, 0.45f),
        SoundEvent.DUCK to synthesizeSweep(260f, 150f, 70, 0.35f),
        SoundEvent.LAND to synthesizeNoiseClick(45, 0.25f),
        SoundEvent.HIT to synthesizeSweep(210f, 70f, 180, 0.6f),
        SoundEvent.MILESTONE to synthesizeArpeggio(floatArrayOf(523.25f, 659.25f, 783.99f), 55, 0.45f),
        SoundEvent.NEW_RECORD to synthesizeArpeggio(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f), 75, 0.55f),
        SoundEvent.UI_TAP to synthesizeSweep(540f, 640f, 35, 0.28f),
        SoundEvent.SKIN_SELECT to synthesizeArpeggio(floatArrayOf(440f, 660f), 50, 0.35f),
        SoundEvent.GAME_OVER to synthesizeArpeggio(floatArrayOf(392f, 329.63f, 261.63f), 110, 0.5f)
    )

    fun setSplashActive(active: Boolean) {
        isInSplash = active
        syncBgmState()
    }

    fun setForeground(foreground: Boolean) {
        isForeground = foreground
        syncBgmState()
    }

    fun updateConfig(sfx: Boolean, bgm: Boolean, vibration: Boolean, volume: Float) {
        sfxEnabled = sfx
        bgmEnabled = bgm
        vibrationEnabled = vibration
        masterVolume = volume.coerceIn(0f, 1f)
        syncBgmState()
    }

    fun playEvent(event: SoundEvent) {
        if (isInSplash || !isForeground || !sfxEnabled || masterVolume <= 0.01f) return
        val buffer = cachedSfxBuffers[event] ?: return
        val vol = masterVolume
        scope.launch {
            playPcmShort(buffer, vol)
        }
    }

    fun vibrateImpact(heavy: Boolean = false) {
        if (isInSplash || !isForeground || !vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            val duration = if (heavy) 55L else 22L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = if (heavy) 190 else 95
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amp))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        } catch (_: Throwable) {
            // Safe ignore on devices without vibrator service
        }
    }

    fun release() {
        bgmJob?.cancel()
        bgmJob = null
    }

    private fun syncBgmState() {
        val shouldPlay = !isInSplash && isForeground && bgmEnabled && masterVolume > 0.01f
        if (shouldPlay && bgmJob?.isActive != true) {
            bgmJob = scope.launch {
                val notes = floatArrayOf(
                    261.63f, 329.63f, 392.00f, 329.63f,
                    293.66f, 349.23f, 440.00f, 349.23f,
                    261.63f, 329.63f, 392.00f, 523.25f,
                    392.00f, 329.63f, 293.66f, 246.94f
                )
                var idx = 0
                while (isActive) {
                    if (!isInSplash && isForeground && bgmEnabled && masterVolume > 0.01f) {
                        val pcm = synthesizeSquareNote(notes[idx % notes.size], 160, 0.12f)
                        playPcmShort(pcm, masterVolume * 0.45f)
                        idx++
                        delay(70L)
                    } else {
                        delay(200L)
                    }
                }
            }
        } else if (!shouldPlay) {
            bgmJob?.cancel()
            bgmJob = null
        }
    }

    private fun playPcmShort(samples: ShortArray, gain: Float) {
        try {
            val scaled = if (gain >= 0.99f) samples else ShortArray(samples.size) { i ->
                (samples[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val byteSize = scaled.size * 2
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
                .setBufferSizeInBytes(byteSize.coerceAtLeast(1024))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(scaled, 0, scaled.size)
            track.play()
            Thread.sleep((samples.size * 1000L / sampleRate) + 15L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe ignore in test / headless audio environments
        }
    }

    private fun synthesizeSweep(startHz: Float, endHz: Float, durationMs: Int, amp: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count.coerceAtLeast(1)
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = 1f - t
            val wave = if (sin(phase) >= 0.0) 1f else -1f
            out[i] = (wave * env * amp * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeSquareNote(freqHz: Float, durationMs: Int, amp: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count.coerceAtLeast(1)
            phase += 2.0 * PI * freqHz / sampleRate
            val env = if (t < 0.1f) t / 0.1f else (1f - t).coerceAtLeast(0f)
            val wave = if (sin(phase) >= 0.0) 1f else -1f
            out[i] = (wave * env * amp * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeArpeggio(freqs: FloatArray, noteMs: Int, amp: Float): ShortArray {
        val noteSamples = (sampleRate * noteMs) / 1000
        val out = ShortArray(noteSamples * freqs.size)
        for (n in freqs.indices) {
            val chunk = synthesizeSquareNote(freqs[n], noteMs, amp)
            System.arraycopy(chunk, 0, out, n * noteSamples, noteSamples)
        }
        return out
    }

    private fun synthesizeNoiseClick(durationMs: Int, amp: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var seed = 1337
        for (i in 0 until count) {
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val n = ((seed and 0xff) / 127.5f) - 1f
            val env = 1f - (i.toFloat() / count.coerceAtLeast(1))
            out[i] = (n * env * amp * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
