package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vaultDataStore by preferencesDataStore(name = "stealth_vault_prefs")

enum class LockMode {
    PIN, PASSWORD
}

enum class DisguiseIconMode(val title: String) {
    DEFAULT("StealthVault"),
    CALCULATOR("Calculator"),
    NOTES("QuickNotes"),
    TOTAL_HIDE("Total Hide")
}

enum class LauncherTheme(val title: String, val subtitle: String) {
    TITANIUM("Desert Titanium", "Signature liquid glass wallpaper"),
    EMERALD("Obsidian Emerald", "Stealth tactical green aurora"),
    SAPPHIRE("Midnight Sapphire", "Deep cobalt flagship glass"),
    CRIMSON("Phantom Crimson", "Dark esport ember sheen")
}

data class SecuritySettings(
    val isLockConfigured: Boolean = false,
    val primarySecretHash: String = "",
    val decoyPinHash: String = "",
    val lockMode: LockMode = LockMode.PIN,
    val calculatorCoverEnabled: Boolean = true,
    val flagSecureEnabled: Boolean = true,
    val autoLockDelaySeconds: Int = 0, // 0 = immediate on background
    val disguiseIconMode: DisguiseIconMode = DisguiseIconMode.DEFAULT,
    val isSetupComplete: Boolean = false,
    val hasSeenOnboarding: Boolean = false,
    val launcherTheme: LauncherTheme = LauncherTheme.TITANIUM,
    val dockGlassOpacity: Float = 0.22f
)

class SecurityPreferences(private val context: Context) {
    private object Keys {
        val PRIMARY_HASH = stringPreferencesKey("primary_secret_hash")
        val DECOY_HASH = stringPreferencesKey("decoy_pin_hash")
        val LOCK_MODE = stringPreferencesKey("lock_mode")
        val CALC_COVER = booleanPreferencesKey("calc_cover_enabled")
        val FLAG_SECURE = booleanPreferencesKey("flag_secure_enabled")
        val AUTO_LOCK_SECONDS = intPreferencesKey("auto_lock_seconds")
        val DISGUISE_MODE = stringPreferencesKey("disguise_icon_mode")
        val SETUP_COMPLETE = booleanPreferencesKey("setup_complete")
        val SEEN_ONBOARDING = booleanPreferencesKey("seen_onboarding")
        val LAUNCHER_THEME = stringPreferencesKey("launcher_theme")
        val DOCK_OPACITY = floatPreferencesKey("dock_glass_opacity")
    }

    val settingsFlow: Flow<SecuritySettings> = context.vaultDataStore.data.map { prefs ->
        val primaryHash = prefs[Keys.PRIMARY_HASH].orEmpty()
        val modeRaw = prefs[Keys.LOCK_MODE] ?: LockMode.PIN.name
        val iconRaw = prefs[Keys.DISGUISE_MODE] ?: DisguiseIconMode.DEFAULT.name
        val themeRaw = prefs[Keys.LAUNCHER_THEME] ?: LauncherTheme.TITANIUM.name
        SecuritySettings(
            isLockConfigured = primaryHash.isNotBlank(),
            primarySecretHash = primaryHash,
            decoyPinHash = prefs[Keys.DECOY_HASH].orEmpty(),
            lockMode = runCatching { LockMode.valueOf(modeRaw) }.getOrDefault(LockMode.PIN),
            calculatorCoverEnabled = prefs[Keys.CALC_COVER] ?: true,
            flagSecureEnabled = prefs[Keys.FLAG_SECURE] ?: true,
            autoLockDelaySeconds = prefs[Keys.AUTO_LOCK_SECONDS] ?: 0,
            disguiseIconMode = runCatching { DisguiseIconMode.valueOf(iconRaw) }
                .getOrDefault(DisguiseIconMode.DEFAULT),
            isSetupComplete = prefs[Keys.SETUP_COMPLETE] ?: false,
            hasSeenOnboarding = prefs[Keys.SEEN_ONBOARDING] ?: false,
            launcherTheme = runCatching { LauncherTheme.valueOf(themeRaw) }
                .getOrDefault(LauncherTheme.TITANIUM),
            dockGlassOpacity = (prefs[Keys.DOCK_OPACITY] ?: 0.22f).coerceIn(0.08f, 0.45f)
        )
    }

    suspend fun savePrimaryLock(secret: String, mode: LockMode) {
        val hashed = CryptoUtils.hashSecret(secret)
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.PRIMARY_HASH] = hashed
            prefs[Keys.LOCK_MODE] = mode.name
            prefs[Keys.SETUP_COMPLETE] = true
            prefs[Keys.SEEN_ONBOARDING] = true
            if (mode == LockMode.PASSWORD) {
                prefs[Keys.CALC_COVER] = false
            }
        }
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.SEEN_ONBOARDING] = seen
        }
    }

    suspend fun setLauncherTheme(theme: LauncherTheme) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.LAUNCHER_THEME] = theme.name
        }
    }

    suspend fun setDockGlassOpacity(opacity: Float) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.DOCK_OPACITY] = opacity.coerceIn(0.08f, 0.45f)
        }
    }

    suspend fun saveDecoyPin(pin: String) {
        context.vaultDataStore.edit { prefs ->
            if (pin.isBlank()) {
                prefs.remove(Keys.DECOY_HASH)
            } else {
                prefs[Keys.DECOY_HASH] = CryptoUtils.hashSecret(pin)
            }
        }
    }

    suspend fun setCalculatorCoverEnabled(enabled: Boolean) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.CALC_COVER] = enabled
        }
    }

    suspend fun setFlagSecureEnabled(enabled: Boolean) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.FLAG_SECURE] = enabled
        }
    }

    suspend fun setAutoLockDelaySeconds(seconds: Int) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.AUTO_LOCK_SECONDS] = seconds
        }
    }

    suspend fun setDisguiseIconMode(mode: DisguiseIconMode) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.DISGUISE_MODE] = mode.name
        }
    }
}
