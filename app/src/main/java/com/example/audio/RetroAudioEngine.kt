package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Process
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.tanh
import kotlin.random.Random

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
 * Low-latency 44.1 kHz real-time streaming audio mixer:
 * - Zero per-note AudioTrack allocations and zero dead gaps between notes
 * - 8-voice polyphonic SFX playback with subtle organic pitch micro-variation
 * - Continuous 4-voice chiptune/arcade BGM with smooth pause ducking & menu/gameplay transitions
 * - Master soft-clipping limiter (`tanh`) to keep SFX + BGM warm and punchy without distortion
 */
class RetroAudioEngine(private val context: Context) {

    private class SfxVoice {
        @Volatile var active: Boolean = false
        var buffer: ShortArray = ShortArray(0)
        var cursor: Float = 0f
        var pitchRate: Float = 1f
        var gain: Float = 1f
    }

    private val voiceLock = Any()
    private val voices = Array(8) { SfxVoice() }
    private var nextStealIndex = 0

    private val bgmSequencer = AudioSynthesizer.BgmSequencer()
    private val sfxBank: Map<SoundEvent, ShortArray> by lazy { AudioSynthesizer.buildSfxBank() }

    private val running = AtomicBoolean(false)
    private var mixerThread: Thread? = null

    @Volatile private var sfxEnabled: Boolean = true
    @Volatile private var bgmEnabled: Boolean = true
    @Volatile private var vibrationEnabled: Boolean = true
    @Volatile private var masterVolume: Float = 0.8f
    @Volatile private var isForeground: Boolean = true
    @Volatile private var isInSplash: Boolean = true
    @Volatile private var isGameplayActive: Boolean = false
    @Volatile private var isGameplayPaused: Boolean = false

    fun setSplashActive(active: Boolean) {
        isInSplash = active
        syncMixerState()
    }

    fun setForeground(foreground: Boolean) {
        isForeground = foreground
        if (!foreground) clearActiveVoices()
        syncMixerState()
    }

    fun setGameplayState(active: Boolean, paused: Boolean) {
        isGameplayActive = active
        isGameplayPaused = paused
    }

    fun updateConfig(sfx: Boolean, bgm: Boolean, vibration: Boolean, volume: Float) {
        sfxEnabled = sfx
        bgmEnabled = bgm
        vibrationEnabled = vibration
        masterVolume = volume.coerceIn(0f, 1f)
        if (!sfx) clearActiveVoices()
        syncMixerState()
    }

    fun playEvent(event: SoundEvent) {
        if (isInSplash || !isForeground || !sfxEnabled || masterVolume <= 0.01f) return
        val buffer = sfxBank[event] ?: return

        // Micro-pitch variance on high-frequency repetitive cues makes movement feel organic
        val pitchRate = when (event) {
            SoundEvent.JUMP -> 0.975f + Random.nextFloat() * 0.055f
            SoundEvent.LAND -> 0.94f + Random.nextFloat() * 0.12f
            SoundEvent.DUCK -> 0.97f + Random.nextFloat() * 0.06f
            SoundEvent.UI_TAP -> 0.985f + Random.nextFloat() * 0.03f
            else -> 1f
        }
        val voiceGain = when (event) {
            SoundEvent.UI_TAP -> 0.55f
            SoundEvent.LAND -> 0.68f
            SoundEvent.DUCK -> 0.65f
            SoundEvent.HIT -> 0.95f
            SoundEvent.NEW_RECORD -> 0.90f
            else -> 0.85f
        }

        synchronized(voiceLock) {
            val slot = voices.firstOrNull { !it.active } ?: voices[nextStealIndex.also {
                nextStealIndex = (nextStealIndex + 1) % voices.size
            }]
            slot.buffer = buffer
            slot.cursor = 0f
            slot.pitchRate = pitchRate
            slot.gain = voiceGain
            slot.active = true
        }
        syncMixerState()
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
            val duration = if (heavy) 52L else 20L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = if (heavy) 185 else 90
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
        stopMixerThread()
        clearActiveVoices()
    }

