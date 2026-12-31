package com.example.ui.screens

import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.os.BatteryManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppCategory
import com.example.data.InstalledAppInfo
import com.example.data.LauncherTheme
import com.example.ui.UnlockResult
import com.example.ui.components.AppIconView
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StealthEmerald
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

/**
 * iPhone 17 Pro Max style Liquid Glass Home Launcher.
 * - Completely excludes all hidden apps from Home Screen, App Library, and Spotlight Search.
 * - Features interactive Dynamic Island, frosted glass Clock widget, 4-column squircle grid,
 *   frosted bottom dock, App Library page, and Spotlight Search with secret PIN unlock!
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun IosLauncherScreen(
    visibleApps: List<InstalledAppInfo>,
    loadIcon: suspend (String) -> Bitmap?,
    onLaunchApp: (String) -> Unit,
    onHideAppRequest: (InstalledAppInfo) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onVerifySecret: suspend (String) -> UnlockResult,
    onSecretUnlocked: (UnlockResult) -> Unit,
    onExitPreview: (() -> Unit)? = null,
    launcherTheme: LauncherTheme = LauncherTheme.TITANIUM,
    dockGlassOpacity: Float = 0.22f
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showSpotlight by remember { mutableStateOf(false) }
    var spotlightQuery by remember { mutableStateOf("") }
    var islandExpanded by remember { mutableStateOf(false) }
    var contextMenuApp by remember { mutableStateOf<InstalledAppInfo?>(null) }

    // Live clock state
    var currentTime by remember { mutableStateOf(formatTime()) }
    var currentDate by remember { mutableStateOf(formatDate()) }
    var batteryPercent by remember { mutableIntStateOf(readBatteryPercent(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatTime()
            currentDate = formatDate()
            batteryPercent = readBatteryPercent(context)
            delay(15_000L)
        }
    }

    // Reserve up to 4 dock apps (pick common launcher utilities first, never hidden apps)
    val dockApps = remember(visibleApps) {
        val preferred = listOf("phone", "dialer", "message", "chrome", "browser", "camera", "settings")
        val picked = mutableListOf<InstalledAppInfo>()
        for (kw in preferred) {
            val match = visibleApps.firstOrNull { app ->
                app !in picked && (
                    app.packageName.contains(kw, ignoreCase = true) ||
                        app.label.contains(kw, ignoreCase = true)
                    )
            }
            if (match != null && picked.size < 4) picked.add(match)
        }
        visibleApps.filter { it !in picked }.take(4 - picked.size).forEach { picked.add(it) }
        picked
    }

    val pagedApps = remember(visibleApps, dockApps) {
        val dockPkgs = dockApps.map { it.packageName }.toSet()
        visibleApps.filter { it.packageName !in dockPkgs }
    }

    // Page 0 has 12 slots (clock widget at top), subsequent pages have 20 slots, last page = App Library
    val firstPageApps = remember(pagedApps) { pagedApps.take(12) }
    val remainingApps = remember(pagedApps) { if (pagedApps.size > 12) pagedApps.drop(12) else emptyList() }
    val extraPageCount = remember(remainingApps) { ceil(remainingApps.size / 20.0).toInt() }
    val totalPages = 1 + extraPageCount + 1 // Page 0 + extra pages + App Library

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

    // Handle back button smoothly
    BackHandler(enabled = showSpotlight || islandExpanded || contextMenuApp != null || onExitPreview != null) {
        when {
            contextMenuApp != null -> contextMenuApp = null
            showSpotlight -> {
                showSpotlight = false
                spotlightQuery = ""
            }
            islandExpanded -> islandExpanded = false
            onExitPreview != null -> onExitPreview()
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_iphone_wallpaper)
    } else null

    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        // 1. Full-bleed wallpaper matching selected LauncherTheme
        if (launcherTheme == LauncherTheme.TITANIUM) {
            AsyncImage(
                model = R.drawable.img_iphone_wallpaper,
                contentDescription = "Launcher Wallpaper",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(launcherThemeBrush(launcherTheme))
            )
        }

        // Soft ambient vignette for icon legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x5504060A),
                            Color(0x1804060A),
                            Color(0x6604060A)
                        )
                    )
                )
        )

        // 2. Main Launcher Column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Dynamic Island Pill
            DynamicIslandHeader(
                timeText = currentTime,
                batteryPercent = batteryPercent,
                expanded = islandExpanded,
                showExitButton = onExitPreview != null,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    islandExpanded = !islandExpanded
                },
                onOpenSearch = {
                    islandExpanded = false
                    showSpotlight = true
                },
                onExitPreview = onExitPreview
            )

            // Pager for Home Screen Pages + App Library
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when {
                    page == 0 -> HomeFirstPage(
                        dateText = currentDate,
                        timeText = currentTime,
                        batteryPercent = batteryPercent,
                        apps = firstPageApps,
                        loadIcon = loadIcon,
                        onAppClick = onLaunchApp,
                        onAppLongPress = { app ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            contextMenuApp = app
                        }
                    )
                    page == totalPages - 1 -> AppLibraryPage(
                        apps = visibleApps,
                        loadIcon = loadIcon,
                        onAppClick = onLaunchApp,
                        onAppLongPress = { app ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            contextMenuApp = app
                        },
                        onSearchTap = { showSpotlight = true }
                    )
                    else -> {
                        val offset = (page - 1) * 20
                        val chunk = remainingApps.drop(offset).take(20)
                        StandardAppGridPage(
                            apps = chunk,
                            loadIcon = loadIcon,
                            onAppClick = onLaunchApp,
                            onAppLongPress = { app ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                contextMenuApp = app
                            }
                        )
                    }
                }
            }

            // Frosted Glass Search Pill (like iOS Spotlight trigger above dock)
            Row(
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(
                        width = 0.8.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.38f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        ),
                        shape = RoundedCornerShape(50)
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showSpotlight = true
                    }
                    .testTag("ios_spotlight_pill")
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.92f),
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            // Page indicator dots
            Row(
                modifier = Modifier.padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(totalPages) { index ->
                    val isSelected = pagerState.currentPage == index
                    val isLibrary = index == totalPages - 1
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Color.White
                                else Color.White.copy(alpha = if (isLibrary) 0.5f else 0.32f)
                            )
                    )
                }
            }

            // Frosted Liquid Glass Bottom Dock
            LiquidGlassDock(
                dockApps = dockApps,
                glassOpacity = dockGlassOpacity,
                loadIcon = loadIcon,
                onAppClick = onLaunchApp,
                onAppLongPress = { app ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    contextMenuApp = app
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 3. Spotlight Search Overlay (HIDDEN APPS ARE 100% ABSENT — Typing PIN unlocks Vault!)
        AnimatedVisibility(
            visible = showSpotlight,
            enter = fadeIn(spring()) + scaleIn(initialScale = 0.96f),
            exit = fadeOut(spring()) + scaleOut(targetScale = 0.96f)
        ) {
            SpotlightSearchOverlay(
                query = spotlightQuery,
                onQueryChange = { newValue ->
                    spotlightQuery = newValue
                },
                visibleApps = visibleApps,
                loadIcon = loadIcon,
                onLaunchApp = { pkg ->
                    showSpotlight = false
                    spotlightQuery = ""
                    onLaunchApp(pkg)
                },
                onSubmitSearch = { candidate ->
                    scope.launch {
                        val result = onVerifySecret(candidate.trim())
                        if (result != UnlockResult.INVALID) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showSpotlight = false
                            spotlightQuery = ""
                            onSecretUnlocked(result)
                        }
                    }
                },
                onDismiss = {
                    showSpotlight = false
                    spotlightQuery = ""
                }
            )
        }

        // 4. Long-Press Frosted App Context Menu
        AnimatedVisibility(
            visible = contextMenuApp != null,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            contextMenuApp?.let { app ->
                AppContextMenuOverlay(
                    app = app,
                    loadIcon = loadIcon,
                    onOpen = {
                        contextMenuApp = null
                        onLaunchApp(app.packageName)
                    },
                    onHide = {
                        contextMenuApp = null
                        onHideAppRequest(app)
                    },
                    onAppInfo = {
                        contextMenuApp = null
                        onOpenAppInfo(app.packageName)
                    },
                    onDismiss = { contextMenuApp = null }
                )
            }
        }
    }
}

@Composable
private fun DynamicIslandHeader(
    timeText: String,
    batteryPercent: Int,
    expanded: Boolean,
    showExitButton: Boolean,
    onToggleExpand: () -> Unit,
    onOpenSearch: () -> Unit,
    onExitPreview: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.labelLarge.copy(
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        )

        // Interactive Dynamic Island capsule
        Box(
            modifier = Modifier
                .animateContentSize(animationSpec = spring(dampingRatio = 0.72f, stiffness = 350f))
                .clip(RoundedCornerShape(if (expanded) 26.dp else 50.dp))
                .background(Color(0xF005070B))
                .border(
                    width = 0.8.dp,
                    color = Color.White.copy(alpha = if (expanded) 0.22f else 0.12f),
                    shape = RoundedCornerShape(if (expanded) 26.dp else 50.dp)
                )
                .clickable { onToggleExpand() }
                .testTag("dynamic_island")
                .padding(
                    horizontal = if (expanded) 16.dp else 14.dp,
                    vertical = if (expanded) 10.dp else 7.dp
                )
        ) {
            if (!expanded) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(StealthEmerald)
                    )
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1A222D))
                    )
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF172636))
                            .border(1.dp, Color(0xFF2B4861), CircleShape)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = StealthEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Focus Active",
                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Spotlight", color = Color.White, fontSize = 12.sp)
                        }
                        if (showExitButton && onExitPreview != null) {
                            TextButton(
                                onClick = onExitPreview,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(StealthEmerald.copy(alpha = 0.22f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowBackIosNew,
                                    contentDescription = null,
                                    tint = StealthEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Vault", color = StealthEmerald, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Right status battery
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (batteryPercent > 90) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryStd,
                contentDescription = "Battery",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$batteryPercent%",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun HomeFirstPage(
    dateText: String,
    timeText: String,
    batteryPercent: Int,
    apps: List<InstalledAppInfo>,
    loadIcon: suspend (String) -> Bitmap?,
    onAppClick: (String) -> Unit,
    onAppLongPress: (InstalledAppInfo) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Liquid Glass Signature Clock & Focus Widget
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0.06f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.36f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = dateText.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.72f),
                        letterSpacing = 1.2.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = Color.White,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1.5).sp
                    )
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(StealthEmerald)
                    )
                    Text(
                        text = "Titanium",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                    )
                }
                Text(
                    text = "Battery $batteryPercent%",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.78f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4-Column Squircle App Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                IosAppIconTile(
                    app = app,
                    loadIcon = loadIcon,
                    onClick = { onAppClick(app.packageName) },
                    onLongPress = { onAppLongPress(app) }
                )
            }
        }
    }
}

@Composable
private fun StandardAppGridPage(
    apps: List<InstalledAppInfo>,
    loadIcon: suspend (String) -> Bitmap?,
    onAppClick: (String) -> Unit,
    onAppLongPress: (InstalledAppInfo) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(apps, key = { it.packageName }) { app ->
            IosAppIconTile(
                app = app,
                loadIcon = loadIcon,
                onClick = { onAppClick(app.packageName) },
                onLongPress = { onAppLongPress(app) }
            )
        }
    }
}

@Composable
private fun AppLibraryPage(
    apps: List<InstalledAppInfo>,
    loadIcon: suspend (String) -> Bitmap?,
    onAppClick: (String) -> Unit,
    onAppLongPress: (InstalledAppInfo) -> Unit,
    onSearchTap: () -> Unit
) {
    val grouped = remember(apps) {
        listOf(
            "Games" to apps.filter { it.category == AppCategory.GAMES },
            "Social" to apps.filter { it.category == AppCategory.SOCIAL },
            "Utilities & Tools" to apps.filter { it.category == AppCategory.TOOLS }
        ).filter { it.second.isNotEmpty() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // App Library search trigger bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .border(0.8.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .clickable { onSearchTap() }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "App Library",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.78f)
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (grouped.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No visible apps in library",
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(grouped, key = { it.first }) { (title, list) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(
                                    0.8.dp,
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.34f),
                                            Color.White.copy(alpha = 0.08f)
                                        )
                                    ),
                                    RoundedCornerShape(26.dp)
                                )
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    list.take(2).forEach { app ->
                                        AppIconView(
                                            packageName = app.packageName,
                                            fallbackLabel = app.label,
                                            loadIcon = loadIcon,
                                            size = 60.dp,
                                            cornerRadius = 16.dp,
                                            modifier = Modifier.clickable { onAppClick(app.packageName) }
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    list.drop(2).take(2).forEach { app ->
                                        AppIconView(
                                            packageName = app.packageName,
                                            fallbackLabel = app.label,
                                            loadIcon = loadIcon,
                                            size = 60.dp,
                                            cornerRadius = 16.dp,
                                            modifier = Modifier.clickable { onAppClick(app.packageName) }
                                        )
                                    }
                                    if (list.size > 4) {
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color.Black.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "+${list.size - 4}",
                                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun IosAppIconTile(
    app: InstalledAppInfo,
    loadIcon: suspend (String) -> Bitmap?,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress
            )
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconView(
            packageName = app.packageName,
            fallbackLabel = app.label,
            loadIcon = loadIcon,
            size = 60.dp,
            cornerRadius = 18.dp
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontSize = 11.sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun LiquidGlassDock(
    dockApps: List<InstalledAppInfo>,
    glassOpacity: Float = 0.22f,
    loadIcon: suspend (String) -> Bitmap?,
    onAppClick: (String) -> Unit,
    onAppLongPress: (InstalledAppInfo) -> Unit
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .clip(RoundedCornerShape(34.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = glassOpacity),
                        Color.White.copy(alpha = (glassOpacity * 0.45f).coerceAtLeast(0.05f))
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.10f)
                    )
                ),
                shape = RoundedCornerShape(34.dp)
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockApps.forEach { app ->
            AppIconView(
                packageName = app.packageName,
                fallbackLabel = app.label,
                loadIcon = loadIcon,
                size = 58.dp,
                cornerRadius = 17.dp,
                modifier = Modifier.combinedClickable(
                    onClick = { onAppClick(app.packageName) },
                    onLongClick = { onAppLongPress(app) }
                )
            )
        }
    }
}

@Composable
private fun SpotlightSearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    visibleApps: List<InstalledAppInfo>,
    loadIcon: suspend (String) -> Bitmap?,
    onLaunchApp: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // ONLY searches visible apps! Hidden games NEVER appear in Spotlight search results.
    val matches = remember(query, visibleApps) {
        if (query.isBlank()) visibleApps.take(8)
        else visibleApps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD906090F))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            // Frosted Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                    cursorBrush = SolidColor(TacticalCyan),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(query) }),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .testTag("ios_spotlight_input"),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                text = "Search apps…",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = Color.White.copy(alpha = 0.45f)
                                )
                            )
                        }
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear",
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TacticalCyan, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Results card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xCC121923),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
            ) {
                if (matches.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Results",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )
                        Text(
                            text = "No matching apps found on this device.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(matches, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onLaunchApp(app.packageName) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconView(
                                    packageName = app.packageName,
                                    fallbackLabel = app.label,
                                    loadIcon = loadIcon,
                                    size = 42.dp,
                                    cornerRadius = 12.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (app.isGame) "Game" else "Application",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = "Open",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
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
private fun AppContextMenuOverlay(
    app: InstalledAppInfo,
    loadIcon: suspend (String) -> Bitmap?,
    onOpen: () -> Unit,
    onHide: () -> Unit,
    onAppInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x9904070C))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(260.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIconView(
                packageName = app.packageName,
                fallbackLabel = app.label,
                loadIcon = loadIcon,
                size = 76.dp,
                cornerRadius = 22.dp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xE618222F),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
            ) {
                Column {
                    ContextMenuItem("Open App", Icons.Rounded.OpenInNew, Color.White, onOpen)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    ContextMenuItem("Hide in Vault", Icons.Filled.VisibilityOff, StealthEmerald, onHide)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    ContextMenuItem("System App Info", Icons.Filled.Info, TextSecondary, onAppInfo)
                }
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = tint,
                fontWeight = FontWeight.Medium
            )
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun formatTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun formatDate(): String =
    SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())

private fun readBatteryPercent(context: android.content.Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
}
