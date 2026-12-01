package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.Individual
import com.example.ui.map.MapStyleHelper
import com.example.ui.theme.DayCyan
import com.example.ui.theme.DayEmerald
import com.example.ui.theme.DayOrange
import com.example.ui.theme.DayPurple
import com.example.ui.theme.LocalAppDarkTheme
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.NeonViolet
import com.example.ui.viewmodel.IndividualViewModel
import com.example.util.ContactsPickerHelper
import com.example.util.ImportedContact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Full-screen Cyberpunk Glassmorphism Data Entry Modal Sheet/Dialog.
 * Triggered directly from the "+" FAB or Edit button inside the Records Screen.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DataEntryDialog(
    viewModel: IndividualViewModel,
    onDismiss: () -> Unit,
    isDarkTheme: Boolean = LocalAppDarkTheme.current
) {
    val name by viewModel.formName.collectAsStateWithLifecycle()
    val phoneNumber by viewModel.formPhoneNumber.collectAsStateWithLifecycle()
    val type by viewModel.formType.collectAsStateWithLifecycle()
    val length by viewModel.formLength.collectAsStateWithLifecycle()
    val width by viewModel.formWidth.collectAsStateWithLifecycle()
    val sScore by viewModel.formSScore.collectAsStateWithLifecycle()
    val fScore by viewModel.formFScore.collectAsStateWithLifecycle()
    val cScore by viewModel.formCScore.collectAsStateWithLifecycle()
    val selectedSButtons by viewModel.formSelectedSButtons.collectAsStateWithLifecycle()
    val selectedCButtons by viewModel.formSelectedCButtons.collectAsStateWithLifecycle()
    val selectedFButtons by viewModel.formSelectedFButtons.collectAsStateWithLifecycle()
    val isSLegacyManual by viewModel.isSLegacyManual.collectAsStateWithLifecycle()
    val isCLegacyManual by viewModel.isCLegacyManual.collectAsStateWithLifecycle()
    val isFLegacyManual by viewModel.isFLegacyManual.collectAsStateWithLifecycle()
    val error by viewModel.formError.collectAsStateWithLifecycle()
    val historicalEntries by viewModel.formHistoricalEntries.collectAsStateWithLifecycle()
    val firstStrikeLat by viewModel.formFirstStrikeLat.collectAsStateWithLifecycle()
    val firstStrikeLng by viewModel.formFirstStrikeLng.collectAsStateWithLifecycle()
    val firstStrikePlaceName by viewModel.formFirstStrikePlaceName.collectAsStateWithLifecycle()

    val calculatedSize by viewModel.liveCalculatedSize.collectAsStateWithLifecycle()
    val calculatedBoost by viewModel.liveCalculatedBoost.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSavingForm.collectAsStateWithLifecycle()

    val isEditing = viewModel.editingId != null
    val context = LocalContext.current
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isAr = currentLang == "ar"

    val coroutineScope = rememberCoroutineScope()
    var showInAppContactsPicker by remember { mutableStateOf(false) }
    var inAppContactsList by remember { mutableStateOf<List<ImportedContact>>(emptyList()) }
    var showContactsPermissionDialog by remember { mutableStateOf(false) }
    var showLocationPicker by remember { mutableStateOf(false) }
    var activeScoreCategoryDialog by remember { mutableStateOf<ScoreCategoryType?>(null) }

    fun applyImportedContact(imported: ImportedContact) {
        if (imported.name.isNotBlank()) {
            viewModel.formName.value = imported.name
        }
        if (imported.phone.isNotBlank()) {
            viewModel.formPhoneNumber.value = imported.phone
        }
        viewModel.formError.value = null
        viewModel.notifyContactImported(imported.name, imported.phone)
    }

    val contactActivityLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val contactUri: Uri? = result.data?.data
            if (contactUri != null) {
                coroutineScope.launch {
                    val imported = try {
                        withContext(Dispatchers.IO) {
                            ContactsPickerHelper.extractContactFromUri(context, contactUri)
                        }
                    } catch (_: Throwable) {
                        null
                    }
                    if (imported != null) {
                        applyImportedContact(imported)
                    } else if (!ContactsPickerHelper.hasReadContactsPermission(context)) {
                        showContactsPermissionDialog = true
                    } else {
                        viewModel.formError.value = when (currentLang) {
                            "ar" -> "تعذر قراءة بيانات جهة الاتصال المختارة"
                            "fr" -> "Impossible de lire le contact sélectionné"
                            else -> "Could not read selected contact details"
                        }
                    }
                }
            }
        }
    }

    fun launchContactsFlow(hasPermission: Boolean) {
        val launched = ContactsPickerHelper.tryLaunchExternalPicker(
            context = context,
            launcher = contactActivityLauncher,
            hasPermission = hasPermission
        )
        if (!launched) {
            if (hasPermission) {
                coroutineScope.launch {
                    val loaded = try {
                        withContext(Dispatchers.IO) {
                            ContactsPickerHelper.loadDeviceContacts(context)
                        }
                    } catch (_: Throwable) {
                        emptyList()
                    }
                    inAppContactsList = loaded
                    showInAppContactsPicker = true
                }
            } else {
                showContactsPermissionDialog = true
            }
        }
    }

    val readContactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        launchContactsFlow(hasPermission = isGranted)
    }

    fun onOpenContacts() {
        val hasPerm = try {
            ContactsPickerHelper.hasReadContactsPermission(context)
        } catch (_: Throwable) {
            false
        }
        if (hasPerm) {
            launchContactsFlow(hasPermission = true)
        } else {
            try {
                readContactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            } catch (_: Throwable) {
                launchContactsFlow(hasPermission = false)
            }
        }
    }

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    var inputYear by remember { mutableStateOf((currentYear - 1).toString()) }
    var inputStrikeCount by remember { mutableStateOf("15") }
    var hasPendingHistoricalDraft by remember { mutableStateOf(false) }
    var inlineEditingYear by remember { mutableStateOf<Int?>(null) }
    var inlineEditYearText by remember { mutableStateOf("") }
    var inlineEditCountText by remember { mutableStateOf("") }
    val totalHistoricalStrikes = historicalEntries.sumOf { it.second }

    val modalBg = if (isDarkTheme) Color(0xFF070B14) else Color(0xFFF1F5F9)
    val accentCyan = if (isDarkTheme) NeonCyan else DayCyan
    val accentEmerald = if (isDarkTheme) NeonEmerald else DayEmerald
    val accentAmber = if (isDarkTheme) NeonAmber else DayOrange
    val accentViolet = if (isDarkTheme) NeonViolet else DayPurple
    val scrollState = rememberScrollState()
    val historicalBringIntoViewRequester = remember { BringIntoViewRequester() }
    var isHistoricalYearFocused by remember { mutableStateOf(false) }
    var isHistoricalCountFocused by remember { mutableStateOf(false) }
    val isHistoricalFocused = isHistoricalYearFocused || isHistoricalCountFocused
    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)

    LaunchedEffect(isHistoricalFocused, imeBottomPx) {
        if (isHistoricalFocused && imeBottomPx > 0) {
            delay(80)
            scrollState.animateScrollTo(scrollState.maxValue)
            historicalBringIntoViewRequester.bringIntoView()
        }
    }

    LaunchedEffect(error) {
        if (error != null) {
            scrollState.animateScrollTo(0)
        }
    }

    BackHandler(
        enabled = !showInAppContactsPicker &&
            !showContactsPermissionDialog &&
            !showLocationPicker &&
            activeScoreCategoryDialog == null
    ) {
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(modalBg)
            .testTag("data_entry_overlay")
    ) {
        // Non-interfering backdrop blocker so clicks never leak through to underlying screens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = modalBg
        ) {
            LiquidGlassBackground(darkTheme = isDarkTheme) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    // Modal Header with Close button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEditing) stringResource(R.string.update_record) else stringResource(R.string.nav_entry),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.auto_calculated),
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isEditing) {
                                Button(
                                    onClick = {
                                        viewModel.saveCurrentForm {
                                            onDismiss()
                                        }
                                    },
                                    enabled = !isSaving,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonCyan,
                                        contentColor = Color(0xFF021B26)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(44.dp)
                                        .testTag("header_update_record_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.update_record),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NeonCyan.copy(alpha = 0.2f))
                                        .border(1.dp, NeonCyan, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = if (isAr) "إدخال جديد" else "NEW ENTRY",
                                        color = NeonCyan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isDarkTheme) Color(0x221E293B) else Color(0xFFE2E8F0))
                                    .border(1.dp, accentCyan.copy(alpha = 0.45f), CircleShape)
                                    .testTag("close_data_entry_dialog_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cancel),
                                    tint = accentCyan
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                            .verticalScroll(scrollState)
                            .padding(16.dp)
                            .testTag("data_entry_scroll_container"),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Error message banner
                        if (error != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonRose.copy(alpha = 0.15f))
                                    .border(1.dp, NeonRose, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = NeonRose,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = error ?: "",
                                        color = NeonRose,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Section 1: Individual Profile & Type
                        LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                darkTheme = isDarkTheme
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.full_name),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        OutlinedButton(
                                            onClick = { onOpenContacts() },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                            modifier = Modifier
                                                .height(34.dp)
                                                .testTag("btn_import_from_contacts")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Contacts,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.import_from_contacts),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { viewModel.formName.value = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_fullname"),
                                        placeholder = { Text(stringResource(R.string.full_name_hint)) },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = { onOpenContacts() },
                                                modifier = Modifier.testTag("trailing_pick_contact_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Contacts,
                                                    contentDescription = stringResource(R.string.import_from_contacts),
                                                    tint = NeonCyan
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = Color(0x3338BDF8)
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.phone_number),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(R.string.phone_number_desc),
                                            fontSize = 11.sp,
                                            color = NeonCyan
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))

                                    OutlinedTextField(
                                        value = phoneNumber,
                                        onValueChange = { viewModel.formPhoneNumber.value = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_phone_number"),
                                        placeholder = { Text(stringResource(R.string.phone_number_hint)) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Phone,
                                                contentDescription = null,
                                                tint = NeonCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = { onOpenContacts() },
                                                modifier = Modifier.testTag("pick_phone_contact_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Contacts,
                                                    contentDescription = stringResource(R.string.import_from_contacts),
                                                    tint = NeonCyan
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = Color(0x3338BDF8)
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = stringResource(R.string.type),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Individual.VALID_TYPES.forEach { t ->
                                            val isSelected = type == t
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        when {
                                                            isSelected -> accentCyan.copy(alpha = 0.22f)
                                                            isDarkTheme -> Color(0x15FFFFFF)
                                                            else -> Color(0xFFE2E8F0)
                                                        }
                                                    )
                                                    .border(
                                                        1.5.dp,
                                                        when {
                                                            isSelected -> accentCyan
                                                            isDarkTheme -> Color(0x25FFFFFF)
                                                            else -> Color(0xFFCBD5E1)
                                                        },
                                                        RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable { viewModel.formType.value = t }
                                                    .padding(vertical = 12.dp)
                                                    .testTag("type_chip_$t"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = t,
                                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                    color = if (isSelected) accentCyan else MaterialTheme.colorScheme.onSurface,
                                                    fontSize = 14.sp
                                                )
                                            }
                                        }
                                    }
                                }
                        }

                        // Section 2: Physical Dimensions & Live SIZE Calculation
                        LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                darkTheme = isDarkTheme
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isAr) "الأبعاد الفيزيائية" else "Physical Dimensions",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(R.string.formula_size),
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = length,
                                            onValueChange = { viewModel.formLength.value = it },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("input_length"),
                                            label = { Text(stringResource(R.string.length)) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = NeonCyan,
                                                unfocusedBorderColor = Color(0x3338BDF8)
                                            )
                                        )

                                        OutlinedTextField(
                                            value = width,
                                            onValueChange = { viewModel.formWidth.value = it },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("input_width"),
                                            label = { Text(stringResource(R.string.width)) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = NeonCyan,
                                                unfocusedBorderColor = Color(0x3338BDF8)
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0x2038BDF8))
                                            .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Calculate,
                                                contentDescription = null,
                                                tint = NeonCyan,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (isAr) "الحجم المحسوب (الطول × العرض)" else "CALCULATED SIZE (L × W)",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Text(
                                            text = "$calculatedSize",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            color = NeonCyan,
                                            modifier = Modifier.testTag("preview_live_size")
                                        )
                                    }
                                }
                        }

                        // Section 3: Scores & Live BOOST Calculation
                        LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                darkTheme = isDarkTheme
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.scores_breakdown),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(R.string.formula_boost),
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    val sDisplayVal = Individual.formatNumber(
                                        IndividualViewModel.parseLocalizedDouble(sScore) ?: 0.0
                                    )
                                    val cDisplayVal = Individual.formatNumber(
                                        IndividualViewModel.parseLocalizedDouble(cScore) ?: 0.0
                                    )
                                    val fDisplayVal = Individual.formatNumber(
                                        IndividualViewModel.parseLocalizedDouble(fScore) ?: 0.0
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        ScoreCategoryTriggerButton(
                                            categoryKey = "S",
                                            valueText = sDisplayVal,
                                            selectedCount = selectedSButtons.size,
                                            maxCount = Individual.S_SCORE_BUTTONS.size,
                                            isLegacyManual = isSLegacyManual,
                                            accent = accentCyan,
                                            currentLang = currentLang,
                                            isDarkTheme = isDarkTheme,
                                            onClick = { activeScoreCategoryDialog = ScoreCategoryType.S },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("score_category_btn_s")
                                        )
                                        ScoreCategoryTriggerButton(
                                            categoryKey = "C",
                                            valueText = cDisplayVal,
                                            selectedCount = selectedCButtons.size,
                                            maxCount = Individual.C_SCORE_BUTTONS.size,
                                            isLegacyManual = isCLegacyManual,
                                            accent = accentAmber,
                                            currentLang = currentLang,
                                            isDarkTheme = isDarkTheme,
                                            onClick = { activeScoreCategoryDialog = ScoreCategoryType.C },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("score_category_btn_c")
                                        )
                                        ScoreCategoryTriggerButton(
                                            categoryKey = "F",
                                            valueText = fDisplayVal,
                                            selectedCount = selectedFButtons.size,
                                            maxCount = Individual.F_SCORE_BUTTONS.size,
                                            isLegacyManual = isFLegacyManual,
                                            accent = accentViolet,
                                            currentLang = currentLang,
                                            isDarkTheme = isDarkTheme,
                                            onClick = { activeScoreCategoryDialog = ScoreCategoryType.F },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("score_category_btn_f")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = when (currentLang) {
                                            "ar" -> "اضغط على S أو C أو F لفتح نافذة إضافة النقاط (+1 لكل زر)"
                                            "fr" -> "Appuyez sur S, C ou F pour ouvrir la fenêtre d'ajout de points"
                                            else -> "Tap S, C, or F to open the points selector popup"
                                        },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(NeonEmerald.copy(alpha = 0.2f), NeonCyan.copy(alpha = 0.15f))
                                                )
                                            )
                                            .border(1.dp, NeonEmerald.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Speed,
                                                    contentDescription = null,
                                                    tint = NeonEmerald,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isAr) "التعزيز الديناميكي" else "DYNAMIC BOOST",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            Text(
                                                text = "$calculatedBoost",
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Black,
                                                color = NeonEmerald,
                                                modifier = Modifier.testTag("preview_live_boost")
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        val s = IndividualViewModel.parseLocalizedDouble(sScore) ?: 0.0
                                        val f = IndividualViewModel.parseLocalizedDouble(fScore) ?: 0.0
                                        val c = IndividualViewModel.parseLocalizedDouble(cScore) ?: 0.0
                                        val sumScores = ((s + f + c) * 100.0).toLong() / 100.0
                                        val sizeBonus = ((calculatedSize / 100.0) * 100.0).toLong() / 100.0

                                        Text(
                                            text = if (isAr) {
                                                "($sumScores المجموع) + ($sizeBonus الحجم/100) = $calculatedBoost"
                                            } else {
                                                "($sumScores sum) + ($sizeBonus size/100) = $calculatedBoost"
                                            },
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                        }

                        // Section 3.5: First-Strike Location (Geospatial Pin for Heatmap)
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("data_entry_location_card"),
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = accentCyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = when (currentLang) {
                                                "ar" -> "موقع الضربة الأولى"
                                                "fr" -> "Lieu du premier strike"
                                                else -> "First-Strike Location"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (firstStrikeLat != null && firstStrikeLng != null) {
                                        IconButton(
                                            onClick = {
                                                viewModel.formFirstStrikeLat.value = null
                                                viewModel.formFirstStrikeLng.value = null
                                                viewModel.formFirstStrikePlaceName.value = ""
                                            },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .testTag("btn_clear_first_strike_location")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = if (isAr) "مسح الموقع" else "Clear Location",
                                                tint = NeonRose,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                val hasCoords = firstStrikeLat != null && firstStrikeLng != null
                                Text(
                                    text = if (hasCoords) {
                                        val coords = String.format(java.util.Locale.US, "%.4f, %.4f", firstStrikeLat, firstStrikeLng)
                                        if (firstStrikePlaceName.isNotBlank()) "$firstStrikePlaceName ($coords)" else coords
                                    } else {
                                        when (currentLang) {
                                            "ar" -> "اختياري — حدّد الموقع على الخريطة الحرارية"
                                            "fr" -> "Optionnel — choisissez un point sur la carte"
                                            else -> "Optional — pin coordinates on the heatmap"
                                        }
                                    },
                                    fontSize = 12.sp,
                                    color = if (hasCoords) accentCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedButton(
                                    onClick = { showLocationPicker = true },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.1.dp, accentCyan.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("btn_pick_first_strike_location")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = accentCyan,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            hasCoords && isAr -> "تغيير الموقع على الخريطة"
                                            hasCoords && currentLang == "fr" -> "Modifier sur la carte"
                                            hasCoords -> "Change Location on Map"
                                            isAr -> "تحديد على الخريطة"
                                            currentLang == "fr" -> "Choisir sur la carte"
                                            else -> "Pick on Map"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        color = accentCyan,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }

                        // Section 4: Historical Strikes Entry per Year
                        LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bringIntoViewRequester(historicalBringIntoViewRequester)
                                    .testTag("historical_strikes_section"),
                                shape = RoundedCornerShape(20.dp),
                                darkTheme = isDarkTheme
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.History,
                                                contentDescription = null,
                                                tint = NeonAmber,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stringResource(R.string.historical_strikes_title),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        if (totalHistoricalStrikes > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(NeonAmber.copy(alpha = 0.2f))
                                                    .border(1.dp, NeonAmber, RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (isAr) "الإجمالي: $totalHistoricalStrikes" else "Total: $totalHistoricalStrikes",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NeonAmber
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = stringResource(R.string.historical_strikes_desc),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = inputYear,
                                            onValueChange = { newValue ->
                                                inputYear = newValue
                                                hasPendingHistoricalDraft = true
                                                if (error != null) viewModel.formError.value = null
                                            },
                                            label = { Text(stringResource(R.string.year)) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .onFocusChanged { focusState ->
                                                    isHistoricalYearFocused = focusState.isFocused
                                                }
                                                .testTag("input_historical_year"),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = NeonCyan,
                                                unfocusedBorderColor = Color(0x3338BDF8)
                                            )
                                        )

                                        OutlinedTextField(
                                            value = inputStrikeCount,
                                            onValueChange = { newValue ->
                                                inputStrikeCount = newValue
                                                hasPendingHistoricalDraft = true
                                                if (error != null) viewModel.formError.value = null
                                            },
                                            label = { Text(stringResource(R.string.strikes_amount)) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .onFocusChanged { focusState ->
                                                    isHistoricalCountFocused = focusState.isFocused
                                                }
                                                .testTag("input_historical_count"),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = NeonEmerald,
                                                unfocusedBorderColor = Color(0x3310B981)
                                            )
                                        )

                                        Button(
                                            onClick = {
                                                val y = IndividualViewModel.parseLocalizedInt(inputYear)
                                                val c = IndividualViewModel.parseLocalizedInt(inputStrikeCount)
                                                if (y != null && y in 1950..2100 && c != null && c in 1..100_000) {
                                                    viewModel.addHistoricalYearEntry(y, c)
                                                    hasPendingHistoricalDraft = false
                                                    viewModel.formError.value = null
                                                    inputYear = (y - 1).coerceIn(1950, 2100).toString()
                                                    inputStrikeCount = "10"
                                                } else {
                                                    viewModel.formError.value = when (currentLang) {
                                                        "ar" -> "يرجى إدخال سنة صحيحة (1950-2100) وعدد ضربات صالح"
                                                        "fr" -> "Veuillez saisir une année valide (1950-2100) et un nombre positif"
                                                        else -> "Please enter a valid year (1950-2100) and strike count"
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .height(56.dp)
                                                .testTag("add_historical_entry_btn"),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = NeonCyan,
                                                contentColor = Color(0xFF021B26)
                                            )
                                        ) {
                                            Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.add_year_entry), fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(currentYear, currentYear - 1, currentYear - 2, currentYear - 3).forEach { yr ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isDarkTheme) Color(0x18FFFFFF) else Color(0xFFE2E8F0))
                                                    .border(
                                                        1.dp,
                                                        if (isDarkTheme) Color(0x28FFFFFF) else Color(0xFFCBD5E1),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        inputYear = yr.toString()
                                                        hasPendingHistoricalDraft = true
                                                        if (error != null) viewModel.formError.value = null
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "$yr",
                                                    fontSize = 11.sp,
                                                    color = accentCyan,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }

                                    if (historicalEntries.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            historicalEntries.forEachIndexed { index, (yr, cnt) ->
                                                val isRowEditing = inlineEditingYear == yr
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (isDarkTheme) Color(0x280F172A) else Color(0xFFF1F5F9))
                                                        .border(
                                                            1.dp,
                                                            if (isRowEditing) accentCyan.copy(alpha = 0.8f) else accentEmerald.copy(alpha = 0.42f),
                                                            RoundedCornerShape(12.dp)
                                                        )
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Text(
                                                                text = if (isAr) "سنة $yr : " else "Year $yr : ",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 13.sp,
                                                                color = accentCyan
                                                            )
                                                            Text(
                                                                text = if (isAr) "$cnt ضربة" else "$cnt strikes",
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 13.sp,
                                                                color = accentEmerald
                                                            )
                                                        }

                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            IconButton(
                                                                onClick = {
                                                                    if (cnt > 1) {
                                                                        viewModel.setHistoricalYearEntry(yr, cnt - 1)
                                                                    }
                                                                },
                                                                enabled = cnt > 1,
                                                                modifier = Modifier
                                                                    .size(30.dp)
                                                                    .clip(CircleShape)
                                                                    .background(if (isDarkTheme) Color(0x1EFFFFFF) else Color(0xFFE2E8F0))
                                                                    .testTag("dec_historical_year_$yr")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Remove,
                                                                    contentDescription = if (isAr) "إنقاص" else "Decrease",
                                                                    tint = if (cnt > 1) accentCyan else accentCyan.copy(alpha = 0.35f),
                                                                    modifier = Modifier.size(15.dp)
                                                                )
                                                            }

                                                            IconButton(
                                                                onClick = {
                                                                    viewModel.setHistoricalYearEntry(yr, (cnt + 1).coerceAtMost(100_000))
                                                                },
                                                                modifier = Modifier
                                                                    .size(30.dp)
                                                                    .clip(CircleShape)
                                                                    .background(if (isDarkTheme) Color(0x1EFFFFFF) else Color(0xFFE2E8F0))
                                                                    .testTag("inc_historical_year_$yr")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Add,
                                                                    contentDescription = if (isAr) "زيادة" else "Increase",
                                                                    tint = accentEmerald,
                                                                    modifier = Modifier.size(15.dp)
                                                                )
                                                            }

                                                            IconButton(
                                                                onClick = {
                                                                    if (isRowEditing) {
                                                                        inlineEditingYear = null
                                                                    } else {
                                                                        inlineEditingYear = yr
                                                                        inlineEditYearText = yr.toString()
                                                                        inlineEditCountText = cnt.toString()
                                                                    }
                                                                },
                                                                modifier = Modifier
                                                                    .size(30.dp)
                                                                    .clip(CircleShape)
                                                                    .background(if (isRowEditing) accentCyan.copy(alpha = 0.2f) else Color.Transparent)
                                                                    .testTag("edit_historical_year_$yr")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Edit,
                                                                    contentDescription = if (isAr) "تعديل" else "Edit",
                                                                    tint = accentCyan,
                                                                    modifier = Modifier.size(15.dp)
                                                                )
                                                            }

                                                            IconButton(
                                                                onClick = {
                                                                    if (isRowEditing) inlineEditingYear = null
                                                                    viewModel.removeHistoricalYearEntry(index)
                                                                },
                                                                modifier = Modifier
                                                                    .size(30.dp)
                                                                    .testTag("remove_historical_year_$yr")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Close,
                                                                    contentDescription = if (isAr) "حذف" else "Remove",
                                                                    tint = NeonRose,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                        }
                                                    }

                                                    if (isRowEditing) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            OutlinedTextField(
                                                                value = inlineEditYearText,
                                                                onValueChange = { inlineEditYearText = it },
                                                                label = { Text(stringResource(R.string.year), fontSize = 11.sp) },
                                                                singleLine = true,
                                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                                shape = RoundedCornerShape(10.dp),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .testTag("inline_edit_year_input_$yr")
                                                            )
                                                            OutlinedTextField(
                                                                value = inlineEditCountText,
                                                                onValueChange = { inlineEditCountText = it },
                                                                label = { Text(stringResource(R.string.strikes_amount), fontSize = 11.sp) },
                                                                singleLine = true,
                                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                                shape = RoundedCornerShape(10.dp),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .testTag("inline_edit_count_input_$yr")
                                                            )
                                                            IconButton(
                                                                onClick = {
                                                                    val parsedYear = IndividualViewModel.parseLocalizedInt(inlineEditYearText)
                                                                    val parsedCount = IndividualViewModel.parseLocalizedInt(inlineEditCountText)
                                                                    if (parsedYear != null && parsedYear in 1950..2100 && parsedCount != null && parsedCount in 1..100_000) {
                                                                        viewModel.updateHistoricalYearEntry(yr, parsedYear, parsedCount)
                                                                        inlineEditingYear = null
                                                                        viewModel.formError.value = null
                                                                    } else {
                                                                        viewModel.formError.value = when (currentLang) {
                                                                            "ar" -> "يرجى إدخال سنة صحيحة (1950-2100) وعدد ضربات صالح"
                                                                            "fr" -> "Veuillez saisir une année valide (1950-2100) et un nombre positif"
                                                                            else -> "Please enter a valid year (1950-2100) and strike count"
                                                                        }
                                                                    }
                                                                },
                                                                modifier = Modifier
                                                                    .size(40.dp)
                                                                    .clip(CircleShape)
                                                                    .background(accentEmerald.copy(alpha = 0.22f))
                                                                    .border(1.dp, accentEmerald, CircleShape)
                                                                    .testTag("inline_edit_apply_btn_$yr")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Check,
                                                                    contentDescription = if (isAr) "تأكيد" else "Apply",
                                                                    tint = accentEmerald,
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
                        }

                        if (error != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonRose.copy(alpha = 0.14f))
                                    .border(1.dp, NeonRose.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = error ?: "",
                                    color = NeonRose,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Action Buttons: Save / Update & Cancel
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                enabled = !isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("cancel_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.cancel))
                            }

                            Button(
                                onClick = {
                                    val editingYr = inlineEditingYear
                                    if (editingYr != null) {
                                        val parsedYear = IndividualViewModel.parseLocalizedInt(inlineEditYearText)
                                        val parsedCount = IndividualViewModel.parseLocalizedInt(inlineEditCountText)
                                        if (parsedYear != null && parsedYear in 1950..2100 && parsedCount != null && parsedCount in 1..100_000) {
                                            viewModel.updateHistoricalYearEntry(editingYr, parsedYear, parsedCount)
                                            inlineEditingYear = null
                                            viewModel.formError.value = null
                                        } else {
                                            viewModel.formError.value = when (currentLang) {
                                                "ar" -> "يرجى إدخال سنة صحيحة (1950-2100) وعدد ضربات صالح"
                                                "fr" -> "Veuillez saisir une année valide (1950-2100) et un nombre positif"
                                                else -> "Please enter a valid year (1950-2100) and strike count"
                                            }
                                            return@Button
                                        }
                                    }
                                    if (hasPendingHistoricalDraft && (inputYear.isNotBlank() || inputStrikeCount.isNotBlank())) {
                                        val pendingY = IndividualViewModel.parseLocalizedInt(inputYear)
                                        val pendingC = IndividualViewModel.parseLocalizedInt(inputStrikeCount)
                                        if (pendingY != null && pendingY in 1950..2100 && pendingC != null && pendingC in 1..100_000) {
                                            viewModel.addHistoricalYearEntry(pendingY, pendingC)
                                            hasPendingHistoricalDraft = false
                                            viewModel.formError.value = null
                                        } else {
                                            viewModel.formError.value = when (currentLang) {
                                                "ar" -> "يرجى إدخال سنة صحيحة (1950-2100) وعدد ضربات صالح"
                                                "fr" -> "Veuillez saisir une année valide (1950-2100) et un nombre positif"
                                                else -> "Please enter a valid year (1950-2100) and strike count"
                                            }
                                            return@Button
                                        }
                                    }
                                    viewModel.saveCurrentForm {
                                        onDismiss()
                                    }
                                },
                                enabled = !isSaving,
                                modifier = Modifier
                                    .weight(2f)
                                    .height(52.dp)
                                    .testTag("save_record_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = Color(0xFF021B26)
                                )
                            ) {
                                if (isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFF021B26)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isEditing) stringResource(R.string.update_record) else stringResource(R.string.save_record),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }

        if (showInAppContactsPicker) {
            InAppContactsPickerDialog(
                contacts = inAppContactsList,
                currentLang = currentLang,
                onSelectContact = { imported ->
                    applyImportedContact(imported)
                    showInAppContactsPicker = false
                },
                onDismiss = { showInAppContactsPicker = false },
                isDarkTheme = isDarkTheme,
                useDialogWindow = false
            )
        }

        if (showContactsPermissionDialog) {
            ContactsPermissionRequiredDialog(
                currentLang = currentLang,
                onOpenSettings = {
                    showContactsPermissionDialog = false
                    ContactsPickerHelper.openAppSettings(context)
                },
                onDismiss = { showContactsPermissionDialog = false },
                isDarkTheme = isDarkTheme,
                useDialogWindow = false
            )
        }

        if (showLocationPicker) {
            val editingId = viewModel.editingId
            val allIndividualsList by viewModel.allIndividuals.collectAsStateWithLifecycle()
            val allEventsList by viewModel.allStrikeEvents.collectAsStateWithLifecycle()
            val existingPersonLocations = remember(editingId, allIndividualsList, allEventsList) {
                if (editingId == null) {
                    emptyList()
                } else {
                    val ind = allIndividualsList.firstOrNull { it.id == editingId }
                    MapStyleHelper.collectAllMappedPoints(
                        listOfNotNull(ind),
                        allEventsList.filter { it.individualId == editingId }
                    )
                }
            }
            FirstStrikeLocationPickerDialog(
                initialLat = firstStrikeLat,
                initialLng = firstStrikeLng,
                initialPlaceName = firstStrikePlaceName,
                currentLang = currentLang,
                isDarkTheme = isDarkTheme,
                personName = name.takeIf { it.isNotBlank() },
                existingPersonLocations = existingPersonLocations,
                onConfirm = { lat, lng, place ->
                    viewModel.formFirstStrikeLat.value = lat
                    viewModel.formFirstStrikeLng.value = lng
                    viewModel.formFirstStrikePlaceName.value = place
                    showLocationPicker = false
                },
                onClear = {
                    viewModel.formFirstStrikeLat.value = null
                    viewModel.formFirstStrikeLng.value = null
                    viewModel.formFirstStrikePlaceName.value = ""
                    showLocationPicker = false
                },
                onDismiss = { showLocationPicker = false }
            )
        }

        activeScoreCategoryDialog?.let { activeCat ->
            val buttons = when (activeCat) {
                ScoreCategoryType.S -> Individual.S_SCORE_BUTTONS
                ScoreCategoryType.C -> Individual.C_SCORE_BUTTONS
                ScoreCategoryType.F -> Individual.F_SCORE_BUTTONS
            }
            val selectedSet = when (activeCat) {
                ScoreCategoryType.S -> selectedSButtons
                ScoreCategoryType.C -> selectedCButtons
                ScoreCategoryType.F -> selectedFButtons
            }
            val rawScoreStr = when (activeCat) {
                ScoreCategoryType.S -> sScore
                ScoreCategoryType.C -> cScore
                ScoreCategoryType.F -> fScore
            }
            val isLegacy = when (activeCat) {
                ScoreCategoryType.S -> isSLegacyManual
                ScoreCategoryType.C -> isCLegacyManual
                ScoreCategoryType.F -> isFLegacyManual
            }
            val catAccent = when (activeCat) {
                ScoreCategoryType.S -> accentCyan
                ScoreCategoryType.C -> accentAmber
                ScoreCategoryType.F -> accentViolet
            }
            ScoreCategorySelectorPopup(
                categoryKey = activeCat.name,
                buttons = buttons,
                selectedButtons = selectedSet,
                scoreDisplayText = Individual.formatNumber(
                    IndividualViewModel.parseLocalizedDouble(rawScoreStr) ?: 0.0
                ),
                isLegacyManual = isLegacy,
                accent = catAccent,
                currentLang = currentLang,
                isDarkTheme = isDarkTheme,
                onToggleButton = { label ->
                    when (activeCat) {
                        ScoreCategoryType.S -> viewModel.toggleSButton(label)
                        ScoreCategoryType.C -> viewModel.toggleCButton(label)
                        ScoreCategoryType.F -> viewModel.toggleFButton(label)
                    }
                },
                onDismiss = { activeScoreCategoryDialog = null }
            )
        }
    }
}

private enum class ScoreCategoryType {
    S, C, F
}

@Composable
private fun ScoreCategoryTriggerButton(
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
        hasActivePoints -> accent.copy(alpha = if (isDarkTheme) 0.20f else 0.13f)
        isDarkTheme -> Color(0x180F172A)
        else -> Color(0xFFF8FAFC)
    }
    val cardBorder = accent.copy(alpha = if (hasActivePoints) 0.72f else 0.35f)

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(if (hasActivePoints) 1.5.dp else 1.dp, cardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = if (isDarkTheme) 0.24f else 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = categoryKey,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = accent
                )
            }
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = when (currentLang) {
                    "ar" -> "تعديل نقاط $categoryKey"
                    "fr" -> "Modifier les points $categoryKey"
                    else -> "Edit $categoryKey points"
                },
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }

        Text(
            text = valueText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("score_total_${categoryKey.lowercase()}")
        )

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
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScoreCategorySelectorPopup(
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


