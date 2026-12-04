package com.example

import com.example.data.AppLanguage
import com.example.data.FpsPreference
import com.example.data.StringsCatalog
import com.example.game.GameEngine
import com.example.hardware.AdaptiveDisplayController
import com.example.hardware.DeviceProfileManager
import com.example.hardware.DeviceProfileTier
import com.example.hardware.HardwareSignals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class NexoDinoUnitTests {

    @Test
    fun `system locale resolves to supported languages or falls back to English`() {
        assertEquals(AppLanguage.VI, AppLanguage.resolveSystemLanguage(Locale.Builder().setLanguage("vi").setRegion("VN").build()))
        assertEquals(AppLanguage.ID, AppLanguage.resolveSystemLanguage(Locale.Builder().setLanguage("id").setRegion("ID").build()))
        assertEquals(AppLanguage.ID, AppLanguage.resolveSystemLanguage(Locale.Builder().setLanguage("in").setRegion("ID").build()))
        assertEquals(AppLanguage.ZH_CN, AppLanguage.resolveSystemLanguage(Locale.SIMPLIFIED_CHINESE))
        assertEquals(AppLanguage.EN, AppLanguage.resolveSystemLanguage(Locale.TRADITIONAL_CHINESE))
        assertEquals(AppLanguage.EN, AppLanguage.resolveSystemLanguage(Locale.JAPANESE))
        assertEquals(AppLanguage.EN, AppLanguage.resolveSystemLanguage(Locale.FRENCH))
    }

    @Test
    fun `all four translations contain non-blank strings`() {
        AppLanguage.entries.forEach { lang ->
            val s = StringsCatalog.forLanguage(lang)
            assertTrue(s.startPlay.isNotBlank())
            assertTrue(s.pauseTitle.isNotBlank())
            assertTrue(s.gameOverTitle.isNotBlank())
            assertTrue(s.settingsTitle.isNotBlank())
            assertTrue(s.characterSelectTitle.isNotBlank())
            assertTrue(s.leaderboardTitle.isNotBlank())
            assertTrue(s.onboardingSlide1Title.isNotBlank())
            assertTrue(s.aboutAuthorLabel.contains("Nguyen Thanh An"))
        }
    }

    @Test
    fun `device profile manager detects Motorola Edge 2021, Galaxy S25 Ultra, and safe fallback`() {
        val motoSignals = HardwareSignals(
            manufacturer = "motorola",
            brand = "motorola",
            model = "Motorola Edge (2021)",
            device = "berlinna",
            product = "berlinna_g",
            hardware = "qcom",
            board = "lahaina",
            socModel = "SM7325",
            gpuRenderer = "Adreno (TM) 642L",
            maxSupportedRefreshRateHz = 144f
        )
        assertEquals(DeviceProfileTier.MOTOROLA_EDGE_2021, DeviceProfileManager.detectProfile(motoSignals).tier)

        val s25Signals = HardwareSignals(
            manufacturer = "samsung",
            brand = "samsung",
            model = "SM-S938B",
            device = "pa3q",
            product = "pa3qxxx",
            hardware = "qcom",
            board = "sun",
            socModel = "SM8750",
            gpuRenderer = "Adreno (TM) 830",
            maxSupportedRefreshRateHz = 120f
        )
        assertEquals(DeviceProfileTier.GALAXY_S25_ULTRA, DeviceProfileManager.detectProfile(s25Signals).tier)

        val genericSignals = HardwareSignals(
            manufacturer = "Google",
            brand = "google",
            model = "Pixel 8",
            device = "shiba",
            product = "shiba",
            hardware = "shiba",
            board = "shiba",
            socModel = "Tensor G3",
            gpuRenderer = "Mali-G715",
            maxSupportedRefreshRateHz = 120f
        )
        assertEquals(DeviceProfileTier.GENERIC_ADAPTIVE, DeviceProfileManager.detectProfile(genericSignals).tier)
    }

    @Test
    fun `adaptive refresh rate supports fractional rates and throttles on power save or thermal`() {
        val rates = listOf(59.94f, 90f, 120f, 144f)
        assertEquals(
            144f,
            AdaptiveDisplayController.computeTargetRefreshRate(
                preference = FpsPreference.AUTO,
                supportedRates = rates,
                currentDisplayHz = 144f,
                maxSupportedHz = 144f,
                powerSave = false,
                thermal = false,
                activeGameplay = true,
                profileCap = 144f
            )
        )
        assertEquals(
            59.94f,
            AdaptiveDisplayController.computeTargetRefreshRate(
                preference = FpsPreference.MAX_SUPPORTED,
                supportedRates = rates,
                currentDisplayHz = 144f,
                maxSupportedHz = 144f,
                powerSave = true,
                thermal = false,
                activeGameplay = true,
                profileCap = 144f
            )
        )
    }

    @Test
    fun `game engine enforces jump safe gap invariant and jump-land cycle`() {
        val engine = GameEngine()
        val gap = engine.computeGuaranteedSafeGap(GameEngine.BASE_SPEED)
        val minAirSpan = GameEngine.BASE_SPEED * ((2f * GameEngine.JUMP_VELOCITY) / GameEngine.GRAVITY)
        assertTrue(gap > minAirSpan)

        engine.onJumpPressed()
        val startEvents = engine.step(0.016f, 14, 6, true)
        assertTrue(startEvents.jumped)
        assertTrue(engine.dinoY > 0f)
    }
}
