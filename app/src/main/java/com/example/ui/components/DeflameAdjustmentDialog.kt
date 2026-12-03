package com.example.ui.components

import android.view.SoundEffectConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.LocalAppDarkTheme
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PlusJakartaSans
import com.example.util.HapticHelper
import java.util.Locale

/**
 * Luxurious Liquid Glass Points Deduction / Penalty Adjustment Dialog.
 * Triggered from the Tune Girl quick-dock control on the Flame screen.
 * Allows selecting preset deduction options (-2, -3, -5, -10, -25, -50 PTS)
 * AND entering custom points manually via a styled text field.
 */
@Composable
fun DeflameAdjustmentDialog(
    currentFlameScore: Double,
    onDismiss: () -> Unit,
    onApply: (Double) -> Unit,
    isHapticEnabled: Boolean = true,
    isGirlMode: Boolean = true,
    currentLang: String = "ar",
    initialDeduction: Double = if (isGirlMode) 3.0 else 2.0
) {
    val isAr = currentLang == "ar"
    val context = LocalContext.current
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val isDarkTheme = LocalAppDarkTheme.current
    val useCustomGlass = LocalLiquidGlassConfig.current.customGlassEnabled

    val primaryColor = if (isGirlMode) Color(0xFFFB7185) else Color(0xFF38BDF8)
    val buttonBgColor = if (isGirlMode) Color(0xFFE11D48) else Color(0xFF0284C7)
    val chipSelectedBg = if (isGirlMode) Color(0xFFBE123C) else Color(0xFF0284C7)
    val iconVector = if (isGirlMode) Icons.Default.Favorite else Icons.Default.AcUnit
    val iconBg = if (isGirlMode) Color(0x33E11D48) else Color(0x330284C7)

    val defaultVal = initialDeduction.coerceAtLeast(0.1)
    val presets = listOf(2.0, 3.0, 5.0, 10.0, 25.0, 50.0)
    var selectedPreset by remember(defaultVal) { mutableDoubleStateOf(defaultVal) }
    var textInput by remember(defaultVal) {
        mutableStateOf(
            if (defaultVal % 1.0 == 0.0) "${defaultVal.toInt()}"
            else String.format(Locale.US, "%.1f", defaultVal)
        )
    }
    var inputError by remember { mutableStateOf<String?>(null) }

    val dialogTitle = if (isGirlMode) stringResource(R.string.girl_adjustment_title) else stringResource(R.string.deflame_adjustment_title)
    val dialogSubtitle = if (isGirlMode) stringResource(R.string.girl_adjustment_subtitle) else stringResource(R.string.deflame_adjustment_subtitle)
    val applyButtonText = if (isGirlMode) stringResource(R.string.girl_apply_action) else stringResource(R.string.deflame_apply_action)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isDarkTheme) 0.68f else 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.navigationBars))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 440.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = primaryColor.copy(alpha = 0.28f),
                        spotColor = primaryColor.copy(alpha = 0.24f)
                    )
                    .then(
                        if (useCustomGlass) {
                            Modifier.liquidGlassSurface(
                                accentColor = primaryColor,
                                isDarkTheme = isDarkTheme
                            )
                        } else {
                            Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF0F172A))
                                .border(
                                    1.2.dp,
                                    Brush.linearGradient(
                                        listOf(primaryColor.copy(alpha = 0.78f), Color(0x5538BDF8))
                                    ),
                                    RoundedCornerShape(24.dp)
                                )
                        }
                    )
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(iconBg)
                                .border(1.5.dp, primaryColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dialogTitle,
                                fontWeight = FontWeight.Bold,
                                fontFamily = PlusJakartaSans,
                                fontSize = 17.sp,
                                color = Color.White
                            )
                            Text(
                                text = dialogSubtitle,
                                fontSize = 10.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isAr) "إغلاق" else "Close",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Current Score status pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryColor.copy(alpha = 0.12f))
                        .border(1.dp, primaryColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.flame_total_points),
                            fontSize = 11.sp,
                            color = Color(0xFFCBD5E1)
                        )
                        Text(
                            text = if (isAr) {
                                "${String.format(Locale.US, "%.1f", currentFlameScore)} نقطة"
                            } else {
                                "${String.format(Locale.US, "%.1f", currentFlameScore)} PTS"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = PlusJakartaSans,
                            color = primaryColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Presets Title
                Text(
                    text = stringResource(R.string.deflame_select_preset),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Quick Preset Chips (clean 3x2 symmetrical grid)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.chunked(3).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPresets.forEach { presetVal ->
                                val isSelected = (selectedPreset == presetVal)
                                val chipText = if (isAr) "-${presetVal.toInt()} نقطة" else "-${presetVal.toInt()} PTS"

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) chipSelectedBg
                                            else Color(0x221E293B)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) primaryColor
                                            else primaryColor.copy(alpha = 0.35f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            HapticHelper.triggerActionHaptic(context, isHapticEnabled)
                                            view.playSoundEffect(SoundEffectConstants.CLICK)
                                            selectedPreset = presetVal
                                            textInput = if (presetVal % 1.0 == 0.0) "${presetVal.toInt()}" else "$presetVal"
                                            inputError = null
                                        }
                                        .padding(horizontal = 8.dp, vertical = 8.dp)
                                        .testTag("adjustment_chip_${presetVal.toInt()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chipText,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else primaryColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Manual Text Input Field
                Text(
                    text = stringResource(R.string.deflame_manual_input_label),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("""^\d*\.?\d*$"""))) {
                            textInput = input
                            val parsed = input.toDoubleOrNull()
                            if (parsed != null && parsed > 0.0) {
                                selectedPreset = parsed
                                inputError = null
                            } else if (input.isNotEmpty()) {
                                inputError = if (isAr) "أدخل قيمة أكبر من 0" else "Enter value > 0"
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.deflame_manual_input_hint),
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                        }
                    ),
                    isError = inputError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = primaryColor.copy(alpha = 0.40f),
                        focusedLabelColor = primaryColor,
                        cursorColor = primaryColor,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("adjustment_manual_input")
                )

                if (inputError != null) {
                    Text(
                        text = inputError ?: "",
                        fontSize = 10.sp,
                        color = Color(0xFFFB7185),
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = stringResource(R.string.flame_cancel_action),
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    GlassButton(
                        onClick = {
                            val points = textInput.toDoubleOrNull() ?: selectedPreset
                            if (points > 0.0) {
                                HapticHelper.triggerActionHaptic(context, isHapticEnabled)
                                view.playSoundEffect(SoundEffectConstants.CLICK)
                                onApply(points)
                                onDismiss()
                            } else {
                                inputError = if (isAr) "أدخل قيمة أكبر من 0" else "Enter value > 0"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = buttonBgColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("adjustment_apply_btn")
                    ) {
                        Text(
                            text = applyButtonText,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
