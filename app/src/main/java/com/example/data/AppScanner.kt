package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val isGame: Boolean,
    val category: AppCategory
)

/**
 * Queries real installed launcher apps using Play-compliant <queries> manifest visibility.
 * Avoids QUERY_ALL_PACKAGES while listing all launchable games and apps on the device.
 */
class AppScanner(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private val iconCache = LruCache<String, Bitmap>(120)

    private val knownGameKeywords = listOf(
        "pubg", "bgmi", "freefire", "free.fire", "codm", "callofduty", "activision",
        "roblox", "minecraft", "mojang", "genshin", "mihoyo", "hoyoverse", "supercell",
        "clash", "brawl", "valorant", "riotgames", "fortnite", "epicgames", "amongus",
        "ludo", "candycrush", "subway", "temple", "asphalt", "gameloft", "ea.gp",
        "efootball", "fifa", "fc.mobile", "chess", "lichess", "stumble", "garena",
        "steam", "epic", "game", "arcade", "racing", "shooter", "craft", "battle"
    )

    private val knownSocialKeywords = listOf(
        "discord", "twitch", "whatsapp", "instagram", "telegram", "snapchat",
        "tiktok", "musically", "twitter", "facebook", "reddit", "youtube", "messenger",
        "signal", "kick"
    )

    suspend fun scanLaunchableApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val myPkg = context.packageName
        resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == myPkg) return@mapNotNull null
                val appInfo = info.activityInfo.applicationInfo
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifBlank { pkg }
                val isGame = detectIsGame(pkg, label, appInfo)
                val category = classifyCategory(pkg, label, appInfo, isGame)
                InstalledAppInfo(
                    packageName = pkg,
                    label = label,
                    isGame = isGame,
                    category = category
                )
            }
            .distinctBy { it.packageName }
            .sortedWith(compareByDescending<InstalledAppInfo> { it.isGame }.thenBy { it.label.lowercase() })
    }

    suspend fun loadAppIcon(packageName: String): Bitmap? = withContext(Dispatchers.IO) {
        iconCache.get(packageName)?.let { return@withContext it }
        try {
            val drawable = pm.getApplicationIcon(packageName)
            val bitmap = drawableToBitmap(drawable, 128)
            iconCache.put(packageName, bitmap)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    fun launchApp(packageName: String): Boolean {
        return try {
            val intent = pm.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openAppDetailsSettings(packageName: String): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openAppNotificationSettings(packageName: String): Boolean {
        return try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
            }.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openSecuritySettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openHomeLauncherSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun detectIsGame(pkg: String, label: String, appInfo: ApplicationInfo): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (appInfo.category == ApplicationInfo.CATEGORY_GAME) return true
        }
        @Suppress("DEPRECATION")
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) return true
        val lower = "$pkg ${label.lowercase()}"
        return knownGameKeywords.any { lower.contains(it) }
    }

    private fun classifyCategory(
        pkg: String,
        label: String,
        appInfo: ApplicationInfo,
        isGame: Boolean
    ): AppCategory {
        if (isGame) return AppCategory.GAMES
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (appInfo.category == ApplicationInfo.CATEGORY_SOCIAL) return AppCategory.SOCIAL
        }
        val lower = "$pkg ${label.lowercase()}"
        if (knownSocialKeywords.any { lower.contains(it) }) return AppCategory.SOCIAL
        return AppCategory.TOOLS
    }

    private fun drawableToBitmap(drawable: Drawable, targetSize: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, targetSize, targetSize, true)
        }
        val bitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
