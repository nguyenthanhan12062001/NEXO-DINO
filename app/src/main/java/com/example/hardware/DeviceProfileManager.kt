package com.example.hardware

import android.app.ActivityManager
import android.content.Context
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.Immutable
import java.util.Locale

enum class DeviceProfileTier(val label: String) {
    MOTOROLA_EDGE_2021("Profile A · SD 778G / 144Hz"),
    GALAXY_S25_ULTRA("Profile B · SD 8 Elite / 120Hz"),
    GENERIC_ADAPTIVE("Standard Adaptive Profile")
}

@Immutable
data class HardwareSignals(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val product: String,
    val hardware: String,
    val board: String,
    val socModel: String,
    val gpuRenderer: String,
    val maxSupportedRefreshRateHz: Float
)

@Immutable
data class DeviceOptimizationProfile(
    val tier: DeviceProfileTier,
    val maxDustParticles: Int,
    val maxSpeedLines: Int,
    val maxSparkles: Int,
    val obstaclePoolSize: Int,
    val enableGlowBackdrop: Boolean,
    val enableHighResShadows: Boolean,
    val reduceOverdraw: Boolean,
    val prioritizeLowInputLatency: Boolean,
    val preferredMaxFpsCap: Float
)

@Immutable
data class RuntimeOptimizationState(
    val profile: DeviceOptimizationProfile,
    val activeRefreshRateHz: Float,
    val maxRefreshRateHz: Float,
    val supportedRefreshRatesHz: List<Float>,
    val targetFrameRateHz: Float,
    val isPowerSaveMode: Boolean,
    val isThermalThrottled: Boolean,
    val isLowMemory: Boolean,
    val isForeground: Boolean,
    val averageFrameTimeMs: Float
) {
    val effectiveDustParticles: Int
        get() = when {
            !isForeground -> 0
            isPowerSaveMode || isThermalThrottled || isLowMemory -> (profile.maxDustParticles / 3).coerceAtLeast(4)
            averageFrameTimeMs > 20f -> (profile.maxDustParticles / 2).coerceAtLeast(6)
            else -> profile.maxDustParticles
        }

    val effectiveSpeedLines: Int
        get() = when {
            !isForeground || isPowerSaveMode || isThermalThrottled -> (profile.maxSpeedLines / 2).coerceAtLeast(2)
            else -> profile.maxSpeedLines
        }

    val effectiveGlowEnabled: Boolean
        get() = profile.enableGlowBackdrop && !isPowerSaveMode && !isThermalThrottled && !isLowMemory

    val effectiveHighResShadows: Boolean
        get() = profile.enableHighResShadows && !isPowerSaveMode && !isThermalThrottled
}

object DeviceProfileManager {

    private val ProfileA_MotorolaEdge2021 = DeviceOptimizationProfile(
        tier = DeviceProfileTier.MOTOROLA_EDGE_2021,
        maxDustParticles = 14,
        maxSpeedLines = 6,
        maxSparkles = 12,
        obstaclePoolSize = 12,
        enableGlowBackdrop = false,
        enableHighResShadows = false,
        reduceOverdraw = true,
        prioritizeLowInputLatency = false,
        preferredMaxFpsCap = 144f
    )

    private val ProfileB_GalaxyS25Ultra = DeviceOptimizationProfile(
        tier = DeviceProfileTier.GALAXY_S25_ULTRA,
        maxDustParticles = 28,
        maxSpeedLines = 12,
        maxSparkles = 24,
        obstaclePoolSize = 16,
        enableGlowBackdrop = true,
        enableHighResShadows = true,
        reduceOverdraw = false,
        prioritizeLowInputLatency = true,
        preferredMaxFpsCap = 120f
    )

    private val ProfileFallback = DeviceOptimizationProfile(
        tier = DeviceProfileTier.GENERIC_ADAPTIVE,
        maxDustParticles = 16,
        maxSpeedLines = 8,
        maxSparkles = 14,
        obstaclePoolSize = 12,
        enableGlowBackdrop = true,
        enableHighResShadows = false,
        reduceOverdraw = true,
        prioritizeLowInputLatency = true,
        preferredMaxFpsCap = 120f
    )

