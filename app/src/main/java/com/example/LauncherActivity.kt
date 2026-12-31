package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.UnlockResult
import com.example.ui.screens.IosLauncherScreen
import com.example.ui.theme.StealthVaultTheme

/**
 * Real Android Default Home Launcher Activity (iPhone 17 Pro Max style Liquid Glass Launcher).
 * Completely excludes all hidden apps from Home Screen, App Library, and Spotlight Search.
 * Typing the Vault PIN/Password in Spotlight Search opens StealthVault immediately.
 */
class LauncherActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            StealthVaultTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                IosLauncherScreen(
                    visibleApps = state.visibleLauncherApps,
                    loadIcon = { pkg -> viewModel.loadAppIcon(pkg) },
                    onLaunchApp = { pkg -> viewModel.launchApp(pkg) },
                    onHideAppRequest = { app -> viewModel.toggleHideApp(app) },
                    onOpenAppInfo = { pkg -> viewModel.openAppDetails(pkg) },
                    onVerifySecret = { candidate -> viewModel.verifySecret(candidate) },
                    onSecretUnlocked = { result ->
                        // Open MainActivity directly into unlocked StealthVault (or Decoy)
                        val intent = Intent(this, MainActivity::class.java).apply {
                            putExtra(
                                MainActivity.EXTRA_UNLOCK_MODE,
                                if (result == UnlockResult.DECOY_VAULT) "DECOY" else "REAL"
                            )
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                        startActivity(intent)
                    },
                    onExitPreview = null,
                    launcherTheme = state.settings.launcherTheme,
                    dockGlassOpacity = state.settings.dockGlassOpacity
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshInstalledApps()
    }
}
