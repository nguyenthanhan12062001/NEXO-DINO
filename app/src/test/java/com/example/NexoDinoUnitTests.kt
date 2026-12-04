package com.example

import com.example.audio.AudioSynthesizer
import com.example.audio.SoundEvent
import com.example.data.AppLanguage
import com.example.data.AppearanceTheme
import com.example.data.BackgroundTheme
import com.example.data.CustomThemeColors
import com.example.data.FpsPreference
import com.example.data.GameSettings
import com.example.data.StringsCatalog
import com.example.game.DinoPose
import com.example.game.GameEngine
import com.example.game.ObstacleKind
import com.example.game.PixelSprites
import com.example.hardware.AdaptiveDisplayController
import com.example.hardware.DeviceProfileManager
import com.example.hardware.DeviceProfileTier
import com.example.hardware.HardwareSignals
import com.example.ui.theme.NexoThemePalettes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.math.abs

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
    fun `all four translations contain non-blank strings including appearance options`() {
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
            AppearanceTheme.entries.forEach { theme ->
                assertTrue(theme.localizedName(s).isNotBlank())
            }
            assertTrue(s.customColorsButton.isNotBlank())
            assertTrue(s.customThemeTitle.isNotBlank())
        }
    }

    @Test
    fun `default appearance is Monochrome Classic and all 6 themes produce distinct palettes`() {
        val defaults = GameSettings()
        assertEquals(AppearanceTheme.CLASSIC, defaults.appearanceTheme)

        val classic = NexoThemePalettes.forAppearance(AppearanceTheme.CLASSIC)
        assertTrue(classic.isMonochrome)
        assertTrue(abs(classic.bg.red - classic.bg.blue) < 0.02f)
        assertTrue(abs(classic.primary.red - classic.primary.blue) < 0.02f)

        val backgrounds = AppearanceTheme.entries.map { theme ->
            NexoThemePalettes.forAppearance(
                theme,
                CustomThemeColors(primaryHex = 0xFFAA55FF, backgroundHex = 0xFF102030)
            ).bg
        }.toSet()
        assertEquals(AppearanceTheme.entries.size, backgrounds.size)
    }

    @Test
    fun `all chrome dino T-Rex sprite grids have uniform dimensions and spans`() {
        assertEquals(10, PixelSprites.allPoseSprites.size)
        PixelSprites.allPoseSprites.forEach { sprite ->
            assertEquals(sprite.height, sprite.rawRows.size)
            assertTrue(sprite.spans.isNotEmpty())
            sprite.rawRows.forEach { row ->
                assertEquals(sprite.width, row.length)
            }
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
    fun `game engine enforces jump safe gap invariant across speeds and jump-fall-land poses`() {
        val engine = GameEngine()
        listOf(GameEngine.BASE_SPEED, 720f, GameEngine.MAX_SPEED).forEach { spd ->
            val gap = engine.computeGuaranteedSafeGap(spd)
            val minAirSpan = spd * ((2f * GameEngine.JUMP_VELOCITY) / GameEngine.GRAVITY)
            assertTrue("Safe gap at speed $spd must exceed air span", gap > minAirSpan)
        }

        // Jump -> Jump pose -> Fall pose -> Land pose
        engine.onJumpPressed()
        val startEvents = engine.step(0.016f, 14, 6, true)
        assertTrue(startEvents.jumped)
        assertTrue(engine.dinoY > 0f)
        assertEquals(DinoPose.JUMP, engine.currentDinoPose)

        var sawFall = false
        var sawLand = false
        repeat(60) {
            val ev = engine.step(0.016f, 14, 6, true)
            if (engine.currentDinoPose == DinoPose.FALL) sawFall = true
            if (ev.landed && engine.currentDinoPose == DinoPose.LAND) sawLand = true
        }
        assertTrue(sawFall)
        assertTrue(sawLand)
    }

    @Test
    fun `variable jump height and fast fall behave cleanly and ducking switches pose`() {
        val shortTapEngine = GameEngine()
        shortTapEngine.onJumpPressed()
        shortTapEngine.step(0.016f, 8, 4, false)
        shortTapEngine.onJumpReleased()
        var shortPeak = 0f
        repeat(50) {
            shortTapEngine.step(0.016f, 8, 4, false)
            if (shortTapEngine.dinoY > shortPeak) shortPeak = shortTapEngine.dinoY
        }

        val fullHoldEngine = GameEngine()
        fullHoldEngine.onJumpPressed()
        var fullPeak = 0f
        repeat(50) {
            fullHoldEngine.step(0.016f, 8, 4, false)
            if (fullHoldEngine.dinoY > fullPeak) fullPeak = fullHoldEngine.dinoY
        }

        assertTrue("Full hold peak ($fullPeak) should exceed short tap peak ($shortPeak)", fullPeak > shortPeak + 20f)

        // Ducking pose on ground
        fullHoldEngine.onJumpReleased()
        repeat(30) { fullHoldEngine.step(0.016f, 8, 4, false) }
        fullHoldEngine.onDuckStateChanged(true)
        fullHoldEngine.step(0.016f, 8, 4, false)
        assertTrue(fullHoldEngine.currentDinoPose == DinoPose.DUCK_1 || fullHoldEngine.currentDinoPose == DinoPose.DUCK_2)
    }

    @Test
    fun `dino starts near center at slow speed and glides smoothly to left anchor as speed increases`() {
        val engine = GameEngine()
        assertEquals(GameEngine.DINO_START_CENTER_X, engine.dinoX, 0.01f)
        assertEquals(GameEngine.START_SPEED, engine.speed, 0.01f)

        var prevX = engine.dinoX
        var sawMidTransition = false
        // Disable active obstacle damage by jumping periodically or clearing active slots so we observe pure acceleration
        repeat(800) {
            for (o in engine.obstacles) o.active = false
            engine.step(0.03f, 8, 4, false)
            assertTrue(
                "dinoX (${engine.dinoX}) must stay smoothly between DINO_LEFT_SETTLE_X and DINO_START_CENTER_X",
                engine.dinoX in (GameEngine.DINO_LEFT_SETTLE_X - 0.01f)..(GameEngine.DINO_START_CENTER_X + 0.01f)
            )
            assertTrue(
                "dinoX should glide monotonically leftward (prev=$prevX, cur=${engine.dinoX})",
                engine.dinoX <= prevX + 0.05f
            )
            if (engine.dinoX < GameEngine.DINO_START_CENTER_X - 20f &&
                engine.dinoX > GameEngine.DINO_LEFT_SETTLE_X + 20f
            ) {
                sawMidTransition = true
            }
            prevX = engine.dinoX
        }
        assertTrue("Expected smooth intermediate leftward transition", sawMidTransition)
        assertTrue("High-speed dino should settle at left anchor", engine.dinoX <= GameEngine.DINO_LEFT_SETTLE_X + 2f)
        assertTrue("Speed should exceed LEFT_SETTLE_SPEED", engine.speed >= GameEngine.LEFT_SETTLE_SPEED)
    }

    @Test
    fun `mid-air duck fast fall lands significantly sooner than normal descent`() {
        val normalEngine = GameEngine()
        val fastFallEngine = GameEngine()

        normalEngine.onJumpPressed()
        fastFallEngine.onJumpPressed()

        var normalStepsToLand = 0
        var fastFallStepsToLand = 0

        for (stepIdx in 1..80) {
            val evNormal = normalEngine.step(0.016f, 8, 4, false)
            if (evNormal.landed && normalStepsToLand == 0) normalStepsToLand = stepIdx

            if (stepIdx == 10) fastFallEngine.onDuckStateChanged(true)
            val evFast = fastFallEngine.step(0.016f, 8, 4, false)
            if (evFast.landed && fastFallStepsToLand == 0) fastFallStepsToLand = stepIdx
        }

        assertTrue(normalStepsToLand > 0 && fastFallStepsToLand > 0)
        assertTrue(
            "Fast fall ($fastFallStepsToLand steps) must land faster than normal ($normalStepsToLand steps)",
            fastFallStepsToLand < normalStepsToLand
        )
    }

    @Test
    fun `speed scales smoothly with score and respects MAX_SPEED cap`() {
        val engine = GameEngine()
        assertEquals(GameEngine.BASE_SPEED, engine.speed, 0.01f)

        var previousSpeed = engine.speed
        repeat(1800) {
            // Advance safely with periodic jumps so speed ramps up
            if (it % 40 == 0) engine.onJumpPressed() else engine.onJumpReleased()
            engine.step(0.03f, 8, 4, false)
            assertTrue("Speed must never go below BASE_SPEED", engine.speed >= GameEngine.BASE_SPEED)
            assertTrue("Speed must not exceed MAX_SPEED", engine.speed <= GameEngine.MAX_SPEED + 0.01f)
            assertTrue("Speed should be non-decreasing", engine.speed >= previousSpeed - 0.01f)
            previousSpeed = engine.speed
        }
        assertTrue("Score should advance and raise speed above base", engine.speed > GameEngine.BASE_SPEED)
    }

    @Test
    fun `pterodactyl altitudes require distinct jump, duck, or low-profile choices`() {
        fun testCollision(kind: ObstacleKind, yOffset: Float, height: Float, ducking: Boolean, jumpSteps: Int): Boolean {
            val engine = GameEngine()
            repeat(40) { engine.step(0.016f, 8, 4, false) } // finish intro run-in
            engine.onDuckStateChanged(ducking)
            if (jumpSteps > 0) {
                engine.onJumpPressed()
                repeat(jumpSteps) { engine.step(0.016f, 8, 4, false) }
            }
            val slot = engine.obstacles[0]
            slot.active = true
            slot.kind = kind
            slot.x = engine.dinoX + 20f
            slot.yOffset = yOffset
            slot.width = 56f
            slot.height = height
            slot.hitPlayer = false
            slot.scored = false

            var hit = false
            repeat(8) {
                if (engine.step(0.016f, 8, 4, false).hitObstacle) hit = true
            }
            return hit
        }

        // PTERO_LOW (yOffset=12, height=34): hits standing, cleared by jump
        assertTrue(testCollision(ObstacleKind.PTERO_LOW, 12f, 34f, ducking = false, jumpSteps = 0))
        assertFalse(testCollision(ObstacleKind.PTERO_LOW, 12f, 34f, ducking = false, jumpSteps = 12))

        // PTERO_MID (yOffset=40, height=34): hits standing head, cleared cleanly by ducking
        assertTrue(testCollision(ObstacleKind.PTERO_MID, 40f, 34f, ducking = false, jumpSteps = 0))
        assertFalse(testCollision(ObstacleKind.PTERO_MID, 40f, 34f, ducking = true, jumpSteps = 0))

        // PTERO_HIGH (yOffset=68, height=32): cleared safely standing & ducking, hits panic-jump ascent
        assertFalse(testCollision(ObstacleKind.PTERO_HIGH, 68f, 32f, ducking = false, jumpSteps = 0))
        assertFalse(testCollision(ObstacleKind.PTERO_HIGH, 68f, 32f, ducking = true, jumpSteps = 0))
        assertTrue(testCollision(ObstacleKind.PTERO_HIGH, 68f, 32f, ducking = false, jumpSteps = 5))
    }

    @Test
    fun `auto cycle transitions cleanly between day and starry night at score milestones`() {
        listOf(AppearanceTheme.CLASSIC, AppearanceTheme.OCEAN).forEach { theme ->
            val palette = NexoThemePalettes.forAppearance(theme)
            assertFalse(PixelSprites.paletteFor(BackgroundTheme.AUTO_CYCLE, 100, palette).isNight)
            assertTrue(PixelSprites.paletteFor(BackgroundTheme.AUTO_CYCLE, 600, palette).isNight)
            assertFalse(PixelSprites.paletteFor(BackgroundTheme.AUTO_CYCLE, 950, palette).isNight)
        }
    }

    @Test
    fun `audio synthesizer generates click-free 44kHz SFX bank for every sound event`() {
        val bank = AudioSynthesizer.buildSfxBank()
        assertEquals(SoundEvent.entries.size, bank.size)

        SoundEvent.entries.forEach { event ->
            val buf = bank[event]!!
            assertTrue("${event.name} buffer must have meaningful duration", buf.size >= 1000)
            // Click-guard fade in/out guarantees boundary samples start and end at zero
            assertEquals("${event.name} must start at zero", 0, buf.first().toInt())
            assertEquals("${event.name} must end near zero", 0, buf.last().toInt())

            var peak = 0
            for (s in buf) {
                val a = abs(s.toInt())
                if (a > peak) peak = a
            }
            assertTrue("${event.name} peak ($peak) must be audible and non-clipping", peak in 1500..32767)
        }
    }

    @Test
    fun `bgm sequencer renders continuous gapless audio and ducks cleanly when paused`() {
        val activeSeq = AudioSynthesizer.BgmSequencer()
        val pausedSeq = AudioSynthesizer.BgmSequencer()
        val frames = 1024
        val activeBuf = FloatArray(frames)
        val pausedBuf = FloatArray(frames)

        var activeEnergy = 0.0
        var pausedEnergy = 0.0
        repeat(45) { blockIdx ->
            activeBuf.fill(0f)
            pausedBuf.fill(0f)
            activeSeq.renderMix(activeBuf, frames, gain = 0.6f, activeGameplay = true, paused = false)
            pausedSeq.renderMix(pausedBuf, frames, gain = 0.6f, activeGameplay = true, paused = true)

            var blockPeak = 0f
            for (i in 0 until frames) {
                assertFalse("BGM sample must never be NaN", activeBuf[i].isNaN())
                val a = abs(activeBuf[i])
                if (a > blockPeak) blockPeak = a
                activeEnergy += activeBuf[i] * activeBuf[i]
                pausedEnergy += pausedBuf[i] * pausedBuf[i]
            }
            if (blockIdx >= 2) {
                assertTrue("BGM block $blockIdx should sustain continuous harmonic tail without dead gaps", blockPeak > 0.002f)
            }
        }
        assertTrue("Paused BGM energy ($pausedEnergy) must duck below active ($activeEnergy)", pausedEnergy < activeEnergy * 0.45)
    }
}
