package com.happymax.materialcalendar.ui.screens.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.CalendarViewMode
import com.happymax.materialcalendar.data.model.DayCell
import com.happymax.materialcalendar.data.model.FirstDayOfWeekOption
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.UserPreferences
import com.happymax.materialcalendar.ui.MaterialCalendarViewModel
import com.happymax.materialcalendar.ui.adaptive.FoldableTwoPaneLayout
import com.happymax.materialcalendar.ui.adaptive.LocalFoldableWindowInfo
import com.happymax.materialcalendar.ui.components.ActionIconPill
import com.happymax.materialcalendar.ui.components.AdaptiveDatePickerModal
import com.happymax.materialcalendar.ui.components.AdaptiveSegmentedControl
import com.happymax.materialcalendar.ui.components.AdaptiveSurfaceCard
import com.happymax.materialcalendar.ui.components.ChineseAlmanacPanel
import com.happymax.materialcalendar.ui.components.EventRowItem
import com.happymax.materialcalendar.ui.components.RocYearBadge
import com.happymax.materialcalendar.ui.components.SmallStatusPill
import com.happymax.materialcalendar.ui.theme.LocalDesignTokens
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private const val MONTH_PAGER_BASE_YEAR = 1901
private const val MONTH_PAGER_TOTAL = 2400 // 1901-01 to 2100-12

private fun YearMonth.toPagerIndex(): Int =
    ((year - MONTH_PAGER_BASE_YEAR) * 12 + (monthValue - 1)).coerceIn(0, MONTH_PAGER_TOTAL - 1)

private fun pagerIndexToYearMonth(index: Int): YearMonth {
    val year = MONTH_PAGER_BASE_YEAR + index / 12
    val month = (index % 12) + 1
    return YearMonth.of(year, month)
}

@Composable
fun CalendarScreen(
    viewModel: MaterialCalendarViewModel,
    contentPadding: PaddingValues,
) {
    val prefs by viewModel.preferences.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val displayedMonth by viewModel.displayedMonth.collectAsState()
    val viewMode by viewModel.calendarViewMode.collectAsState()
    val liveClock by viewModel.liveClockText.collectAsState()
    val holidayStore by viewModel.holidayStore.collectAsState()
    val syncState by viewModel.syncState.collectAsState()

    val tokens = LocalDesignTokens.current
    val foldable = LocalFoldableWindowInfo.current
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedAlmanac = remember(selectedDate, prefs.holidayRegion, holidayStore, syncState.eventsByDate) {
        viewModel.getAlmanacInfo(selectedDate)
    }

    if (showDatePicker) {
        AdaptiveDatePickerModal(
            initialDate = selectedDate,
            onDateSelected = { viewModel.selectDate(it) },
            onDismiss = { showDatePicker = false },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.pageBackground)
    ) {
        CalendarToolbarHeader(
            displayedMonth = displayedMonth,
            selectedDate = selectedDate,
            liveClock = liveClock,
            viewMode = viewMode,
            prefs = prefs,
            onPickDate = { showDatePicker = true },
            onJumpToday = { viewModel.jumpToToday() },
            onPrev = { viewModel.stepPrevious() },
            onNext = { viewModel.stepNext() },
            onChangeViewMode = { viewModel.setCalendarViewMode(it) },
            onQuickToggleTheme = { viewModel.toggleDesignThemeStyle() },
            showQuickThemeBtn = !foldable.useNavigationRail,
        )

        when (viewMode) {
            CalendarViewMode.MONTH -> {
                MonthCalendarBody(
                    viewModel = viewModel,
                    prefs = prefs,
                    selectedDate = selectedDate,
                    displayedMonth = displayedMonth,
                    selectedAlmanac = selectedAlmanac,
                    holidayRevision = holidayStore.hashCode(),
                    syncRevision = syncState.eventsByDate.hashCode(),
                    contentPadding = contentPadding,
                )
            }

            CalendarViewMode.WEEK -> {
                WeekCalendarBody(
                    viewModel = viewModel,
                    prefs = prefs,
                    selectedDate = selectedDate,
                    selectedAlmanac = selectedAlmanac,
                    holidayRevision = holidayStore.hashCode(),
                    syncRevision = syncState.eventsByDate.hashCode(),
                    contentPadding = contentPadding,
                )
            }

            CalendarViewMode.DAY -> {
                DayCalendarBody(
                    viewModel = viewModel,
                    prefs = prefs,
                    selectedDate = selectedDate,
                    selectedAlmanac = selectedAlmanac,
                    contentPadding = contentPadding,
                )
            }
        }
    }
}

