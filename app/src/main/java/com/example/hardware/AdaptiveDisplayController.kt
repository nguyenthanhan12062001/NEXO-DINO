package com.example.hardware

import android.app.Activity
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.example.data.FpsPreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class AdaptiveDisplayController(private val context: Context) {

    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
    private var currentSurface: Surface? = null
    private var lastAppliedFrameRateHz: Float = -1f
    private var currentFpsPreference: FpsPreference = FpsPreference.AUTO
    private var isActiveGameplay: Boolean = false
    private var isForeground: Boolean = true
    private var rollingFrameTimeMs: Float = 16.6f

    private var profile: DeviceOptimizationProfile = DeviceProfileManager.detectProfile(
        DeviceProfileManager.collectHardwareSignals(context, maxRefreshRateHz = 60f)
    )

    private val _runtimeState = MutableStateFlow(
        RuntimeOptimizationState(
            profile = profile,
            activeRefreshRateHz = 60f,
            maxRefreshRateHz = 60f,
            supportedRefreshRatesHz = listOf(60f),
            targetFrameRateHz = 60f,
            isPowerSaveMode = false,
            isThermalThrottled = false,
            isLowMemory = false,
            isForeground = true,
            averageFrameTimeMs = 16.6f
        )
    )
    val runtimeState: StateFlow<RuntimeOptimizationState> = _runtimeState.asStateFlow()

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refreshDisplayMetrics()
        override fun onDisplayRemoved(displayId: Int) = refreshDisplayMetrics()
        override fun onDisplayChanged(displayId: Int) = refreshDisplayMetrics()
    }

    fun initialize(activity: Activity? = null) {
        val display = resolveDisplay(activity)
        val rates = extractSupportedRefreshRates(display)
        val maxHz = rates.maxOrNull() ?: 60f
        profile = DeviceProfileManager.detectProfile(
            DeviceProfileManager.collectHardwareSignals(context, maxRefreshRateHz = maxHz)
        )
        displayManager?.registerDisplayListener(displayListener, Handler(Looper.getMainLooper()))
        refreshDisplayMetrics(activity)
    }

    fun release() {
        displayManager?.unregisterDisplayListener(displayListener)
        currentSurface = null
        lastAppliedFrameRateHz = -1f
    }

    fun attachSurfaceView(surfaceView: SurfaceView) {
        surfaceView.holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                currentSurface = holder.surface
                lastAppliedFrameRateHz = -1f
                applyFrameRateIfChanged()
            }

            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                currentSurface = holder.surface
                applyFrameRateIfChanged()
            }

            override fun surfaceDestroyed(holder: SurfaceHolder) {
                if (currentSurface === holder.surface) {
                    currentSurface = null
                    lastAppliedFrameRateHz = -1f
                }
            }
        })
    }

    fun onForegroundChanged(foreground: Boolean) {
        isForeground = foreground
        if (!foreground) {
            lastAppliedFrameRateHz = -1f
        }
        recomputeState()
    }

    fun setActiveGameplay(active: Boolean) {
        if (isActiveGameplay != active) {
            isActiveGameplay = active
            recomputeState()
        }
    }

    fun setFpsPreference(preference: FpsPreference) {
        if (currentFpsPreference != preference) {
            currentFpsPreference = preference
            recomputeState()
        }
    }

    fun reportFrameDurationMs(frameMs: Float) {
        val clamped = frameMs.coerceIn(2f, 100f)
        rollingFrameTimeMs = rollingFrameTimeMs * 0.9f + clamped * 0.1f
    }

    fun refreshDisplayMetrics(activity: Activity? = null) {
        val display = resolveDisplay(activity)
        val supportedRates = extractSupportedRefreshRates(display)
        val currentHz = display?.mode?.refreshRate ?: display?.refreshRate ?: 60f
        val maxHz = supportedRates.maxOrNull()?.coerceAtLeast(currentHz) ?: currentHz
        recomputeState(
            currentRefreshHz = currentHz,
            maxRefreshHz = maxHz,
            supportedRates = supportedRates
        )
    }

    private fun recomputeState(
        currentRefreshHz: Float = _runtimeState.value.activeRefreshRateHz,
        maxRefreshHz: Float = _runtimeState.value.maxRefreshRateHz,
        supportedRates: List<Float> = _runtimeState.value.supportedRefreshRatesHz
    ) {
        val powerSave = DeviceProfileManager.isPowerSaveEnabled(context)
        val thermal = DeviceProfileManager.isDeviceThermalThrottled(context)
        val lowMem = DeviceProfileManager.isLowMemory(context)

        val desiredHz = computeTargetRefreshRate(
            preference = currentFpsPreference,
            supportedRates = supportedRates,
            currentDisplayHz = currentRefreshHz,
            maxSupportedHz = maxRefreshHz,
            powerSave = powerSave,
            thermal = thermal,
            activeGameplay = isActiveGameplay,
            profileCap = profile.preferredMaxFpsCap
        )

        _runtimeState.value = RuntimeOptimizationState(
            profile = profile,
            activeRefreshRateHz = currentRefreshHz,
            maxRefreshRateHz = maxRefreshHz,
            supportedRefreshRatesHz = supportedRates,
            targetFrameRateHz = desiredHz,
            isPowerSaveMode = powerSave,
            isThermalThrottled = thermal,
            isLowMemory = lowMem,
            isForeground = isForeground,
            averageFrameTimeMs = rollingFrameTimeMs
        )
        applyFrameRateIfChanged()
    }

    private fun applyFrameRateIfChanged() {
        if (!isForeground) return
        val targetHz = _runtimeState.value.targetFrameRateHz
        val surface = currentSurface
        if (surface != null && surface.isValid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (abs(lastAppliedFrameRateHz - targetHz) > 0.25f) {
                try {
                    surface.setFrameRate(
                        targetHz,
                        Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE,
                        Surface.CHANGE_FRAME_RATE_ONLY_IF_SEAMLESS
                    )
                    lastAppliedFrameRateHz = targetHz
                } catch (_: Throwable) {
                    // Safe fallback on OEMs that reject seamless changes
                }
            }
        }
    }

    fun applyWindowPreferredModeIfNeeded(activity: Activity) {
        if (!isForeground) return
        val display = resolveDisplay(activity) ?: return
        val targetHz = _runtimeState.value.targetFrameRateHz
        val modes = display.supportedModes
        val bestMode = modes.minByOrNull { abs(it.refreshRate - targetHz) } ?: return
        val params = activity.window.attributes
        if (params.preferredDisplayModeId != bestMode.modeId) {
            params.preferredDisplayModeId = bestMode.modeId
            activity.window.attributes = params
        }
    }

    private fun resolveDisplay(activity: Activity?): Display? {
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display?.let { return it }
        }
        return displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
    }

    companion object {
        fun extractSupportedRefreshRates(display: Display?): List<Float> {
            if (display == null) return listOf(60f)
            val distinct = display.supportedModes
                .map { it.refreshRate }
                .filter { it >= 24f }
                .distinctBy { (it * 100f).toInt() }
                .sorted()
            return if (distinct.isEmpty()) listOf(display.refreshRate.coerceAtLeast(60f)) else distinct
        }

        fun computeTargetRefreshRate(
            preference: FpsPreference,
            supportedRates: List<Float>,
            currentDisplayHz: Float,
            maxSupportedHz: Float,
            powerSave: Boolean,
            thermal: Boolean,
            activeGameplay: Boolean,
            profileCap: Float
        ): Float {
            if (powerSave || thermal) {
                return pickClosestSupported(supportedRates, 60f).coerceAtMost(60f)
            }
            val desiredRaw = when (preference) {
                FpsPreference.AUTO -> {
                    if (activeGameplay) minOf(maxSupportedHz, profileCap) else minOf(currentDisplayHz, 90f)
                }
                FpsPreference.FPS_60 -> 60f
                FpsPreference.FPS_90 -> minOf(90f, maxSupportedHz)
                FpsPreference.FPS_120 -> minOf(120f, maxSupportedHz)
                FpsPreference.MAX_SUPPORTED -> minOf(maxSupportedHz, profileCap)
            }
            return pickClosestSupported(supportedRates, desiredRaw)
        }

        fun pickClosestSupported(supportedRates: List<Float>, targetHz: Float): Float {
            if (supportedRates.isEmpty()) return targetHz
            return supportedRates.minByOrNull { abs(it - targetHz) } ?: targetHz
        }
    }
}
