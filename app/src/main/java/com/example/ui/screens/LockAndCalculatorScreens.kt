package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LockMode
import com.example.ui.UnlockResult
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PanicCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.StealthEmerald
import com.example.ui.theme.StealthEmeraldContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import kotlin.math.roundToInt

/**
 * First-time vault lock setup screen (also reusable for changing lock).
 * Supports both 4-8 digit numeric PIN and custom alphanumeric Password.
 */
@Composable
fun VaultLockSetupScreen(
    title: String = "Create Vault Lock",
    subtitle: String = "Protect hidden games with a private PIN or password",
    initialMode: LockMode = LockMode.PIN,
    onComplete: (secret: String, mode: LockMode) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    var mode by remember { mutableStateOf(initialMode) }
    var firstEntry by remember { mutableStateOf("") }
    var confirmEntry by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }

    val currentEntry = if (isConfirming) confirmEntry else firstEntry
    fun setCurrent(value: String) {
        errorText = null
        if (isConfirming) confirmEntry = value else firstEntry = value
    }

    fun submitStep() {
        val candidate = currentEntry.trim()
        if (mode == LockMode.PIN && candidate.length < 4) {
            errorText = "Enter at least 4 digits"
            return
        }
        if (mode == LockMode.PASSWORD && candidate.length < 4) {
            errorText = "Enter at least 4 characters"
            return
        }
        if (!isConfirming) {
            isConfirming = true
            errorText = null
        } else {
            if (confirmEntry.trim() == firstEntry.trim()) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onComplete(firstEntry.trim(), mode)
            } else {
                errorText = "Passcodes do not match. Try again."
                confirmEntry = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StealthEmerald.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.16f),
                        radius = size.width * 0.72f
                    )
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (onCancel != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                TextButton(onClick = onCancel) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        } else {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Shield Icon Badge
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(StealthEmeraldContainer)
                .border(1.dp, StealthEmerald.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = "Vault Lock",
                tint = StealthEmerald,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (isConfirming) "Confirm Your Lock" else title,
            style = MaterialTheme.typography.headlineLarge.copy(color = TextPrimary),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isConfirming) "Re-enter to verify and seal your vault" else subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // PIN / Password segmented switch (only before confirm step)
        if (!isConfirming) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianCard)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                ModeChip("PIN", selected = mode == LockMode.PIN) {
                    mode = LockMode.PIN
                    firstEntry = ""
                    confirmEntry = ""
                    errorText = null
                }
                ModeChip("Password", selected = mode == LockMode.PASSWORD) {
                    mode = LockMode.PASSWORD
                    firstEntry = ""
                    confirmEntry = ""
                    errorText = null
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (mode == LockMode.PIN) {
            PinDotsIndicator(
                length = currentEntry.length,
                maxDisplay = 6,
                isError = errorText != null
            )
        } else {
            OutlinedTextField(
                value = currentEntry,
                onValueChange = { setCurrent(it.take(24)) },
                singleLine = true,
                placeholder = { Text("Enter secret password", color = TextMuted) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle visibility",
                            tint = TextSecondary
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitStep() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StealthEmerald,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = StealthEmerald,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp)
                    .testTag("password_setup_input")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = errorText ?: if (mode == LockMode.PIN) "4–8 digits (e.g. 2580)" else "Min 4 characters",
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (errorText != null) PanicCrimson else TextMuted
            )
        )

        Spacer(modifier = Modifier.weight(1f))

        if (mode == LockMode.PIN) {
            TacticalNumericKeypad(
                onDigit = { digit ->
                    if (currentEntry.length < 8) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        setCurrent(currentEntry + digit)
                    }
                },
                onBackspace = {
                    if (currentEntry.isNotEmpty()) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        setCurrent(currentEntry.dropLast(1))
                    }
                },
                onConfirm = { submitStep() },
                confirmEnabled = currentEntry.length >= 4
            )
        } else {
            Button(
                onClick = { submitStep() },
                enabled = currentEntry.length >= 4,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StealthEmerald,
                    contentColor = OnEmerald,
                    disabledContainerColor = ObsidianCardElevated,
                    disabledContentColor = TextMuted
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp)
                    .height(54.dp)
                    .testTag("password_setup_continue")
            ) {
                Text(
                    text = if (isConfirming) "Seal Vault" else "Continue",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (isConfirming) {
            TextButton(
                onClick = {
                    isConfirming = false
                    confirmEntry = ""
                    errorText = null
                }
            ) {
                Text("Start over", color = TextSecondary)
            }
        }
    }
}

/**
 * Direct Stealth Lock Screen (used when Calculator Cover is OFF or when LockMode == PASSWORD).
 */
