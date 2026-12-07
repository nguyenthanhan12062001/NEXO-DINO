package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DinoSkin
import com.example.ui.screens.AboutGameDialog
import com.example.ui.screens.AnimatedSplashScreen
import com.example.ui.screens.AppUpdateDialog
import com.example.ui.screens.FeatureDiscoveryOverlay
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GameplayDiscoveryTargets
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MenuDiscoveryTargets
import com.example.ui.screens.OnboardingOverviewModal
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkinSelectorScreen
import com.example.ui.theme.NexoDinoTheme
import com.example.update.AppUpdateState

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val unknownSourcesLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.onUnknownSourcesPermissionResult()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Immediately hand off from Android 12+ system SplashScreen to Compose AnimatedSplashScreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashView ->
                splashView.remove()
            }
        }

        enableEdgeToEdge()
        configureImmersiveLandscapeWindow()
        viewModel.initializeApp(this)

        setContent {
            val persisted by viewModel.persistedState.collectAsStateWithLifecycle()
            val strings by viewModel.strings.collectAsStateWithLifecycle()
            val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
            val isPaused by viewModel.isPaused.collectAsStateWithLifecycle()
            val showAbout by viewModel.showAboutDialog.collectAsStateWithLifecycle()
            val showOnboarding by viewModel.showOnboardingModal.collectAsStateWithLifecycle()
            val menuDiscoveryStep by viewModel.menuDiscoveryStep.collectAsStateWithLifecycle()
            val gameplayDiscoveryStep by viewModel.gameplayDiscoveryStep.collectAsStateWithLifecycle()
            val isInitialized by viewModel.isAppInitialized.collectAsStateWithLifecycle()
            val gameOverSummary by viewModel.gameOverSummary.collectAsStateWithLifecycle()
            val runtimeOpt by viewModel.runtimeOptimization.collectAsStateWithLifecycle()
            val updateState by viewModel.updateState.collectAsStateWithLifecycle()
            val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()

            LaunchedEffect(runtimeOpt.targetFrameRateHz) {
                viewModel.displayController.applyWindowPreferredModeIfNeeded(this@MainActivity)
            }

            NexoDinoTheme(
                language = persisted.language,
                appearanceTheme = persisted.settings.appearanceTheme,
                customColors = persisted.settings.customThemeColors
            ) {
                NexoDinoAppRoot(
                    currentScreen = currentScreen,
                    persisted = persisted,
                    strings = strings,
                    isPaused = isPaused,
                    showAbout = showAbout,
                    showOnboarding = showOnboarding,
                    menuDiscoveryStep = menuDiscoveryStep,
                    gameplayDiscoveryStep = gameplayDiscoveryStep,
                    isInitialized = isInitialized,
                    gameOverSummary = gameOverSummary,
                    runtimeOptimization = runtimeOpt,
                    updateState = updateState,
                    showUpdateDialog = showUpdateDialog,
                    onRequestUnknownSourcesPermission = {
                        unknownSourcesLauncher.launch(viewModel.updateManager.buildUnknownSourcesSettingsIntent())
                    },
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        configureImmersiveLandscapeWindow()
        viewModel.onAppForegroundChanged(true)
        viewModel.displayController.refreshDisplayMetrics(this)
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppForegroundChanged(false)
    }

    private fun configureImmersiveLandscapeWindow() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    }
}

