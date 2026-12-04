package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.nexoDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexo_dino_prefs")

class NexoPreferencesRepository(private val context: Context) {

    private object Keys {
        val SCHEMA_VERSION = intPreferencesKey("schema_version")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val USER_SELECTED_LANGUAGE = booleanPreferencesKey("user_selected_language")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val MENU_DISCOVERY_SEEN = booleanPreferencesKey("menu_discovery_seen")
        val GAMEPLAY_DISCOVERY_SEEN = booleanPreferencesKey("gameplay_discovery_seen")
        val BEST_SCORE = intPreferencesKey("best_score")
        val UNLOCKED_SKINS = stringPreferencesKey("unlocked_skins_json")
        val LEADERBOARD = stringPreferencesKey("leaderboard_json")

        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val BGM_ENABLED = booleanPreferencesKey("bgm_enabled")
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val CONTROL_SIZE = floatPreferencesKey("control_size")
        val CONTROL_OPACITY = floatPreferencesKey("control_opacity")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SCREEN_SHAKE_ENABLED = booleanPreferencesKey("screen_shake_enabled")
        val SELECTED_SKIN_ID = stringPreferencesKey("selected_skin_id")
        val APPEARANCE_THEME = stringPreferencesKey("appearance_theme")
        val CUSTOM_PRIMARY_HEX = stringPreferencesKey("custom_primary_hex")
        val CUSTOM_BG_HEX = stringPreferencesKey("custom_bg_hex")
        val CUSTOM_SURFACE_HEX = stringPreferencesKey("custom_surface_hex")
        val CUSTOM_SKY_HEX = stringPreferencesKey("custom_sky_hex")
        val BACKGROUND_THEME = stringPreferencesKey("background_theme")
        val PIXEL_EFFECT_ENABLED = booleanPreferencesKey("pixel_effect_enabled")
        val FPS_PREFERENCE = stringPreferencesKey("fps_preference")
    }

    val stateFlow: Flow<PersistedAppState> = context.nexoDataStore.data.map { prefs ->
        decodeState(prefs)
    }

