package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppCategory
import com.example.data.HiddenAppEntity
import com.example.ui.components.AppIconView
import com.example.ui.components.StatusPill
import com.example.ui.components.StealthScoreRing
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PanicCrimson
import com.example.ui.theme.PanicCrimsonContainer
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.StealthEmerald
import com.example.ui.theme.StealthEmeraldContainer
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    hiddenApps: List<HiddenAppEntity>,
    averageStealthScore: Int,
    isDecoy: Boolean,
    searchQuery: String,
    activeFilter: AppCategory?,
    onSearchChange: (String) -> Unit,
    onFilterChange: (AppCategory?) -> Unit,
    onPanicLock: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenIosLauncher: () -> Unit,
    onOpenAnalytics: () -> Unit = {},
    onOpenPlaybook: () -> Unit = {},
    onOpenThemes: () -> Unit = {},
    onLaunchApp: (String) -> Unit,
    onUnhideApp: (HiddenAppEntity) -> Unit,
    onUpdateChecklist: (String, Boolean, Boolean, Boolean) -> Unit,
    onUpdateAliasAndNote: (String, String, String) -> Unit,
    onOpenAppDetails: (String) -> Unit,
    onOpenNotificationSettings: (String) -> Unit,
    onOpenSecuritySettings: () -> Unit,
    loadIcon: suspend (String) -> Bitmap?
) {
    var selectedApp by remember { mutableStateOf<HiddenAppEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Tactical Hero Banner with Stealth Score Gauge
        item {
            VaultHeroCard(
                hiddenCount = hiddenApps.size,
                gamesCount = hiddenApps.count { it.isGame },
                stealthScore = if (isDecoy) 0 else averageStealthScore,
                isDecoy = isDecoy,
                onPanicLock = onPanicLock
            )
        }

        // 2. Quick launch banner + Quick Pages strip (hidden on decoy mode)
        if (!isDecoy) {
            item {
                IosLauncherBannerCard(onClick = onOpenIosLauncher)
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickPageTile(
                        label = "Stats",
                        icon = Icons.Filled.BarChart,
                        accent = StealthEmerald,
                        onClick = onOpenAnalytics,
                        modifier = Modifier.weight(1f).testTag("vault_open_stats")
                    )
                    QuickPageTile(
                        label = "Playbook",
                        icon = Icons.Filled.MenuBook,
                        accent = SignalAmber,
                        onClick = onOpenPlaybook,
                        modifier = Modifier.weight(1f).testTag("vault_open_playbook")
                    )
                    QuickPageTile(
                        label = "Themes",
                        icon = Icons.Filled.Palette,
                        accent = TacticalCyan,
                        onClick = onOpenThemes,
                        modifier = Modifier.weight(1f).testTag("vault_open_themes")
                    )
                }
            }
        }

        // 3. In-vault private search & category filters
        if (!isDecoy && (hiddenApps.isNotEmpty() || searchQuery.isNotBlank() || activeFilter != null)) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        placeholder = {
                            Text("Search inside vault…", color = TextMuted)
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StealthEmerald,
                            unfocusedBorderColor = HairlineBorder,
                            focusedContainerColor = ObsidianCard,
                            unfocusedContainerColor = ObsidianCard,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = StealthEmerald
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            VaultChip(
                                label = "All",
                                selected = activeFilter == null,
                                onClick = { onFilterChange(null) }
                            )
                        }
                        items(AppCategory.entries) { cat ->
                            VaultChip(
                                label = cat.label,
                                selected = activeFilter == cat,
                                onClick = { onFilterChange(if (activeFilter == cat) null else cat) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Empty state OR Hidden Game cards
        if (hiddenApps.isEmpty()) {
            item {
                VaultEmptyState(
                    isDecoy = isDecoy,
                    onScanClick = onOpenScanner
                )
            }
        } else {
            items(hiddenApps, key = { it.packageName }) { app ->
                HiddenAppCard(
                    app = app,
                    loadIcon = loadIcon,
                    onPlay = { onLaunchApp(app.packageName) },
                    onManage = { selectedApp = app }
                )
            }
        }
    }

    // Per-App Deep Stealth Checklist & OS Hide Sheet
    selectedApp?.let { initialApp ->
        val freshApp = hiddenApps.firstOrNull { it.packageName == initialApp.packageName } ?: initialApp
        DeepStealthBottomSheet(
            app = freshApp,
            loadIcon = loadIcon,
            onDismiss = { selectedApp = null },
            onLaunch = {
                selectedApp = null
                onLaunchApp(freshApp.packageName)
            },
            onUnhide = {
                selectedApp = null
                onUnhideApp(freshApp)
            },
            onChecklistChange = { removedHome, muted, hiddenSearch ->
                onUpdateChecklist(freshApp.packageName, removedHome, muted, hiddenSearch)
            },
            onSaveAlias = { alias, note ->
                onUpdateAliasAndNote(freshApp.packageName, alias, note)
            },
            onOpenAppDetails = { onOpenAppDetails(freshApp.packageName) },
            onOpenNotifications = { onOpenNotificationSettings(freshApp.packageName) },
            onOpenSecuritySettings = onOpenSecuritySettings
        )
    }
}

@Composable
private fun VaultHeroCard(
    hiddenCount: Int,
    gamesCount: Int,
    stealthScore: Int,
    isDecoy: Boolean,
    onPanicLock: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_vault_hero)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(
                1.dp,
                if (isDecoy) HairlineBorder else StealthEmerald.copy(alpha = 0.28f),
                RoundedCornerShape(24.dp)
            )
    ) {
        AsyncImage(
            model = R.drawable.img_vault_hero,
            contentDescription = "Stealth Vault Banner",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(174.dp)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xE8080B0F),
                            Color(0xB3080B0F),
                            Color(0x66080B0F)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    label = if (isDecoy) "STANDARD SPACE" else "STEALTH ACTIVE",
                    accent = if (isDecoy) TextSecondary else StealthEmerald
                )

                Surface(
                    onClick = onPanicLock,
                    color = PanicCrimsonContainer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .border(0.8.dp, PanicCrimson.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .testTag("panic_lock_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Panic Lock",
                            tint = PanicCrimson,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Lock",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PanicCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isDecoy) "My Space" else "Hidden Game Vault",
                        style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isDecoy) {
                            "0 apps stored"
                        } else {
                            "$hiddenCount hidden · $gamesCount ${if (gamesCount == 1) "game" else "games"}"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }

                if (!isDecoy) {
                    StealthScoreRing(percent = stealthScore)
                }
            }
        }
    }
}

