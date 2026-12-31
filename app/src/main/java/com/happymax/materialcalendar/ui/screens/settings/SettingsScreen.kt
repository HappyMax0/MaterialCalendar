package com.happymax.materialcalendar.ui.screens.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DevicesFold
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.BuildConfig
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.model.AppLanguage
import com.happymax.materialcalendar.data.model.ColorThemeMode
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.FirstDayOfWeekOption
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.MaterialAccentPreset
import com.happymax.materialcalendar.ui.MaterialCalendarViewModel
import com.happymax.materialcalendar.ui.adaptive.DevicePosture
import com.happymax.materialcalendar.ui.adaptive.LocalFoldableWindowInfo
import com.happymax.materialcalendar.ui.components.AdaptiveGroupedSection
import com.happymax.materialcalendar.ui.components.AdaptivePageHeader
import com.happymax.materialcalendar.ui.components.AdaptiveSectionTitle
import com.happymax.materialcalendar.ui.components.AdaptiveSegmentedControl
import com.happymax.materialcalendar.ui.components.AdaptiveSurfaceCard
import com.happymax.materialcalendar.ui.components.AdaptiveSwitch
import com.happymax.materialcalendar.ui.components.SmallStatusPill
import com.happymax.materialcalendar.ui.screens.holidays.regionDisplayName
import com.happymax.materialcalendar.ui.theme.LocalDesignTokens
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: MaterialCalendarViewModel,
    contentPadding: PaddingValues,
) {
    val prefs by viewModel.preferences.collectAsState()
    val subscriptions by viewModel.subscriptions.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val tokens = LocalDesignTokens.current
    val foldable = LocalFoldableWindowInfo.current
    val scrollState = rememberScrollState()

    var showAddIcsDialog by remember { mutableStateOf(false) }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> viewModel.onCalendarPermissionResult(granted) },
    )

    if (showAddIcsDialog) {
        AddIcsSubscriptionDialog(
            onAdd = { name, url -> viewModel.addIcsSubscription(name, url) },
            onDismiss = { showAddIcsDialog = false },
        )
    }

    val cacheClearedMsg = stringResource(R.string.settings_cache_cleared)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.pageBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AdaptivePageHeader(
            title = stringResource(R.string.nav_settings),
            subtitle = if (prefs.designThemeStyle == DesignThemeStyle.SAMSUNG_ONE_UI) {
                stringResource(R.string.theme_style_one_ui)
            } else {
                stringResource(R.string.theme_style_material_you)
            },
            isCollapsed = scrollState.value > 60,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .verticalScroll(scrollState)
                .padding(
                    start = tokens.screenHorizontalPadding,
                    end = tokens.screenHorizontalPadding,
                    bottom = contentPadding.calculateBottomPadding() + 20.dp,
                ),
        ) {
            // 1. Featured Dual Design System Switcher (Material You vs Samsung One UI)
            AdaptiveSectionTitle(text = stringResource(R.string.settings_section_design))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DesignSystemPreviewCard(
                    title = stringResource(R.string.theme_style_material_you),
                    subtitle = stringResource(R.string.theme_style_material_you_sub),
                    isOneUiPreview = false,
                    selected = prefs.designThemeStyle == DesignThemeStyle.MATERIAL_YOU,
                    onClick = { viewModel.setDesignThemeStyle(DesignThemeStyle.MATERIAL_YOU) },
                    modifier = Modifier.weight(1f),
                )
                DesignSystemPreviewCard(
                    title = stringResource(R.string.theme_style_one_ui),
                    subtitle = stringResource(R.string.theme_style_one_ui_sub),
                    isOneUiPreview = true,
                    selected = prefs.designThemeStyle == DesignThemeStyle.SAMSUNG_ONE_UI,
                    onClick = { viewModel.setDesignThemeStyle(DesignThemeStyle.SAMSUNG_ONE_UI) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Color Mode, Dynamic Color, Accent, Language, Clock Seconds
            val appearanceItems = buildList<@Composable () -> Unit> {
                add {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_color_mode),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        AdaptiveSegmentedControl(
                            options = listOf(
                                ColorThemeMode.SYSTEM to stringResource(R.string.settings_color_mode_system),
                                ColorThemeMode.LIGHT to stringResource(R.string.settings_color_mode_light),
                                ColorThemeMode.DARK to stringResource(R.string.settings_color_mode_dark),
                            ),
                            selected = prefs.colorThemeMode,
                            onSelect = { viewModel.setColorThemeMode(it) },
                        )
                    }
                }

                if (prefs.designThemeStyle == DesignThemeStyle.MATERIAL_YOU) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        add {
                            SettingsToggleRow(
                                title = stringResource(R.string.settings_dynamic_color),
                                subtitle = stringResource(R.string.settings_dynamic_color_desc),
                                checked = prefs.useDynamicColor,
                                onCheckedChange = { viewModel.setUseDynamicColor(it) },
                            )
                        }
                    }
                    if (!prefs.useDynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                        add {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_accent_palette),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    MaterialAccentPreset.entries.forEach { preset ->
                                        val isSelected = preset == prefs.accentPreset
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                    else tokens.cardContainerElevated
                                                )
                                                .clickable { viewModel.setAccentPreset(preset) }
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(preset.seedArgb)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(12.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = preset.labelZh,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                add {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.settings_language),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = lang == prefs.language
                                val label = if (lang == AppLanguage.AUTO) {
                                    stringResource(R.string.settings_language_auto)
                                } else {
                                    lang.displayName
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { viewModel.setLanguage(lang) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        !selected -> tokens.cardContainerElevated
                                        tokens.isOneUi -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = when {
                                            !selected -> MaterialTheme.colorScheme.onSurface
                                            tokens.isOneUi -> MaterialTheme.colorScheme.onPrimaryContainer
                                            else -> MaterialTheme.colorScheme.onPrimary
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                add {
                    SettingsToggleRow(
                        title = stringResource(R.string.settings_show_seconds),
                        subtitle = stringResource(R.string.settings_show_seconds_desc),
                        icon = Icons.Rounded.Schedule,
                        checked = prefs.showClockSeconds,
                        onCheckedChange = { viewModel.setShowClockSeconds(it) },
                    )
                }
            }
            AdaptiveGroupedSection(items = appearanceItems)

            // 2. Calendar Settings
            AdaptiveSectionTitle(text = stringResource(R.string.settings_section_calendar))
            AdaptiveGroupedSection(
                items = listOf(
                    {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = stringResource(R.string.settings_first_day),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(R.string.settings_first_day_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            AdaptiveSegmentedControl(
                                options = listOf(
                                    FirstDayOfWeekOption.SUNDAY to stringResource(R.string.settings_first_day_sunday),
                                    FirstDayOfWeekOption.MONDAY to stringResource(R.string.settings_first_day_monday),
                                ),
                                selected = prefs.firstDayOfWeek,
                                onSelect = { viewModel.setFirstDayOfWeek(it) },
                            )
                        }
                    },
                    {
                        SettingsToggleRow(
                            title = stringResource(R.string.settings_show_week_no),
                            subtitle = stringResource(R.string.settings_show_week_no_desc),
                            icon = Icons.Rounded.CalendarMonth,
                            checked = prefs.showWeekNumbers,
                            onCheckedChange = { viewModel.setShowWeekNumbers(it) },
                        )
                    },
                    {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.settings_holiday_region),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_holiday_region_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                HolidayRegion.entries.forEach { reg ->
                                    val selected = reg == prefs.holidayRegion
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { viewModel.setHolidayRegion(reg) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = when {
                                            !selected -> tokens.cardContainerElevated
                                            tokens.isOneUi -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.primary
                                        },
                                    ) {
                                        Text(
                                            text = regionDisplayName(reg),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = when {
                                                !selected -> MaterialTheme.colorScheme.onSurface
                                                tokens.isOneUi -> MaterialTheme.colorScheme.onPrimaryContainer
                                                else -> MaterialTheme.colorScheme.onPrimary
                                            },
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }
                        }
                    },
                )
            )

            // 3. Calendar Sync & ICS Subscriptions
            AdaptiveSectionTitle(text = stringResource(R.string.settings_section_sync))
            val syncItems = buildList<@Composable () -> Unit> {
                add {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = stringResource(R.string.settings_system_calendar),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (syncState.hasCalendarPermission && prefs.systemCalendarSyncEnabled) {
                                    stringResource(R.string.settings_system_calendar_desc_on, syncState.syncedEventCount)
                                } else {
                                    stringResource(R.string.settings_system_calendar_desc_off)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (!syncState.hasCalendarPermission) {
                            FilledTonalButton(
                                onClick = {
                                    calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                                },
                                shape = RoundedCornerShape(if (tokens.isOneUi) 20.dp else 14.dp),
                            ) {
                                Text(stringResource(R.string.settings_grant_permission))
                            }
                        } else {
                            AdaptiveSwitch(
                                checked = prefs.systemCalendarSyncEnabled,
                                onCheckedChange = { viewModel.setSystemCalendarSyncEnabled(it) },
                            )
                        }
                    }
                }

                add {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_ics_subscriptions),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            val lastSyncText = syncState.lastSyncedAt?.let {
                                stringResource(
                                    R.string.settings_last_synced,
                                    it.format(DateTimeFormatter.ofPattern("MM/dd HH:mm")),
                                )
                            } ?: if (subscriptions.isEmpty()) stringResource(R.string.settings_ics_empty) else ""
                            if (lastSyncText.isNotBlank()) {
                                Text(
                                    text = lastSyncText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (syncState.isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                IconButton(onClick = { viewModel.syncCalendarsNow() }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = stringResource(R.string.settings_sync_now),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = { showAddIcsDialog = true },
                                shape = RoundedCornerShape(if (tokens.isOneUi) 20.dp else 14.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.action_add))
                            }
                        }
                    }
                }

                subscriptions.forEach { sub ->
                    add {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sub.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = sub.url,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            AdaptiveSwitch(
                                checked = sub.enabled,
                                onCheckedChange = { viewModel.toggleIcsSubscription(sub.id, it) },
                            )
                            IconButton(onClick = { viewModel.removeIcsSubscription(sub.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = tokens.avoidsRed,
                                )
                            }
                        }
                    }
                }
            }
            AdaptiveGroupedSection(items = syncItems)

            // 4. Data & Cache
            AdaptiveSectionTitle(text = stringResource(R.string.settings_section_data))
            AdaptiveGroupedSection(
                items = listOf(
                    {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = stringResource(R.string.settings_clear_cache),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(R.string.settings_clear_cache_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            FilledTonalButton(
                                onClick = { viewModel.clearHolidayCache(cacheClearedMsg) },
                                shape = RoundedCornerShape(if (tokens.isOneUi) 20.dp else 14.dp),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_clear))
                            }
                        }
                    }
                )
            )

            // 5. About & Foldable Status
            AdaptiveSectionTitle(text = stringResource(R.string.settings_section_about))
            val postureLabel = when (foldable.posture) {
                is DevicePosture.BookPosture -> stringResource(R.string.posture_book)
                is DevicePosture.TabletopPosture -> stringResource(R.string.posture_tabletop)
                DevicePosture.Normal -> if (foldable.useTwoPaneSideBySide) {
                    stringResource(R.string.posture_expanded)
                } else {
                    stringResource(R.string.posture_compact)
                }
            }

            AdaptiveSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    SmallStatusPill(
                        text = "v${BuildConfig.VERSION_NAME}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.settings_about_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DevicesFold,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "${stringResource(R.string.settings_foldable_status, postureLabel)} (${foldable.widthDp.value.toInt()}×${foldable.heightDp.value.toInt()}dp)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ref: FluentCalendar · tyme4j · NateScarlet/holiday-cn · ruyut/TaiwanCalendar · HK 1823 · MO gov.mo",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                )
            }
        }
    }
}