@Composable
fun VaultPinUnlockScreen(
    lockMode: LockMode,
    onVerifySecret: suspend (String) -> UnlockResult,
    onUnlocked: (UnlockResult) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val shakeOffset = remember { Animatable(0f) }

    var input by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }

    fun triggerError() {
        errorText = "Incorrect passcode"
        input = ""
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            for (target in listOf(-18f, 18f, -12f, 12f, -6f, 0f)) {
                shakeOffset.animateTo(target, animationSpec = tween(42))
            }
        }
    }

    fun attemptUnlock(candidate: String) {
        if (candidate.isBlank()) return
        scope.launch {
            val result = onVerifySecret(candidate.trim())
            if (result != UnlockResult.INVALID) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onUnlocked(result)
            } else {
                triggerError()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StealthEmerald.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.22f),
                        radius = size.width * 0.72f
                    )
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(StealthEmeraldContainer)
                .border(1.dp, StealthEmerald.copy(alpha = 0.4f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Locked",
                tint = StealthEmerald,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Enter Passcode",
            style = MaterialTheme.typography.headlineLarge.copy(color = TextPrimary)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Vault contents stay invisible until unlocked",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        Box(
            modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
        ) {
            if (lockMode == LockMode.PIN) {
                PinDotsIndicator(
                    length = input.length,
                    maxDisplay = 6,
                    isError = errorText != null
                )
            } else {
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        errorText = null
                        input = it
                    },
                    singleLine = true,
                    placeholder = { Text("Enter password", color = TextMuted) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password",
                                tint = TextSecondary
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { attemptUnlock(input) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StealthEmerald,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = StealthEmerald,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 340.dp)
                        .testTag("password_unlock_input")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = errorText ?: "",
            style = MaterialTheme.typography.bodySmall.copy(color = PanicCrimson)
        )

        Spacer(modifier = Modifier.weight(1f))

        if (lockMode == LockMode.PIN) {
            TacticalNumericKeypad(
                onDigit = { digit ->
                    errorText = null
                    if (input.length < 8) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        input += digit
                    }
                },
                onBackspace = {
                    if (input.isNotEmpty()) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        input = input.dropLast(1)
                    }
                },
                onConfirm = { attemptUnlock(input) },
                confirmEnabled = input.length >= 4
            )
        } else {
            Button(
                onClick = { attemptUnlock(input) },
                enabled = input.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StealthEmerald,
                    contentColor = OnEmerald
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp)
                    .height(54.dp)
                    .testTag("password_unlock_button")
            ) {
                Text("Unlock Vault", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Fully functional Calculator Cover Screen.
 * Looks and calculates like a sleek dark calculator — typing your secret PIN and pressing '='
 * silently unlocks the hidden Game Vault (or Decoy Vault if using Decoy PIN).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun CalculatorCoverScreen(
    onVerifySecret: suspend (String) -> UnlockResult,
    onUnlocked: (UnlockResult) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var display by remember { mutableStateOf("0") }
    var history by remember { mutableStateOf("") }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }

    val fmt = remember { DecimalFormat("0.########") }

    fun clearAll() {
        display = "0"
        history = ""
        pendingOp = null
        storedValue = null
        resetOnNextDigit = false
    }

    fun calculate(a: Double, b: Double, op: String): Double? = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) null else a / b
        else -> b
    }

    fun pressDigit(d: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (resetOnNextDigit || display == "0") {
            display = if (d == ".") "0." else d
            resetOnNextDigit = false
        } else if (display.length < 12) {
            if (d == "." && display.contains(".")) return
            display += d
        }
    }

    fun pressOperator(op: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val currentVal = display.toDoubleOrNull() ?: return
        if (storedValue != null && pendingOp != null && !resetOnNextDigit) {
            val res = calculate(storedValue!!, currentVal, pendingOp!!)
            if (res != null) {
                storedValue = res
                display = fmt.format(res)
            }
        } else {
            storedValue = currentVal
        }
        pendingOp = op
        history = "${fmt.format(storedValue!!)} $op"
        resetOnNextDigit = true
    }

    fun pressEquals() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        // First, check if the raw display equals the real Vault PIN or Decoy PIN!
        if (pendingOp == null) {
            val candidate = display.trim()
            scope.launch {
                val result = onVerifySecret(candidate)
                if (result != UnlockResult.INVALID) {
                    clearAll()
                    onUnlocked(result)
                }
            }
            return
        }
        val b = display.toDoubleOrNull() ?: return
        val a = storedValue ?: return
        val op = pendingOp ?: return
        val res = calculate(a, b, op)
        history = "${fmt.format(a)} $op ${fmt.format(b)} ="
        display = if (res == null || res.isNaN() || res.isInfinite()) "Error" else fmt.format(res)
        storedValue = null
        pendingOp = null
        resetOnNextDigit = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Ultra-discreet header (looks strictly like a normal calculator)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Calc",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.combinedClickable(
                    onClick = {},
                    onLongClick = {
                        // Subtle silent cue: clear
                        clearAll()
                    }
                )
            )
            Text(
                text = "DEG",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
        }

        // Display area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = history,
                style = MaterialTheme.typography.titleMedium.copy(color = TextMuted),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedContent(targetState = display, label = "calc_display") { value ->
                Text(
                    text = value,
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = TextPrimary,
                        fontSize = if (value.length > 9) 40.sp else 58.sp,
                        fontWeight = FontWeight.Light
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("calculator_display")
                )
            }
        }

        // Tactile keypad rows
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcRow {
                CalcButton("C", bg = ObsidianCardElevated, fg = SignalAmber, modifier = Modifier.weight(1f)) {
                    clearAll()
                }
                CalcButton("⌫", bg = ObsidianCardElevated, fg = TextPrimary, modifier = Modifier.weight(1f)) {
                    display = if (display.length > 1) display.dropLast(1) else "0"
                }
                CalcButton("%", bg = ObsidianCardElevated, fg = TextPrimary, modifier = Modifier.weight(1f)) {
                    val v = display.toDoubleOrNull() ?: return@CalcButton
                    display = fmt.format(v / 100.0)
                }
                CalcButton("÷", bg = Color(0xFF142B36), fg = Color(0xFF38BDF8), modifier = Modifier.weight(1f)) {
                    pressOperator("÷")
                }
            }
            CalcRow {
                CalcButton("7", modifier = Modifier.weight(1f)) { pressDigit("7") }
                CalcButton("8", modifier = Modifier.weight(1f)) { pressDigit("8") }
                CalcButton("9", modifier = Modifier.weight(1f)) { pressDigit("9") }
                CalcButton("×", bg = Color(0xFF142B36), fg = Color(0xFF38BDF8), modifier = Modifier.weight(1f)) {
                    pressOperator("×")
                }
            }
            CalcRow {
                CalcButton("4", modifier = Modifier.weight(1f)) { pressDigit("4") }
                CalcButton("5", modifier = Modifier.weight(1f)) { pressDigit("5") }
                CalcButton("6", modifier = Modifier.weight(1f)) { pressDigit("6") }
                CalcButton("−", bg = Color(0xFF142B36), fg = Color(0xFF38BDF8), modifier = Modifier.weight(1f)) {
                    pressOperator("−")
                }
            }
            CalcRow {
                CalcButton("1", modifier = Modifier.weight(1f)) { pressDigit("1") }
                CalcButton("2", modifier = Modifier.weight(1f)) { pressDigit("2") }
                CalcButton("3", modifier = Modifier.weight(1f)) { pressDigit("3") }
                CalcButton("+", bg = Color(0xFF142B36), fg = Color(0xFF38BDF8), modifier = Modifier.weight(1f)) {
                    pressOperator("+")
                }
            }
            CalcRow {
                CalcButton("±", bg = ObsidianCard, fg = TextSecondary, modifier = Modifier.weight(1f)) {
                    val v = display.toDoubleOrNull() ?: return@CalcButton
                    display = fmt.format(-v)
                }
                CalcButton("0", modifier = Modifier.weight(1f)) { pressDigit("0") }
                CalcButton(".", modifier = Modifier.weight(1f)) { pressDigit(".") }
                CalcButton(
                    "=",
                    bg = StealthEmerald,
                    fg = OnEmerald,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calculator_equals")
                ) {
                    pressEquals()
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun CalcRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun CalcButton(
    label: String,
    bg: Color = ObsidianCard,
    fg: Color = TextPrimary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = bg,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .height(70.dp)
            .border(0.75.dp, HairlineBorder.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = fg,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) StealthEmerald else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (selected) OnEmerald else TextSecondary
            )
        )
    }
}

