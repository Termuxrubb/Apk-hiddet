package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HiddenAppEntity
import com.example.data.LauncherTheme
import com.example.ui.components.AppIconView
import com.example.ui.components.StealthScoreRing
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PanicCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.StealthEmerald
import com.example.ui.theme.StealthEmeraldContainer
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
private fun SubPageTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianCard)
                .border(0.8.dp, HairlineBorder, RoundedCornerShape(14.dp))
                .testTag("subpage_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
        }
    }
}

/**
 * Page 1: Gaming Vault Activity & Stealth Analytics (Canvas bars + real Room stats)
 */
@Composable
fun AnalyticsStatsPage(
    hiddenApps: List<HiddenAppEntity>,
    averageStealthScore: Int,
    loadIcon: suspend (String) -> Bitmap?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val totalLaunches = hiddenApps.sumOf { it.launchCount }
    val fullyStealthCount = hiddenApps.count { it.stealthPercent == 100 }
    val gamesCount = hiddenApps.count { it.isGame }
    val sortedByLaunches = hiddenApps.sortedByDescending { it.launchCount }
    val maxLaunch = (sortedByLaunches.firstOrNull()?.launchCount ?: 1).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            SubPageTopBar(
                title = "Vault Analytics",
                subtitle = "Stealth coverage & hidden game launches",
                onBack = onBack
            )
        }

        // Top KPI Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("HIDDEN", "${hiddenApps.size}", StealthEmerald, Modifier.weight(1f))
                StatTile("GAMES", "$gamesCount", TacticalCyan, Modifier.weight(1f))
                StatTile("LAUNCHES", "$totalLaunches", SignalAmber, Modifier.weight(1f))
            }
        }

        // Stealth Health Card
        item {
            Surface(
                color = ObsidianCard,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(0.8.dp, HairlineBorder, RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Overall Stealth Health",
                            style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (hiddenApps.isEmpty()) {
                                "Hide games to start tracking real stealth protection."
                            } else {
                                "$fullyStealthCount of ${hiddenApps.size} apps completed the full 100% OS-hide checklist."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    StealthScoreRing(percent = averageStealthScore, size = 78.dp, strokeWidth = 7.dp)
                }
            }
        }

        // Canvas Stealth Breakdown Bars
        item {
            val total = hiddenApps.size.coerceAtLeast(1)
            val removedRatio = hiddenApps.count { it.checklistRemovedFromHome }.toFloat() / total
            val mutedRatio = hiddenApps.count { it.checklistNotificationsMuted }.toFloat() / total
            val osHiddenRatio = hiddenApps.count { it.checklistHiddenInOsSearch }.toFloat() / total

            Surface(
                color = ObsidianCard,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(0.8.dp, HairlineBorder, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "PROTECTION LAYERS",
                        style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                    )
                    CoverageBar("Locked in StealthVault", if (hiddenApps.isEmpty()) 0f else 1f, StealthEmerald)
                    CoverageBar("Removed from Default Home", removedRatio, TacticalCyan)
                    CoverageBar("Notifications Muted", mutedRatio, SignalAmber)
                    CoverageBar("OS Private Space / Search Hide", osHiddenRatio, PanicCrimson)
                }
            }
        }

        if (sortedByLaunches.isNotEmpty()) {
            item {
                Text(
                    text = "HIDDEN GAME ACTIVITY",
                    style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(start = 4.dp, top = 4.dp)
                )
            }
            items(sortedByLaunches, key = { it.packageName }) { app ->
                val ratio = app.launchCount.toFloat() / maxLaunch.toFloat()
                Surface(
                    color = ObsidianCard,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .border(0.8.dp, HairlineBorder, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconView(
                            packageName = app.packageName,
                            fallbackLabel = app.originalLabel,
                            loadIcon = loadIcon,
                            size = 44.dp,
                            cornerRadius = 12.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = app.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${app.launchCount} plays",
                                    style = MaterialTheme.typography.labelMedium.copy(color = StealthEmerald)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                            ) {
                                drawRoundRect(
                                    color = ObsidianCardElevated,
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(listOf(StealthEmerald, TacticalCyan)),
                                    size = Size(size.width * ratio.coerceAtLeast(0.03f), size.height),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.border(0.8.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = accent))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun CoverageBar(label: String, ratio: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
            Text(
                "${(ratio * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium.copy(color = color)
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            drawRoundRect(
                color = ObsidianCardElevated,
                cornerRadius = CornerRadius(12f, 12f)
            )
            if (ratio > 0f) {
                drawRoundRect(
                    color = color,
                    size = Size(size.width * ratio.coerceIn(0f, 1f), size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
        }
    }
}

/**
 * Page 2: Zero-Trace Stealth Playbook Page
 */
@Composable
fun StealthPlaybookPage(
    onOpenHomeSettings: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onOpenIosLauncher: () -> Unit,
    onCopiedMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    fun copyText(label: String, value: String) {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, value))
        onCopiedMessage("Copied $value")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            SubPageTopBar(
                title = "Stealth Playbook",
                subtitle = "Step-by-step zero-trace hiding guide",
                onBack = onBack
            )
        }

        item {
            PlaybookStepCard(
                step = "01",
                title = "Set iPhone 17 Pro Max Launcher",
                body = "Make StealthVault's Liquid Glass Launcher your default Home app so hidden games disappear from Home Screen, App Library & Spotlight Search.",
                icon = Icons.Filled.PhoneIphone,
                accent = TacticalCyan,
                actionLabel = "Set Default Home",
                onAction = onOpenHomeSettings
            )
        }

        item {
            PlaybookStepCard(
                step = "02",
                title = "Silence Game Notifications",
                body = "Open each hidden game inside Vault → Mute Notif so clan invites, match alerts, and updates never leak on the lockscreen.",
                icon = Icons.Filled.NotificationsOff,
                accent = SignalAmber,
                actionLabel = "Open Launcher",
                onAction = onOpenIosLauncher
            )
        }

        item {
            PlaybookStepCard(
                step = "03",
                title = "Hide from Android Settings & Search",
                body = "Android prevents third-party apps from removing other apps from System Settings → Apps. Use Android 15 Private Space, Samsung Secure Folder, or Xiaomi Hidden Apps for complete OS-level invisibility.",
                icon = Icons.Filled.Security,
                accent = StealthEmerald,
                actionLabel = "Open Security Settings",
                onAction = onOpenSecuritySettings
            )
        }

        item {
            Surface(
                color = ObsidianCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(0.8.dp, PanicCrimson.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PanicCrimson.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Dialpad, contentDescription = null, tint = PanicCrimson)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Recovery Codes (Total Hide)", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                            Text("Keep these handy if you hide the app icon", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { copyText("Dialer Code", "*#*#7788#*#*") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("*#*#7788#*#*")
                        }
                        OutlinedButton(
                            onClick = { copyText("Deep Link", "stealthvault://open") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Link")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybookStepCard(
    step: String,
    title: String,
    body: String,
    icon: ImageVector,
    accent: Color,
    actionLabel: String,
    onAction: () -> Unit
) {
    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .border(0.8.dp, HairlineBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = step,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = accent,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                    modifier = Modifier.weight(1f)
                )
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(body, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent.copy(alpha = 0.18f),
                    contentColor = accent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Page 3: iPhone 17 Pro Max Launcher Theme & Glass Studio
 */
@Composable
fun LauncherThemesPage(
    activeTheme: LauncherTheme,
    dockOpacity: Float,
    onSelectTheme: (LauncherTheme) -> Unit,
    onDockOpacityChange: (Float) -> Unit,
    onOpenLauncher: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            SubPageTopBar(
                title = "Launcher Studio",
                subtitle = "Customize your iPhone 17 Pro Max look",
                onBack = onBack
            )
        }

        items(LauncherTheme.entries) { theme ->
            val selected = theme == activeTheme
            ThemePreviewCard(
                theme = theme,
                selected = selected,
                onClick = { onSelectTheme(theme) }
            )
        }

        item {
            Surface(
                color = ObsidianCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(0.8.dp, HairlineBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Dock Liquid Glass Frost",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                        )
                        Text(
                            text = "${(dockOpacity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(color = TacticalCyan)
                        )
                    }
                    Slider(
                        value = dockOpacity,
                        onValueChange = onDockOpacityChange,
                        valueRange = 0.08f..0.45f,
                        colors = SliderDefaults.colors(
                            thumbColor = TacticalCyan,
                            activeTrackColor = TacticalCyan,
                            inactiveTrackColor = ObsidianCardElevated
                        )
                    )
                }
            }
        }

        item {
            Button(
                onClick = onOpenLauncher,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StealthEmerald,
                    contentColor = OnEmerald
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .height(54.dp)
                    .testTag("themes_preview_launcher_btn")
            ) {
                Icon(Icons.Filled.PhoneIphone, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Preview iPhone 17 Pro Max Launcher", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    theme: LauncherTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_iphone_wallpaper)
    } else null

    Surface(
        onClick = onClick,
        color = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .border(
                width = if (selected) 1.5.dp else 0.8.dp,
                color = if (selected) StealthEmerald else HairlineBorder,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 58.dp, height = 84.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            ) {
                if (theme == LauncherTheme.TITANIUM) {
                    AsyncImage(
                        model = R.drawable.img_iphone_wallpaper,
                        contentDescription = theme.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(launcherThemeBrush(theme))
                    )
                }
                // Miniature Dynamic Island pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                        .size(width = 20.dp, height = 5.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.85f))
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(theme.title, style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                Text(theme.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected",
                    tint = StealthEmerald,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

fun launcherThemeBrush(theme: LauncherTheme): Brush = when (theme) {
    LauncherTheme.TITANIUM -> Brush.verticalGradient(
        listOf(Color(0xFF0A0D12), Color(0xFF141B24), Color(0xFF06080C))
    )
    LauncherTheme.EMERALD -> Brush.linearGradient(
        listOf(Color(0xFF051310), Color(0xFF0B3A2D), Color(0xFF051621), Color(0xFF04080B))
    )
    LauncherTheme.SAPPHIRE -> Brush.linearGradient(
        listOf(Color(0xFF060A18), Color(0xFF0F2958), Color(0xFF0B1933), Color(0xFF04070D))
    )
    LauncherTheme.CRIMSON -> Brush.linearGradient(
        listOf(Color(0xFF14060A), Color(0xFF44111E), Color(0xFF1B0B1A), Color(0xFF060508))
    )
}