/**
 * Interactive visual preview card differentiating Material You vs Samsung One UI 8.5 at a glance.
 */
@Composable
private fun DesignSystemPreviewCard(
    title: String,
    subtitle: String,
    isOneUiPreview: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    val shape = RoundedCornerShape(if (isOneUiPreview) 26.dp else 20.dp)

    val previewCanvas = if (isOneUiPreview) {
        if (tokens.isDark) Color(0xFF000000) else Color(0xFFF2F2F7)
    } else {
        if (tokens.isDark) Color(0xFF14171D) else Color(0xFFF5F7FF)
    }
    val previewCard = if (isOneUiPreview) {
        if (tokens.isDark) Color(0xFF1A1A1E) else Color(0xFFFFFFFF)
    } else {
        if (tokens.isDark) Color(0xFF232834) else Color(0xFFE6ECFA)
    }
    val previewAccent = if (isOneUiPreview) {
        Color(0xFF0381FE)
    } else {
        Color(0xFF5B55A8)
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = tokens.cardContainer,
        border = BorderStroke(
            width = if (selected) 2.2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else tokens.dividerColor,
        ),
        shadowElevation = tokens.cardElevation,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Miniature UI Schematic Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(if (isOneUiPreview) 18.dp else 14.dp))
                    .background(previewCanvas)
                    .padding(8.dp),
            ) {
                if (isOneUiPreview) {
                    // One UI schematic: Viewing header + 26dp focus block + floating capsule nav
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(42.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(previewAccent.copy(alpha = 0.7f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewCard)
                        )
                        // Floating pill nav bar
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .fillMaxWidth(0.76f)
                                .height(14.dp)
                                .clip(CircleShape)
                                .background(previewCard)
                                .border(0.6.dp, previewAccent.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 4.dp)
                                    .width(20.dp)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(previewAccent)
                            )
                        }
                    }
                } else {
                    // Material You schematic: Top bar + expressive tonal cards + M3 dock bar
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(previewAccent)
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(previewAccent.copy(alpha = 0.35f))
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(previewCard)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.65f)
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(previewAccent.copy(alpha = 0.2f))
                            )
                        }
                        // Edge-to-edge M3 NavigationBar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(13.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(previewCard),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .width(18.dp)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(previewAccent)
                            )
                        }
                    }
                }

                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        AdaptiveSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AddIcsSubscriptionDialog(
    onAdd: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_ics_add)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.settings_ics_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(stringResource(R.string.settings_ics_url_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (url.isNotBlank()) {
                        onAdd(name, url)
                        onDismiss()
                    }
                }
            ) {
                Text(stringResource(R.string.action_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
