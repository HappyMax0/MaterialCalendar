package com.happymax.materialcalendar.ui.screens.toolbox

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.ui.MaterialCalendarViewModel
import com.happymax.materialcalendar.ui.adaptive.FoldableTwoPaneLayout
import com.happymax.materialcalendar.ui.components.ActionIconPill
import com.happymax.materialcalendar.ui.components.AdaptiveDatePickerModal
import com.happymax.materialcalendar.ui.components.AdaptivePageHeader
import com.happymax.materialcalendar.ui.components.AdaptiveSegmentedControl
import com.happymax.materialcalendar.ui.components.AdaptiveSurfaceCard
import com.happymax.materialcalendar.ui.components.AdaptiveSwitch
import com.happymax.materialcalendar.ui.components.RocYearBadge
import com.happymax.materialcalendar.ui.screens.calendar.weekdayShortLabel
import com.happymax.materialcalendar.ui.theme.LocalDesignTokens
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

private enum class ToolboxTab {
    INTERVAL,
    LUNAR_CONVERSION,
}

@Composable
fun ToolboxScreen(
    viewModel: MaterialCalendarViewModel,
    contentPadding: PaddingValues,
) {
    val prefs by viewModel.preferences.collectAsState()
    val tokens = LocalDesignTokens.current
    var selectedTool by rememberSaveable { mutableStateOf(ToolboxTab.INTERVAL) }

    val scrollLeft = rememberScrollState()
    val scrollRight = rememberScrollState()
    val scrollCompact = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.pageBackground)
    ) {
        AdaptivePageHeader(
            title = stringResource(R.string.nav_toolbox),
            subtitle = if (selectedTool == ToolboxTab.INTERVAL) {
                stringResource(R.string.toolbox_interval_title)
            } else {
                stringResource(R.string.toolbox_conversion_title)
            },
            isCollapsed = scrollCompact.value > 50 || scrollRight.value > 50,
        )

        FoldableTwoPaneLayout(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = tokens.screenHorizontalPadding),
            primaryPane = { mod ->
                // Master pane on unfolded foldable: Tool selector cards
                Column(
                    modifier = mod
                        .verticalScroll(scrollLeft)
                        .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                    verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
                ) {
                    ToolOptionCard(
                        title = stringResource(R.string.toolbox_interval_title),
                        description = stringResource(R.string.toolbox_interval_desc),
                        icon = Icons.Rounded.DateRange,
                        selected = selectedTool == ToolboxTab.INTERVAL,
                        onClick = { selectedTool = ToolboxTab.INTERVAL },
                    )
                    ToolOptionCard(
                        title = stringResource(R.string.toolbox_conversion_title),
                        description = stringResource(R.string.toolbox_conversion_desc),
                        icon = Icons.Rounded.SyncAlt,
                        selected = selectedTool == ToolboxTab.LUNAR_CONVERSION,
                        onClick = { selectedTool = ToolboxTab.LUNAR_CONVERSION },
                    )
                }
            },
            secondaryPane = { mod ->
                Column(
                    modifier = mod
                        .verticalScroll(scrollRight)
                        .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                    verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
                ) {
                    if (selectedTool == ToolboxTab.INTERVAL) {
                        DateIntervalWorkspace(
                            showRoc = prefs.holidayRegion.showRocYear,
                            onJumpCalendar = { viewModel.openDateInCalendar(it) },
                        )
                    } else {
                        LunarConversionWorkspace(
                            showRoc = prefs.holidayRegion.showRocYear,
                            onJumpCalendar = { viewModel.openDateInCalendar(it) },
                            onJumpAlmanac = { viewModel.openDateInAlmanac(it) },
                        )
                    }
                }
            },
            compactContent = { mod ->
                Column(
                    modifier = mod
                        .verticalScroll(scrollCompact)
                        .padding(bottom = contentPadding.calculateBottomPadding() + 14.dp),
                    verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        AdaptiveSegmentedControl(
                            options = listOf(
                                ToolboxTab.INTERVAL to stringResource(R.string.toolbox_interval_title),
                                ToolboxTab.LUNAR_CONVERSION to stringResource(R.string.toolbox_conversion_title),
                            ),
                            selected = selectedTool,
                            onSelect = { selectedTool = it },
                        )
                    }

                    if (selectedTool == ToolboxTab.INTERVAL) {
                        DateIntervalWorkspace(
                            showRoc = prefs.holidayRegion.showRocYear,
                            onJumpCalendar = { viewModel.openDateInCalendar(it) },
                        )
                    } else {
                        LunarConversionWorkspace(
                            showRoc = prefs.holidayRegion.showRocYear,
                            onJumpCalendar = { viewModel.openDateInCalendar(it) },
                            onJumpAlmanac = { viewModel.openDateInAlmanac(it) },
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun ToolOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tokens = LocalDesignTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else tokens.cardContainer,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        shadowElevation = tokens.cardElevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DateIntervalWorkspace(
    showRoc: Boolean,
    onJumpCalendar: (LocalDate) -> Unit,
) {
    val tokens = LocalDesignTokens.current
    var subMode by rememberSaveable { mutableIntStateOf(0) } // 0=Between, 1=Offset

    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now().plusDays(30)) }
    var offsetBaseDate by remember { mutableStateOf(LocalDate.now()) }
    var offsetDaysText by rememberSaveable { mutableStateOf("100") }

    var pickingTarget by remember { mutableStateOf<Int?>(null) } // 1=start, 2=end, 3=offsetBase

    when (pickingTarget) {
        1 -> AdaptiveDatePickerModal(startDate, { startDate = it }, { pickingTarget = null })
        2 -> AdaptiveDatePickerModal(endDate, { endDate = it }, { pickingTarget = null })
        3 -> AdaptiveDatePickerModal(offsetBaseDate, { offsetBaseDate = it }, { pickingTarget = null })
    }

    AdaptiveSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            AdaptiveSegmentedControl(
                options = listOf(
                    0 to stringResource(R.string.interval_mode_between),
                    1 to stringResource(R.string.interval_mode_offset),
                ),
                selected = subMode,
                onSelect = { subMode = it },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (subMode == 0) {
            DatePickerFieldRow(
                label = stringResource(R.string.interval_start_date),
                date = startDate,
                showRoc = showRoc,
                onClick = { pickingTarget = 1 },
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                FilledTonalButton(
                    onClick = {
                        val tmp = startDate
                        startDate = endDate
                        endDate = tmp
                    },
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.interval_swap))
                }
            }

            DatePickerFieldRow(
                label = stringResource(R.string.interval_end_date),
                date = endDate,
                showRoc = showRoc,
                onClick = { pickingTarget = 2 },
            )

            Spacer(modifier = Modifier.height(18.dp))

            val rawDays = ChronoUnit.DAYS.between(startDate, endDate)
            val absDays = abs(rawDays)
            val weeks = absDays / 7
            val remDays = absDays % 7
            val weekdays = LunarAlmanacEngine.countWeekdaysBetween(startDate, endDate)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.innerCardCornerRadius),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.interval_result_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$rawDays ${stringResource(R.string.interval_days_unit)}",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.interval_breakdown, weeks, remDays, weekdays),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            DatePickerFieldRow(
                label = stringResource(R.string.interval_offset_base),
                date = offsetBaseDate,
                showRoc = showRoc,
                onClick = { pickingTarget = 3 },
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = offsetDaysText,
                onValueChange = { input ->
                    if (input.isEmpty() || input == "-" || input.toLongOrNull() != null) {
                        offsetDaysText = input.take(7)
                    }
                },
                label = { Text(stringResource(R.string.interval_offset_days)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(tokens.innerCardCornerRadius),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(-30, -7, 7, 30, 100, 365).forEach { preset ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { offsetDaysText = preset.toString() },
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.cardContainerElevated,
                    ) {
                        Text(
                            text = if (preset > 0) "+$preset" else "$preset",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val delta = offsetDaysText.toLongOrNull() ?: 0L
            val targetDate = runCatching { offsetBaseDate.plusDays(delta) }.getOrDefault(offsetBaseDate)
            val targetAlmanac = remember(targetDate) { LunarAlmanacEngine.getAlmanacInfo(targetDate) }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.innerCardCornerRadius),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.interval_offset_result),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${targetDate.year}年${targetDate.monthValue}月${targetDate.dayOfMonth}日 · 周${weekdayShortLabel(targetDate.dayOfWeek)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${targetAlmanac.lunarFullLabel} · ${targetAlmanac.sixtyCycleDay}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FilledTonalButton(onClick = { onJumpCalendar(targetDate) }) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.conversion_jump_calendar))
                    }
                }
            }
        }
    }
}

