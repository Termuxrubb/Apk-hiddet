package com.example

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddModerator
import androidx.compose.material.icons.filled.Masks
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AddModerator
import androidx.compose.material.icons.outlined.Masks
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LockMode
import com.example.ui.AuthState
import com.example.ui.MainViewModel
import com.example.ui.SubPage
import com.example.ui.UnlockResult
import com.example.ui.VaultTab
import com.example.ui.screens.AnalyticsStatsPage
import com.example.ui.screens.CalculatorCoverScreen
import com.example.ui.screens.DisguiseScreen
import com.example.ui.screens.IosLauncherScreen
import com.example.ui.screens.LauncherThemesPage
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.StealthPlaybookPage
import com.example.ui.screens.VaultLockSetupScreen
import com.example.ui.screens.VaultPinUnlockScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StealthEmerald
import com.example.ui.theme.StealthEmeraldContainer
import com.example.ui.theme.StealthVaultTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_UNLOCK_MODE = "extra_unlock_mode"
    }

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleUnlockIntent(intent)

        setContent {
            StealthVaultTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                var isChangingLock by remember { mutableStateOf(false) }

                // Apply real FLAG_SECURE screenshot & Recent Apps preview blocker dynamically
                LaunchedEffect(state.settings.flagSecureEnabled) {
                    if (state.settings.flagSecureEnabled) {
                        window.setFlags(
                            WindowManager.LayoutParams.FLAG_SECURE,
                            WindowManager.LayoutParams.FLAG_SECURE
                        )
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }

                // Surface status messages via snackbar
                LaunchedEffect(state.statusMessage) {
                    state.statusMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearStatusMessage()
                    }
                }

                when {
                    // Full-screen iPhone 17 Pro Max Liquid Glass Launcher preview
                    state.showIosLauncherPreview -> {
                        IosLauncherScreen(
                            visibleApps = state.visibleLauncherApps,
                            loadIcon = { pkg -> viewModel.loadAppIcon(pkg) },
                            onLaunchApp = { pkg -> viewModel.launchApp(pkg) },
                            onHideAppRequest = { app -> viewModel.toggleHideApp(app) },
                            onOpenAppInfo = { pkg -> viewModel.openAppDetails(pkg) },
                            onVerifySecret = { candidate -> viewModel.verifySecret(candidate) },
                            onSecretUnlocked = { result ->
                                viewModel.applyUnlockResult(result, exitLauncher = true)
                            },
                            onExitPreview = { viewModel.closeIosLauncher() },
                            launcherTheme = state.settings.launcherTheme,
                            dockGlassOpacity = state.settings.dockGlassOpacity
                        )
                    }

                    isChangingLock -> {
                        BackHandler { isChangingLock = false }
                        VaultLockSetupScreen(
                            title = "Change Vault Lock",
                            subtitle = "Enter a new PIN or password for your vault",
                            initialMode = state.settings.lockMode,
                            onComplete = { secret, mode ->
                                viewModel.changePrimaryLock(secret, mode)
                                isChangingLock = false
                            },
                            onCancel = { isChangingLock = false }
                        )
                    }

                    else -> when (val auth = state.authState) {
                        AuthState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ObsidianVoid),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = StealthEmerald)
                            }
                        }

                        AuthState.Onboarding -> {
                            OnboardingScreen(onFinish = { viewModel.completeOnboarding() })
                        }

                        AuthState.NeedsSetup -> {
                            VaultLockSetupScreen(
                                onComplete = { secret, mode ->
                                    viewModel.setupPrimaryLock(secret, mode)
                                }
                            )
                        }

                        AuthState.Locked -> {
                            val showCalc = state.settings.calculatorCoverEnabled &&
                                state.settings.lockMode == LockMode.PIN
                            if (showCalc) {
                                CalculatorCoverScreen(
                                    onVerifySecret = { candidate -> viewModel.verifySecret(candidate) },
                                    onUnlocked = { result -> viewModel.applyUnlockResult(result) }
                                )
                            } else {
                                VaultPinUnlockScreen(
                                    lockMode = state.settings.lockMode,
                                    onVerifySecret = { candidate -> viewModel.verifySecret(candidate) },
                                    onUnlocked = { result -> viewModel.applyUnlockResult(result) }
                                )
                            }
                        }

                        is AuthState.Unlocked -> {
                            BackHandler(
                                enabled = state.activeSubPage != SubPage.NONE || state.activeTab != VaultTab.VAULT
                            ) {
                                if (state.activeSubPage != SubPage.NONE) {
                                    viewModel.closeSubPage()
                                } else {
                                    viewModel.setTab(VaultTab.VAULT)
                                }
                            }
                            MainVaultShell(
                                activeTab = state.activeTab,
                                showBottomBar = state.activeSubPage == SubPage.NONE && !auth.isDecoy,
                                snackbarHostState = snackbarHostState,
                                onSelectTab = { viewModel.setTab(it) }
                            ) { paddingModifier ->
                                val navKey = if (state.activeSubPage != SubPage.NONE) {
                                    state.activeSubPage.name
                                } else {
                                    state.activeTab.name
                                }

                                AnimatedContent(
                                    targetState = navKey,
                                    transitionSpec = {
                                        (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 8 }) togetherWith
                                            (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 10 })
                                    },
                                    modifier = paddingModifier,
                                    label = "vault_pages"
                                ) { key ->
                                    when (key) {
                                        SubPage.ANALYTICS.name -> AnalyticsStatsPage(
                                            hiddenApps = state.hiddenApps,
                                            averageStealthScore = state.averageStealthScore,
                                            loadIcon = { pkg -> viewModel.loadAppIcon(pkg) },
                                            onBack = { viewModel.closeSubPage() }
                                        )

                                        SubPage.PLAYBOOK.name -> StealthPlaybookPage(
                                            onOpenHomeSettings = viewModel::openHomeSettings,
                                            onOpenSecuritySettings = viewModel::openSecuritySettings,
                                            onOpenIosLauncher = viewModel::openIosLauncher,
                                            onCopiedMessage = viewModel::showStatus,
                                            onBack = { viewModel.closeSubPage() }
                                        )

                                        SubPage.LAUNCHER_THEMES.name -> LauncherThemesPage(
                                            activeTheme = state.settings.launcherTheme,
                                            dockOpacity = state.settings.dockGlassOpacity,
                                            onSelectTheme = viewModel::setLauncherTheme,
                                            onDockOpacityChange = viewModel::setDockGlassOpacity,
                                            onOpenLauncher = viewModel::openIosLauncher,
                                            onBack = { viewModel.closeSubPage() }
                                        )

                                        VaultTab.SCANNER.name -> ScannerScreen(
                                            apps = state.filteredScannerApps,
                                            hiddenPackages = state.hiddenPackageSet,
                                            isScanning = state.isScanning,
                                            searchQuery = state.scannerSearchQuery,
                                            gamesOnly = state.scannerGamesOnly,
                                            onSearchChange = viewModel::setScannerSearch,
                                            onGamesOnlyChange = viewModel::setScannerGamesOnly,
                                            onRefresh = viewModel::refreshInstalledApps,
                                            onToggleHide = viewModel::toggleHideApp,
                                            loadIcon = { pkg -> viewModel.loadAppIcon(pkg) }
                                        )

                                        VaultTab.DISGUISE.name -> DisguiseScreen(
                                            settings = state.settings,
                                            onApplyDisguiseMode = viewModel::applyDisguiseMode,
                                            onToggleCalcCover = viewModel::setCalculatorCover,
                                            onToggleFlagSecure = viewModel::setFlagSecure,
                                            onSetAutoLockDelay = viewModel::setAutoLockDelay,
                                            onOpenChangeLock = { isChangingLock = true },
                                            onSaveDecoyPin = viewModel::saveDecoyPin,
                                            onOpenIosLauncherPreview = viewModel::openIosLauncher,
                                            onOpenHomeSettings = viewModel::openHomeSettings,
                                            onOpenSecuritySettings = viewModel::openSecuritySettings,
                                            onOpenThemesPage = { viewModel.openSubPage(SubPage.LAUNCHER_THEMES) },
                                            onOpenPlaybookPage = { viewModel.openSubPage(SubPage.PLAYBOOK) }
                                        )

                                        else -> VaultScreen(
                                            hiddenApps = state.displayedHiddenApps,
                                            averageStealthScore = state.averageStealthScore,
                                            isDecoy = auth.isDecoy,
                                            searchQuery = state.vaultSearchQuery,
                                            activeFilter = state.vaultFilter,
                                            onSearchChange = viewModel::setVaultSearch,
                                            onFilterChange = viewModel::setVaultFilter,
                                            onPanicLock = viewModel::panicLock,
                                            onOpenScanner = { viewModel.setTab(VaultTab.SCANNER) },
                                            onOpenIosLauncher = viewModel::openIosLauncher,
                                            onOpenAnalytics = { viewModel.openSubPage(SubPage.ANALYTICS) },
                                            onOpenPlaybook = { viewModel.openSubPage(SubPage.PLAYBOOK) },
                                            onOpenThemes = { viewModel.openSubPage(SubPage.LAUNCHER_THEMES) },
                                            onLaunchApp = viewModel::launchApp,
                                            onUnhideApp = { app ->
                                                viewModel.unhideByPackage(app.packageName, app.displayName)
                                            },
                                            onUpdateChecklist = viewModel::updateChecklist,
                                            onUpdateAliasAndNote = viewModel::updateAliasAndNote,
                                            onOpenAppDetails = viewModel::openAppDetails,
                                            onOpenNotificationSettings = viewModel::openNotificationSettings,
                                            onOpenSecuritySettings = viewModel::openSecuritySettings,
                                            loadIcon = { pkg -> viewModel.loadAppIcon(pkg) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUnlockIntent(intent)
    }

    private fun handleUnlockIntent(intent: Intent?) {
        when (intent?.getStringExtra(EXTRA_UNLOCK_MODE)) {
            "REAL" -> viewModel.applyUnlockResult(UnlockResult.REAL_VAULT, exitLauncher = true)
            "DECOY" -> viewModel.applyUnlockResult(UnlockResult.DECOY_VAULT, exitLauncher = true)
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppForegrounded()
    }

    override fun onStop() {
        super.onStop()
        viewModel.onAppBackgrounded()
    }
}

@Composable
private fun MainVaultShell(
    activeTab: VaultTab,
    showBottomBar: Boolean,
    snackbarHostState: SnackbarHostState,
    onSelectTab: (VaultTab) -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    val visibleTabs = VaultTab.entries

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val isExpanded = maxWidth >= 600.dp

        if (isExpanded && showBottomBar) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = ObsidianSurface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    visibleTabs.forEach { tab ->
                        val selected = activeTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab, selected),
                                    contentDescription = tabLabel(tab)
                                )
                            },
                            label = { Text(tabLabel(tab)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = StealthEmerald,
                                selectedTextColor = StealthEmerald,
                                indicatorColor = StealthEmeraldContainer,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
                Scaffold(
                    containerColor = ObsidianVoid,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = ObsidianCard,
                                contentColor = TextPrimary
                            )
                        }
                    }
                ) { innerPadding ->
                    content(Modifier.padding(innerPadding).fillMaxSize())
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = ObsidianVoid,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = if (showBottomBar) 82.dp else 12.dp)
                        ) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = ObsidianCard,
                                contentColor = TextPrimary
                            )
                        }
                    }
                ) { innerPadding ->
                    content(Modifier.padding(innerPadding).fillMaxSize())
                }

                // Sleek floating glassy pill Bottom Navigation Bar
                if (showBottomBar) {
                    FloatingGlassNavBar(
                        activeTab = activeTab,
                        onSelectTab = onSelectTab,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassNavBar(
    activeTab: VaultTab,
    onSelectTab: (VaultTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xEA171F2A), Color(0xF00E131B))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.16f), HairlineBorder)
                ),
                shape = RoundedCornerShape(30.dp)
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        VaultTab.entries.forEach { tab ->
            val selected = activeTab == tab
            val bg by animateColorAsState(
                targetValue = if (selected) StealthEmeraldContainer else Color.Transparent,
                label = "nav_bg"
            )
            val tint by animateColorAsState(
                targetValue = if (selected) StealthEmerald else TextMuted,
                label = "nav_tint"
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(bg)
                    .clickable { onSelectTab(tab) }
                    .testTag("nav_tab_${tab.name.lowercase()}")
                    .padding(horizontal = if (selected) 18.dp else 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tabLabel(tab),
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
                if (selected) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tabLabel(tab),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = tint,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun tabLabel(tab: VaultTab): String = when (tab) {
    VaultTab.VAULT -> "Vault"
    VaultTab.SCANNER -> "Hide Apps"
    VaultTab.DISGUISE -> "Disguise"
}

private fun tabIcon(tab: VaultTab, selected: Boolean) = when (tab) {
    VaultTab.VAULT -> if (selected) Icons.Filled.Shield else Icons.Outlined.Shield
    VaultTab.SCANNER -> if (selected) Icons.Filled.AddModerator else Icons.Outlined.AddModerator
    VaultTab.DISGUISE -> if (selected) Icons.Filled.Masks else Icons.Outlined.Masks
}
