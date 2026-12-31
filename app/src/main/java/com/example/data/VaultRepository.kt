package com.example.data

import android.graphics.Bitmap
import com.example.stealth.LauncherDisguiseManager
import kotlinx.coroutines.flow.Flow

class VaultRepository(
    private val dao: VaultDao,
    val securityPreferences: SecurityPreferences,
    private val scanner: AppScanner,
    private val disguiseManager: LauncherDisguiseManager
) {
    val hiddenApps: Flow<List<HiddenAppEntity>> = dao.observeAllHiddenApps()
    val securitySettings: Flow<SecuritySettings> = securityPreferences.settingsFlow

    suspend fun hideApp(app: InstalledAppInfo) {
        dao.insertApp(
            HiddenAppEntity(
                packageName = app.packageName,
                originalLabel = app.label,
                isGame = app.isGame,
                category = app.category.name
            )
        )
    }

    suspend fun unhideApp(packageName: String) {
        dao.deleteByPackage(packageName)
    }

    suspend fun updateChecklist(
        packageName: String,
        removedHome: Boolean,
        muted: Boolean,
        hiddenSearch: Boolean
    ) {
        dao.updateChecklist(packageName, removedHome, muted, hiddenSearch)
    }

    suspend fun updateAliasAndNote(packageName: String, alias: String, note: String) {
        dao.updateAliasAndNote(packageName, alias.trim(), note.trim())
    }

    suspend fun launchHiddenApp(packageName: String): Boolean {
        val launched = scanner.launchApp(packageName)
        if (launched) {
            dao.recordLaunch(packageName, System.currentTimeMillis())
        }
        return launched
    }

    suspend fun scanDeviceApps(): List<InstalledAppInfo> = scanner.scanLaunchableApps()

    suspend fun loadIcon(packageName: String): Bitmap? = scanner.loadAppIcon(packageName)

    fun openAppDetails(packageName: String): Boolean = scanner.openAppDetailsSettings(packageName)

    fun openNotificationSettings(packageName: String): Boolean =
        scanner.openAppNotificationSettings(packageName)

    fun openSecuritySettings(): Boolean = scanner.openSecuritySettings()

    fun openHomeSettings(): Boolean = scanner.openHomeLauncherSettings()

    suspend fun applyDisguiseMode(mode: DisguiseIconMode) {
        disguiseManager.applyMode(mode)
        securityPreferences.setDisguiseIconMode(mode)
    }
}
