package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.Individual
import com.example.data.model.StrikeEvent
import com.example.data.repository.IndividualRepository
import com.example.ui.components.DynamicAnimatedProfileCard
import com.example.ui.components.GlassTypeBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassInnerPanel
import com.example.ui.components.PersonFirstStrikeLocationDialogHost
import com.example.ui.components.PersonHistoricalStrikesEditorDialog
import com.example.ui.components.PersonMultiStrikeDialog
import com.example.ui.components.StrikeEventLocationDialogHost
import com.example.ui.components.StrikerStatusBadge
import com.example.ui.theme.DayCyan
import com.example.ui.theme.DayEmerald
import com.example.ui.theme.DayOrange
import com.example.ui.theme.DayPurple
import com.example.ui.theme.DayRose
import com.example.ui.theme.DayTextPrimary
import com.example.ui.theme.LocalAppDarkTheme
import com.example.ui.theme.LocalScaffoldContentPadding
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.NeonSky
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.viewmodel.IndividualViewModel
import com.example.util.HapticHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class DetailSectionTab {
    ALL,
    SPECS,
    STRIKES,
    LOCATIONS
}

private enum class StrikeTimelineFilter {
    ALL,
    FIRST,
    ROUTINE,
    HISTORICAL
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StrikerDetailScreen(
    individualId: Long,
    viewModel: IndividualViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToStrike: (Long) -> Unit,
    onNavigateToCompare: (Long) -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = LocalAppDarkTheme.current
) {
    BackHandler {
        onNavigateBack()
    }

    val allList by viewModel.allIndividuals.collectAsStateWithLifecycle()
    val lastStrikeMap by viewModel.individualLastStrikeMap.collectAsStateWithLifecycle()
    val allStrikeEvents by viewModel.allStrikeEvents.collectAsStateWithLifecycle()
    val historicalByIndividual by viewModel.historicalStrikesByIndividual.collectAsStateWithLifecycle()
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isHapticFeedbackEnabled by viewModel.isHapticFeedbackEnabled

    val isAr = currentLang == "ar"
    val isFr = currentLang == "fr"
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scaffoldPadding = LocalScaffoldContentPadding.current

    val accentCyan = if (isDarkTheme) NeonCyan else DayCyan
    val accentEmerald = if (isDarkTheme) NeonEmerald else DayEmerald
    val accentAmber = if (isDarkTheme) NeonAmber else DayOrange
    val accentViolet = if (isDarkTheme) NeonViolet else DayPurple
    val accentRose = if (isDarkTheme) NeonRose else DayRose
    val routineMagenta = Color(0xFFD946EF)

    val individual = remember(allList, individualId) {
        allList.firstOrNull { it.id == individualId }
    }
    val personStrikeEvents = remember(allStrikeEvents, individualId) {
        allStrikeEvents
            .filter { it.individualId == individualId }
            .sortedWith(
                compareByDescending<StrikeEvent> { it.timestamp }
                    .thenByDescending { it.id }
            )
    }
    val personHistoricalByYear = remember(historicalByIndividual, personStrikeEvents, individualId) {
        val fromMap = historicalByIndividual[individualId].orEmpty()
        if (fromMap.isNotEmpty()) {
            fromMap.sortedByDescending { it.first }
        } else {
            personStrikeEvents
                .filter { IndividualRepository.isHistoricalStrikeType(it.strikeType) && it.count > 0 }
                .groupBy { it.year }
                .mapValues { (_, list) -> list.sumOf { it.count } }
                .toList()
                .sortedByDescending { it.first }
        }
    }

    var selectedSection by remember(individualId) { mutableStateOf(DetailSectionTab.ALL) }
    var selectedTimelineFilter by remember(individualId) { mutableStateOf(StrikeTimelineFilter.ALL) }
    var showAllTimelineEvents by remember(individualId) { mutableStateOf(false) }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showHistoricalEditDialog by remember { mutableStateOf(false) }
    var showFirstLocationDialog by remember { mutableStateOf(false) }
    var showMultiStrikeDialog by remember { mutableStateOf(false) }
    var strikeEventForLocationEdit by remember { mutableStateOf<StrikeEvent?>(null) }

    if (individual == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(
                    top = scaffoldPadding.calculateTopPadding() + 16.dp,
                    bottom = scaffoldPadding.calculateBottomPadding() + 16.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                darkTheme = isDarkTheme
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOff,
                        contentDescription = null,
                        tint = accentRose,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = when {
                            isAr -> "لم يتم العثور على ملف الضارب"
                            isFr -> "Profil striker introuvable"
                            else -> "Striker profile not found"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentCyan.copy(alpha = 0.18f))
                            .border(1.dp, accentCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateBack)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("striker_detail_back_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = accentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.nav_dashboard),
                                fontWeight = FontWeight.Bold,
                                color = accentCyan
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val status = viewModel.getStatusForIndividual(individual, lastStrikeMap)
    val firstStrikesCount = remember(personStrikeEvents) {
        personStrikeEvents.filter { it.isFirstStrike }.sumOf { it.count.coerceAtLeast(1) }
    }
    val routineStrikesCount = remember(personStrikeEvents) {
        personStrikeEvents.filter {
            !it.isFirstStrike && (it.hasLocation || !IndividualRepository.isHistoricalStrikeType(it.strikeType))
        }.sumOf { it.count.coerceAtLeast(1) }
    }
    val historicalStrikesCount = remember(personHistoricalByYear, personStrikeEvents) {
        if (personHistoricalByYear.isNotEmpty()) {
            personHistoricalByYear.sumOf { it.second }
        } else {
            personStrikeEvents.filter { IndividualRepository.isHistoricalStrikeType(it.strikeType) }
                .sumOf { it.count.coerceAtLeast(0) }
        }
    }
    val pinnedLocationEvents = remember(personStrikeEvents) {
        personStrikeEvents.filter { it.hasLocation }
    }
    val formattedUpdatedAt = remember(individual.updatedAt, currentLang) {
        val locale = when (currentLang) {
            "ar" -> Locale("ar")
            "fr" -> Locale("fr")
            else -> Locale.US
        }
        SimpleDateFormat("yyyy-MM-dd • HH:mm", locale).format(Date(individual.updatedAt))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(
                top = scaffoldPadding.calculateTopPadding() + 4.dp,
                bottom = scaffoldPadding.calculateBottomPadding()
            )
            .testTag("striker_detail_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 24.dp
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Tactical Action Strip (Back + Edit / Strike / Compare / Delete)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDarkTheme) Color(0x281E293B) else Color(0xECFFFFFF))
                        .border(1.dp, accentCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .clickable {
                            HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                            onNavigateBack()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("striker_detail_back_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.nav_dashboard),
                        tint = accentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.nav_dashboard),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PlusJakartaSans,
                        color = accentCyan
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailTopActionCircle(
                        icon = Icons.Default.Bolt,
                        contentDescription = stringResource(R.string.nav_strike),
                        tint = accentAmber,
                        isDarkTheme = isDarkTheme,
                        testTag = "striker_detail_strike_btn",
                        onClick = {
                            HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                            onNavigateToStrike(individual.id)
                        }
                    )
                    DetailTopActionCircle(
                        icon = Icons.AutoMirrored.Filled.CompareArrows,
                        contentDescription = stringResource(R.string.nav_compare),
                        tint = accentViolet,
                        isDarkTheme = isDarkTheme,
                        testTag = "striker_detail_compare_btn",
                        onClick = {
                            HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                            onNavigateToCompare(individual.id)
                        }
                    )
                    DetailTopActionCircle(
                        icon = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.update_record),
                        tint = accentEmerald,
                        isDarkTheme = isDarkTheme,
                        testTag = "record_edit_btn_${individual.id}",
                        onClick = {
                            HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                            viewModel.openDataEntryForEdit(individual)
                        }
                    )
                    DetailTopActionCircle(
                        icon = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = accentRose,
                        isDarkTheme = isDarkTheme,
                        testTag = "striker_detail_delete_btn",
                        onClick = {
                            HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                            showDeleteConfirmDialog = true
                        }
                    )
                }
            }

            // 2. Hero Striker Identity & Telemetry Banner
            DynamicAnimatedProfileCard(
                status = status,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("striker_detail_hero_card"),
                shape = RoundedCornerShape(22.dp),
                darkTheme = isDarkTheme
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = individual.fullName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                fontFamily = PlusJakartaSans,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StrikerStatusBadge(status = status, darkTheme = isDarkTheme)
                                GlassTypeBadge(type = individual.type, darkTheme = isDarkTheme)
                            }
                        }

                        // Last updated badge
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = when {
                                    isAr -> "آخر تحديث"
                                    isFr -> "Mise à jour"
                                    else -> "Updated"
                                },
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formattedUpdatedAt,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = PlusJakartaSans,
                                color = accentCyan
                            )
                        }
                    }

                    // Phone Number strip (Copy if present, or quick Edit prompt if empty)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDarkTheme) Color(0x201E293B) else Color(0x90F1F5F9))
                            .border(
                                1.dp,
                                accentCyan.copy(alpha = if (individual.phoneNumber.isNotBlank()) 0.38f else 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                                if (individual.phoneNumber.isNotBlank()) {
                                    clipboardManager.setText(AnnotatedString(individual.phoneNumber))
                                } else {
                                    viewModel.openDataEntryForEdit(individual)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("striker_detail_phone_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = stringResource(R.string.phone_number),
                                tint = if (individual.phoneNumber.isNotBlank()) accentCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (individual.phoneNumber.isNotBlank()) {
                                    individual.phoneNumber
                                } else when {
                                    isAr -> "لا يوجد رقم هاتف — اضغط لإضافته"
                                    isFr -> "Aucun numéro — appuyez pour ajouter"
                                    else -> "No phone linked — tap to add"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = if (individual.phoneNumber.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                                color = if (individual.phoneNumber.isNotBlank()) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (individual.phoneNumber.isNotBlank()) Icons.Default.ContentCopy else Icons.Default.Edit,
                            contentDescription = null,
                            tint = accentCyan,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // 3-Column Primary KPI Telemetry Strip (BOOST, Strikes, Total Score)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroKpiTile(
                            label = if (isAr) "BOOST" else "BOOST",
                            value = "${individual.boost}",
                            accent = accentEmerald,
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier.weight(1f)
                        )
                        HeroKpiTile(
                            label = when {
                                isAr -> "الضربات"
                                isFr -> "Strikes"
                                else -> "Strikes"
                            },
                            value = "${individual.strikeCount}",
                            accent = accentAmber,
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("record_strike_count_${individual.id}")
                        )
                        HeroKpiTile(
                            label = when {
                                isAr -> "النتيجة"
                                isFr -> "Score"
                                else -> "Total Score"
                            },
                            value = "${individual.totalScore}",
                            accent = NeonSky,
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                }
            }

            // 3. Clean Section Focus Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val sectionTabs = listOf(
                    DetailSectionTab.ALL to when {
                        isAr -> "الكل"
                        isFr -> "Tout"
                        else -> "All Details"
                    },
                    DetailSectionTab.SPECS to when {
                        isAr -> "المعلومات والمقاييس"
                        isFr -> "Specs & Scores"
                        else -> "Specs & Ratings"
                    },
                    DetailSectionTab.STRIKES to when {
                        isAr -> "الضربات والسجل"
                        isFr -> "Strikes & Logs"
                        else -> "Strikes & History"
                    },
                    DetailSectionTab.LOCATIONS to when {
                        isAr -> "المواقع"
                        isFr -> "Lieux"
                        else -> "Locations"
                    }
                )
                sectionTabs.forEach { (tab, label) ->
                    val isSelected = selectedSection == tab
                    val tabColor = when (tab) {
                        DetailSectionTab.ALL -> accentCyan
                        DetailSectionTab.SPECS -> accentEmerald
                        DetailSectionTab.STRIKES -> accentAmber
                        DetailSectionTab.LOCATIONS -> accentViolet
                    }
                    Box(
                        modifier = Modifier
                            .testTag("detail_section_tab_${tab.name.lowercase()}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) tabColor.copy(alpha = if (isDarkTheme) 0.24f else 0.16f)
                                else if (isDarkTheme) Color(0x181E293B) else Color(0xD8FFFFFF)
                            )
                            .border(
                                if (isSelected) 1.4.dp else 1.dp,
                                if (isSelected) tabColor else tabColor.copy(alpha = 0.25f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                                selectedSection = tab
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontFamily = PlusJakartaSans,
                            color = if (isSelected) tabColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 4. SECTION 1: Physical Metrics, Dimensions & S/F/C Tactical Scores
            if (selectedSection == DetailSectionTab.ALL || selectedSection == DetailSectionTab.SPECS) {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("person_specs_panel_${individual.id}"),
                    shape = RoundedCornerShape(20.dp),
                    darkTheme = isDarkTheme
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeaderRow(
                            icon = Icons.Default.Straighten,
                            title = when {
                                isAr -> "المقاييس والتقييمات الفنية"
                                isFr -> "Mesures & Évaluations"
                                else -> "Measurements & Tactical Ratings"
                            },
                            accent = accentEmerald,
                            actionLabel = when {
                                isAr -> "تعديل"
                                isFr -> "Modifier"
                                else -> "Edit Info"
                            },
                            actionTestTag = "striker_detail_edit_specs_btn",
                            isDarkTheme = isDarkTheme,
                            onActionClick = {
                                HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                                viewModel.openDataEntryForEdit(individual)
                            }
                        )

                        // Dimensions 3-up row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DimensionTile(
                                label = stringResource(R.string.length),
                                value = "${individual.length}",
                                accent = accentCyan,
                                isDarkTheme = isDarkTheme,
                                modifier = Modifier.weight(1f)
                            )
                            DimensionTile(
                                label = stringResource(R.string.width),
                                value = "${individual.width}",
                                accent = accentViolet,
                                isDarkTheme = isDarkTheme,
                                modifier = Modifier.weight(1f)
                            )
                            DimensionTile(
                                label = stringResource(R.string.size),
                                value = "${individual.size}",
                                accent = accentEmerald,
                                isDarkTheme = isDarkTheme,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // S / F / C Bars
                        LiquidGlassInnerPanel(
                            modifier = Modifier.fillMaxWidth(),
                            darkTheme = isDarkTheme
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.scores_breakdown),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = PlusJakartaSans,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                ScoreBarRow(label = "S", value = individual.sScore, accent = NeonSky, isDarkTheme = isDarkTheme)
                                ScoreBarRow(label = "F", value = individual.fScore, accent = NeonViolet, isDarkTheme = isDarkTheme)
                                ScoreBarRow(label = "C", value = individual.cScore, accent = NeonAmber, isDarkTheme = isDarkTheme)
                            }
                        }

                        // Formula Summary Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            accentEmerald.copy(alpha = if (isDarkTheme) 0.16f else 0.10f),
                                            accentCyan.copy(alpha = if (isDarkTheme) 0.14f else 0.08f)
                                        )
                                    )
                                )
                                .border(0.9.dp, accentEmerald.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Speed,
                                        contentDescription = null,
                                        tint = accentEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${individual.boost} × ${individual.strikeCount}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = PlusJakartaSans,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "= ${individual.totalScore}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = PlusJakartaSans,
                                    color = accentAmber
                                )
                            }
                        }
                    }
                }
            }

            // 5. SECTION 2: Strikes, Yearly Historical Strikes & Strike Event Log
            if (selectedSection == DetailSectionTab.ALL || selectedSection == DetailSectionTab.STRIKES) {
                // 5A. Historical Strikes by Year
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("person_yearly_strikes_panel_${individual.id}"),
                    shape = RoundedCornerShape(20.dp),
                    darkTheme = isDarkTheme
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeaderRow(
                            icon = Icons.Default.History,
                            title = when {
                                isAr -> "الضربات التاريخية حسب السنة"
                                isFr -> "Strikes historiques par année"
                                else -> "Historical Strikes by Year"
                            },
                            accent = accentCyan,
                            actionLabel = when {
                                isAr -> "تعديل"
                                isFr -> "Modifier"
                                else -> "Edit"
                            },
                            actionTestTag = "btn_edit_person_yearly_strikes_${individual.id}",
                            isDarkTheme = isDarkTheme,
                            onActionClick = {
                                HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                                showHistoricalEditDialog = true
                            }
                        )

                        if (personHistoricalByYear.isEmpty()) {
                            Text(
                                text = when {
                                    isAr -> "لا توجد ضربات تاريخية مسجلة حسب السنة بعد"
                                    isFr -> "Aucun strike historique enregistré par année"
                                    else -> "No historical yearly strikes logged yet"
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                personHistoricalByYear.forEach { (yr, cnt) ->
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(accentEmerald.copy(alpha = if (isDarkTheme) 0.16f else 0.12f))
                                            .border(1.dp, accentEmerald.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "$yr:",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentCyan
                                        )
                                        Text(
                                            text = "$cnt",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = accentEmerald
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5B. Full Strikes & Activity Log + Multi-Strike Adder
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("person_multi_strike_panel_${individual.id}"),
                    shape = RoundedCornerShape(20.dp),
                    darkTheme = isDarkTheme
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accentAmber.copy(alpha = 0.18f))
                                        .border(1.dp, accentAmber.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Whatshot,
                                        contentDescription = null,
                                        tint = accentAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = when {
                                            isAr -> "سجل السترايكات والتسجيلات"
                                            isFr -> "Journal des strikes & activités"
                                            else -> "Strikes Log & Events"
                                        },
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = PlusJakartaSans,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when {
                                            isAr -> "أولى: $firstStrikesCount • روتيني: $routineStrikesCount • تاريخي: $historicalStrikesCount"
                                            isFr -> "Premier: $firstStrikesCount • Routinier: $routineStrikesCount • Hist.: $historicalStrikesCount"
                                            else -> "First: $firstStrikesCount • Routine: $routineStrikesCount • Historical: $historicalStrikesCount"
                                        },
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                NeonAmber.copy(alpha = 0.24f),
                                                routineMagenta.copy(alpha = 0.22f)
                                            )
                                        )
                                    )
                                    .border(1.dp, NeonAmber.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                                        showMultiStrikeDialog = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("btn_add_multi_strike_${individual.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = NeonAmber,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = when {
                                            isAr -> "إضافة سترايكات"
                                            isFr -> "Ajouter"
                                            else -> "Add Strikes"
                                        },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDarkTheme) Color.White else DayTextPrimary
                                    )
                                }
                            }
                        }

                        // Filter chips for timeline
                        if (personStrikeEvents.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val timelineFilters = listOf(
                                    StrikeTimelineFilter.ALL to when {
                                        isAr -> "الكل (${personStrikeEvents.size})"
                                        isFr -> "Tous (${personStrikeEvents.size})"
                                        else -> "All (${personStrikeEvents.size})"
                                    },
                                    StrikeTimelineFilter.FIRST to "First Strike",
                                    StrikeTimelineFilter.ROUTINE to when {
                                        isAr -> "روتيني"
                                        isFr -> "Routinier"
                                        else -> "Routine"
                                    },
                                    StrikeTimelineFilter.HISTORICAL to when {
                                        isAr -> "تاريخي"
                                        isFr -> "Historique"
                                        else -> "Historical"
                                    }
                                )
                                timelineFilters.forEach { (flt, fltLabel) ->
                                    val selected = selectedTimelineFilter == flt
                                    val fltColor = when (flt) {
                                        StrikeTimelineFilter.ALL -> accentCyan
                                        StrikeTimelineFilter.FIRST -> NeonAmber
                                        StrikeTimelineFilter.ROUTINE -> routineMagenta
                                        StrikeTimelineFilter.HISTORICAL -> accentEmerald
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(
                                                if (selected) fltColor.copy(alpha = 0.2f)
                                                else if (isDarkTheme) Color(0x16FFFFFF) else Color(0xFFE2E8F0)
                                            )
                                            .border(
                                                0.9.dp,
                                                if (selected) fltColor else Color.Transparent,
                                                RoundedCornerShape(9.dp)
                                            )
                                            .clickable { selectedTimelineFilter = flt }
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = fltLabel,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) fltColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        val filteredEvents = remember(personStrikeEvents, selectedTimelineFilter) {
                            when (selectedTimelineFilter) {
                                StrikeTimelineFilter.ALL -> personStrikeEvents.sortedWith(
                                    compareByDescending<StrikeEvent> { it.hasLocation }
                                        .thenByDescending { it.timestamp }
                                        .thenByDescending { it.id }
                                )
                                StrikeTimelineFilter.FIRST -> personStrikeEvents.filter { it.isFirstStrike }
                                StrikeTimelineFilter.ROUTINE -> personStrikeEvents.filter {
                                    !it.isFirstStrike && !IndividualRepository.isHistoricalStrikeType(it.strikeType)
                                }
                                StrikeTimelineFilter.HISTORICAL -> personStrikeEvents.filter {
                                    IndividualRepository.isHistoricalStrikeType(it.strikeType)
                                }
                            }
                        }
                        val visibleEvents = if (showAllTimelineEvents || selectedSection == DetailSectionTab.STRIKES) {
                            filteredEvents
                        } else {
                            filteredEvents.take(8)
                        }

                        if (filteredEvents.isEmpty()) {
                            Text(
                                text = when {
                                    isAr -> "لا توجد تسجيلات سترايك مطابقة بعد — اضغط «إضافة سترايكات» للبدء."
                                    isFr -> "Aucun strike enregistré pour ce filtre."
                                    else -> "No strike events logged yet — tap Add Strikes to begin."
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                visibleEvents.forEach { ev ->
                                    StrikeDetailEventRow(
                                        event = ev,
                                        isDarkTheme = isDarkTheme,
                                        isAr = isAr,
                                        isFr = isFr,
                                        accentCyan = accentCyan,
                                        accentEmerald = accentEmerald,
                                        accentRose = accentRose,
                                        routineMagenta = routineMagenta,
                                        onEditLocation = { strikeEventForLocationEdit = ev },
                                        onDeleteEvent = {
                                            HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                                            viewModel.deleteStrikeEvent(ev)
                                        }
                                    )
                                }
                            }
                            if (filteredEvents.size > 8 && selectedSection != DetailSectionTab.STRIKES) {
                                TextButton(
                                    onClick = { showAllTimelineEvents = !showAllTimelineEvents },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text(
                                        text = if (showAllTimelineEvents) {
                                            if (isAr) "عرض أقل" else "Show less"
                                        } else {
                                            if (isAr) "عرض كل السجل (${filteredEvents.size})" else "Show all (${filteredEvents.size})"
                                        },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. SECTION 3: Geospatial Footprint & Mapped Locations
            if (selectedSection == DetailSectionTab.ALL || selectedSection == DetailSectionTab.LOCATIONS) {
                val firstEventFallback = remember(pinnedLocationEvents) {
                    pinnedLocationEvents.firstOrNull { it.isFirstStrike }
                }
                val hasFirstLoc = individual.hasFirstStrikeLocation || firstEventFallback != null
                val primaryLat = if (individual.hasFirstStrikeLocation) individual.firstStrikeLat else firstEventFallback?.lat
                val primaryLng = if (individual.hasFirstStrikeLocation) individual.firstStrikeLng else firstEventFallback?.lng
                val primaryPlace = if (individual.hasFirstStrikeLocation) {
                    individual.firstStrikePlaceName
                } else {
                    firstEventFallback?.placeName.orEmpty()
                }
                val pinnedPlaceLabels = remember(pinnedLocationEvents) {
                    pinnedLocationEvents.map { ev ->
                        ev.placeName.ifBlank {
                            String.format(Locale.US, "%.4f, %.4f", ev.lat, ev.lng)
                        }
                    }.distinct()
                }

                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("person_first_strike_location_panel_${individual.id}"),
                    shape = RoundedCornerShape(20.dp),
                    darkTheme = isDarkTheme
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeaderRow(
                            icon = Icons.Default.LocationOn,
                            title = when {
                                isAr -> "مواقع الشخص والخريطة"
                                isFr -> "Localisations sur la carte"
                                else -> "Geospatial Locations"
                            },
                            accent = if (hasFirstLoc) accentAmber else accentCyan,
                            actionLabel = when {
                                hasFirstLoc && isAr -> "تعديل"
                                hasFirstLoc && isFr -> "Modifier"
                                hasFirstLoc -> "Edit"
                                isAr -> "تحديد"
                                isFr -> "Épingler"
                                else -> "Pin"
                            },
                            actionTestTag = "btn_edit_person_location_${individual.id}",
                            isDarkTheme = isDarkTheme,
                            onActionClick = {
                                HapticHelper.triggerActionHaptic(context, isHapticFeedbackEnabled)
                                showFirstLocationDialog = true
                            }
                        )

                        // Primary First-Strike Pin Card
                        LiquidGlassInnerPanel(
                            modifier = Modifier.fillMaxWidth(),
                            darkTheme = isDarkTheme
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            (if (hasFirstLoc) accentAmber else accentCyan).copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MyLocation,
                                        contentDescription = null,
                                        tint = if (hasFirstLoc) accentAmber else accentCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            isAr -> "موقع الضربة الأولى (الأساسي)"
                                            isFr -> "Premier strike (Principal)"
                                            else -> "Primary First-Strike Location"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentCyan
                                    )
                                    Text(
                                        text = when {
                                            hasFirstLoc -> {
                                                val coords = String.format(Locale.US, "%.4f, %.4f", primaryLat, primaryLng)
                                                primaryPlace.ifBlank { coords }
                                            }
                                            pinnedPlaceLabels.isNotEmpty() -> {
                                                if (isAr) {
                                                    "مواقع مسجلة (${pinnedLocationEvents.size}): ${pinnedPlaceLabels.joinToString(" • ")}"
                                                } else {
                                                    "Pinned strike locations (${pinnedLocationEvents.size}): ${pinnedPlaceLabels.joinToString(" • ")}"
                                                }
                                            }
                                            else -> when {
                                                isAr -> "لم يتم تحديد موقع بعد — اضغط «تحديد» لوضعه على الخريطة"
                                                isFr -> "Aucun lieu épinglé pour le moment"
                                                else -> "No primary location pinned yet"
                                            }
                                        },
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (hasFirstLoc && primaryLat != null && primaryLng != null && primaryPlace.isNotBlank()) {
                                        Text(
                                            text = String.format(Locale.US, "%.5f, %.5f", primaryLat, primaryLng),
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // List of All Pinned Event Locations for quick jump/edit
                        if (pinnedLocationEvents.isNotEmpty()) {
                            Text(
                                text = when {
                                    isAr -> "جميع نقاط السترايك المثبتة (${pinnedLocationEvents.size})"
                                    isFr -> "Tous les points enregistrés (${pinnedLocationEvents.size})"
                                    else -> "All Pinned Strike Points (${pinnedLocationEvents.size})"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                pinnedLocationEvents.forEach { ev ->
                                    val pinColor = if (ev.isFirstStrike) NeonAmber else routineMagenta
                                    val coordsLabel = String.format(Locale.US, "%.4f, %.4f", ev.lat, ev.lng)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isDarkTheme) Color(0x1C1E293B) else Color(0xFFF1F5F9))
                                            .border(0.9.dp, pinColor.copy(alpha = 0.38f), RoundedCornerShape(12.dp))
                                            .clickable { strikeEventForLocationEdit = ev }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = pinColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = ev.placeName.ifBlank { coordsLabel },
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${if (ev.isFirstStrike) "First Strike" else if (isAr) "روتيني" else "Routine"} • +${ev.count} • ${ev.date} • $coordsLabel",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = if (isAr) "تعديل الموقع" else "Edit location",
                                            tint = accentCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Hosts scoped cleanly to StrikerDetailScreen
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = if (isDarkTheme) Color(0xFF0E1729) else Color(0xFFF8FAFC),
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = { Text(stringResource(R.string.confirm_delete_title)) },
            text = { Text("${stringResource(R.string.confirm_delete_msg)}\n(${individual.fullName})") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteIndividual(individual)
                        showDeleteConfirmDialog = false
                        onNavigateBack()
                    },
                    modifier = Modifier.testTag("confirm_delete_btn")
                ) {
                    Text(stringResource(R.string.delete), color = accentRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showHistoricalEditDialog) {
        PersonHistoricalStrikesEditorDialog(
            individual = individual,
            personStrikeEvents = personStrikeEvents,
            initialHistoricalByYear = personHistoricalByYear,
            onLoadHistoricalFromDb = { viewModel.loadHistoricalStrikesByYear(individual.id) },
            currentLang = currentLang,
            isDarkTheme = isDarkTheme,
            isHapticEnabled = isHapticFeedbackEnabled,
            onDismiss = { showHistoricalEditDialog = false },
            onSave = { editedEntries ->
                viewModel.saveHistoricalStrikesForPerson(individual.id, editedEntries) {
                    showHistoricalEditDialog = false
                }
            }
        )
    }

    if (showFirstLocationDialog) {
        PersonFirstStrikeLocationDialogHost(
            target = individual,
            personStrikeEvents = personStrikeEvents,
            currentLang = currentLang,
            isDarkTheme = isDarkTheme,
            onConfirm = { lat, lng, place ->
                viewModel.updatePersonFirstStrikeLocation(individual.id, lat, lng, place)
                showFirstLocationDialog = false
            },
            onClear = {
                viewModel.updatePersonFirstStrikeLocation(individual.id, null, null, "")
                showFirstLocationDialog = false
            },
            onDismiss = { showFirstLocationDialog = false }
        )
    }

    if (showMultiStrikeDialog) {
        PersonMultiStrikeDialog(
            individual = individual,
            personStrikeEvents = personStrikeEvents,
            currentLang = currentLang,
            isDarkTheme = isDarkTheme,
            isHapticEnabled = isHapticFeedbackEnabled,
            onDismiss = { showMultiStrikeDialog = false },
            onConfirmAdd = { count, isFirstStrike, lat, lng, placeName ->
                viewModel.recordStrikesWithLocation(
                    id = individual.id,
                    delta = count,
                    isFirstStrike = isFirstStrike,
                    lat = lat,
                    lng = lng,
                    placeName = placeName
                )
                showMultiStrikeDialog = false
            }
        )
    }

    strikeEventForLocationEdit?.let { targetEvent ->
        StrikeEventLocationDialogHost(
            targetEvent = targetEvent,
            ownerPerson = individual,
            personStrikeEvents = personStrikeEvents,
            currentLang = currentLang,
            isDarkTheme = isDarkTheme,
            onConfirm = { lat, lng, place, isFirstStrike ->
                viewModel.updateStrikeEventLocation(
                    eventId = targetEvent.id,
                    lat = lat,
                    lng = lng,
                    placeName = place,
                    isFirstStrike = isFirstStrike
                )
                strikeEventForLocationEdit = null
            },
            onClear = {
                viewModel.updateStrikeEventLocation(
                    eventId = targetEvent.id,
                    lat = null,
                    lng = null,
                    placeName = "",
                    isFirstStrike = targetEvent.isFirstStrike
                )
                strikeEventForLocationEdit = null
            },
            onDismiss = { strikeEventForLocationEdit = null }
        )
    }
}

@Composable
private fun DetailTopActionCircle(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    isDarkTheme: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = if (isDarkTheme) 0.16f else 0.12f))
            .border(1.dp, tint.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun HeroKpiTile(
    label: String,
    value: String,
    accent: Color,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = if (isDarkTheme) 0.14f else 0.10f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            fontFamily = PlusJakartaSans,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SectionHeaderRow(
    icon: ImageVector,
    title: String,
    accent: Color,
    actionLabel: String,
    actionTestTag: String,
    isDarkTheme: Boolean,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = PlusJakartaSans,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = if (isDarkTheme) 0.18f else 0.12f))
                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag(actionTestTag),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = actionLabel,
                    tint = accent,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = actionLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun DimensionTile(
    label: String,
    value: String,
    accent: Color,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDarkTheme) Color(0x1E1E293B) else Color(0x88F1F5F9))
            .border(0.9.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = PlusJakartaSans,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = PlusJakartaSans,
            color = accent
        )
    }
}

@Composable
private fun ScoreBarRow(
    label: String,
    value: Double,
    accent: Color,
    isDarkTheme: Boolean
) {
    val progress = (value / 100.0).toFloat().coerceIn(0.04f, 1f)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                fontFamily = PlusJakartaSans,
                color = accent
            )
            Text(
                text = "$value",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = PlusJakartaSans,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(if (isDarkTheme) Color(0x22FFFFFF) else Color(0xFFE2E8F0))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent.copy(alpha = 0.72f), accent)
                        )
                    )
            )
        }
    }
}

@Composable
private fun StrikeDetailEventRow(
    event: StrikeEvent,
    isDarkTheme: Boolean,
    isAr: Boolean,
    isFr: Boolean,
    accentCyan: Color,
    accentEmerald: Color,
    accentRose: Color,
    routineMagenta: Color,
    onEditLocation: () -> Unit,
    onDeleteEvent: () -> Unit
) {
    val isHistorical = IndividualRepository.isHistoricalStrikeType(event.strikeType)
    val catColor = when {
        event.isFirstStrike -> NeonAmber
        isHistorical -> accentEmerald
        else -> routineMagenta
    }
    val catLabel = when {
        event.isFirstStrike -> "First Strike"
        isHistorical -> when {
            isAr -> "تاريخي"
            isFr -> "Historique"
            else -> "Historical"
        }
        else -> when {
            isAr -> "روتيني"
            isFr -> "Routinier"
            else -> "Routine"
        }
    }
    val locText = if (event.hasLocation) {
        event.placeName.ifBlank {
            String.format(Locale.US, "%.4f, %.4f", event.lat, event.lng)
        }
    } else when {
        isAr -> "تحديد الموقع"
        isFr -> "Définir lieu"
        else -> "Set Location"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isDarkTheme) Color(0x1E1E293B) else Color(0xFFF1F5F9))
            .border(1.dp, catColor.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
            .padding(horizontal = 11.dp, vertical = 10.dp)
            .testTag("person_strike_event_row_${event.id}"),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(catColor.copy(alpha = 0.2f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = catLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = catColor
                    )
                }
                Text(
                    text = "+${event.count}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = if (event.time.isNotBlank()) "${event.date} • ${event.time}" else event.date,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onDeleteEvent,
                modifier = Modifier
                    .size(30.dp)
                    .testTag("btn_delete_strike_event_${event.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.delete),
                    tint = accentRose.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        if (event.notes.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Notes,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(13.dp)
                )
                Text(
                    text = event.notes,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "BOOST: ${event.performanceValue}",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (event.hasLocation) catColor.copy(alpha = 0.14f) else accentCyan.copy(alpha = 0.12f)
                    )
                    .border(
                        0.9.dp,
                        (if (event.hasLocation) catColor else accentCyan).copy(alpha = 0.45f),
                        RoundedCornerShape(9.dp)
                    )
                    .clickable(onClick = onEditLocation)
                    .padding(horizontal = 9.dp, vertical = 5.dp)
                    .testTag("btn_edit_person_strike_loc_${event.id}")
            ) {
                Icon(
                    imageVector = if (event.hasLocation) Icons.Default.LocationOn else Icons.Default.AddLocationAlt,
                    contentDescription = null,
                    tint = if (event.hasLocation) catColor else accentCyan,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = locText,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (event.hasLocation) MaterialTheme.colorScheme.onSurface else accentCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 180.dp)
                )
            }
        }
    }
}