@Composable
private fun NexoDinoAppRoot(
    currentScreen: AppScreen,
    persisted: com.example.data.PersistedAppState,
    strings: com.example.data.LocalizedStrings,
    isPaused: Boolean,
    showAbout: Boolean,
    showOnboarding: Boolean,
    menuDiscoveryStep: Int?,
    gameplayDiscoveryStep: Int?,
    isInitialized: Boolean,
    gameOverSummary: GameOverSummary?,
    runtimeOptimization: com.example.hardware.RuntimeOptimizationState,
    updateState: AppUpdateState,
    showUpdateDialog: Boolean,
    onRequestUnknownSourcesPermission: () -> Unit,
    viewModel: MainViewModel
) {
    val selectedSkin = remember(persisted.settings.selectedSkinId) {
        DinoSkin.byId(persisted.settings.selectedSkinId)
    }
    var menuTargets by remember { mutableStateOf(MenuDiscoveryTargets()) }
    var gameplayTargets by remember { mutableStateOf(GameplayDiscoveryTargets()) }
    var runKey by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "screen_transition"
        ) { screen ->
            when (screen) {
                AppScreen.SPLASH -> {
                    AnimatedSplashScreen(
                        isAppInitialized = isInitialized,
                        onFinished = { viewModel.onSplashFinished() }
                    )
                }

                AppScreen.MAIN_MENU -> {
                    MainMenuScreen(
                        strings = strings,
                        bestScore = persisted.bestScore,
                        selectedSkin = selectedSkin,
                        isAnimated = !showOnboarding && !showAbout && !showUpdateDialog,
                        updateState = updateState,
                        onStartPlay = {
                            runKey++
                            viewModel.startGameplay()
                        },
                        onOpenLeaderboard = { viewModel.openLeaderboard() },
                        onOpenSkinSelector = { viewModel.openSkinSelector() },
                        onOpenSettings = { viewModel.openSettings(fromPause = false) },
                        onOpenAbout = { viewModel.setAboutDialogVisible(true) },
                        onOpenUpdate = {
                            when (updateState) {
                                is AppUpdateState.Available,
                                is AppUpdateState.PermissionRequired,
                                is AppUpdateState.Downloading,
                                is AppUpdateState.ReadyToInstall -> viewModel.openUpdateDialog()
                                else -> viewModel.checkForUpdates(silent = false)
                            }
                        },
                        onDiscoveryTargetsChanged = { menuTargets = it }
                    )
                }

                AppScreen.GAMEPLAY -> {
                    androidx.compose.runtime.key(runKey) {
                        GameplayScreen(
                            strings = strings,
                            bestScore = persisted.bestScore,
                            settings = persisted.settings,
                            skin = selectedSkin,
                            isPaused = isPaused,
                            showPauseOverlay = isPaused && gameplayDiscoveryStep == null,
                            runtimeOptimization = runtimeOptimization,
                            displayController = viewModel.displayController,
                            audioEngine = viewModel.audioEngine,
                            onAttachSurfaceView = { viewModel.attachSurfaceView(it) },
                            onPause = { viewModel.pauseGameplay() },
                            onResume = { viewModel.resumeGameplay() },
                            onRestart = {
                                runKey++
                                viewModel.startGameplay()
                            },
                            onOpenSettingsFromPause = { viewModel.openSettings(fromPause = true) },
                            onExitToMenu = { viewModel.navigateToMainMenu() },
                            onGameOver = { sc, sec, obs -> viewModel.onRunGameOver(sc, sec, obs) },
                            onDiscoveryTargetsChanged = { gameplayTargets = it }
                        )
                    }
                }

                AppScreen.GAME_OVER -> {
                    val summary = gameOverSummary ?: GameOverSummary(0, persisted.bestScore, 0, 0, false)
                    GameOverScreen(
                        strings = strings,
                        summary = summary,
                        skin = selectedSkin,
                        backgroundTheme = persisted.settings.backgroundTheme,
                        onRestart = {
                            runKey++
                            viewModel.startGameplay()
                        },
                        onHome = { viewModel.navigateToMainMenu() },
                        onLeaderboard = { viewModel.openLeaderboard() }
                    )
                }

                AppScreen.SETTINGS -> {
                    SettingsScreen(
                        strings = strings,
                        currentLanguage = persisted.language,
                        settings = persisted.settings,
                        runtimeOptimization = runtimeOptimization,
                        updateState = updateState,
                        onBack = { viewModel.closeSettings() },
                        onSelectLanguage = { viewModel.setLanguage(it) },
                        onUpdateSettings = { viewModel.updateSettings(it) },
                        onOpenSkinSelector = { viewModel.openSkinSelector() },
                        onSetAppearanceTheme = { viewModel.setAppearanceTheme(it) },
                        onSetCustomThemeColors = { viewModel.setCustomThemeColors(it) },
                        onSetBackgroundTheme = { viewModel.setBackgroundTheme(it) },
                        onSetFpsPreference = { viewModel.setFpsPreference(it) },
                        onCheckForUpdates = { viewModel.checkForUpdates(silent = false) },
                        onOpenUpdateDialog = { viewModel.openUpdateDialog() },
                        onResetSettings = { viewModel.resetSettings() },
                        onClearRecords = { viewModel.clearRecords() }
                    )
                }

                AppScreen.SKIN_SELECTOR -> {
                    SkinSelectorScreen(
                        strings = strings,
                        selectedSkinId = persisted.settings.selectedSkinId,
                        unlockedSkinIds = persisted.unlockedSkinIds,
                        onSelectSkin = { viewModel.selectSkin(it) },
                        onBack = { viewModel.navigateToMainMenu() }
                    )
                }

                AppScreen.LEADERBOARD -> {
                    LeaderboardScreen(
                        strings = strings,
                        entries = persisted.leaderboard,
                        bestScore = persisted.bestScore,
                        onBack = { viewModel.navigateToMainMenu() }
                    )
                }
            }
        }

        if (showAbout && currentScreen == AppScreen.MAIN_MENU) {
            AboutGameDialog(
                strings = strings,
                runtimeOptimization = runtimeOptimization,
                onCheckUpdates = {
                    viewModel.setAboutDialogVisible(false)
                    viewModel.checkForUpdates(silent = false)
                },
                onDismiss = { viewModel.setAboutDialogVisible(false) }
            )
        }

        if (showUpdateDialog) {
            AppUpdateDialog(
                strings = strings,
                updateState = updateState,
                onCheckAgain = { viewModel.checkForUpdates(silent = false) },
                onStartUpdate = { viewModel.startOrContinueUpdate(onRequestUnknownSourcesPermission) },
                onManualInstall = { viewModel.triggerManualInstall() },
                onDismiss = { viewModel.dismissUpdateDialog() }
            )
        }

        if (showOnboarding && currentScreen == AppScreen.MAIN_MENU) {
            OnboardingOverviewModal(
                strings = strings,
                onComplete = { viewModel.completeOnboardingOverview() }
            )
        }

        if (!showOnboarding && menuDiscoveryStep != null && currentScreen == AppScreen.MAIN_MENU) {
            val (bounds, title, body) = when (menuDiscoveryStep) {
                0 -> Triple(menuTargets.playBounds, strings.discoveryStartTitle, strings.discoveryStartBody)
                1 -> Triple(menuTargets.skinsBounds, strings.discoverySkinsTitle, strings.discoverySkinsBody)
                2 -> Triple(menuTargets.leaderboardBounds, strings.discoveryLeaderboardTitle, strings.discoveryLeaderboardBody)
                else -> Triple(menuTargets.settingsBounds, strings.discoverySettingsTitle, strings.discoverySettingsBody)
            }
            FeatureDiscoveryOverlay(
                targetBounds = bounds,
                title = title,
                body = body,
                stepLabel = "${menuDiscoveryStep + 1}/4",
                strings = strings,
                onNext = { viewModel.advanceMenuDiscovery() },
                onSkip = { viewModel.skipMenuDiscovery() }
            )
        }

        if (gameplayDiscoveryStep != null && currentScreen == AppScreen.GAMEPLAY) {
            val (bounds, title, body) = when (gameplayDiscoveryStep) {
                0 -> Triple(gameplayTargets.jumpBounds, strings.discoveryJumpTitle, strings.discoveryJumpBody)
                else -> Triple(gameplayTargets.duckBounds, strings.discoveryDuckTitle, strings.discoveryDuckBody)
            }
            FeatureDiscoveryOverlay(
                targetBounds = bounds,
                title = title,
                body = body,
                stepLabel = "${gameplayDiscoveryStep + 1}/2",
                strings = strings,
                onNext = { viewModel.advanceGameplayDiscovery() }
            )
        }
    }
}