@Composable
private fun LunarConversionWorkspace(
    showRoc: Boolean,
    onJumpCalendar: (LocalDate) -> Unit,
    onJumpAlmanac: (LocalDate) -> Unit,
) {
    val tokens = LocalDesignTokens.current
    var gregorianDate by remember { mutableStateOf(LocalDate.now()) }
    var showGregorianPicker by remember { mutableStateOf(false) }

    val initialLunar = remember { LunarAlmanacEngine.solarToLunar(LocalDate.now()) }
    var lunarYear by rememberSaveable { mutableIntStateOf(initialLunar.first) }
    var lunarMonth by rememberSaveable { mutableIntStateOf(abs(initialLunar.second)) }
    var isLeapMonth by rememberSaveable { mutableStateOf(initialLunar.second < 0) }
    var lunarDay by rememberSaveable { mutableIntStateOf(initialLunar.third) }

    fun syncFromGregorian(date: LocalDate) {
        gregorianDate = date
        val (ly, signedLm, ld) = LunarAlmanacEngine.solarToLunar(date)
        lunarYear = ly
        lunarMonth = abs(signedLm)
        isLeapMonth = signedLm < 0
        lunarDay = ld
    }

    fun syncFromLunar(y: Int, m: Int, leap: Boolean, d: Int) {
        val safeYear = y.coerceIn(1901, 2099)
        val safeMonth = m.coerceIn(1, 12)
        val yearLeap = LunarAlmanacEngine.getLeapMonthOfLunarYear(safeYear)
        val safeLeap = leap && (yearLeap == safeMonth)
        val maxDay = LunarAlmanacEngine.getLunarMonthDayCount(safeYear, safeMonth, safeLeap)
        val safeDay = d.coerceIn(1, maxDay)

        lunarYear = safeYear
        lunarMonth = safeMonth
        isLeapMonth = safeLeap
        lunarDay = safeDay

        LunarAlmanacEngine.lunarToSolar(safeYear, safeMonth, safeLeap, safeDay)?.let {
            gregorianDate = it
        }
    }

    if (showGregorianPicker) {
        AdaptiveDatePickerModal(
            initialDate = gregorianDate,
            onDateSelected = { syncFromGregorian(it) },
            onDismiss = { showGregorianPicker = false },
        )
    }

    val almanac = remember(gregorianDate) { LunarAlmanacEngine.getAlmanacInfo(gregorianDate) }
    val leapMonthOfYear = remember(lunarYear) { LunarAlmanacEngine.getLeapMonthOfLunarYear(lunarYear) }
    val maxDayInLunarMonth = remember(lunarYear, lunarMonth, isLeapMonth) {
        LunarAlmanacEngine.getLunarMonthDayCount(lunarYear, lunarMonth, isLeapMonth)
    }

    AdaptiveSurfaceCard {
        Text(
            text = stringResource(R.string.conversion_gregorian),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(10.dp))

        DatePickerFieldRow(
            label = stringResource(R.string.conversion_gregorian),
            date = gregorianDate,
            showRoc = showRoc,
            onClick = { showGregorianPicker = true },
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = stringResource(R.string.conversion_lunar),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(10.dp))

        StepperRow(
            label = stringResource(R.string.conversion_lunar_year),
            valueText = "${lunarYear}年 (${almanac.sixtyCycleYear}·${almanac.zodiac})",
            onDecrement = { syncFromLunar(lunarYear - 1, lunarMonth, isLeapMonth, lunarDay) },
            onIncrement = { syncFromLunar(lunarYear + 1, lunarMonth, isLeapMonth, lunarDay) },
        )

        Spacer(modifier = Modifier.height(8.dp))

        StepperRow(
            label = stringResource(R.string.conversion_lunar_month),
            valueText = (if (isLeapMonth) "闰" else "") + almanac.lunarMonthName,
            onDecrement = {
                val prevMonth = if (lunarMonth == 1) 12 else lunarMonth - 1
                syncFromLunar(lunarYear, prevMonth, false, lunarDay)
            },
            onIncrement = {
                val nextMonth = if (lunarMonth == 12) 1 else lunarMonth + 1
                syncFromLunar(lunarYear, nextMonth, false, lunarDay)
            },
        )

        if (leapMonthOfYear == lunarMonth) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(tokens.innerCardCornerRadius))
                    .background(tokens.cardContainerElevated)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${stringResource(R.string.conversion_leap_month)}（闰${lunarMonth}月）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AdaptiveSwitch(
                    checked = isLeapMonth,
                    onCheckedChange = { syncFromLunar(lunarYear, lunarMonth, it, lunarDay) },
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        StepperRow(
            label = stringResource(R.string.conversion_lunar_day),
            valueText = "${almanac.lunarDayName} ($lunarDay/$maxDayInLunarMonth)",
            onDecrement = {
                val prevDay = if (lunarDay <= 1) maxDayInLunarMonth else lunarDay - 1
                syncFromLunar(lunarYear, lunarMonth, isLeapMonth, prevDay)
            },
            onIncrement = {
                val nextDay = if (lunarDay >= maxDayInLunarMonth) 1 else lunarDay + 1
                syncFromLunar(lunarYear, lunarMonth, isLeapMonth, nextDay)
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Summary + Quick Jump Actions
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.innerCardCornerRadius),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "${gregorianDate.year}年${gregorianDate.monthValue}月${gregorianDate.dayOfMonth}日 · 周${weekdayShortLabel(gregorianDate.dayOfWeek)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "${almanac.sixtyCycleFull} · ${almanac.lunarFullLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { onJumpCalendar(gregorianDate) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(if (tokens.isOneUi) 22.dp else 14.dp),
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.conversion_jump_calendar), maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = { onJumpAlmanac(gregorianDate) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(if (tokens.isOneUi) 22.dp else 14.dp),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.conversion_jump_almanac), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun DatePickerFieldRow(
    label: String,
    date: LocalDate,
    showRoc: Boolean,
    onClick: () -> Unit,
) {
    val tokens = LocalDesignTokens.current
    val rocTemplate = stringResource(R.string.roc_year)
    val beforeRocTemplate = stringResource(R.string.before_roc_year)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.innerCardCornerRadius))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(tokens.innerCardCornerRadius),
        color = tokens.cardContainerElevated,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${date.year}年${date.monthValue}月${date.dayOfMonth}日 · 周${weekdayShortLabel(date.dayOfWeek)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (showRoc) {
                        RocYearBadge(
                            rocYearText = LunarAlmanacEngine.formatRocYear(date.year, rocTemplate, beforeRocTemplate)
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    val tokens = LocalDesignTokens.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.innerCardCornerRadius),
        color = tokens.cardContainerElevated,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionIconPill(onClick = onDecrement, contentDescription = "-") {
                    Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                ActionIconPill(onClick = onIncrement, contentDescription = "+") {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
