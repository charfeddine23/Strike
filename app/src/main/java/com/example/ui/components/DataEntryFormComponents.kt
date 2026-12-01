package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NeonRose
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.viewmodel.IndividualViewModel

internal enum class ScoreCategoryType {
    S, C, F
}

/**
 * Unified, collision-free section header used across all cards in DataEntryDialog.
 * Stacking subtitle below the title inside Modifier.weight(1f) guarantees zero text overlap
 * across Arabic (RTL), French, and English on narrow screens.
 */
@Composable
internal fun DataEntrySectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    accent: Color,
    isDarkTheme: Boolean,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = if (isDarkTheme) 0.18f else 0.12f))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
internal fun HistoricalStrikeEntryCard(
    year: Int,
    count: Int,
    isRowEditing: Boolean,
    inlineEditYearText: String,
    inlineEditCountText: String,
    accentCyan: Color,
    accentEmerald: Color,
    isDarkTheme: Boolean,
    isAr: Boolean,
    currentLang: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onToggleEdit: () -> Unit,
    onRemove: () -> Unit,
    onEditYearChange: (String) -> Unit,
    onEditCountChange: (String) -> Unit,
    onApplyEdit: () -> Unit,
    onCancelEdit: () -> Unit
) {
    val surfaceBg = if (isDarkTheme) Color(0xFF0E1729) else Color(0xFFF8FAFC)
    val borderColor = if (isRowEditing) {
        accentCyan.copy(alpha = 0.85f)
    } else {
        accentEmerald.copy(alpha = if (isDarkTheme) 0.36f else 0.45f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceBg)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Year & Count stacked inside weight(1f) so labels NEVER collide with action controls
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (isAr) "سنة $year" else "Year $year",
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = PlusJakartaSans,
                    fontSize = 13.sp,
                    color = accentCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isAr -> "$count ضربة"
                        currentLang == "fr" -> "$count frappes"
                        else -> "$count strikes"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = accentEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Crisp evenly spaced action strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    enabled = count > 1,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDarkTheme) Color(0x16FFFFFF) else Color(0xFFE2E8F0))
                        .testTag("dec_historical_year_$year")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = if (isAr) "إنقاص" else "Decrease",
                        tint = if (count > 1) accentCyan else accentCyan.copy(alpha = 0.35f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDarkTheme) Color(0x16FFFFFF) else Color(0xFFE2E8F0))
                        .testTag("inc_historical_year_$year")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = if (isAr) "زيادة" else "Increase",
                        tint = accentEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onToggleEdit,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isRowEditing) accentCyan.copy(alpha = 0.22f)
                            else if (isDarkTheme) Color(0x16FFFFFF) else Color(0xFFE2E8F0)
                        )
                        .testTag("edit_historical_year_$year")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = if (isAr) "تعديل" else "Edit",
                        tint = accentCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonRose.copy(alpha = if (isDarkTheme) 0.14f else 0.10f))
                        .testTag("remove_historical_year_$year")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = if (isAr) "حذف" else "Remove",
                        tint = NeonRose,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (isRowEditing) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDarkTheme) Color(0xFF09101E) else Color(0xFFF1F5F9))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inlineEditYearText,
                        onValueChange = onEditYearChange,
                        label = { Text(stringResource(R.string.year), fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentCyan,
                            unfocusedBorderColor = accentCyan.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("inline_edit_year_input_$year")
                    )
                    OutlinedTextField(
                        value = inlineEditCountText,
                        onValueChange = onEditCountChange,
                        label = { Text(stringResource(R.string.strikes_amount), fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentEmerald,
                            unfocusedBorderColor = accentEmerald.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("inline_edit_count_input_$year")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelEdit,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = onApplyEdit,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentEmerald,
                            contentColor = Color(0xFF031712)
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(40.dp)
                            .testTag("inline_edit_apply_btn_$year")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isAr -> "تطبيق"
                                currentLang == "fr" -> "Appliquer"
                                else -> "Apply"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScoreCategoryTriggerButton(
    categoryKey: String,
    valueText: String,
    selectedCount: Int,
    maxCount: Int,
    isLegacyManual: Boolean,
    accent: Color,
    currentLang: String,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasActivePoints = selectedCount > 0 || isLegacyManual
    val cardBg = when {
        hasActivePoints -> accent.copy(alpha = if (isDarkTheme) 0.18f else 0.12f)
        isDarkTheme -> Color(0xFF0E1729)
        else -> Color(0xFFF8FAFC)
    }
    val cardBorder = accent.copy(alpha = if (hasActivePoints) 0.72f else 0.30f)

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(if (hasActivePoints) 1.4.dp else 1.dp, cardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = if (isDarkTheme) 0.24f else 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = categoryKey,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = PlusJakartaSans,
                    color = accent
                )
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (isDarkTheme) 0.14f else 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = when (currentLang) {
                        "ar" -> "تعديل نقاط $categoryKey"
                        "fr" -> "Modifier les points $categoryKey"
                        else -> "Edit $categoryKey points"
                    },
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Text(
            text = valueText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            fontFamily = PlusJakartaSans,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("score_total_${categoryKey.lowercase()}")
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(accent.copy(alpha = if (isDarkTheme) 0.14f else 0.10f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (isLegacyManual) {
                    when (currentLang) {
                        "ar" -> "قيمة سابقة"
                        "fr" -> "Ancien"
                        else -> "Legacy"
                    }
                } else {
                    "$selectedCount / $maxCount"
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ScoreCategorySelectorPopup(
    categoryKey: String,
    buttons: List<String>,
    selectedButtons: Set<String>,
    scoreDisplayText: String,
    isLegacyManual: Boolean,
    accent: Color,
    currentLang: String,
    isDarkTheme: Boolean,
    onToggleButton: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val panelBg = if (isDarkTheme) Color(0xF70B1324) else Color(0xFFF8FAFC)
    val popupScroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.navigationBars))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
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
                    ambientColor = accent.copy(alpha = 0.28f),
                    spotColor = accent.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(panelBg)
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = if (isDarkTheme) 0.16f else 0.09f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.2f, 0f),
                            radius = size.width * 0.85f
                        )
                    )
                }
                .border(1.3.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                .padding(18.dp)
                .testTag("score_category_popup_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = if (isDarkTheme) 0.22f else 0.15f))
                                .border(1.2.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = categoryKey,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = accent
                            )
                        }
                        Column {
                            Text(
                                text = when (currentLang) {
                                    "ar" -> "إضافة نقاط الفئة $categoryKey"
                                    "fr" -> "Points de catégorie $categoryKey"
                                    else -> "Add $categoryKey Points"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when (currentLang) {
                                    "ar" -> "+1 نقطة لكل زر يتم إضافته"
                                    "fr" -> "+1 pt pour chaque bouton ajouté"
                                    else -> "+1 pt per selected button"
                                },
                                fontSize = 11.5.sp,
                                color = accent
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isDarkTheme) Color(0x22FFFFFF) else Color(0xFFE2E8F0))
                            .testTag("close_score_category_popup_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cancel),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = if (isDarkTheme) 0.14f else 0.10f))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (currentLang) {
                            "ar" -> "مجموع نقاط $categoryKey"
                            "fr" -> "Total $categoryKey"
                            else -> "$categoryKey Score"
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isLegacyManual) {
                            when (currentLang) {
                                "ar" -> "سابق: $scoreDisplayText"
                                "fr" -> "Ancien: $scoreDisplayText"
                                else -> "Legacy: $scoreDisplayText"
                            }
                        } else {
                            "$scoreDisplayText (${selectedButtons.size}/${buttons.size})"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = accent
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(popupScroll)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        buttons.forEach { label ->
                            val isSelected = label in selectedButtons
                            val tagSlug = label.replace(Regex("\\s+"), "_")
                            val chipBg = when {
                                isSelected -> accent.copy(alpha = if (isDarkTheme) 0.25f else 0.16f)
                                isDarkTheme -> Color(0x16FFFFFF)
                                else -> Color(0xFFE2E8F0)
                            }
                            val chipBorder = when {
                                isSelected -> accent
                                isDarkTheme -> Color(0x28FFFFFF)
                                else -> Color(0xFFCBD5E1)
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(chipBg)
                                    .border(if (isSelected) 1.5.dp else 1.dp, chipBorder, RoundedCornerShape(12.dp))
                                    .clickable { onToggleButton(label) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                                    .testTag("score_btn_${categoryKey.lowercase()}_$tagSlug"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Add,
                                        contentDescription = if (isSelected) {
                                            when (currentLang) {
                                                "ar" -> "إزالة $label"
                                                "fr" -> "Retirer $label"
                                                else -> "Remove $label"
                                            }
                                        } else {
                                            when (currentLang) {
                                                "ar" -> "إضافة $label"
                                                "fr" -> "Ajouter $label"
                                                else -> "Add $label"
                                            }
                                        },
                                        tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isSelected) {
                                        Text(
                                            text = "+1",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF06131F)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_done_score_category_popup")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (currentLang) {
                            "ar" -> "تم"
                            "fr" -> "Terminé"
                            else -> "Done"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