    fun detectProfile(signals: HardwareSignals): DeviceOptimizationProfile {
        val modelUpper = signals.model.uppercase(Locale.ROOT)
        val deviceLower = signals.device.lowercase(Locale.ROOT)
        val productLower = signals.product.lowercase(Locale.ROOT)
        val mfgLower = signals.manufacturer.lowercase(Locale.ROOT)
        val brandLower = signals.brand.lowercase(Locale.ROOT)
        val socUpper = signals.socModel.uppercase(Locale.ROOT)
        val boardLower = signals.board.lowercase(Locale.ROOT)
        val hwLower = signals.hardware.lowercase(Locale.ROOT)
        val gpuUpper = signals.gpuRenderer.uppercase(Locale.ROOT)

        val isMoto = mfgLower.contains("motorola") || brandLower.contains("motorola")
        val isEdge2021Model = modelUpper.contains("EDGE (2021)") ||
            modelUpper.contains("EDGE 2021") ||
            modelUpper.contains("XT2141") ||
            deviceLower.contains("berlinna") ||
            productLower.contains("berlinna")
        val isSd778G = socUpper.contains("SM7325") ||
            socUpper.contains("778G") ||
            boardLower.contains("lahaina") && isMoto ||
            hwLower.contains("qcom") && gpuUpper.contains("642L") ||
            gpuUpper.contains("ADRENO (TM) 642L")

        if ((isMoto && (isEdge2021Model || isSd778G)) ||
            (gpuUpper.contains("642L") && signals.maxSupportedRefreshRateHz >= 135f)
        ) {
            return ProfileA_MotorolaEdge2021
        }

        val isSamsung = mfgLower.contains("samsung") || brandLower.contains("samsung")
        val isS25UltraModel = modelUpper.contains("SM-S938") ||
            modelUpper.contains("GALAXY S25 ULTRA") ||
            deviceLower.startsWith("pa3q") ||
            productLower.startsWith("pa3q")
        val isSd8Elite = socUpper.contains("SM8750") ||
            socUpper.contains("8 ELITE") ||
            gpuUpper.contains("ADRENO (TM) 830") ||
            gpuUpper.contains("830")

        if ((isSamsung && (isS25UltraModel || isSd8Elite)) ||
            (gpuUpper.contains("830") && signals.maxSupportedRefreshRateHz >= 115f)
        ) {
            return ProfileB_GalaxyS25Ultra
        }

        return ProfileFallback
    }

    fun collectHardwareSignals(context: Context, maxRefreshRateHz: Float): HardwareSignals {
        val socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL
        } else {
            ""
        }
        val gpuRenderer = queryGpuRendererSafe()
        return HardwareSignals(
            manufacturer = Build.MANUFACTURER ?: "",
            brand = Build.BRAND ?: "",
            model = Build.MODEL ?: "",
            device = Build.DEVICE ?: "",
            product = Build.PRODUCT ?: "",
            hardware = Build.HARDWARE ?: "",
            board = Build.BOARD ?: "",
            socModel = socModel,
            gpuRenderer = gpuRenderer,
            maxSupportedRefreshRateHz = maxRefreshRateHz
        )
    }

    fun isDeviceThermalThrottled(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.currentThermalStatus >= PowerManager.THERMAL_STATUS_MODERATE
    }

    fun isPowerSaveEnabled(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isPowerSaveMode
    }

    fun isLowMemory(context: Context): Boolean {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return info.lowMemory || am.isLowRamDevice
    }

    private fun queryGpuRendererSafe(): String {
        return try {
            val dpy = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (dpy == EGL14.EGL_NO_DISPLAY) return ""
            val version = IntArray(2)
            if (!EGL14.eglInitialize(dpy, version, 0, version, 1)) return ""
            val configAttr = intArrayOf(
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfig = IntArray(1)
            if (!EGL14.eglChooseConfig(dpy, configAttr, 0, configs, 0, 1, numConfig, 0) || numConfig[0] == 0) {
                EGL14.eglTerminate(dpy)
                return ""
            }
            val ctxAttr = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
            val ctx = EGL14.eglCreateContext(dpy, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttr, 0)
            val surfAttr = intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE)
            val surf = EGL14.eglCreatePbufferSurface(dpy, configs[0], surfAttr, 0)
            EGL14.eglMakeCurrent(dpy, surf, surf, ctx)
            val renderer = GLES20.glGetString(GLES20.GL_RENDERER) ?: ""
            EGL14.eglMakeCurrent(dpy, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            EGL14.eglDestroySurface(dpy, surf)
            EGL14.eglDestroyContext(dpy, ctx)
            EGL14.eglTerminate(dpy)
            renderer
        } catch (_: Throwable) {
            ""
        }
    }
}