    private fun clearActiveVoices() {
        synchronized(voiceLock) {
            for (v in voices) {
                v.active = false
                v.cursor = 0f
            }
        }
    }

    @Synchronized
    private fun syncMixerState() {
        val shouldRun = !isInSplash && isForeground && (bgmEnabled || sfxEnabled) && masterVolume > 0.01f
        if (shouldRun) {
            if (!running.get()) {
                startMixerThread()
            }
        } else {
            stopMixerThread()
        }
    }

    private fun startMixerThread() {
        // Warm SFX bank before entering real-time audio loop
        sfxBank
        running.set(true)
        val thread = Thread({
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            } catch (_: Throwable) {
            }
            runMixerLoop()
        }, "NexoDinoAudioMixer")
        thread.isDaemon = true
        mixerThread = thread
        thread.start()
    }

    private fun stopMixerThread() {
        running.set(false)
        val thread = mixerThread
        mixerThread = null
        if (thread != null && thread !== Thread.currentThread()) {
            try {
                thread.join(120L)
            } catch (_: InterruptedException) {
            }
        }
    }

    private fun runMixerLoop() {
        var track: AudioTrack? = null
        try {
            val sr = AudioSynthesizer.SAMPLE_RATE
            val chunkFrames = 1024
            val minBufBytes = AudioTrack.getMinBufferSize(
                sr,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBufBytes <= 0) return

            val bufBytes = maxOf(minBufBytes, chunkFrames * 2 * 2)
            val builder = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sr)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder.setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            }

            track = builder.build()
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                return
            }

            bgmSequencer.reset()
            val floatMix = FloatArray(chunkFrames)
            val pcmOut = ShortArray(chunkFrames)
            track.play()

            while (running.get()) {
                floatMix.fill(0f)

                val vol = masterVolume
                if (bgmEnabled && !isInSplash && isForeground && vol > 0.01f) {
                    bgmSequencer.renderMix(
                        outBuffer = floatMix,
                        count = chunkFrames,
                        gain = 0.58f,
                        activeGameplay = isGameplayActive,
                        paused = isGameplayPaused
                    )
                }

                if (sfxEnabled && !isInSplash && isForeground && vol > 0.01f) {
                    mixVoicesInto(floatMix, chunkFrames)
                }

                // Soft-clip master bus & write blocking DMA frames
                for (i in 0 until chunkFrames) {
                    val sample = tanh((floatMix[i] * vol).toDouble()).toFloat()
                    pcmOut[i] = (sample * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }

                val written = track.write(pcmOut, 0, chunkFrames)
                if (written < 0) break
            }
        } catch (_: Throwable) {
            // Safe ignore in headless JVM / test environments without Android audio hardware
        } finally {
            try {
                track?.pause()
                track?.flush()
                track?.stop()
            } catch (_: Throwable) {
            }
            try {
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun mixVoicesInto(mix: FloatArray, count: Int) {
        synchronized(voiceLock) {
            for (v in voices) {
                if (!v.active) continue
                val buf = v.buffer
                val len = buf.size
                if (len <= 1) {
                    v.active = false
                    continue
                }
                var cursor = v.cursor
                val rate = v.pitchRate
                val gain = v.gain
                for (i in 0 until count) {
                    val idx0 = cursor.toInt()
                    if (idx0 >= len - 1) {
                        v.active = false
                        break
                    }
                    val frac = cursor - idx0
                    val s0 = buf[idx0].toFloat()
                    val s1 = buf[idx0 + 1].toFloat()
                    val interpolated = (s0 + (s1 - s0) * frac) / Short.MAX_VALUE
                    mix[i] += interpolated * gain
                    cursor += rate
                }
                v.cursor = cursor
            }
        }
    }
}
