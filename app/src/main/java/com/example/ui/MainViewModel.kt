package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.StealthVaultApp
import com.example.data.AppCategory
import com.example.data.CryptoUtils
import com.example.data.DisguiseIconMode
import com.example.data.HiddenAppEntity
import com.example.data.InstalledAppInfo
import com.example.data.LauncherTheme
import com.example.data.LockMode
import com.example.data.SecuritySettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class VaultTab {
    VAULT, SCANNER, DISGUISE
}

enum class SubPage {
    NONE, ANALYTICS, PLAYBOOK, LAUNCHER_THEMES
}

sealed interface AuthState {
    data object Loading : AuthState
    data object Onboarding : AuthState
    data object NeedsSetup : AuthState
    data object Locked : AuthState
    data class Unlocked(val isDecoy: Boolean) : AuthState
}

enum class UnlockResult {
    REAL_VAULT, DECOY_VAULT, INVALID
}

data class VaultUiState(
    val authState: AuthState = AuthState.Loading,
    val settings: SecuritySettings = SecuritySettings(),
    val hiddenApps: List<HiddenAppEntity> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val visibleLauncherApps: List<InstalledAppInfo> = emptyList(),
    val isScanning: Boolean = false,
    val activeTab: VaultTab = VaultTab.VAULT,
    val activeSubPage: SubPage = SubPage.NONE,
    val showIosLauncherPreview: Boolean = false,
    val vaultSearchQuery: String = "",
    val vaultFilter: AppCategory? = null,
    val scannerSearchQuery: String = "",
    val scannerGamesOnly: Boolean = false,
    val statusMessage: String? = null
) {
    val displayedHiddenApps: List<HiddenAppEntity>
        get() {
            if (authState is AuthState.Unlocked && authState.isDecoy) {
                return emptyList()
            }
            return hiddenApps.filter { app ->
                val matchesFilter = vaultFilter == null || app.category == vaultFilter.name
                val matchesQuery = vaultSearchQuery.isBlank() ||
                    app.displayName.contains(vaultSearchQuery, ignoreCase = true) ||
                    app.originalLabel.contains(vaultSearchQuery, ignoreCase = true)
                matchesFilter && matchesQuery
            }
        }

    val filteredScannerApps: List<InstalledAppInfo>
        get() = installedApps.filter { app ->
            val matchesGames = !scannerGamesOnly || app.isGame
            val matchesQuery = scannerSearchQuery.isBlank() ||
                app.label.contains(scannerSearchQuery, ignoreCase = true) ||
                app.packageName.contains(scannerSearchQuery, ignoreCase = true)
            matchesGames && matchesQuery
        }

    val hiddenPackageSet: Set<String>
        get() = hiddenApps.map { it.packageName }.toSet()

    val averageStealthScore: Int
        get() = if (hiddenApps.isEmpty()) 0 else hiddenApps.map { it.stealthPercent }.average().toInt()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as StealthVaultApp).container.repository

    private val _isUnlocked = MutableStateFlow(false)
    private val _isDecoy = MutableStateFlow(false)
    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _isScanning = MutableStateFlow(false)
    private val _activeTab = MutableStateFlow(VaultTab.VAULT)
    private val _activeSubPage = MutableStateFlow(SubPage.NONE)
    private val _showIosLauncher = MutableStateFlow(false)
    private val _vaultSearch = MutableStateFlow("")
    private val _vaultFilter = MutableStateFlow<AppCategory?>(null)
    private val _scannerSearch = MutableStateFlow("")
    private val _scannerGamesOnly = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _settingsLoaded = MutableStateFlow(false)

    private var backgroundedAtMillis: Long = 0L

    private val baseDataFlow = combine(
        repository.securitySettings,
        repository.hiddenApps,
        _installedApps,
        _isScanning
    ) { settings, hidden, installed, scanning ->
        _settingsLoaded.value = true
        val hiddenPkgs = hidden.map { it.packageName }.toSet()
        val visible = installed.filter { it.packageName !in hiddenPkgs }
        Quadruple(settings, hidden, installed, Pair(visible, scanning))
    }

    private val navAndFilterFlow = combine(
        _isUnlocked,
        _isDecoy,
        _activeTab,
        _activeSubPage,
        _showIosLauncher
    ) { unlocked, decoy, tab, subPage, iosLauncher ->
        NavState(unlocked, decoy, tab, subPage, iosLauncher)
    }

    private val queryFlow = combine(
        _vaultSearch,
        _vaultFilter,
        _scannerSearch,
        _scannerGamesOnly,
        _statusMessage
    ) { vSearch, vFilter, sSearch, gamesOnly, msg ->
        QueryState(vSearch, vFilter, sSearch, gamesOnly, msg)
    }

    val uiState: StateFlow<VaultUiState> = combine(
        baseDataFlow,
        navAndFilterFlow,
        queryFlow
    ) { data, nav, query ->
        val settings = data.first
        val auth = when {
            !_settingsLoaded.value -> AuthState.Loading
            !settings.isLockConfigured && !settings.hasSeenOnboarding -> AuthState.Onboarding
            !settings.isLockConfigured -> AuthState.NeedsSetup
            nav.unlocked -> AuthState.Unlocked(isDecoy = nav.decoy)
            else -> AuthState.Locked
        }
        VaultUiState(
            authState = auth,
            settings = settings,
            hiddenApps = data.second,
            installedApps = data.third,
            visibleLauncherApps = data.fourth.first,
            isScanning = data.fourth.second,
            activeTab = nav.tab,
            activeSubPage = nav.subPage,
            showIosLauncherPreview = nav.iosLauncher,
            vaultSearchQuery = query.vaultSearch,
            vaultFilter = query.vaultFilter,
            scannerSearchQuery = query.scannerSearch,
            scannerGamesOnly = query.scannerGamesOnly,
            statusMessage = query.message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VaultUiState()
    )

    init {
        refreshInstalledApps()
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.securityPreferences.setHasSeenOnboarding(true)
        }
    }

    fun setLauncherTheme(theme: LauncherTheme) {
        viewModelScope.launch {
            repository.securityPreferences.setLauncherTheme(theme)
            _statusMessage.value = "Launcher theme set to ${theme.title}"
        }
    }

    fun setDockGlassOpacity(opacity: Float) {
        viewModelScope.launch {
            repository.securityPreferences.setDockGlassOpacity(opacity)
        }
    }

    fun openSubPage(page: SubPage) {
        _activeSubPage.value = page
    }

    fun closeSubPage() {
        _activeSubPage.value = SubPage.NONE
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isScanning.value = true
            val scanned = repository.scanDeviceApps()
            _installedApps.value = scanned
            _isScanning.value = false
        }
    }

    suspend fun loadAppIcon(packageName: String): Bitmap? = repository.loadIcon(packageName)

    fun setupPrimaryLock(secret: String, mode: LockMode) {
        viewModelScope.launch {
            repository.securityPreferences.savePrimaryLock(secret, mode)
            _isDecoy.value = false
            _isUnlocked.value = true
            _statusMessage.value = "Vault sealed with ${if (mode == LockMode.PIN) "PIN" else "password"}"
        }
    }

    fun changePrimaryLock(secret: String, mode: LockMode) {
        viewModelScope.launch {
            repository.securityPreferences.savePrimaryLock(secret, mode)
            _statusMessage.value = "Vault lock updated"
        }
    }

    suspend fun verifySecret(candidate: String): UnlockResult = withContext(Dispatchers.Default) {
        val settings = uiState.value.settings
        if (candidate.isBlank()) return@withContext UnlockResult.INVALID
        if (CryptoUtils.verifySecret(candidate, settings.primarySecretHash)) {
            return@withContext UnlockResult.REAL_VAULT
        }
        if (settings.decoyPinHash.isNotBlank() &&
            CryptoUtils.verifySecret(candidate, settings.decoyPinHash)
        ) {
            return@withContext UnlockResult.DECOY_VAULT
        }
        UnlockResult.INVALID
    }

    fun applyUnlockResult(result: UnlockResult, exitLauncher: Boolean = true) {
        when (result) {
            UnlockResult.REAL_VAULT -> {
                _isDecoy.value = false
                _isUnlocked.value = true
                if (exitLauncher) _showIosLauncher.value = false
                _activeTab.value = VaultTab.VAULT
                _activeSubPage.value = SubPage.NONE
            }
            UnlockResult.DECOY_VAULT -> {
                _isDecoy.value = true
                _isUnlocked.value = true
                if (exitLauncher) _showIosLauncher.value = false
                _activeTab.value = VaultTab.VAULT
                _activeSubPage.value = SubPage.NONE
            }
            UnlockResult.INVALID -> Unit
        }
    }

    fun saveDecoyPin(pin: String) {
        viewModelScope.launch {
            repository.securityPreferences.saveDecoyPin(pin)
            _statusMessage.value = if (pin.isBlank()) "Decoy PIN removed" else "Decoy PIN saved"
        }
    }

    fun panicLock() {
        _isUnlocked.value = false
        _isDecoy.value = false
        _showIosLauncher.value = false
        _activeSubPage.value = SubPage.NONE
    }

    fun onAppBackgrounded() {
        backgroundedAtMillis = System.currentTimeMillis()
        val settings = uiState.value.settings
        if (settings.isLockConfigured && settings.autoLockDelaySeconds == 0) {
            _isUnlocked.value = false
            _isDecoy.value = false
            _activeSubPage.value = SubPage.NONE
        }
    }

    fun onAppForegrounded() {
        val settings = uiState.value.settings
        if (settings.isLockConfigured && _isUnlocked.value && backgroundedAtMillis > 0L) {
            val elapsedSec = (System.currentTimeMillis() - backgroundedAtMillis) / 1000L
            if (elapsedSec >= settings.autoLockDelaySeconds) {
                _isUnlocked.value = false
                _isDecoy.value = false
                _activeSubPage.value = SubPage.NONE
            }
        }
        backgroundedAtMillis = 0L
        refreshInstalledApps()
    }

    fun setTab(tab: VaultTab) {
        _activeSubPage.value = SubPage.NONE
        _activeTab.value = tab
    }

    fun openIosLauncher() {
        _showIosLauncher.value = true
    }

    fun closeIosLauncher() {
        _showIosLauncher.value = false
    }

    fun setVaultSearch(query: String) {
        _vaultSearch.value = query
    }

    fun setVaultFilter(category: AppCategory?) {
        _vaultFilter.value = category
    }

    fun setScannerSearch(query: String) {
        _scannerSearch.value = query
    }

    fun setScannerGamesOnly(onlyGames: Boolean) {
        _scannerGamesOnly.value = onlyGames
    }

    fun toggleHideApp(app: InstalledAppInfo) {
        viewModelScope.launch {
            if (app.packageName in uiState.value.hiddenPackageSet) {
                repository.unhideApp(app.packageName)
                _statusMessage.value = "${app.label} unhidden"
            } else {
                repository.hideApp(app)
                _statusMessage.value = "${app.label} hidden from launcher & search"
            }
        }
    }

    fun unhideByPackage(packageName: String, name: String) {
        viewModelScope.launch {
            repository.unhideApp(packageName)
            _statusMessage.value = "$name removed from vault"
        }
    }

    fun updateChecklist(
        packageName: String,
        removedHome: Boolean,
        muted: Boolean,
        hiddenSearch: Boolean
    ) {
        viewModelScope.launch {
            repository.updateChecklist(packageName, removedHome, muted, hiddenSearch)
        }
    }

    fun updateAliasAndNote(packageName: String, alias: String, note: String) {
        viewModelScope.launch {
            repository.updateAliasAndNote(packageName, alias, note)
            _statusMessage.value = "Stealth alias saved"
        }
    }

    fun launchApp(packageName: String) {
        viewModelScope.launch {
            val ok = repository.launchHiddenApp(packageName)
            if (!ok) {
                _statusMessage.value = "App could not be launched (may be disabled or uninstalled)"
            }
        }
    }

    fun openAppDetails(packageName: String) {
        if (!repository.openAppDetails(packageName)) {
            _statusMessage.value = "Unable to open system app settings"
        }
    }

    fun openNotificationSettings(packageName: String) {
        if (!repository.openNotificationSettings(packageName)) {
            _statusMessage.value = "Unable to open notification settings"
        }
    }

    fun openSecuritySettings() {
        if (!repository.openSecuritySettings()) {
            _statusMessage.value = "Unable to open system security settings"
        }
    }

    fun openHomeSettings() {
        if (!repository.openHomeSettings()) {
            _statusMessage.value = "Select StealthVault in Android Settings → Default Apps → Home"
        }
    }

    fun showStatus(message: String) {
        _statusMessage.value = message
    }

    fun setCalculatorCover(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled && uiState.value.settings.lockMode == LockMode.PASSWORD) {
                _statusMessage.value = "Switch to numeric PIN to enable Calculator Cover"
                return@launch
            }
            repository.securityPreferences.setCalculatorCoverEnabled(enabled)
        }
    }

    fun setFlagSecure(enabled: Boolean) {
        viewModelScope.launch {
            repository.securityPreferences.setFlagSecureEnabled(enabled)
            _statusMessage.value = if (enabled) {
                "Screenshots & Recents preview blocked"
            } else {
                "Recents preview allowed"
            }
        }
    }

    fun setAutoLockDelay(seconds: Int) {
        viewModelScope.launch {
            repository.securityPreferences.setAutoLockDelaySeconds(seconds)
        }
    }

    fun applyDisguiseMode(mode: DisguiseIconMode) {
        viewModelScope.launch {
            repository.applyDisguiseMode(mode)
            _statusMessage.value = when (mode) {
                DisguiseIconMode.DEFAULT -> "Launcher icon set to StealthVault"
                DisguiseIconMode.CALCULATOR -> "Launcher icon disguised as Calculator"
                DisguiseIconMode.NOTES -> "Launcher icon disguised as QuickNotes"
                DisguiseIconMode.TOTAL_HIDE -> "App icon removed from drawer & search. Reopen via *#*#7788#*#* or Settings."
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
private data class NavState(
    val unlocked: Boolean,
    val decoy: Boolean,
    val tab: VaultTab,
    val subPage: SubPage,
    val iosLauncher: Boolean
)
private data class QueryState(
    val vaultSearch: String,
    val vaultFilter: AppCategory?,
    val scannerSearch: String,
    val scannerGamesOnly: Boolean,
    val message: String?
)