@Composable
private fun CalendarToolbarHeader(
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    liveClock: String,
    viewMode: CalendarViewMode,
    prefs: UserPreferences,
    onPickDate: () -> Unit,
    onJumpToday: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onChangeViewMode: (CalendarViewMode) -> Unit,
    onQuickToggleTheme: () -> Unit,
    showQuickThemeBtn: Boolean,
) {
    val tokens = LocalDesignTokens.current
    val foldable = LocalFoldableWindowInfo.current
    val rocTemplate = stringResource(R.string.roc_year)
    val beforeRocTemplate = stringResource(R.string.before_roc_year)

    val locale = Locale.getDefault()
    val isEnglish = locale.language.equals("en", ignoreCase = true)
    val titleYear = if (viewMode == CalendarViewMode.MONTH) displayedMonth.year else selectedDate.year
    val titleMonth = if (viewMode == CalendarViewMode.MONTH) displayedMonth.monthValue else selectedDate.monthValue
    val headerTitle = when {
        viewMode == CalendarViewMode.DAY && isEnglish -> selectedDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
        viewMode == CalendarViewMode.DAY -> "${selectedDate.year}/${selectedDate.monthValue}/${selectedDate.dayOfMonth}"
        isEnglish -> YearMonth.of(titleYear, titleMonth).format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
        else -> "${titleYear}年${titleMonth}月"
    }

    val rocText = if (prefs.holidayRegion.showRocYear) {
        LunarAlmanacEngine.formatRocYear(titleYear, rocTemplate, beforeRocTemplate)
    } else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = tokens.screenHorizontalPadding + 4.dp,
                vertical = if (foldable.isTabletop) 4.dp else 8.dp,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left: Date Title + ROC Badge + Live Clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onPickDate)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = headerTitle,
                            style = if (tokens.isOneUi) {
                                MaterialTheme.typography.headlineMedium
                            } else {
                                MaterialTheme.typography.headlineSmall
                            },
                            fontWeight = if (tokens.isOneUi) FontWeight.SemiBold else FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        if (rocText != null) {
                            RocYearBadge(rocYearText = rocText)
                        }
                    }

                    if (liveClock.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = liveClock,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (tokens.isOneUi) {
                                Text(
                                    text = "· One UI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            // Right: Quick actions (Theme Toggle, Today, Prev/Next)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (showQuickThemeBtn) {
                    ActionIconPill(
                        onClick = onQuickToggleTheme,
                        contentDescription = stringResource(R.string.settings_design_style),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = stringResource(R.string.settings_design_style),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                ActionIconPill(
                    onClick = onJumpToday,
                    contentDescription = stringResource(R.string.action_today),
                    highlighted = selectedDate != LocalDate.now(),
                    horizontalPadding = 10.dp,
                ) {
                    Text(
                        text = stringResource(R.string.action_today),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedDate != LocalDate.now()) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }

                ActionIconPill(
                    onClick = onPrev,
                    contentDescription = stringResource(R.string.action_prev),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.action_prev),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }

                ActionIconPill(
                    onClick = onNext,
                    contentDescription = stringResource(R.string.action_next),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.action_next),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // View mode switcher row: Month / Week / Day + Pick Date button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AdaptiveSegmentedControl(
                options = listOf(
                    CalendarViewMode.MONTH to stringResource(R.string.view_month),
                    CalendarViewMode.WEEK to stringResource(R.string.view_week),
                    CalendarViewMode.DAY to stringResource(R.string.view_day),
                ),
                selected = viewMode,
                onSelect = onChangeViewMode,
            )

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(if (tokens.isOneUi) 20.dp else 14.dp))
                    .clickable(onClick = onPickDate),
                shape = RoundedCornerShape(if (tokens.isOneUi) 20.dp else 14.dp),
                color = tokens.cardContainerElevated,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_pick_date),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthCalendarBody(
    viewModel: MaterialCalendarViewModel,
    prefs: UserPreferences,
    selectedDate: LocalDate,
    displayedMonth: YearMonth,
    selectedAlmanac: com.happymax.materialcalendar.data.model.ChineseAlmanacInfo,
    holidayRevision: Int,
    syncRevision: Int,
    contentPadding: PaddingValues,
) {
    val tokens = LocalDesignTokens.current
    val pagerState = rememberPagerState(
        initialPage = displayedMonth.toPagerIndex(),
        pageCount = { MONTH_PAGER_TOTAL },
    )
    val scope = rememberCoroutineScope()

    // Sync external month navigation into pager
    LaunchedEffect(displayedMonth) {
        val target = displayedMonth.toPagerIndex()
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    // Sync user swipe back to ViewModel
    LaunchedEffect(pagerState.settledPage) {
        val ym = pagerIndexToYearMonth(pagerState.settledPage)
        if (ym != displayedMonth) {
            viewModel.setDisplayedMonth(ym)
        }
    }

    val monthGridCard: @Composable (Modifier, Boolean) -> Unit = { mod, compactCells ->
        AdaptiveSurfaceCard(
            modifier = mod,
            contentPadding = if (compactCells) 8.dp else 12.dp,
        ) {
            WeekdayHeaderRow(
                firstDayOfWeek = prefs.firstDayOfWeek,
                showWeekNumbers = prefs.showWeekNumbers,
            )

            Spacer(modifier = Modifier.height(if (compactCells) 4.dp else 6.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                beyondViewportPageCount = 1,
            ) { page ->
                val ym = pagerIndexToYearMonth(page)
                val cells = remember(
                    ym,
                    prefs.firstDayOfWeek,
                    prefs.showWeekNumbers,
                    prefs.holidayRegion,
                    holidayRevision,
                    syncRevision,
                ) {
                    viewModel.buildMonthCells(ym)
                }

                MonthDaysGrid(
                    cells = cells,
                    selectedDate = selectedDate,
                    showWeekNumbers = prefs.showWeekNumbers,
                    compactHeight = compactCells,
                    onSelectDay = { cell ->
                        viewModel.selectDate(cell.date)
                        val targetYm = YearMonth.from(cell.date)
                        if (targetYm != ym) {
                            scope.launch { pagerState.animateScrollToPage(targetYm.toPagerIndex()) }
                        }
                    },
                )
            }
        }
    }

    val detailPane: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod
                .verticalScroll(rememberScrollState())
                .padding(bottom = contentPadding.calculateBottomPadding() + 8.dp),
        ) {
            ChineseAlmanacPanel(
                almanac = selectedAlmanac,
                region = prefs.holidayRegion,
                onOpenFullAlmanac = { viewModel.openDateInAlmanac(selectedDate) },
            )
        }
    }

    FoldableTwoPaneLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenHorizontalPadding),
        primaryPane = { mod ->
            val foldable = LocalFoldableWindowInfo.current
            Box(
                modifier = mod.verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter,
            ) {
                monthGridCard(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (foldable.isTabletop) 4.dp else 16.dp),
                    foldable.isTabletop,
                )
            }
        },
        secondaryPane = { mod ->
            detailPane(mod)
        },
        compactContent = { mod ->
            Column(
                modifier = mod
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
            ) {
                monthGridCard(Modifier.fillMaxWidth(), false)
                ChineseAlmanacPanel(
                    almanac = selectedAlmanac,
                    region = prefs.holidayRegion,
                    onOpenFullAlmanac = { viewModel.openDateInAlmanac(selectedDate) },
                )
            }
        },
    )
}

