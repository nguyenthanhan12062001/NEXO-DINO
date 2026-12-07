package com.example.data

import androidx.compose.runtime.Immutable

enum class DinoAccessory {
    NONE,
    BANDANA,
    EXPLORER,
    ROYAL_CROWN,
    CYBER_VISOR,
    FOSSIL
}

@Immutable
data class DinoSkin(
    val id: String,
    val unlockScore: Int,
    val bodyHex: Long,
    val bellyHex: Long,
    val accentHex: Long,
    val outlineHex: Long,
    val accessory: DinoAccessory = DinoAccessory.NONE
) {
    companion object {
        val ALL_SKINS = listOf(
            DinoSkin(
                id = "classic_sand",
                unlockScore = 0,
                bodyHex = 0xFF2B2B30,
                bellyHex = 0xFF6A6A74,
                accentHex = 0xFF8C8C96,
                outlineHex = 0xFF141418,
                accessory = DinoAccessory.NONE
            ),
            DinoSkin(
                id = "coral_ember",
                unlockScore = 250,
                bodyHex = 0xFFE6785E,
                bellyHex = 0xFFFCE8CF,
                accentHex = 0xFFD93848,
                outlineHex = 0xFF1A1416,
                accessory = DinoAccessory.BANDANA
            ),
            DinoSkin(
                id = "twilight_dino",
                unlockScore = 600,
                bodyHex = 0xFF7CA47C,
                bellyHex = 0xFFEFE6CE,
                accentHex = 0xFFC88B44,
                outlineHex = 0xFF1A2018,
                accessory = DinoAccessory.EXPLORER
            ),
            DinoSkin(
                id = "gold_pharaoh",
                unlockScore = 1000,
                bodyHex = 0xFFF4C54C,
                bellyHex = 0xFFFFF4D2,
                accentHex = 0xFF8B38B8,
                outlineHex = 0xFF1E1710,
                accessory = DinoAccessory.ROYAL_CROWN
            ),
            DinoSkin(
                id = "cyber_nexo",
                unlockScore = 1500,
                bodyHex = 0xFF2D3250,
                bellyHex = 0xFF424769,
                accentHex = 0xFF00F5D4,
                outlineHex = 0xFF0B0A16,
                accessory = DinoAccessory.CYBER_VISOR
            ),
            DinoSkin(
                id = "fossil_rex",
                unlockScore = 2200,
                bodyHex = 0xFFEDE8DC,
                bellyHex = 0xFF565863,
                accentHex = 0xFFB8B4A8,
                outlineHex = 0xFF18181D,
                accessory = DinoAccessory.FOSSIL
            )
        )

        fun byId(id: String): DinoSkin = ALL_SKINS.firstOrNull { it.id == id } ?: ALL_SKINS.first()

        fun localizedName(skinId: String, strings: LocalizedStrings): String = when (skinId) {
            "classic_sand" -> strings.skinClassicName
            "coral_ember" -> strings.skinCoralName
            "twilight_dino" -> strings.skinTwilightName
            "gold_pharaoh" -> strings.skinPharaohName
            "cyber_nexo" -> strings.skinCyberName
            "fossil_rex" -> strings.skinFossilName
            else -> strings.skinClassicName
        }

        fun localizedDescription(skinId: String, strings: LocalizedStrings): String = when (skinId) {
            "classic_sand" -> strings.skinClassicDesc
            "coral_ember" -> strings.skinCoralDesc
            "twilight_dino" -> strings.skinTwilightDesc
            "gold_pharaoh" -> strings.skinPharaohDesc
            "cyber_nexo" -> strings.skinCyberDesc
            "fossil_rex" -> strings.skinFossilDesc
            else -> strings.skinClassicDesc
        }
    }
}

enum class BackgroundTheme {
    AUTO_CYCLE,
    DESERT_DAY,
    SUNSET_CANYON,
    STARRY_DUNES;