@Composable
private fun PinDotsIndicator(
    length: Int,
    maxDisplay: Int,
    isError: Boolean
) {
    val count = maxOf(4, length.coerceAtMost(8)).coerceAtMost(maxOf(maxDisplay, length))
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { idx ->
            val filled = idx < length
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isError -> PanicCrimson
                            filled -> StealthEmerald
                            else -> Color.Transparent
                        }
                    )
                    .border(
                        width = 1.6.dp,
                        color = when {
                            isError -> PanicCrimson
                            filled -> StealthEmerald
                            else -> HairlineBorder
                        },
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
private fun TacticalNumericKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )
    Column(
        modifier = Modifier.widthIn(max = 320.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { digit ->
                    KeypadButton(digit = digit, onClick = { onDigit(digit) })
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Backspace
            Surface(
                onClick = onBackspace,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        tint = TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            KeypadButton(digit = "0", onClick = { onDigit("0") })

            // Confirm / Enter
            Surface(
                onClick = onConfirm,
                enabled = confirmEnabled,
                shape = CircleShape,
                color = if (confirmEnabled) StealthEmerald else ObsidianCardElevated,
                modifier = Modifier
                    .size(72.dp)
                    .testTag("pin_confirm_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "OK",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (confirmEnabled) OnEmerald else TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(digit: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = ObsidianCard,
        modifier = Modifier
            .size(72.dp)
            .border(0.8.dp, HairlineBorder, CircleShape)
            .testTag("pin_key_$digit")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}
