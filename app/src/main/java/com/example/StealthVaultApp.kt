package com.example

import android.app.Application
import com.example.data.AppScanner
import com.example.data.SecurityPreferences
import com.example.data.VaultDatabase
import com.example.data.VaultRepository
import com.example.stealth.LauncherDisguiseManager

class AppContainer(application: Application) {
    private val database by lazy { VaultDatabase.getInstance(application) }
    private val securityPreferences by lazy { SecurityPreferences(application) }
    private val appScanner by lazy { AppScanner(application) }
    private val disguiseManager by lazy { LauncherDisguiseManager(application) }

    val repository by lazy {
        VaultRepository(
            dao = database.vaultDao(),
            securityPreferences = securityPreferences,
            scanner = appScanner,
            disguiseManager = disguiseManager
        )
    }
}

class StealthVaultApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