@Composable
private fun WeekdayHeaderRow(
    firstDayOfWeek: FirstDayOfWeekOption,
    showWeekNumbers: Boolean,
) {
    val tokens = LocalDesignTokens.current
    val days = remember(firstDayOfWeek) { LunarAlmanacEngine.getOrderedWeekDays(firstDayOfWeek) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showWeekNumbers) {
            Spacer(modifier = Modifier.width(24.dp))
        }
        days.forEach { dow ->
            val isWeekend = dow == DayOfWeek.SUNDAY || dow == DayOfWeek.SATURDAY
            Text(
                text = weekdayShortLabel(dow),
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isWeekend) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isWeekend) tokens.weekendText else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MonthDaysGrid(
    cells: List<DayCell>,
    selectedDate: LocalDate,
    showWeekNumbers: Boolean,
    compactHeight: Boolean,
    onSelectDay: (DayCell) -> Unit,
) {
    val tokens = LocalDesignTokens.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 2.dp else 4.dp),
    ) {
        for (weekIndex in 0 until 6) {
            val rowCells = cells.subList(weekIndex * 7, (weekIndex + 1) * 7)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showWeekNumbers) {
                    val weekNo = rowCells.first().weekNumber
                    Text(
                        text = weekNo.toString(),
                        modifier = Modifier.width(24.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }

                rowCells.forEach { cell ->
                    DayCellItem(
                        cell = cell,
                        isSelected = cell.date == selectedDate,
                        compactHeight = compactHeight,
                        onClick = { onSelectDay(cell) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (tokens.isOneUi && weekIndex < 5 && !compactHeight) {
                HorizontalDivider(
                    thickness = 0.4.dp,
                    color = tokens.dividerColor.copy(alpha = 0.55f),
                )
            }
        }
    }
}

@Composable
private fun DayCellItem(
    cell: DayCell,
    isSelected: Boolean,
    compactHeight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    val shape = RoundedCornerShape(tokens.dayCellCornerRadius)

    val bgColor = when {
        cell.isToday && isSelected -> tokens.todayContainer
        isSelected -> tokens.selectedDayContainer
        else -> Color.Transparent
    }

    val borderModifier = if (isSelected && !cell.isToday) {
        Modifier.border(1.4.dp, tokens.selectedDayBorder, shape)
    } else if (cell.isToday && !isSelected) {
        Modifier.border(1.4.dp, tokens.todayContainer, shape)
    } else {
        Modifier
    }

    val dayTextColor = when {
        cell.isToday && isSelected -> tokens.onTodayContainer
        cell.isToday -> tokens.todayContainer
        cell.isHoliday -> tokens.holidayGreen
        cell.isWorkdayOverride -> tokens.workdayRed
        cell.isWeekend -> tokens.weekendText
        else -> MaterialTheme.colorScheme.onSurface
    }

    val lunarTextColor = when {
        cell.isToday && isSelected -> tokens.onTodayContainer.copy(alpha = 0.88f)
        cell.isHoliday -> tokens.holidayGreen
        cell.isWorkdayOverride -> tokens.workdayRed
        cell.isSpecialLunarLabel -> tokens.lunarSpecialText
        cell.isWeekend -> tokens.weekendText.copy(alpha = 0.82f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .height(if (compactHeight) 46.dp else 56.dp)
            .padding(horizontal = 1.5.dp, vertical = 1.dp)
            .clip(shape)
            .background(bgColor)
            .then(borderModifier)
            .clickable(onClick = onClick)
            .alpha(if (cell.isCurrentMonth) 1f else 0.36f),
    ) {
        // Holiday ("休") or Makeup Workday ("班") corner badge
        if (cell.isHoliday || cell.isWorkdayOverride) {
            val badgeBg = if (cell.isHoliday) tokens.holidayGreen else tokens.workdayRed
            val badgeText = stringResource(if (cell.isHoliday) R.string.badge_holiday else R.string.badge_workday)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
                    .height(if (compactHeight) 13.dp else 15.dp)
                    .widthIn(min = if (compactHeight) 13.dp else 15.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (cell.isToday && isSelected) Color.White.copy(alpha = 0.28f) else badgeBg)
                    .padding(horizontal = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontSize = if (compactHeight) 8.sp else 9.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = if (compactHeight) 2.dp else 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = cell.date.dayOfMonth.toString(),
                fontSize = if (compactHeight) 15.sp else 17.sp,
                fontWeight = if (cell.isToday || isSelected || cell.isWeekend) FontWeight.Bold else FontWeight.SemiBold,
                color = dayTextColor,
                lineHeight = 19.sp,
                maxLines = 1,
            )
            Text(
                text = cell.lunarLabel,
                fontSize = if (compactHeight) 9.sp else 10.sp,
                color = lunarTextColor,
                lineHeight = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }

        // Synced event indicator dot at bottom
        if (cell.hasSyncedEvents) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (cell.isToday && isSelected) tokens.onTodayContainer else tokens.eventDotColor)
            )
        }
    }
}

/**
 * Week View:
 * - Unfolded / Expanded / Book Posture: 7-column rich scrollable week board (inspired by FluentCalendar's WeekPage.xaml)
 * - Compact / Tabletop: 7-day strip + detailed ChineseAlmanacPanel below
 */
@Composable
private fun WeekCalendarBody(
    viewModel: MaterialCalendarViewModel,
    prefs: UserPreferences,
    selectedDate: LocalDate,
    selectedAlmanac: com.happymax.materialcalendar.data.model.ChineseAlmanacInfo,
    holidayRevision: Int,
    syncRevision: Int,
    contentPadding: PaddingValues,
) {
    val tokens = LocalDesignTokens.current
    val foldable = LocalFoldableWindowInfo.current
    val weekDates = remember(selectedDate, prefs.firstDayOfWeek) {
        LunarAlmanacEngine.getWeekDates(selectedDate, prefs.firstDayOfWeek.dayOfWeek)
    }
    val weekAlmanacs = remember(weekDates, prefs.holidayRegion, holidayRevision, syncRevision) {
        weekDates.map { viewModel.getAlmanacInfo(it) }
    }
    val today = LocalDate.now()

    if (foldable.useTwoPaneSideBySide) {
        // Large unfolded screen: horizontal scrollable 7-day rich board
        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(rememberScrollState())
                .padding(
                    start = tokens.screenHorizontalPadding,
                    end = tokens.screenHorizontalPadding,
                    bottom = contentPadding.calculateBottomPadding() + 12.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            weekAlmanacs.forEach { info ->
                val isSelected = info.date == selectedDate
                val isToday = info.date == today
                val weekNo = LunarAlmanacEngine.getWeekNumber(info.date, prefs.firstDayOfWeek.dayOfWeek)

                Surface(
                    modifier = Modifier
                        .width(236.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(tokens.cardCornerRadius))
                        .clickable { viewModel.selectDate(info.date) },
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    color = tokens.cardContainer,
                    border = if (isSelected) BorderStroke(1.8.dp, tokens.selectedDayBorder) else null,
                    shadowElevation = tokens.cardElevation,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Day Header
                        val isWeekendDay = info.date.dayOfWeek == DayOfWeek.SATURDAY || info.date.dayOfWeek == DayOfWeek.SUNDAY
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isToday) tokens.todayContainer else tokens.cardContainerElevated),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = info.date.dayOfMonth.toString(),
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isToday -> tokens.onTodayContainer
                                            isWeekendDay -> tokens.weekendText
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                }
                                Column {
                                    Text(
                                        text = weekdayShortLabel(info.date.dayOfWeek),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isWeekendDay) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isWeekendDay) tokens.weekendText else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = info.lunarFullLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.lunarSpecialText,
                                    )
                                }
                            }
                            if (prefs.showWeekNumbers && info.date.dayOfWeek == prefs.firstDayOfWeek.dayOfWeek) {
                                SmallStatusPill(
                                    text = stringResource(R.string.week_number_short, weekNo),
                                    containerColor = tokens.cardContainerElevated,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        info.holidayDay?.let { h ->
                            SmallStatusPill(
                                text = "${h.name} · ${stringResource(if (h.isOffDay) R.string.holiday_day_off else R.string.holiday_makeup_work)}",
                                containerColor = if (h.isOffDay) tokens.holidayGreenContainer else tokens.workdayRedContainer,
                                contentColor = if (h.isOffDay) tokens.holidayGreen else tokens.workdayRed,
                            )
                        }

                        if (info.syncedEvents.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                info.syncedEvents.forEach { ev -> EventRowItem(event = ev) }
                            }
                        }

                        HorizontalDivider(color = tokens.dividerColor, thickness = 0.6.dp)

                        Text(
                            text = "${stringResource(R.string.almanac_recommends_short)}: ${info.recommends.take(6).joinToString("、")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.recommendsGreen,
                        )
                        Text(
                            text = "${stringResource(R.string.almanac_avoids_short)}: ${info.avoids.take(6).joinToString("、")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.avoidsRed,
                        )
                    }
                }
            }
        }
    } else {
        // Compact or Tabletop: Week strip on top, Almanac details below
        val weekStripCard: @Composable (Modifier) -> Unit = { mod ->
            AdaptiveSurfaceCard(modifier = mod, contentPadding = 12.dp) {
                if (prefs.showWeekNumbers) {
                    val wkNo = LunarAlmanacEngine.getWeekNumber(selectedDate, prefs.firstDayOfWeek.dayOfWeek)
                    Text(
                        text = stringResource(R.string.week_number_short, wkNo),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp, start = 4.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    weekAlmanacs.forEach { info ->
                        val isSel = info.date == selectedDate
                        val isTd = info.date == today
                        val isWknd = info.date.dayOfWeek == DayOfWeek.SATURDAY || info.date.dayOfWeek == DayOfWeek.SUNDAY
                        val shape = RoundedCornerShape(tokens.dayCellCornerRadius)

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 1.dp)
                                .clip(shape)
                                .background(
                                    when {
                                        isTd && isSel -> tokens.todayContainer
                                        isSel -> tokens.selectedDayContainer
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { viewModel.selectDate(info.date) }
                                .padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = weekdayShortLabel(info.date.dayOfWeek),
                                fontSize = 11.sp,
                                fontWeight = if (isWknd) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isTd && isSel -> tokens.onTodayContainer.copy(alpha = 0.85f)
                                    isWknd -> tokens.weekendText
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = info.date.dayOfMonth.toString(),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isTd && isSel -> tokens.onTodayContainer
                                    isTd -> tokens.todayContainer
                                    isWknd -> tokens.weekendText
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = info.lunarDayName,
                                fontSize = 10.sp,
                                color = if (isTd && isSel) tokens.onTodayContainer.copy(alpha = 0.85f)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = tokens.screenHorizontalPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
            verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
        ) {
            weekStripCard(Modifier.fillMaxWidth())
            ChineseAlmanacPanel(
                almanac = selectedAlmanac,
                region = prefs.holidayRegion,
                onOpenFullAlmanac = { viewModel.openDateInAlmanac(selectedDate) },
            )
        }
    }
}

/**
 * Day View:
 * Single-day focused view with full Almanac + Schedule Timeline; adapts to Two-Pane on foldables.
 */
@Composable
private fun DayCalendarBody(
    viewModel: MaterialCalendarViewModel,
    prefs: UserPreferences,
    selectedDate: LocalDate,
    selectedAlmanac: com.happymax.materialcalendar.data.model.ChineseAlmanacInfo,
    contentPadding: PaddingValues,
) {
    val tokens = LocalDesignTokens.current
    val dayOfYearDiff = ChronoUnit.DAYS.between(LocalDate.now(), selectedDate)
    val relativeLabel = when {
        dayOfYearDiff == 0L -> stringResource(R.string.holidays_countdown_today)
        dayOfYearDiff > 0L -> stringResource(R.string.holidays_countdown_future, dayOfYearDiff)
        else -> stringResource(R.string.holidays_countdown_past, -dayOfYearDiff)
    }

    val heroCard: @Composable (Modifier) -> Unit = { mod ->
        AdaptiveSurfaceCard(modifier = mod) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(if (tokens.isOneUi) 22.dp else 18.dp))
                            .background(tokens.todayContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = selectedDate.dayOfMonth.toString(),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.onTodayContainer,
                        )
                    }
                    Column {
                        Text(
                            text = "${selectedDate.year}年${selectedDate.monthValue}月 · 周${weekdayShortLabel(selectedDate.dayOfWeek)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${selectedAlmanac.lunarFullLabel} · ${selectedAlmanac.sixtyCycleDay}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                SmallStatusPill(
                    text = relativeLabel,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }

    val scheduleCard: @Composable (Modifier) -> Unit = { mod ->
        AdaptiveSurfaceCard(modifier = mod) {
            Text(
                text = stringResource(R.string.events_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (selectedAlmanac.syncedEvents.isEmpty() && selectedAlmanac.holidayDay == null) {
                Text(
                    text = stringResource(R.string.events_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                selectedAlmanac.holidayDay?.let { h ->
                    SmallStatusPill(
                        text = "${h.name} · ${stringResource(if (h.isOffDay) R.string.holiday_day_off else R.string.holiday_makeup_work)}",
                        containerColor = if (h.isOffDay) tokens.holidayGreenContainer else tokens.workdayRedContainer,
                        contentColor = if (h.isOffDay) tokens.holidayGreen else tokens.workdayRed,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedAlmanac.syncedEvents.forEach { ev -> EventRowItem(event = ev) }
                }
            }
        }
    }

    FoldableTwoPaneLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenHorizontalPadding),
        primaryPane = { mod ->
            Column(
                modifier = mod
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
            ) {
                heroCard(Modifier.fillMaxWidth())
                ChineseAlmanacPanel(
                    almanac = selectedAlmanac,
                    region = prefs.holidayRegion,
                    onOpenFullAlmanac = { viewModel.openDateInAlmanac(selectedDate) },
                )
            }
        },
        secondaryPane = { mod ->
            Column(
                modifier = mod
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
            ) {
                scheduleCard(Modifier.fillMaxWidth())
            }
        },
        compactContent = { mod ->
            Column(
                modifier = mod
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
            ) {
                heroCard(Modifier.fillMaxWidth())
                ChineseAlmanacPanel(
                    almanac = selectedAlmanac,
                    region = prefs.holidayRegion,
                    onOpenFullAlmanac = { viewModel.openDateInAlmanac(selectedDate) },
                )
            }
        },
    )
}

@Composable
fun weekdayShortLabel(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
    DayOfWeek.SUNDAY -> stringResource(R.string.week_sun)
    DayOfWeek.MONDAY -> stringResource(R.string.week_mon)
    DayOfWeek.TUESDAY -> stringResource(R.string.week_tue)
    DayOfWeek.WEDNESDAY -> stringResource(R.string.week_wed)
    DayOfWeek.THURSDAY -> stringResource(R.string.week_thu)
    DayOfWeek.FRIDAY -> stringResource(R.string.week_fri)
    DayOfWeek.SATURDAY -> stringResource(R.string.week_sat)
}
