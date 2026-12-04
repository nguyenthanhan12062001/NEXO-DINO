package com.example.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Pure Kotlin 44.1 kHz anti-aliased DSP synthesizer and polyphonic chiptune/arcade BGM sequencer.
 * Zero Android dependencies so all waveforms, envelopes, and mix outputs can be unit-tested on JVM.
 */
object AudioSynthesizer {

    const val SAMPLE_RATE = 44100
    private const val TWO_PI = 2.0 * PI

    /**
     * PolyBLEP anti-aliasing correction for crisp retro pulse waves without harsh digital aliasing.
     */
    private fun polyBlep(t: Double, dt: Double): Double {
        return when {
            t < dt -> {
                val x = t / dt
                x + x - x * x - 1.0
            }
            t > 1.0 - dt -> {
                val x = (t - 1.0) / dt
                x * x + x + x + 1.0
            }
            else -> 0.0
        }
    }

    private fun pulseOsc(phase01: Double, dt: Double, duty: Double = 0.5): Float {
        val raw = if (phase01 < duty) 1.0 else -1.0
        val corrected = raw + polyBlep(phase01, dt) - polyBlep((phase01 + 1.0 - duty) % 1.0, dt)
        return corrected.toFloat()
    }

    private fun triangleOsc(phase01: Double): Float {
        return (4.0 * abs(phase01 - 0.5) - 1.0).toFloat()
    }

    /**
     * Smooth 3ms fade-in/out edge guard to eliminate buffer-boundary clicks/pops.
     */
    private fun applyClickGuard(buf: FloatArray, fadeSamples: Int = (SAMPLE_RATE * 0.003f).toInt()) {
        val n = minOf(fadeSamples, buf.size / 2)
        for (i in 0 until n) {
            val w = i.toFloat() / n.coerceAtLeast(1)
            buf[i] *= w
            buf[buf.size - 1 - i] *= w
        }
    }

