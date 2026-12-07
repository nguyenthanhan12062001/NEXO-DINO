package com.example

import android.app.Activity
import android.app.Application
import android.view.SurfaceView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroAudioEngine
import com.example.audio.SoundEvent
import com.example.data.AppLanguage
import com.example.data.AppearanceTheme
import com.example.data.BackgroundTheme
import com.example.data.CustomThemeColors
import com.example.data.FpsPreference
import com.example.data.GameSettings
import com.example.data.LocalizedStrings
import com.example.data.NexoPreferencesRepository
import com.example.data.PersistedAppState
import com.example.data.StringsCatalog
import com.example.hardware.AdaptiveDisplayController
import com.example.hardware.RuntimeOptimizationState
import com.example.update.AppUpdateManager
import com.example.update.AppUpdateState
import com.example.update.GithubReleaseInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
    SPLASH,
    MAIN_MENU,
    GAMEPLAY,
    GAME_OVER,
    SETTINGS,
    SKIN_SELECTOR,
    LEADERBOARD
}

data class GameOverSummary(
    val score: Int,
    val bestScore: Int,
    val survivalSeconds: Int,
    val obstaclesPassed: Int,
    val isNewRecord: Boolean
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NexoPreferencesRepository(application)
    val displayController = AdaptiveDisplayController(application)
    val audioEngine = RetroAudioEngine(application)
    val updateManager = AppUpdateManager(application)

    private val _persistedState = MutableStateFlow(PersistedAppState())
    val persistedState: StateFlow<PersistedAppState> = _persistedState.asStateFlow()

    private val _strings = MutableStateFlow(StringsCatalog.forLanguage(AppLanguage.EN))
    val strings: StateFlow<LocalizedStrings> = _strings.asStateFlow()

    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _showSettingsFromPause = MutableStateFlow(false)
    val showSettingsFromPause: StateFlow<Boolean> = _showSettingsFromPause.asStateFlow()

    private val _showAboutDialog = MutableStateFlow(false)
    val showAboutDialog: StateFlow<Boolean> = _showAboutDialog.asStateFlow()

    private val _showOnboardingModal = MutableStateFlow(false)
    val showOnboardingModal: StateFlow<Boolean> = _showOnboardingModal.asStateFlow()

    private val _menuDiscoveryStep = MutableStateFlow<Int?>(null)
    val menuDiscoveryStep: StateFlow<Int?> = _menuDiscoveryStep.asStateFlow()

    private val _gameplayDiscoveryStep = MutableStateFlow<Int?>(null)
    val gameplayDiscoveryStep: StateFlow<Int?> = _gameplayDiscoveryStep.asStateFlow()

    private val _isAppInitialized = MutableStateFlow(false)
    val isAppInitialized: StateFlow<Boolean> = _isAppInitialized.asStateFlow()

    private val _gameOverSummary = MutableStateFlow<GameOverSummary?>(null)
    val gameOverSummary: StateFlow<GameOverSummary?> = _gameOverSummary.asStateFlow()

    val runtimeOptimization: StateFlow<RuntimeOptimizationState> = displayController.runtimeState
    val updateState: StateFlow<AppUpdateState> = updateManager.state
    val showUpdateDialog: StateFlow<Boolean> = updateManager.showDialog

    private var hasInitializedOnce = false
    private var pendingPermissionRelease: GithubReleaseInfo? = null

    init {
        viewModelScope.launch {
            repository.stateFlow.collect { state ->
                _persistedState.value = state
                _strings.value = StringsCatalog.forLanguage(state.language)
                audioEngine.updateConfig(
                    sfx = state.settings.soundEffectsEnabled,
                    bgm = state.settings.backgroundMusicEnabled,
                    vibration = state.settings.vibrationEnabled,
                    volume = state.settings.masterVolume
                )
                displayController.setFpsPreference(state.settings.fpsPreference)
            }
        }
    }

    fun initializeApp(activity: Activity) {
        if (hasInitializedOnce) return
        hasInitializedOnce = true

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.initializeFirstLaunchIfNeeded()
                updateManager.cleanupDownloadedUpdates()
            }
            displayController.initialize(activity)
            _isAppInitialized.value = true
            // Silent check for newer GitHub releases in background
            launch { updateManager.checkForUpdates(silent = true) }
        }
    }

    fun onSplashFinished() {
        audioEngine.setSplashActive(false)
        audioEngine.setGameplayState(active = false, paused = false)
        _currentScreen.value = AppScreen.MAIN_MENU
        displayController.setActiveGameplay(false)
        val state = _persistedState.value
        if (!state.hasCompletedOnboarding) {
            _showOnboardingModal.value = true
        } else if (!state.hasSeenMenuDiscovery) {
            _menuDiscoveryStep.value = 0
        }
    }

    fun attachSurfaceView(surfaceView: SurfaceView) {
        displayController.attachSurfaceView(surfaceView)
    }

    fun onAppForegroundChanged(foreground: Boolean) {
        displayController.onForegroundChanged(foreground)
        audioEngine.setForeground(foreground)
        if (!foreground && _currentScreen.value == AppScreen.GAMEPLAY) {
            _isPaused.value = true
            displayController.setActiveGameplay(false)
            audioEngine.setGameplayState(active = true, paused = true)
        }
    }

    fun completeOnboardingOverview() {
        _showOnboardingModal.value = false
        viewModelScope.launch {
            repository.completeOnboarding()
        }
        if (!_persistedState.value.hasSeenMenuDiscovery) {
            _menuDiscoveryStep.value = 0
        }
    }

    fun advanceMenuDiscovery() {
        val current = _menuDiscoveryStep.value ?: return
        if (current >= 3) {
            _menuDiscoveryStep.value = null
            viewModelScope.launch { repository.markMenuDiscoverySeen() }
        } else {
            _menuDiscoveryStep.value = current + 1
        }
    }

    fun skipMenuDiscovery() {
        _menuDiscoveryStep.value = null
        viewModelScope.launch { repository.markMenuDiscoverySeen() }
    }

    fun advanceGameplayDiscovery() {
        val current = _gameplayDiscoveryStep.value ?: return
        if (current >= 1) {
            _gameplayDiscoveryStep.value = null
            _isPaused.value = false
            displayController.setActiveGameplay(true)
            audioEngine.setGameplayState(active = true, paused = false)
            viewModelScope.launch { repository.markGameplayDiscoverySeen() }
        } else {
            _gameplayDiscoveryStep.value = current + 1
        }
    }

    fun startGameplay() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        _gameOverSummary.value = null
        _showSettingsFromPause.value = false
        val needDiscovery = !_persistedState.value.hasSeenGameplayDiscovery
        _isPaused.value = needDiscovery
        _gameplayDiscoveryStep.value = if (needDiscovery) 0 else null
        _currentScreen.value = AppScreen.GAMEPLAY
        displayController.setActiveGameplay(!needDiscovery)
        audioEngine.setGameplayState(active = true, paused = needDiscovery)
    }

    fun pauseGameplay() {
        if (_currentScreen.value == AppScreen.GAMEPLAY && !_isPaused.value) {
            audioEngine.playEvent(SoundEvent.UI_TAP)
            _isPaused.value = true
            displayController.setActiveGameplay(false)
            audioEngine.setGameplayState(active = true, paused = true)
        }
    }

    fun resumeGameplay() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        _isPaused.value = false
        _showSettingsFromPause.value = false
        displayController.setActiveGameplay(true)
        audioEngine.setGameplayState(active = true, paused = false)
    }

    fun openSettings(fromPause: Boolean = false) {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        _showSettingsFromPause.value = fromPause
        _currentScreen.value = AppScreen.SETTINGS
        displayController.setActiveGameplay(false)
        audioEngine.setGameplayState(active = false, paused = fromPause)
    }

    fun closeSettings() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        if (_showSettingsFromPause.value) {
            _showSettingsFromPause.value = false
            _currentScreen.value = AppScreen.GAMEPLAY
            audioEngine.setGameplayState(active = true, paused = _isPaused.value)
        } else {
            _currentScreen.value = AppScreen.MAIN_MENU
            audioEngine.setGameplayState(active = false, paused = false)
        }
    }

    fun openSkinSelector() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        _currentScreen.value = AppScreen.SKIN_SELECTOR
        displayController.setActiveGameplay(false)
        audioEngine.setGameplayState(active = false, paused = false)
    }

    fun openLeaderboard() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        _currentScreen.value = AppScreen.LEADERBOARD
        displayController.setActiveGameplay(false)
        audioEngine.setGameplayState(active = false, paused = false)
    }

    fun navigateToMainMenu() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        _isPaused.value = false
        _showSettingsFromPause.value = false
        _currentScreen.value = AppScreen.MAIN_MENU
        displayController.setActiveGameplay(false)
        audioEngine.setGameplayState(active = false, paused = false)
    }

    fun setAboutDialogVisible(visible: Boolean) {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        _showAboutDialog.value = visible
    }

    fun onRunGameOver(score: Int, survivalSeconds: Int, obstaclesPassed: Int) {
        displayController.setActiveGameplay(false)
        audioEngine.setGameplayState(active = false, paused = false)
        val skinId = _persistedState.value.settings.selectedSkinId
        val prevBest = _persistedState.value.bestScore
        val isNewRecord = score > prevBest && score > 0
        audioEngine.playEvent(if (isNewRecord) SoundEvent.NEW_RECORD else SoundEvent.GAME_OVER)
        _gameOverSummary.value = GameOverSummary(
            score = score,
            bestScore = maxOf(prevBest, score),
            survivalSeconds = survivalSeconds,
            obstaclesPassed = obstaclesPassed,
            isNewRecord = isNewRecord
        )
        _currentScreen.value = AppScreen.GAME_OVER
        viewModelScope.launch {
            repository.recordRunResult(
                score = score,
                survivalSeconds = survivalSeconds,
                obstaclesPassed = obstaclesPassed,
                skinId = skinId
            )
        }
    }

    fun setLanguage(language: AppLanguage) {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        viewModelScope.launch { repository.updateSettings(transform) }
    }

    fun selectSkin(skinId: String) {
        audioEngine.playEvent(SoundEvent.SKIN_SELECT)
        updateSettings { it.copy(selectedSkinId = skinId) }
    }

    fun setAppearanceTheme(theme: AppearanceTheme) {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        updateSettings { it.copy(appearanceTheme = theme) }
    }

    fun setCustomThemeColors(colors: CustomThemeColors) {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        updateSettings { it.copy(appearanceTheme = AppearanceTheme.CUSTOM, customThemeColors = colors) }
    }

    fun setBackgroundTheme(theme: BackgroundTheme) {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        updateSettings { it.copy(backgroundTheme = theme) }
    }

    fun setFpsPreference(preference: FpsPreference) {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        updateSettings { it.copy(fpsPreference = preference) }
    }

    fun resetSettings() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        viewModelScope.launch { repository.resetSettingsToDefault() }
    }

    fun clearRecords() {
        audioEngine.playEvent(SoundEvent.HIT)
        viewModelScope.launch { repository.clearAllRecords() }
    }

    fun checkForUpdates(silent: Boolean = false) {
        if (!silent) audioEngine.playEvent(SoundEvent.UI_TAP)
        viewModelScope.launch {
            updateManager.checkForUpdates(silent = silent)
        }
    }

    fun openUpdateDialog() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        updateManager.openUpdateDialog()
    }

    fun dismissUpdateDialog() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        updateManager.dismissUpdateDialog()
    }

    fun startOrContinueUpdate(onRequestUnknownSourcesPermission: () -> Unit) {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        val release = when (val s = updateState.value) {
            is AppUpdateState.Available -> s.release
            is AppUpdateState.PermissionRequired -> s.release
            is AppUpdateState.Error -> s.retryRelease
            else -> null
        } ?: return

        pendingPermissionRelease = release
        viewModelScope.launch {
            updateManager.beginDownloadAndInstall(
                release = release,
                onNeedPermission = onRequestUnknownSourcesPermission
            )
        }
    }

    fun onUnknownSourcesPermissionResult() {
        val release = pendingPermissionRelease
            ?: (updateState.value as? AppUpdateState.PermissionRequired)?.release
            ?: (updateState.value as? AppUpdateState.Available)?.release
            ?: return
        if (updateManager.canInstallUnknownApps()) {
            pendingPermissionRelease = null
            viewModelScope.launch {
                updateManager.beginDownloadAndInstall(release = release, onNeedPermission = {})
            }
        }
    }

    fun triggerManualInstall() {
        audioEngine.playEvent(SoundEvent.UI_TAP)
        updateManager.triggerManualInstall()
    }

    override fun onCleared() {
        super.onCleared()
        displayController.release()
        audioEngine.release()
        updateManager.release()
    }
}
