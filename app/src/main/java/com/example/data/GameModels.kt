package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class DinoSkin(
    val id: String,
    val unlockScore: Int,
    val bodyHex: Long,
    val bellyHex: Long,
    val accentHex: Long,
    val outlineHex: Long
) {
    companion object {
        val ALL_SKINS = listOf(
            DinoSkin(
                id = "classic_sand",
                unlockScore = 0,
                bodyHex = 0xFFF4BD68,
                bellyHex = 0xFFF5F0E5,
                accentHex = 0xFFE66B60,
                outlineHex = 0xFF141418
            ),
            DinoSkin(
                id = "coral_ember",
                unlockScore = 250,
                bodyHex = 0xFFE66B60,
                bellyHex = 0xFFFFD88A,
                accentHex = 0xFFF5F0E5,
                outlineHex = 0xFF141418
            ),
            DinoSkin(
                id = "twilight_dino",
                unlockScore = 600,
                bodyHex = 0xFF829DEB,
                bellyHex = 0xFFF5F0E5,
                accentHex = 0xFFF4BD68,
                outlineHex = 0xFF141418
            ),
            DinoSkin(
                id = "gold_pharaoh",
                unlockScore = 1000,
                bodyHex = 0xFFFFD452,
                bellyHex = 0xFFFFF3C4,
                accentHex = 0xFF5D76C9,
                outlineHex = 0xFF141418
            ),
            DinoSkin(
                id = "cyber_nexo",
                unlockScore = 1500,
                bodyHex = 0xFF47E5BC,
                bellyHex = 0xFF25243D,
                accentHex = 0xFFE66B60,
                outlineHex = 0xFF0E1424
            )
        )

        fun byId(id: String): DinoSkin = ALL_SKINS.firstOrNull { it.id == id } ?: ALL_SKINS.first()

        fun localizedName(skinId: String, strings: LocalizedStrings): String = when (skinId) {
            "classic_sand" -> strings.skinClassicName
            "coral_ember" -> strings.skinCoralName
            "twilight_dino" -> strings.skinTwilightName
            "gold_pharaoh" -> strings.skinPharaohName
            "cyber_nexo" -> strings.skinCyberName
            else -> strings.skinClassicName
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

enum class AppearanceTheme {
    CLASSIC, // Monochrome: white, black, gray (default)
    DESERT,
    OCEAN,
    FOREST,
    SUNSET,
    CUSTOM;

    fun localizedName(strings: LocalizedStrings): String = when (this) {
        CLASSIC -> strings.appearanceClassic
        DESERT -> strings.appearanceDesert
        OCEAN -> strings.appearanceOcean
        FOREST -> strings.appearanceForest
        SUNSET -> strings.appearanceSunset
        CUSTOM -> strings.appearanceCustom
    }
}

@Immutable
data class CustomThemeColors(
    val primaryHex: Long = 0xFFE8EAEE,
    val backgroundHex: Long = 0xFF16191F,
    val surfaceHex: Long = 0xFF232832,
    val skyHex: Long = 0xFF3E566E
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