    private fun toShortPcm(buf: FloatArray): ShortArray {
        applyClickGuard(buf)
        return ShortArray(buf.size) { i ->
            val limited = tanh(buf[i].toDouble()).toFloat()
            (limited * Short.MAX_VALUE * 0.92f).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    /**
     * Pre-renders all tactile, anti-aliased, filtered SFX buffers at 44.1 kHz.
     */
    fun buildSfxBank(): Map<SoundEvent, ShortArray> = mapOf(
        SoundEvent.JUMP to synthJump(),
        SoundEvent.DUCK to synthDuck(),
        SoundEvent.LAND to synthLand(),
        SoundEvent.HIT to synthHit(),
        SoundEvent.MILESTONE to synthMilestone(),
        SoundEvent.NEW_RECORD to synthNewRecord(),
        SoundEvent.UI_TAP to synthUiTap(),
        SoundEvent.SKIN_SELECT to synthSkinSelect(),
        SoundEvent.GAME_OVER to synthGameOver()
    )

    private fun synthJump(): ShortArray {
        val count = (SAMPLE_RATE * 0.135f).toInt()
        val buf = FloatArray(count)
        var phase = 0.0
        var subPhase = 0.0
        var lpf = 0f
        var noiseSeed = 4111
        var noiseLpf = 0f

        for (i in 0 until count) {
            val t = i.toFloat() / count
            // Exponential Chrome-style upward pitch scoop (255 -> 665 Hz)
            val curve = 1f - exp(-5.2f * t)
            val freq = 255f + 410f * curve
            val dt = freq.toDouble() / SAMPLE_RATE
            phase = (phase + dt) % 1.0
            subPhase = (subPhase + dt) % 1.0

            val pulse = pulseOsc(phase, dt, duty = 0.25)
            val subSine = sin(subPhase * TWO_PI).toFloat()
            val rawTone = pulse * 0.58f + subSine * 0.42f

            // Dynamic low-pass sweep opens on attack then warms smoothly
            val cutoffAlpha = (0.34f - 0.16f * t).coerceIn(0.08f, 0.45f)
            lpf += (rawTone - lpf) * cutoffAlpha

            // Subtle 24ms air-pop at takeoff
            noiseSeed = (noiseSeed * 1103515245 + 12345) and 0x7fffffff
            val n = ((noiseSeed and 0xff) / 127.5f) - 1f
            noiseLpf += (n - noiseLpf) * 0.22f
            val airEnv = exp(-48f * t) * 0.12f

            val attack = minOf(1f, t / 0.04f)
            val decay = exp(-4.8f * t)
            buf[i] = (lpf * attack * decay * 0.54f) + (noiseLpf * airEnv)
        }
        return toShortPcm(buf)
    }

    private fun synthDuck(): ShortArray {
        val count = (SAMPLE_RATE * 0.085f).toInt()
        val buf = FloatArray(count)
        var phase = 0.0
        var seed = 7331
        var bpLow = 0f
        var bpMid = 0f

        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = 290f * exp(-1.15f * t) + 75f
            val dt = freq.toDouble() / SAMPLE_RATE
            phase = (phase + dt) % 1.0

            val body = triangleOsc(phase) * 0.55f + sin(phase * TWO_PI).toFloat() * 0.45f
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val white = ((seed and 0xff) / 127.5f) - 1f
            // Soft aerodynamic whoosh (band-limited noise)
            bpLow += (white - bpLow) * 0.06f
            bpMid += (white - bpMid) * 0.24f
            val swoosh = (bpMid - bpLow) * 0.28f

            val env = minOf(1f, t / 0.08f) * exp(-5.6f * t)
            buf[i] = (body * 0.40f + swoosh) * env
        }
        return toShortPcm(buf)
    }

    private fun synthLand(): ShortArray {
        val count = (SAMPLE_RATE * 0.072f).toInt()
        val buf = FloatArray(count)
        var phase = 0.0
        var seed = 9187
        var sandLpf = 0f

        for (i in 0 until count) {
            val t = i.toFloat() / count
            // Earthy sub-bass thump (118 -> 52 Hz)
            val freq = 52f + 66f * exp(-9.5f * t)
            phase = (phase + freq.toDouble() / SAMPLE_RATE) % 1.0
            val thump = sin(phase * TWO_PI).toFloat() * exp(-8.5f * t)

            // Filtered dry sand brush
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val white = ((seed and 0xff) / 127.5f) - 1f
            val cutoff = (0.14f - 0.09f * t).coerceIn(0.03f, 0.20f)
            sandLpf += (white - sandLpf) * cutoff
            val sandEnv = exp(-14f * t)

            val attack = minOf(1f, t / 0.04f)
            buf[i] = attack * (thump * 0.46f + sandLpf * sandEnv * 0.28f)
        }
        return toShortPcm(buf)
    }

    private fun synthHit(): ShortArray {
        val count = (SAMPLE_RATE * 0.24f).toInt()
        val buf = FloatArray(count)
        var subPhase = 0.0
        var gritPhase = 0.0
        var seed = 5519
        var lpf = 0f

        for (i in 0 until count) {
            val t = i.toFloat() / count
            val subFreq = 46f + 135f * exp(-10f * t)
            subPhase = (subPhase + subFreq.toDouble() / SAMPLE_RATE) % 1.0
            val sub = sin(subPhase * TWO_PI).toFloat() * exp(-4.8f * t)

            val gritFreq = 195f * exp(-3.5f * t) + 55f
            val dt = gritFreq.toDouble() / SAMPLE_RATE
            gritPhase = (gritPhase + dt) % 1.0
            val grit = pulseOsc(gritPhase, dt, duty = 0.35)

            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val white = ((seed and 0xff) / 127.5f) - 1f
            val rawCrunch = grit * 0.45f + white * 0.55f
            val cutoff = (0.36f - 0.28f * t).coerceIn(0.04f, 0.4f)
            lpf += (rawCrunch - lpf) * cutoff

            val attack = minOf(1f, t / 0.02f)
            val crunchEnv = exp(-7.2f * t)
            buf[i] = attack * (sub * 0.62f + lpf * crunchEnv * 0.48f)
        }
        return toShortPcm(buf)
    }

    private fun synthMilestone(): ShortArray {
        // Iconic crisp two-note chime with warm octave shimmer & lingering bell decay
        val notes = floatArrayOf(659.25f, 987.77f) // E5 -> B5
        val startsSec = floatArrayOf(0.0f, 0.085f)
        val totalSamples = (SAMPLE_RATE * 0.38f).toInt()
        val buf = FloatArray(totalSamples)

        for (n in notes.indices) {
            val startIdx = (startsSec[n] * SAMPLE_RATE).toInt()
            var p1 = 0.0
            var p2 = 0.0
            var lpf = 0f
            for (i in startIdx until totalSamples) {
                val localT = (i - startIdx).toFloat() / (SAMPLE_RATE * 0.26f)
                val dt = notes[n].toDouble() / SAMPLE_RATE
                p1 = (p1 + dt) % 1.0
                p2 = (p2 + dt * 2.0) % 1.0
                val tone = pulseOsc(p1, dt, 0.25) * 0.52f +
                    triangleOsc(p1) * 0.34f +
                    sin(p2 * TWO_PI).toFloat() * 0.14f
                lpf += (tone - lpf) * 0.26f
                val env = minOf(1f, localT / 0.025f) * exp(-4.8f * localT)
                buf[i] += lpf * env * 0.44f
            }
        }
        return toShortPcm(buf)
    }

    private fun synthNewRecord(): ShortArray {
        // Uplifting 4-note arcade fanfare (C5 - E5 - G5 - C6) with warm triad pad
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f)
        val startsSec = floatArrayOf(0.0f, 0.085f, 0.17f, 0.26f)
        val totalSamples = (SAMPLE_RATE * 0.68f).toInt()
        val buf = FloatArray(totalSamples)

        for (n in notes.indices) {
            val startIdx = (startsSec[n] * SAMPLE_RATE).toInt()
            val decayRate = if (n == notes.lastIndex) 3.4f else 5.8f
            var p = 0.0
            var pSub = 0.0
            var lpf = 0f
            for (i in startIdx until totalSamples) {
                val localT = (i - startIdx).toFloat() / (SAMPLE_RATE * 0.35f)
                val dt = notes[n].toDouble() / SAMPLE_RATE
                p = (p + dt) % 1.0
                pSub = (pSub + dt * 0.5) % 1.0
                val voice = pulseOsc(p, dt, 0.25) * 0.48f +
                    triangleOsc(p) * 0.32f +
                    sin(pSub * TWO_PI).toFloat() * 0.20f
                lpf += (voice - lpf) * 0.28f
                val env = minOf(1f, localT / 0.025f) * exp(-decayRate * localT)
                buf[i] += lpf * env * 0.38f
            }
        }
        return toShortPcm(buf)
    }