    suspend fun initializeFirstLaunchIfNeeded(): PersistedAppState {
        val current = context.nexoDataStore.data.first()
        val hasUserSelected = current[Keys.USER_SELECTED_LANGUAGE] ?: false
        val savedCode = current[Keys.LANGUAGE_CODE]
        if (!hasUserSelected && savedCode == null) {
            val systemLang = AppLanguage.resolveSystemLanguage()
            context.nexoDataStore.edit { prefs ->
                prefs[Keys.SCHEMA_VERSION] = 1
                prefs[Keys.LANGUAGE_CODE] = systemLang.code
                prefs[Keys.USER_SELECTED_LANGUAGE] = false
            }
        }
        return decodeState(context.nexoDataStore.data.first())
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.nexoDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
            prefs[Keys.USER_SELECTED_LANGUAGE] = true
        }
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        context.nexoDataStore.edit { prefs ->
            val current = decodeSettings(prefs)
            val updated = transform(current)
            prefs[Keys.SFX_ENABLED] = updated.soundEffectsEnabled
            prefs[Keys.BGM_ENABLED] = updated.backgroundMusicEnabled
            prefs[Keys.MASTER_VOLUME] = updated.masterVolume.coerceIn(0f, 1f)
            prefs[Keys.CONTROL_SIZE] = updated.controlSizeScale.coerceIn(0.8f, 1.3f)
            prefs[Keys.CONTROL_OPACITY] = updated.controlOpacity.coerceIn(0.35f, 0.95f)
            prefs[Keys.VIBRATION_ENABLED] = updated.vibrationEnabled
            prefs[Keys.SCREEN_SHAKE_ENABLED] = updated.screenShakeEnabled
            prefs[Keys.SELECTED_SKIN_ID] = updated.selectedSkinId
            prefs[Keys.APPEARANCE_THEME] = updated.appearanceTheme.name
            prefs[Keys.CUSTOM_PRIMARY_HEX] = updated.customThemeColors.primaryHex.toString(16)
            prefs[Keys.CUSTOM_BG_HEX] = updated.customThemeColors.backgroundHex.toString(16)
            prefs[Keys.CUSTOM_SURFACE_HEX] = updated.customThemeColors.surfaceHex.toString(16)
            prefs[Keys.CUSTOM_SKY_HEX] = updated.customThemeColors.skyHex.toString(16)
            prefs[Keys.BACKGROUND_THEME] = updated.backgroundTheme.name
            prefs[Keys.PIXEL_EFFECT_ENABLED] = updated.pixelEffectEnabled
            prefs[Keys.FPS_PREFERENCE] = updated.fpsPreference.name
        }
    }

    suspend fun completeOnboarding() {
        context.nexoDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun markMenuDiscoverySeen() {
        context.nexoDataStore.edit { prefs ->
            prefs[Keys.MENU_DISCOVERY_SEEN] = true
        }
    }

    suspend fun markGameplayDiscoverySeen() {
        context.nexoDataStore.edit { prefs ->
            prefs[Keys.GAMEPLAY_DISCOVERY_SEEN] = true
        }
    }

    suspend fun recordRunResult(
        score: Int,
        survivalSeconds: Int,
        obstaclesPassed: Int,
        skinId: String,
        timestampMillis: Long = System.currentTimeMillis()
    ): Boolean {
        var isNewRecord = false
        context.nexoDataStore.edit { prefs ->
            val prevBest = prefs[Keys.BEST_SCORE] ?: 0
            val newBest = maxOf(prevBest, score)
            isNewRecord = score > prevBest && score > 0
            prefs[Keys.BEST_SCORE] = newBest

            val unlocked = decodeSkins(prefs[Keys.UNLOCKED_SKINS]).toMutableSet()
            DinoSkin.ALL_SKINS.forEach { skin ->
                if (newBest >= skin.unlockScore) {
                    unlocked.add(skin.id)
                }
            }
            prefs[Keys.UNLOCKED_SKINS] = encodeSkins(unlocked)

            if (score > 0) {
                val existing = decodeLeaderboard(prefs[Keys.LEADERBOARD]).toMutableList()
                existing.add(
                    LeaderboardEntry(
                        score = score,
                        timestampMillis = timestampMillis,
                        survivalSeconds = survivalSeconds,
                        obstaclesPassed = obstaclesPassed,
                        skinId = skinId
                    )
                )
                val top10 = existing
                    .sortedWith(compareByDescending<LeaderboardEntry> { it.score }.thenByDescending { it.timestampMillis })
                    .take(10)
                prefs[Keys.LEADERBOARD] = encodeLeaderboard(top10)
            }
        }
        return isNewRecord
    }

    suspend fun resetSettingsToDefault() {
        val defaults = GameSettings()
        updateSettings { defaults }
    }

    suspend fun clearAllRecords() {
        context.nexoDataStore.edit { prefs ->
            prefs[Keys.BEST_SCORE] = 0
            prefs[Keys.LEADERBOARD] = "[]"
            prefs[Keys.UNLOCKED_SKINS] = encodeSkins(setOf("classic_sand"))
            prefs[Keys.SELECTED_SKIN_ID] = "classic_sand"
        }
    }

    private fun decodeState(prefs: Preferences): PersistedAppState {
        val hasUserSelected = prefs[Keys.USER_SELECTED_LANGUAGE] ?: false
        val language = if (hasUserSelected) {
            AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]) ?: AppLanguage.resolveSystemLanguage()
        } else {
            AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]) ?: AppLanguage.resolveSystemLanguage()
        }
        val settings = decodeSettings(prefs)
        val unlocked = decodeSkins(prefs[Keys.UNLOCKED_SKINS])
        val safeSelectedSkin = if (settings.selectedSkinId in unlocked) settings.selectedSkinId else "classic_sand"
        return PersistedAppState(
            schemaVersion = prefs[Keys.SCHEMA_VERSION] ?: 1,
            language = language,
            hasUserSelectedLanguage = hasUserSelected,
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            hasSeenMenuDiscovery = prefs[Keys.MENU_DISCOVERY_SEEN] ?: false,
            hasSeenGameplayDiscovery = prefs[Keys.GAMEPLAY_DISCOVERY_SEEN] ?: false,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            unlockedSkinIds = unlocked,
            leaderboard = decodeLeaderboard(prefs[Keys.LEADERBOARD]),
            settings = settings.copy(selectedSkinId = safeSelectedSkin)
        )
    }

    private fun decodeSettings(prefs: Preferences): GameSettings {
        val appearance = prefs[Keys.APPEARANCE_THEME]?.let { name ->
            AppearanceTheme.entries.firstOrNull { it.name == name }
        } ?: AppearanceTheme.CLASSIC
        val defaultsCustom = CustomThemeColors()
        val customColors = CustomThemeColors(
            primaryHex = prefs[Keys.CUSTOM_PRIMARY_HEX]?.toLongOrNull(16) ?: defaultsCustom.primaryHex,
            backgroundHex = prefs[Keys.CUSTOM_BG_HEX]?.toLongOrNull(16) ?: defaultsCustom.backgroundHex,
            surfaceHex = prefs[Keys.CUSTOM_SURFACE_HEX]?.toLongOrNull(16) ?: defaultsCustom.surfaceHex,
            skyHex = prefs[Keys.CUSTOM_SKY_HEX]?.toLongOrNull(16) ?: defaultsCustom.skyHex
        )
        val theme = prefs[Keys.BACKGROUND_THEME]?.let { name ->
            BackgroundTheme.entries.firstOrNull { it.name == name }
        } ?: BackgroundTheme.AUTO_CYCLE
        val fps = prefs[Keys.FPS_PREFERENCE]?.let { name ->
            FpsPreference.entries.firstOrNull { it.name == name }
        } ?: FpsPreference.AUTO
        return GameSettings(
            soundEffectsEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            backgroundMusicEnabled = prefs[Keys.BGM_ENABLED] ?: true,
            masterVolume = prefs[Keys.MASTER_VOLUME] ?: 0.8f,
            controlSizeScale = prefs[Keys.CONTROL_SIZE] ?: 1.0f,
            controlOpacity = prefs[Keys.CONTROL_OPACITY] ?: 0.72f,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            screenShakeEnabled = prefs[Keys.SCREEN_SHAKE_ENABLED] ?: true,
            selectedSkinId = prefs[Keys.SELECTED_SKIN_ID] ?: "classic_sand",
            appearanceTheme = appearance,
            customThemeColors = customColors,
            backgroundTheme = theme,
            pixelEffectEnabled = prefs[Keys.PIXEL_EFFECT_ENABLED] ?: true,
            fpsPreference = fps
        )
    }

    private fun decodeSkins(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return setOf("classic_sand")
        return try {
            val arr = JSONArray(raw)
            val result = mutableSetOf("classic_sand")
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotBlank()) result.add(id)
            }
            result
        } catch (_: Exception) {
            setOf("classic_sand")
        }
    }

    private fun encodeSkins(skins: Set<String>): String {
        val arr = JSONArray()
        skins.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeLeaderboard(raw: String?): List<LeaderboardEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        LeaderboardEntry(
                            score = obj.optInt("score", 0),
                            timestampMillis = obj.optLong("timestampMillis", 0L),
                            survivalSeconds = obj.optInt("survivalSeconds", 0),
                            obstaclesPassed = obj.optInt("obstaclesPassed", 0),
                            skinId = obj.optString("skinId", "classic_sand")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeLeaderboard(entries: List<LeaderboardEntry>): String {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("score", entry.score)
                    put("timestampMillis", entry.timestampMillis)
                    put("survivalSeconds", entry.survivalSeconds)
                    put("obstaclesPassed", entry.obstaclesPassed)
                    put("skinId", entry.skinId)
                }
            )
        }
        return arr.toString()
    }
}