@Composable
private fun QuickPageTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = ObsidianCard,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(66.dp)
            .border(0.8.dp, HairlineBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
            )
        }
    }
}

@Composable
private fun IosLauncherBannerCard(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .border(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(
                        TacticalCyan.copy(alpha = 0.45f),
                        StealthEmerald.copy(alpha = 0.35f)
                    )
                ),
                RoundedCornerShape(20.dp)
            )
            .testTag("open_ios_launcher_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TacticalCyanContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PhoneIphone,
                    contentDescription = "iPhone 17 Pro Max Launcher",
                    tint = TacticalCyan,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "iPhone 17 Pro Max Launcher",
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                )
                Text(
                    text = "Hidden games vanish from Home & Spotlight search",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ArrowForwardIos,
                contentDescription = "Open launcher",
                tint = TacticalCyan,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun HiddenAppCard(
    app: HiddenAppEntity,
    loadIcon: suspend (String) -> Bitmap?,
    onPlay: () -> Unit,
    onManage: () -> Unit
) {
    val stealthColor = when {
        app.stealthPercent >= 75 -> StealthEmerald
        app.stealthPercent >= 50 -> SignalAmber
        else -> TacticalCyan
    }

    Surface(
        onClick = onManage,
        color = ObsidianCard,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .border(0.8.dp, HairlineBorder, RoundedCornerShape(18.dp))
            .testTag("hidden_app_card_${app.packageName}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconView(
                packageName = app.packageName,
                fallbackLabel = app.originalLabel,
                loadIcon = loadIcon,
                size = 52.dp,
                cornerRadius = 15.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = app.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (app.isGame) {
                        StatusPill(label = "GAME", accent = TacticalCyan)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${app.stealthPercent}% stealth",
                        style = MaterialTheme.typography.labelMedium.copy(color = stealthColor)
                    )
                    Text(
                        text = "· ${app.launchCount} launches",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StealthEmeraldContainer,
                    contentColor = StealthEmerald
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .border(0.8.dp, StealthEmerald.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Launch ${app.displayName}",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text("Play", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp))
            }
        }
    }
}

@Composable
private fun VaultEmptyState(
    isDecoy: Boolean,
    onScanClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_vault_empty)
    } else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isDecoy) {
            AsyncImage(
                model = R.drawable.img_vault_empty,
                contentDescription = "Empty vault illustration",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(190.dp)
                    .clip(RoundedCornerShape(28.dp))
            )
            Spacer(modifier = Modifier.height(18.dp))
        } else {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(ObsidianCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VisibilityOff,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = if (isDecoy) "Nothing stored yet" else "Your vault is empty",
            style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isDecoy) {
                "Apps moved to this space will appear here."
            } else {
                "Scan installed games and move them inside StealthVault so they vanish from launcher & search."
            },
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            textAlign = TextAlign.Center
        )
        if (!isDecoy) {
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onScanClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StealthEmerald,
                    contentColor = OnEmerald
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("empty_scan_cta")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Scan & Hide Apps", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun VaultChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = StealthEmeraldContainer,
            selectedLabelColor = StealthEmerald,
            containerColor = ObsidianCard,
            labelColor = TextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = HairlineBorder,
            selectedBorderColor = StealthEmerald.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeepStealthBottomSheet(
    app: HiddenAppEntity,
    loadIcon: suspend (String) -> Bitmap?,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onUnhide: () -> Unit,
    onChecklistChange: (Boolean, Boolean, Boolean) -> Unit,
    onSaveAlias: (String, String) -> Unit,
    onOpenAppDetails: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSecuritySettings: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var aliasInput by remember(app.packageName) { mutableStateOf(app.customAlias) }
    var noteInput by remember(app.packageName) { mutableStateOf(app.stealthNote) }
    var removedHome by remember(app.packageName) { mutableStateOf(app.checklistRemovedFromHome) }
    var muted by remember(app.packageName) { mutableStateOf(app.checklistNotificationsMuted) }
    var hiddenSearch by remember(app.packageName) { mutableStateOf(app.checklistHiddenInOsSearch) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconView(
                    packageName = app.packageName,
                    fallbackLabel = app.originalLabel,
                    loadIcon = loadIcon,
                    size = 56.dp,
                    cornerRadius = 16.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StealthScoreRing(percent = app.stealthPercent, size = 56.dp, strokeWidth = 5.dp)
            }

            // Launch & Unhide quick buttons
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onLaunch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StealthEmerald,
                        contentColor = OnEmerald
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Launch Game")
                }
                OutlinedButton(
                    onClick = onUnhide,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PanicCrimson),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanicCrimson.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Unhide")
                }
            }

            HorizontalDivider(color = HairlineBorder)

            Text(
                text = "FULL-HIDE CHECKLIST",
                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
            )
            ChecklistToggleRow(
                label = "Hidden in iPhone Launcher & Search",
                checked = true,
                enabled = false,
                onCheckedChange = {}
            )
            ChecklistToggleRow(
                label = "Removed from default Home Screen",
                checked = removedHome,
                onCheckedChange = {
                    removedHome = it
                    onChecklistChange(removedHome, muted, hiddenSearch)
                }
            )
            ChecklistToggleRow(
                label = "Notifications muted (no shade leaks)",
                checked = muted,
                onCheckedChange = {
                    muted = it
                    onChecklistChange(removedHome, muted, hiddenSearch)
                }
            )
            ChecklistToggleRow(
                label = "Moved to OS Private Space / Hidden Apps",
                checked = hiddenSearch,
                onCheckedChange = {
                    hiddenSearch = it
                    onChecklistChange(removedHome, muted, hiddenSearch)
                }
            )

            // Quick OS Action Shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OsShortcutChip(
                    label = "App Info",
                    icon = Icons.Filled.Settings,
                    onClick = onOpenAppDetails,
                    modifier = Modifier.weight(1f)
                )
                OsShortcutChip(
                    label = "Mute Notif",
                    icon = Icons.Filled.NotificationsOff,
                    onClick = onOpenNotifications,
                    modifier = Modifier.weight(1f)
                )
                OsShortcutChip(
                    label = "OS Hide",
                    icon = Icons.Filled.Security,
                    onClick = onOpenSecuritySettings,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = HairlineBorder)

            Text(
                text = "IN-VAULT DISGUISE NAME",
                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
            )
            OutlinedTextField(
                value = aliasInput,
                onValueChange = { aliasInput = it.take(30) },
                singleLine = true,
                placeholder = { Text("Rename inside vault (e.g. PDF Tools)", color = TextMuted) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StealthEmerald,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = ObsidianCardElevated,
                    unfocusedContainerColor = ObsidianCardElevated
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onSaveAlias(aliasInput, noteInput) }) {
                    Text("Save Alias", color = StealthEmerald, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ChecklistToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianCardElevated)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            enabled = enabled,
            onCheckedChange = if (enabled) onCheckedChange else null,
            colors = CheckboxDefaults.colors(
                checkedColor = StealthEmerald,
                uncheckedColor = TextMuted,
                checkmarkColor = OnEmerald,
                disabledCheckedColor = StealthEmerald.copy(alpha = 0.65f)
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (checked) TextPrimary else TextSecondary
            )
        )
    }
}

@Composable
private fun OsShortcutChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = ObsidianCardElevated,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(48.dp)
            .border(0.8.dp, HairlineBorder, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = TacticalCyan, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