    private fun synthUiTap(): ShortArray {
        // Subtle tactile marimba/wood-blip micro-click (38ms)
        val count = (SAMPLE_RATE * 0.038f).toInt()
        val buf = FloatArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = 640f + 220f * exp(-12f * t)
            phase = (phase + freq.toDouble() / SAMPLE_RATE) % 1.0
            val tone = sin(phase * TWO_PI).toFloat() * 0.78f +
                sin(phase * 2.0 * TWO_PI).toFloat() * 0.22f
            val env = minOf(1f, t / 0.06f) * exp(-6.8f * t)
            buf[i] = tone * env * 0.32f
        }
        return toShortPcm(buf)
    }

    private fun synthSkinSelect(): ShortArray {
        val notes = floatArrayOf(440f, 659.25f)
        val startsSec = floatArrayOf(0.0f, 0.065f)
        val totalSamples = (SAMPLE_RATE * 0.22f).toInt()
        val buf = FloatArray(totalSamples)
        for (n in notes.indices) {
            val startIdx = (startsSec[n] * SAMPLE_RATE).toInt()
            var p = 0.0
            for (i in startIdx until totalSamples) {
                val localT = (i - startIdx).toFloat() / (SAMPLE_RATE * 0.14f)
                val dt = notes[n].toDouble() / SAMPLE_RATE
                p = (p + dt) % 1.0
                val wave = triangleOsc(p) * 0.65f + sin(p * TWO_PI).toFloat() * 0.35f
                val env = minOf(1f, localT / 0.03f) * exp(-4.8f * localT)
                buf[i] += wave * env * 0.38f
            }
        }
        return toShortPcm(buf)
    }

    private fun synthGameOver(): ShortArray {
        // Warm expressive descending cadence (G4 -> Eb4 -> C4 with subtle pitch sag)
        val notes = floatArrayOf(392.00f, 311.13f, 261.63f)
        val startsSec = floatArrayOf(0.0f, 0.13f, 0.26f)
        val totalSamples = (SAMPLE_RATE * 0.56f).toInt()
        val buf = FloatArray(totalSamples)

        for (n in notes.indices) {
            val startIdx = (startsSec[n] * SAMPLE_RATE).toInt()
            val isLast = n == notes.lastIndex
            var p = 0.0
            var lpf = 0f
            for (i in startIdx until totalSamples) {
                val localT = (i - startIdx).toFloat() / (SAMPLE_RATE * 0.26f)
                val sag = if (isLast) (1f - 0.045f * localT.coerceIn(0f, 1.2f)) else 1f
                val dt = (notes[n] * sag).toDouble() / SAMPLE_RATE
                p = (p + dt) % 1.0
                val tone = pulseOsc(p, dt, 0.35) * 0.45f + triangleOsc(p) * 0.55f
                lpf += (tone - lpf) * 0.20f
                val decay = if (isLast) 3.4f else 5.2f
                val env = minOf(1f, localT / 0.04f) * exp(-decay * localT)
                buf[i] += lpf * env * 0.40f
            }
        }
        return toShortPcm(buf)
    }

    /**
     * Continuous, gapless 32-step polyphonic chiptune/arcade BGM generator.
     * Synthesizes warm triangle bass, low-passed pulse melody, soft harmonic chord plucks,
     * and subtle percussion in real-time with overlapping release tails and smooth mood control.
     */
    class BgmSequencer {
        // 32 sixteenth-note steps (2 bars at 4/4) in C Minor / Dorian desert-runner groove
        private val bassFreqs = floatArrayOf(
            130.81f, 0f, 130.81f, 0f, 155.56f, 0f, 174.61f, 0f,
            196.00f, 0f, 196.00f, 0f, 174.61f, 0f, 155.56f, 0f,
            116.54f, 0f, 116.54f, 0f, 130.81f, 0f, 146.83f, 0f,
            98.00f, 0f, 116.54f, 0f, 130.81f, 0f, 146.83f, 0f
        )

        private val melodyFreqs = floatArrayOf(
            523.25f, 0f, 622.25f, 587.33f, 523.25f, 0f, 392.00f, 0f,
            466.16f, 0f, 523.25f, 0f, 587.33f, 622.25f, 587.33f, 0f,
            466.16f, 0f, 523.25f, 466.16f, 392.00f, 0f, 349.23f, 0f,
            392.00f, 0f, 466.16f, 0f, 523.25f, 0f, 392.00f, 0f
        )

        private val arpFreqs = floatArrayOf(
            261.63f, 311.13f, 392.00f, 311.13f, 261.63f, 311.13f, 392.00f, 466.16f,
            233.08f, 293.66f, 349.23f, 293.66f, 233.08f, 293.66f, 349.23f, 392.00f,
            196.00f, 233.08f, 293.66f, 233.08f, 196.00f, 233.08f, 293.66f, 349.23f,
            233.08f, 261.63f, 311.13f, 261.63f, 196.00f, 233.08f, 293.66f, 349.23f
        )

        private var stepIndex = 0
        private var samplesUntilNextStep = 0

        // Voice states (each carries overlapping release tail across steps for zero-gap legato flow)
        private var bassFreq = 130.81f
        private var bassPhase = 0.0
        private var bassEnv = 0f

        private var leadFreq = 523.25f
        private var leadPhase = 0.0
        private var leadEnv = 0f
        private var leadLpf = 0f
        private var vibratoPhase = 0.0

        private var arpFreq = 261.63f
        private var arpPhase = 0.0
        private var arpEnv = 0f

        private var kickPhase = 0.0
        private var kickEnv = 0f
        private var hatEnv = 0f
        private var hatSeed = 2027
        private var hatHpfPrev = 0f
        private var hatPrevIn = 0f

        private var smoothedEnergy = 0f // 0f = calm menu/paused, 1f = active gameplay

        fun reset() {
            stepIndex = 0
            samplesUntilNextStep = 0
            bassEnv = 0f
            leadEnv = 0f
            arpEnv = 0f
            kickEnv = 0f
            hatEnv = 0f
        }

        /**
         * Renders [count] continuous BGM samples into [outBuffer], mixing additively.
         * Smoothly ducks energy and brightness when in menus or paused.
         */
        fun renderMix(
            outBuffer: FloatArray,
            count: Int,
            gain: Float,
            activeGameplay: Boolean,
            paused: Boolean
        ) {
            if (gain <= 0.001f) return
            val targetEnergy = when {
                paused -> 0.25f
                activeGameplay -> 1.0f
                else -> 0.55f
            }
            val tempoBpm = if (activeGameplay && !paused) 136f else 122f
            val samplesPerStep = ((SAMPLE_RATE * 60f) / (tempoBpm * 4f)).toInt().coerceAtLeast(1024)

            for (i in 0 until count) {
                smoothedEnergy += (targetEnergy - smoothedEnergy) * 0.00025f

                if (samplesUntilNextStep <= 0) {
                    triggerStep(stepIndex, activeGameplay && !paused)
                    stepIndex = (stepIndex + 1) % 32
                    samplesUntilNextStep = samplesPerStep
                }
                samplesUntilNextStep--

                // 1. Warm Bass (triangle + sub sine)
                var bassSample = 0f
                if (bassEnv > 0.0005f) {
                    val bDt = bassFreq.toDouble() / SAMPLE_RATE
                    bassPhase = (bassPhase + bDt) % 1.0
                    bassSample = (triangleOsc(bassPhase) * 0.65f + sin(bassPhase * TWO_PI).toFloat() * 0.35f) * bassEnv
                    bassEnv *= 0.99972f
                }

                // 2. Soft Low-Passed Pulse Lead with subtle vibrato
                var leadSample = 0f
                if (leadEnv > 0.0005f) {
                    vibratoPhase = (vibratoPhase + 5.2 / SAMPLE_RATE) % 1.0
                    val vib = 1.0 + 0.004 * sin(vibratoPhase * TWO_PI)
                    val lDt = (leadFreq * vib) / SAMPLE_RATE
                    leadPhase = (leadPhase + lDt) % 1.0
                    val rawLead = pulseOsc(leadPhase, lDt, 0.28) * 0.72f + triangleOsc(leadPhase) * 0.28f
                    val leadCutoff = 0.09f + 0.14f * smoothedEnergy
                    leadLpf += (rawLead - leadLpf) * leadCutoff
                    leadSample = leadLpf * leadEnv
                    leadEnv *= 0.99968f
                }

                // 3. Gentle Background Chord Pluck
                var arpSample = 0f
                if (arpEnv > 0.0005f) {
                    val aDt = arpFreq.toDouble() / SAMPLE_RATE
                    arpPhase = (arpPhase + aDt) % 1.0
                    arpSample = sin(arpPhase * TWO_PI).toFloat() * arpEnv
                    arpEnv *= 0.99955f
                }

                // 4. Soft Kick & Brushed Hi-Hat Groove
                var percSample = 0f
                if (kickEnv > 0.0005f) {
                    val kFreq = 46f + 78f * kickEnv * kickEnv
                    kickPhase = (kickPhase + kFreq.toDouble() / SAMPLE_RATE) % 1.0
                    percSample += sin(kickPhase * TWO_PI).toFloat() * kickEnv * 0.26f
                    kickEnv *= 0.9992f
                }
                if (hatEnv > 0.0005f) {
                    hatSeed = (hatSeed * 1103515245 + 12345) and 0x7fffffff
                    val white = ((hatSeed and 0xff) / 127.5f) - 1f
                    val hpf = white - hatPrevIn + 0.88f * hatHpfPrev
                    hatPrevIn = white
                    hatHpfPrev = hpf
                    percSample += (hpf * 0.07f) * hatEnv
                    hatEnv *= 0.9980f
                }

                val duckGain = if (paused) 0.42f else if (activeGameplay) 1.0f else 0.78f
                val mix = (bassSample * 0.24f + leadSample * 0.16f * smoothedEnergy + arpSample * 0.10f + percSample * smoothedEnergy) *
                    gain * duckGain
                outBuffer[i] += mix
            }
        }

        private fun triggerStep(step: Int, drumsActive: Boolean) {
            val b = bassFreqs[step]
            if (b > 0f) {
                bassFreq = b
                bassEnv = 1.0f
            }
            val m = melodyFreqs[step]
            if (m > 0f) {
                leadFreq = m
                leadEnv = 1.0f
            }
            val a = arpFreqs[step]
            if (a > 0f) {
                arpFreq = a
                arpEnv = 0.85f
            }
            if (drumsActive) {
                if (step % 8 == 0) {
                    kickPhase = 0.0
                    kickEnv = 1.0f
                }
                if (step % 4 == 2) {
                    hatEnv = 0.85f
                }
            }
        }
    }
}
