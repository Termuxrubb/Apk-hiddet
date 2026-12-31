package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.ScreenshotMonitor
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.ArrowForwardIos
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DisguiseIconMode
import com.example.data.LockMode
import com.example.data.SecuritySettings
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PanicCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SignalAmberContainer
import com.example.ui.theme.StealthEmerald
import com.example.ui.theme.StealthEmeraldContainer
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DisguiseScreen(
    settings: SecuritySettings,
    onApplyDisguiseMode: (DisguiseIconMode) -> Unit,
    onToggleCalcCover: (Boolean) -> Unit,
    onToggleFlagSecure: (Boolean) -> Unit,
    onSetAutoLockDelay: (Int) -> Unit,
    onOpenChangeLock: () -> Unit,
    onSaveDecoyPin: (String) -> Unit,
    onOpenIosLauncherPreview: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onOpenThemesPage: () -> Unit = {},
    onOpenPlaybookPage: () -> Unit = {}
) {
    var showGhostConfirmDialog by remember { mutableStateOf(false) }
    var showDecoyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Text(
                    text = "Stealth & Disguise",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                )
                Text(
                    text = "Hide from drawer, search, screenshots & recents",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }

        // 1. iPhone 17 Pro Max Liquid Glass Home Launcher Card
        item {
            Surface(
                color = ObsidianCard,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(1.dp, TacticalCyan.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(TacticalCyanContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhoneIphone,
                                contentDescription = null,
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
                                text = "Liquid Glass Home · Hidden apps never show in Spotlight Search",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenIosLauncherPreview,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TacticalCyan,
                                contentColor = ObsidianVoid
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("disguise_preview_ios_launcher")
                        ) {
                            Text("Open Launcher", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onOpenHomeSettings,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                            border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("disguise_set_default_home")
                        ) {
                            Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Set Default")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onOpenThemesPage) {
                            Text("Customize Themes", color = TacticalCyan, fontSize = 12.sp)
                        }
                        TextButton(onClick = onOpenPlaybookPage) {
                            Text("Stealth Playbook", color = StealthEmerald, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 2. Launcher Icon Disguise & Total Hide
        item {
            SectionHeader("LAUNCHER ICON & SEARCH STEALTH")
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
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DisguiseOptionRow(
                        title = "StealthVault",
                        desc = "Standard visible shield icon",
                        icon = Icons.Filled.Shield,
                        accent = StealthEmerald,
                        selected = settings.disguiseIconMode == DisguiseIconMode.DEFAULT,
                        onClick = { onApplyDisguiseMode(DisguiseIconMode.DEFAULT) }
                    )
                    DisguiseOptionRow(
                        title = "Calculator",
                        desc = "Replaces icon & name with Calculator",
                        icon = Icons.Filled.Calculate,
                        accent = TacticalCyan,
                        selected = settings.disguiseIconMode == DisguiseIconMode.CALCULATOR,
                        onClick = { onApplyDisguiseMode(DisguiseIconMode.CALCULATOR) }
                    )
                    DisguiseOptionRow(
                        title = "QuickNotes",
                        desc = "Replaces icon & name with QuickNotes",
                        icon = Icons.Filled.Description,
                        accent = SignalAmber,
                        selected = settings.disguiseIconMode == DisguiseIconMode.NOTES,
                        onClick = { onApplyDisguiseMode(DisguiseIconMode.NOTES) }
                    )
                    DisguiseOptionRow(
                        title = "Total Hide (No Icon)",
                        desc = "Removes from drawer & search completely (*#*#7788#*#*)",
                        icon = Icons.Filled.VisibilityOff,
                        accent = PanicCrimson,
                        selected = settings.disguiseIconMode == DisguiseIconMode.TOTAL_HIDE,
                        onClick = { showGhostConfirmDialog = true }
                    )
                }
            }
        }

        // 3. Security & Lock Controls
        item {
            SectionHeader("LOCK & PRIVACY")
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
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleSettingRow(
                        title = "Calculator Cover Screen",
                        desc = if (settings.lockMode == LockMode.PASSWORD) {
                            "Requires numeric PIN lock mode"
                        } else {
                            "Opens as working calculator; enter PIN + = to unlock"
                        },
                        icon = Icons.Filled.Calculate,
                        checked = settings.calculatorCoverEnabled,
                        enabled = settings.lockMode == LockMode.PIN,
                        onCheckedChange = onToggleCalcCover
                    )
                    ToggleSettingRow(
                        title = "Block Screenshots & Recents",
                        desc = "Blanks vault preview in Recent Apps switcher",
                        icon = Icons.Filled.ScreenshotMonitor,
                        checked = settings.flagSecureEnabled,
                        onCheckedChange = onToggleFlagSecure
                    )

                    ActionSettingRow(
                        title = "Change Vault Lock",
                        desc = "Current mode: ${if (settings.lockMode == LockMode.PIN) "Numeric PIN" else "Password"}",
                        icon = Icons.Filled.Lock,
                        onClick = onOpenChangeLock
                    )
                    ActionSettingRow(
                        title = "Decoy PIN (Fake Vault)",
                        desc = if (settings.decoyPinHash.isNotBlank()) "Configured · Opens empty space" else "Not set · Tap to add",
                        icon = Icons.Filled.Key,
                        onClick = { showDecoyDialog = true }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Auto-Lock on Background",
                            style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Instant", 30 to "30s", 60 to "1 min").forEach { (sec, label) ->
                            val selected = settings.autoLockDelaySeconds == sec
                            FilterChip(
                                selected = selected,
                                onClick = { onSetAutoLockDelay(sec) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StealthEmeraldContainer,
                                    selectedLabelColor = StealthEmerald,
                                    containerColor = ObsidianCardElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = HairlineBorder,
                                    selectedBorderColor = StealthEmerald.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }
                }
            }
        }

        // 4. Honest Android Settings & Private Space Guide
        item {
            Surface(
                color = SignalAmberContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(0.8.dp, SignalAmber.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = SignalAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hide from Android Settings Too",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                        )
                    }
                    Text(
                        text = "Inside the iPhone 17 Pro Max Launcher, hidden games are 100% invisible on Home, App Library & Spotlight Search. Because Android blocks third-party apps from deleting other apps from System Settings → Apps, use Android 15 Private Space or Samsung Secure Folder to hide them from System Settings as well.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Button(
                        onClick = onOpenSecuritySettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SignalAmber,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Open Security & Private Space", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showGhostConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showGhostConfirmDialog = false },
            containerColor = ObsidianCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Hide from Drawer & Search?") },
            text = {
                Text(
                    "This removes StealthVault's icon from your home screen, app drawer, and launcher search. To reopen later:\n\n" +
                        "• Dial *#*#7788#*#* in your Phone app\n" +
                        "• Open link stealthvault://open\n" +
                        "• Or Settings → Apps → StealthVault → Open"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGhostConfirmDialog = false
                        onApplyDisguiseMode(DisguiseIconMode.TOTAL_HIDE)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PanicCrimson,
                        contentColor = Color.White
                    )
                ) {
                    Text("Hide Icon")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGhostConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showDecoyDialog) {
        var decoyInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDecoyDialog = false },
            containerColor = ObsidianCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Decoy PIN (Fake Vault)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Entering this alternate PIN opens an empty harmless space so nobody sees your real hidden games.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = decoyInput,
                        onValueChange = { decoyInput = it.filter { c -> c.isDigit() }.take(8) },
                        singleLine = true,
                        placeholder = { Text("4–8 digits (blank clears)", color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StealthEmerald,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDecoyDialog = false
                        onSaveDecoyPin(decoyInput)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StealthEmerald,
                        contentColor = OnEmerald
                    )
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDecoyDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(top = 4.dp, start = 4.dp)
    )
}

@Composable
private fun DisguiseOptionRow(
    title: String,
    desc: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else ObsidianCardElevated)
            .border(
                0.8.dp,
                if (selected) accent.copy(alpha = 0.55f) else Color.Transparent,
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
            Text(desc, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Selected",
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    desc: String,
    icon: ImageVector,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianCardElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = TacticalCyan, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (enabled) TextPrimary else TextMuted
                )
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnEmerald,
                checkedTrackColor = StealthEmerald,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ObsidianVoid,
                uncheckedBorderColor = HairlineBorder
            )
        )
    }
}

@Composable
private fun ActionSettingRow(
    title: String,
    desc: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianCardElevated)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = StealthEmerald, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary))
            Text(desc, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
        }
        Icon(
            imageVector = Icons.Rounded.ArrowForwardIos,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(14.dp)
        )
    }
}
