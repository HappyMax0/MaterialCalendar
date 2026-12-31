package com.happymax.materialcalendar.wear.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Today
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.AnimatedPage
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.HorizontalPagerScaffold
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.ChineseAlmanacInfo
import com.happymax.materialcalendar.data.model.DayCell
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.FirstDayOfWeekOption
import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.SolarTermItem
import com.happymax.materialcalendar.data.model.UserPreferences
import com.happymax.materialcalendar.wear.R
import com.happymax.materialcalendar.wear.WearCalendarViewModel
import com.happymax.materialcalendar.wear.theme.LocalWearDesignTokens
import com.happymax.materialcalendar.wear.theme.WearMaterialCalendarTheme
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun WearMaterialCalendarApp(
    viewModel: WearCalendarViewModel,
    initialPage: Int = 0,
) {
    val prefs by viewModel.preferences.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val displayedMonth by viewModel.displayedMonth.collectAsState()
    val holidayYear by viewModel.holidayYear.collectAsState()
    val holidayStore by viewModel.holidayStore.collectAsState()

    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 4 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(initialPage) {
        if (pagerState.currentPage != initialPage) {
            pagerState.animateScrollToPage(initialPage)
        }
    }

    val monthCells = remember(displayedMonth, prefs.firstDayOfWeek, prefs.holidayRegion, holidayStore) {
        viewModel.buildMonthCells(displayedMonth)
    }
    val almanac = remember(selectedDate, prefs.holidayRegion, holidayStore) {
        viewModel.getAlmanacInfo(selectedDate)
    }
    val holidayGroups = remember(holidayYear, prefs.holidayRegion, holidayStore) {
        viewModel.getHolidayGroups(holidayYear)
    }
    val solarTerms = remember(holidayYear) {
        viewModel.getSolarTerms(holidayYear)
    }

    WearMaterialCalendarTheme(
        designStyle = prefs.designThemeStyle,
        accentPreset = prefs.accentPreset,
    ) {
        AppScaffold(
            timeText = { TimeText() },
        ) {
            HorizontalPagerScaffold(pagerState = pagerState) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    AnimatedPage(pageIndex = page, pagerState = pagerState) {
                        when (page) {
                            0 -> WearMonthCalendarPage(
                                displayedMonth = displayedMonth,
                                selectedDate = selectedDate,
                                cells = monthCells,
                                almanac = almanac,
                                prefs = prefs,
                                onSelectDay = { viewModel.selectDate(it) },
                                onPrevMonth = { viewModel.stepMonth(-1) },
                                onNextMonth = { viewModel.stepMonth(1) },
                                onJumpToday = { viewModel.jumpToToday() },
                                onOpenAlmanac = { scope.launch { pagerState.animateScrollToPage(1) } },
                            )

                            1 -> WearAlmanacPage(
                                almanac = almanac,
                                region = prefs.holidayRegion,
                                onPrevDay = { viewModel.stepDay(-1) },
                                onNextDay = { viewModel.stepDay(1) },
                                onJumpToday = { viewModel.jumpToToday() },
                            )

                            2 -> WearHolidaysPage(
                                year = holidayYear,
                                region = prefs.holidayRegion,
                                holidayGroups = holidayGroups,
                                solarTerms = solarTerms,
                                onPrevYear = { viewModel.stepHolidayYear(-1) },
                                onNextYear = { viewModel.stepHolidayYear(1) },
                                onJumpToDate = { date ->
                                    viewModel.selectDate(date)
                                    scope.launch { pagerState.animateScrollToPage(0) }
                                },
                            )

                            3 -> WearSettingsPage(
                                prefs = prefs,
                                onToggleTheme = { viewModel.toggleThemeStyle() },
                                onCycleAccent = { viewModel.cycleAccentPreset() },
                                onCycleRegion = { viewModel.cycleHolidayRegion() },
                                onToggleStartMonday = { viewModel.setStartMonday(it) },
                                onRefreshCache = { viewModel.refreshHolidayCache() },
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Page 0: Round-watch optimized compact 6x7 Month Calendar Grid + Selected Day Lunar & Holiday glance pill.
 */
@Composable
fun WearMonthCalendarPage(
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    cells: List<DayCell>,
    almanac: ChineseAlmanacInfo,
    prefs: UserPreferences,
    onSelectDay: (LocalDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onOpenAlmanac: () -> Unit,
) {
    val tokens = LocalWearDesignTokens.current
    val locale = Locale.getDefault()
    val monthTitle = if (locale.language.equals("en", ignoreCase = true)) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))
    } else {
        "${displayedMonth.year}/${displayedMonth.monthValue}"
    }
    val orderedWeekDays = remember(prefs.firstDayOfWeek) {
        LunarAlmanacEngine.getOrderedWeekDays(prefs.firstDayOfWeek)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(top = 24.dp, bottom = 14.dp, start = 14.dp, end = 14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Month navigation header (inset for round watch top bezel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(tokens.cardContainerHigh)
                        .clickable(onClick = onPrevMonth),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.wear_prev_day),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onJumpToday)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = monthTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (tokens.isOneUi) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(tokens.cardContainerHigh)
                        .clickable(onClick = onNextMonth),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.wear_next_day),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Weekday row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            ) {
                orderedWeekDays.forEach { dow ->
                    val isWeekend = dow == DayOfWeek.SUNDAY || dow == DayOfWeek.SATURDAY
                    Text(
                        text = wearWeekdayShort(dow),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 9.5.sp,
                        fontWeight = if (isWeekend) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isWeekend) tokens.weekendText else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 6x7 Month grid (compact round-safe layout)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                for (row in 0 until 6) {
                    val rowCells = cells.subList(row * 7, (row + 1) * 7)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowCells.forEach { cell ->
                            val isSelected = cell.date == selectedDate
                            val cellShape = if (tokens.isOneUi) CircleShape else RoundedCornerShape(7.dp)
                            val bg = when {
                                cell.isToday && isSelected -> tokens.todayFill
                                isSelected -> tokens.selectedFill
                                else -> Color.Transparent
                            }
                            val borderMod = if (isSelected && !cell.isToday) {
                                Modifier.border(1.dp, tokens.selectedOutline, cellShape)
                            } else if (cell.isToday && !isSelected) {
                                Modifier.border(1.dp, tokens.todayFill, cellShape)
                            } else {
                                Modifier
                            }
                            val fg = when {
                                cell.isToday && isSelected -> tokens.onTodayFill
                                cell.isToday -> tokens.todayFill
                                cell.isHoliday -> tokens.holidayGreen
                                cell.isWorkdayOverride -> tokens.workdayRed
                                cell.isWeekend -> tokens.weekendText
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(21.dp)
                                    .padding(0.5.dp)
                                    .clip(cellShape)
                                    .background(bg)
                                    .then(borderMod)
                                    .clickable { onSelectDay(cell.date) }
                                    .alpha(if (cell.isCurrentMonth) 1f else 0.30f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = cell.date.dayOfMonth.toString(),
                                    fontSize = 10.5.sp,
                                    fontWeight = if (cell.isToday || isSelected || cell.isWeekend) FontWeight.Bold else FontWeight.Medium,
                                    color = fg,
                                    maxLines = 1,
                                )
                                if (cell.isHoliday || cell.isWorkdayOverride) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 1.dp)
                                            .size(3.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (cell.isToday && isSelected) tokens.onTodayFill
                                                else if (cell.isHoliday) tokens.holidayGreen
                                                else tokens.workdayRed
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Selected Day Lunar + Holiday Pill (tap to view Almanac page)
            val summaryText = buildString {
                append(almanac.lunarFullLabel)
                almanac.holidayDay?.let { h ->
                    append(" · ")
                    append(h.name)
                } ?: almanac.lunarFestival?.let { f ->
                    append(" · ")
                    append(f)
                } ?: if (almanac.isExactSolarTermDay) {
                    append(" · ")
                    append(almanac.solarTerm)
                } else {
                    append(" · ")
                    append(almanac.sixtyCycleDay)
                }
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tokens.cardContainer)
                    .clickable(onClick = onOpenAlmanac)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = summaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = tokens.lunarAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Page 1: Scrollable Round-Screen Chinese Almanac (老黄历) with rotary TransformingLazyColumn + EdgeButton.
 */
@Composable
fun WearAlmanacPage(
    almanac: ChineseAlmanacInfo,
    region: HolidayRegion,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
) {
    val tokens = LocalWearDesignTokens.current
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val isToday = almanac.date == LocalDate.now()
    val rocTpl = stringResource(R.string.wear_roc_year)
    val beforeRocTpl = stringResource(R.string.wear_before_roc_year)

    ScreenScaffold(
        scrollState = listState,
        edgeButton = {
            if (!isToday) {
                EdgeButton(onClick = onJumpToday) {
                    Icon(
                        imageVector = Icons.Rounded.Today,
                        contentDescription = stringResource(R.string.wear_today),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(R.string.wear_today), fontSize = 12.sp)
                }
            }
        },
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = 30.dp,
                bottom = if (!isToday) 56.dp else 38.dp,
                start = 12.dp,
                end = 12.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Text(
                    text = stringResource(R.string.wear_page_almanac),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            // Hero Lunar & GanZhi Card
            item {
                Card(
                    onClick = onJumpToday,
                    colors = CardDefaults.cardColors(containerColor = tokens.cardContainer),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "${almanac.date.year}/${almanac.date.monthValue}/${almanac.date.dayOfMonth}" +
                                if (region.showRocYear) " · ${LunarAlmanacEngine.formatRocYear(almanac.date.year, rocTpl, beforeRocTpl)}" else "",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = almanac.lunarFullLabel,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tokens.isOneUi) tokens.workdayRed else MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${almanac.sixtyCycleFull} · ${stringResource(R.string.wear_zodiac, almanac.zodiac)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${almanac.constellation} · ${stringResource(R.string.wear_solar_term)} ${almanac.solarTerm}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Prev / Next Day buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilledTonalButton(
                        onClick = onPrevDay,
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.wear_prev_day),
                            fontSize = 11.sp,
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    FilledTonalButton(
                        onClick = onNextDay,
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.wear_next_day),
                            fontSize = 11.sp,
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Holiday / Makeup Workday banner if present
            almanac.holidayDay?.let { h ->
                item {
                    Card(
                        onClick = {},
                        colors = CardDefaults.cardColors(
                            containerColor = if (h.isOffDay) tokens.holidayGreenContainer else tokens.workdayRedContainer,
                        ),
                        shape = RoundedCornerShape(tokens.cardCornerRadius),
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    ) {
                        Text(
                            text = "${h.name} · ${stringResource(if (h.isOffDay) R.string.wear_day_off else R.string.wear_makeup_work)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (h.isOffDay) tokens.holidayGreen else tokens.workdayRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Yi (宜)
            item {
                Card(
                    onClick = {},
                    colors = CardDefaults.cardColors(containerColor = tokens.holidayGreenContainer),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(R.string.wear_yi),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.holidayGreen,
                        )
                        Text(
                            text = almanac.recommends.joinToString("、").ifBlank { stringResource(R.string.wear_none) },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Ji (忌)
            item {
                Card(
                    onClick = {},
                    colors = CardDefaults.cardColors(containerColor = tokens.workdayRedContainer),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(R.string.wear_ji),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.workdayRed,
                        )
                        Text(
                            text = almanac.avoids.joinToString("、").ifBlank { stringResource(R.string.wear_none) },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Gods, PengZu, Fetus God, Five Elements, Nine Star, Duty
            item {
                Card(
                    onClick = {},
                    colors = CardDefaults.cardColors(containerColor = tokens.cardContainer),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        WearAlmanacMetaRow(stringResource(R.string.wear_good_gods), almanac.goodGods.joinToString("、"), tokens.holidayGreen)
                        WearAlmanacMetaRow(stringResource(R.string.wear_bad_gods), almanac.badGods.joinToString("、"), tokens.workdayRed)
                        WearAlmanacMetaRow(stringResource(R.string.wear_fetus_god), almanac.fetusDay, MaterialTheme.colorScheme.primary)
                        WearAlmanacMetaRow(stringResource(R.string.wear_pengzu), almanac.pengZu, MaterialTheme.colorScheme.tertiary)
                        WearAlmanacMetaRow(stringResource(R.string.wear_five_elements), almanac.fiveElements, MaterialTheme.colorScheme.primary)
                        WearAlmanacMetaRow(stringResource(R.string.wear_nine_star), almanac.nineStar, MaterialTheme.colorScheme.primary)
                        WearAlmanacMetaRow(stringResource(R.string.wear_duty), "${almanac.duty}执位", MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun WearAlmanacMetaRow(label: String, value: String, labelColor: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = labelColor)
        Text(
            text = value.ifBlank { stringResource(R.string.wear_none) },
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Page 2: Public Holidays Countdown & 24 Solar Terms on Wear OS.
 */
@Composable
fun WearHolidaysPage(
    year: Int,
    region: HolidayRegion,
    holidayGroups: List<HolidayGroup>,
    solarTerms: List<SolarTermItem>,
    onPrevYear: () -> Unit,
    onNextYear: () -> Unit,
    onJumpToDate: (LocalDate) -> Unit,
) {
    val tokens = LocalWearDesignTokens.current
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val today = LocalDate.now()

    ScreenScaffold(scrollState = listState) {
        TransformingLazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 30.dp, bottom = 38.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.wear_page_holidays),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${wearRegionName(region)} · $year",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilledTonalButton(
                        onClick = onPrevYear,
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "${year - 1}",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    FilledTonalButton(
                        onClick = onNextYear,
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "${year + 1}",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (holidayGroups.isEmpty()) {
                item {
                    Card(
                        onClick = {},
                        colors = CardDefaults.cardColors(containerColor = tokens.cardContainer),
                        shape = RoundedCornerShape(tokens.cardCornerRadius),
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    ) {
                        Text(
                            text = stringResource(R.string.wear_holidays_empty),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                items(holidayGroups, key = { "hol_${year}_${it.name}" }) { group ->
                    val firstDate = group.firstOffDay
                    val countdown = firstDate?.let { d ->
                        val diff = ChronoUnit.DAYS.between(today, d)
                        when {
                            diff == 0L -> stringResource(R.string.wear_countdown_today)
                            diff > 0L -> stringResource(R.string.wear_countdown_future, diff)
                            else -> stringResource(R.string.wear_countdown_past, -diff)
                        }
                    }.orEmpty()

                    Card(
                        onClick = { firstDate?.let(onJumpToDate) },
                        colors = CardDefaults.cardColors(containerColor = tokens.cardContainer),
                        shape = RoundedCornerShape(tokens.cardCornerRadius),
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = group.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (countdown.isNotBlank()) {
                                    Text(
                                        text = countdown,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            if (firstDate != null) {
                                val lastDate = group.offDays.lastOrNull() ?: firstDate
                                val rangeText = if (firstDate == lastDate) {
                                    "${firstDate.monthValue}/${firstDate.dayOfMonth}"
                                } else {
                                    "${firstDate.monthValue}/${firstDate.dayOfMonth} – ${lastDate.monthValue}/${lastDate.dayOfMonth}"
                                }
                                Text(
                                    text = "$rangeText · ${stringResource(R.string.wear_holidays_days_off, group.offDays.size)}",
                                    fontSize = 11.sp,
                                    color = tokens.holidayGreen,
                                )
                            }
                            if (group.workDays.isNotEmpty()) {
                                val works = group.workDays.joinToString(", ") { "${it.monthValue}/${it.dayOfMonth}" }
                                Text(
                                    text = "${stringResource(R.string.wear_holidays_makeup, group.workDays.size)}: $works",
                                    fontSize = 10.sp,
                                    color = tokens.workdayRed,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.wear_solar_terms_header),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            items(solarTerms, key = { "term_${it.date}_${it.name}" }) { term ->
                Card(
                    onClick = { onJumpToDate(term.date) },
                    colors = CardDefaults.cardColors(containerColor = tokens.cardContainer),
                    shape = RoundedCornerShape(tokens.cardCornerRadius),
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = term.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${term.date.monthValue}/${term.date.dayOfMonth}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Page 3: Watch Settings — switch live between Material You Watch & Samsung One UI Watch!
 */
@Composable
fun WearSettingsPage(
    prefs: UserPreferences,
    onToggleTheme: () -> Unit,
    onCycleAccent: () -> Unit,
    onCycleRegion: () -> Unit,
    onToggleStartMonday: (Boolean) -> Unit,
    onRefreshCache: () -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val themeName = if (prefs.designThemeStyle == DesignThemeStyle.SAMSUNG_ONE_UI) {
        stringResource(R.string.wear_theme_one_ui)
    } else {
        stringResource(R.string.wear_theme_material_you)
    }

    ScreenScaffold(scrollState = listState) {
        TransformingLazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 30.dp, bottom = 38.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Text(
                    text = stringResource(R.string.wear_page_settings),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            // Dual Theme Switcher (Material You vs Samsung One UI Watch)
            item {
                Button(
                    onClick = onToggleTheme,
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                    label = { Text(stringResource(R.string.wear_theme_style), maxLines = 1) },
                    secondaryLabel = { Text(themeName, maxLines = 1) },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                )
            }

            if (prefs.designThemeStyle == DesignThemeStyle.MATERIAL_YOU) {
                item {
                    FilledTonalButton(
                        onClick = onCycleAccent,
                        label = { Text(stringResource(R.string.wear_accent_palette), maxLines = 1) },
                        secondaryLabel = { Text(prefs.accentPreset.labelZh, maxLines = 1) },
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    )
                }
            }

            // Holiday Region Cycler
            item {
                FilledTonalButton(
                    onClick = onCycleRegion,
                    icon = { Icon(Icons.Rounded.Public, contentDescription = null) },
                    label = { Text(stringResource(R.string.wear_holiday_region), maxLines = 1) },
                    secondaryLabel = { Text(wearRegionName(prefs.holidayRegion), maxLines = 1) },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                )
            }

            // Week starts Monday toggle
            item {
                val isMonday = prefs.firstDayOfWeek == FirstDayOfWeekOption.MONDAY
                SwitchButton(
                    checked = isMonday,
                    onCheckedChange = onToggleStartMonday,
                    label = { Text(stringResource(R.string.wear_start_monday), maxLines = 1) },
                    secondaryLabel = {
                        Text(
                            stringResource(if (isMonday) R.string.wear_start_monday_short else R.string.wear_start_sunday),
                            maxLines = 1,
                        )
                    },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                )
            }

            // Refresh Holiday Cache
            item {
                FilledTonalButton(
                    onClick = onRefreshCache,
                    icon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                    label = { Text(stringResource(R.string.wear_refresh_cache), maxLines = 1) },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                )
            }
        }
    }
}

@Composable
private fun wearWeekdayShort(dow: DayOfWeek): String = when (dow) {
    DayOfWeek.SUNDAY -> stringResource(R.string.wear_week_sun)
    DayOfWeek.MONDAY -> stringResource(R.string.wear_week_mon)
    DayOfWeek.TUESDAY -> stringResource(R.string.wear_week_tue)
    DayOfWeek.WEDNESDAY -> stringResource(R.string.wear_week_wed)
    DayOfWeek.THURSDAY -> stringResource(R.string.wear_week_thu)
    DayOfWeek.FRIDAY -> stringResource(R.string.wear_week_fri)
    DayOfWeek.SATURDAY -> stringResource(R.string.wear_week_sat)
}

@Composable
private fun wearRegionName(region: HolidayRegion): String = when (region) {
    HolidayRegion.CHINA -> stringResource(R.string.wear_region_china)
    HolidayRegion.HONG_KONG -> stringResource(R.string.wear_region_hk)
    HolidayRegion.MACAU -> stringResource(R.string.wear_region_mo)
    HolidayRegion.TAIWAN -> stringResource(R.string.wear_region_tw)
}