    fun localizedName(strings: LocalizedStrings): String = when (this) {
        AUTO_CYCLE -> strings.themeAuto
        DESERT_DAY -> strings.themeDesertDay
        SUNSET_CANYON -> strings.themeSunsetCanyon
        STARRY_DUNES -> strings.themeStarryDunes
    }
}

enum class WeatherEffect {
    NONE,
    SAND_DRIFT,
    SNOWFALL,
    MIST,
    NEON_STREAKS
}

enum class AppearanceTheme {
    CLASSIC, // Ink & Paper (Monochrome editorial default)
    DESERT,  // Dusk Mirage
    OCEAN,   // Glacier Drift
    FOREST,  // Matcha Zen
    SUNSET,  // Neon Grid
    CUSTOM;  // Custom Studio

    fun localizedName(strings: LocalizedStrings): String = when (this) {
        CLASSIC -> strings.appearanceClassic
        DESERT -> strings.appearanceDesert
        OCEAN -> strings.appearanceOcean
        FOREST -> strings.appearanceForest
        SUNSET -> strings.appearanceSunset
        CUSTOM -> strings.appearanceCustom
    }

    fun weatherEffect(): WeatherEffect = when (this) {
        CLASSIC -> WeatherEffect.NONE
        DESERT -> WeatherEffect.SAND_DRIFT
        OCEAN -> WeatherEffect.SNOWFALL
        FOREST -> WeatherEffect.MIST
        SUNSET -> WeatherEffect.NEON_STREAKS
        CUSTOM -> WeatherEffect.NONE
    }
}

@Immutable
data class CustomThemeColors(
    val primaryHex: Long = 0xFF00F5D4,
    val backgroundHex: Long = 0xFF12151E,
    val surfaceHex: Long = 0xFF1D2230,
    val skyHex: Long = 0xFF2E4766
)

enum class FpsPreference {
    AUTO,
    FPS_60,
    FPS_90,
    FPS_120,
    MAX_SUPPORTED;

    fun localizedName(strings: LocalizedStrings, maxDeviceHz: Float): String = when (this) {
        AUTO -> strings.fpsAuto
        FPS_60 -> "60 Hz"
        FPS_90 -> "90 Hz"
        FPS_120 -> "120 Hz"
        MAX_SUPPORTED -> "${strings.fpsMax} (${maxDeviceHz.toInt()} Hz)"
    }
}

@Immutable
data class GameSettings(
    val soundEffectsEnabled: Boolean = true,
    val backgroundMusicEnabled: Boolean = true,
    val masterVolume: Float = 0.8f,
    val controlSizeScale: Float = 1.0f, // 0.8f .. 1.3f
    val controlOpacity: Float = 0.72f,  // 0.35f .. 0.95f
    val vibrationEnabled: Boolean = true,
    val screenShakeEnabled: Boolean = true,
    val selectedSkinId: String = "classic_sand",
    val appearanceTheme: AppearanceTheme = AppearanceTheme.CLASSIC,
    val customThemeColors: CustomThemeColors = CustomThemeColors(),
    val backgroundTheme: BackgroundTheme = BackgroundTheme.AUTO_CYCLE,
    val pixelEffectEnabled: Boolean = true,
    val fpsPreference: FpsPreference = FpsPreference.AUTO
)

@Immutable
data class LeaderboardEntry(
    val score: Int,
    val timestampMillis: Long,
    val survivalSeconds: Int,
    val obstaclesPassed: Int,
    val skinId: String
)

@Immutable
data class PersistedAppState(
    val schemaVersion: Int = 1,
    val language: AppLanguage = AppLanguage.EN,
    val hasUserSelectedLanguage: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val hasSeenMenuDiscovery: Boolean = false,
    val hasSeenGameplayDiscovery: Boolean = false,
    val bestScore: Int = 0,
    val unlockedSkinIds: Set<String> = setOf("classic_sand"),
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val settings: GameSettings = GameSettings()
)
