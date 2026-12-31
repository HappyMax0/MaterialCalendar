package com.happymax.materialcalendar.ui.screens.holidays

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.SolarTermItem
import com.happymax.materialcalendar.ui.MaterialCalendarViewModel
import com.happymax.materialcalendar.ui.adaptive.FoldableTwoPaneLayout
import com.happymax.materialcalendar.ui.components.ActionIconPill
import com.happymax.materialcalendar.ui.components.AdaptivePageHeader
import com.happymax.materialcalendar.ui.components.AdaptiveSectionTitle
import com.happymax.materialcalendar.ui.components.AdaptiveSegmentedControl
import com.happymax.materialcalendar.ui.components.AdaptiveSurfaceCard
import com.happymax.materialcalendar.ui.components.RocYearBadge
import com.happymax.materialcalendar.ui.components.SmallStatusPill
import com.happymax.materialcalendar.ui.theme.LocalDesignTokens
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun HolidaysScreen(
    viewModel: MaterialCalendarViewModel,
    contentPadding: PaddingValues,
) {
    val prefs by viewModel.preferences.collectAsState()
    val year by viewModel.holidayPageYear.collectAsState()
    val holidayStore by viewModel.holidayStore.collectAsState()
    val loadingYears by viewModel.loadingHolidayYears.collectAsState()
    val tokens = LocalDesignTokens.current

    var compactTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Holidays, 1 = Solar Terms
    val holidaysListState = rememberLazyListState()
    val solarTermsListState = rememberLazyListState()

    val holidayGroups = remember(year, prefs.holidayRegion, holidayStore) {
        viewModel.getHolidayGroups(year)
    }
    val solarTerms = remember(year) {
        viewModel.getSolarTerms(year)
    }
    val isLoading = loadingYears.contains("${prefs.holidayRegion.code}:$year")

    val rocTemplate = stringResource(R.string.roc_year)
    val beforeRocTemplate = stringResource(R.string.before_roc_year)
    val rocText = if (prefs.holidayRegion.showRocYear) {
        LunarAlmanacEngine.formatRocYear(year, rocTemplate, beforeRocTemplate)
    } else null

    val isCollapsed = holidaysListState.firstVisibleItemIndex > 0 ||
        holidaysListState.firstVisibleItemScrollOffset > 50 ||
        solarTermsListState.firstVisibleItemIndex > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.pageBackground)
    ) {
        AdaptivePageHeader(
            title = stringResource(R.string.nav_holidays),
            subtitle = "${regionDisplayName(prefs.holidayRegion)} · ${year}年",
            isCollapsed = isCollapsed,
            actions = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (rocText != null) {
                        RocYearBadge(rocYearText = rocText)
                    }
                    ActionIconPill(
                        onClick = { viewModel.setHolidayPageYear(year - 1) },
                        contentDescription = stringResource(R.string.action_prev),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(if (tokens.isOneUi) 18.dp else 12.dp),
                        color = tokens.cardContainer,
                    ) {
                        Text(
                            text = "${year}年",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                    ActionIconPill(
                        onClick = { viewModel.setHolidayPageYear(year + 1) },
                        contentDescription = stringResource(R.string.action_next),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            },
        )

        // Region Selector Row (4 Regions matching FluentCalendar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = tokens.screenHorizontalPadding + 2.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HolidayRegion.entries.forEach { reg ->
                val selected = reg == prefs.holidayRegion
                val chipShape = RoundedCornerShape(if (tokens.isOneUi) 20.dp else 12.dp)
                Surface(
                    modifier = Modifier
                        .clip(chipShape)
                        .clickable { viewModel.setHolidayRegion(reg) },
                    shape = chipShape,
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else tokens.cardContainer,
                ) {
                    Text(
                        text = regionDisplayName(reg),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        val holidaysPane: @Composable (Modifier, Boolean) -> Unit = { mod, showTitle ->
            LazyColumn(
                state = holidaysListState,
                modifier = mod,
                contentPadding = PaddingValues(
                    top = 6.dp,
                    bottom = contentPadding.calculateBottomPadding() + 14.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
            ) {
                if (showTitle) {
                    item {
                        AdaptiveSectionTitle(text = stringResource(R.string.holidays_tab_holidays))
                    }
                }
                if (isLoading && holidayGroups.isEmpty()) {
                    item {
                        AdaptiveSurfaceCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.holidays_loading),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else if (holidayGroups.isEmpty()) {
                    item {
                        AdaptiveSurfaceCard {
                            Text(
                                text = stringResource(R.string.holidays_empty, year),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 18.dp),
                            )
                        }
                    }
                } else {
                    items(holidayGroups, key = { "${year}_${prefs.holidayRegion.code}_${it.name}" }) { group ->
                        HolidayGroupCard(
                            group = group,
                            showRoc = prefs.holidayRegion.showRocYear,
                            onDateClick = { viewModel.openDateInCalendar(it) },
                        )
                    }
                }
            }
        }

        val solarTermsPane: @Composable (Modifier, Boolean) -> Unit = { mod, showTitle ->
            val today = LocalDate.now()
            val nextTerm = remember(solarTerms, today) {
                solarTerms.firstOrNull { !it.date.isBefore(today) }
            }

            LazyColumn(
                state = solarTermsListState,
                modifier = mod,
                contentPadding = PaddingValues(
                    top = 6.dp,
                    bottom = contentPadding.calculateBottomPadding() + 14.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showTitle) {
                    item {
                        AdaptiveSectionTitle(text = stringResource(R.string.holidays_tab_solar_terms))
                    }
                }
                items(solarTerms, key = { "${it.date}_${it.name}" }) { term ->
                    SolarTermRowCard(
                        item = term,
                        isUpcoming = term == nextTerm,
                        showRoc = prefs.holidayRegion.showRocYear,
                        onClick = { viewModel.openDateInCalendar(term.date) },
                    )
                }
            }
        }

        FoldableTwoPaneLayout(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = tokens.screenHorizontalPadding),
            primaryPane = { mod -> holidaysPane(mod, true) },
            secondaryPane = { mod -> solarTermsPane(mod, true) },
            compactContent = { mod ->
                Column(modifier = mod) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AdaptiveSegmentedControl(
                            options = listOf(
                                0 to stringResource(R.string.holidays_tab_holidays),
                                1 to stringResource(R.string.holidays_tab_solar_terms),
                            ),
                            selected = compactTab,
                            onSelect = { compactTab = it },
                        )
                    }
                    if (compactTab == 0) {
                        holidaysPane(Modifier.weight(1f).fillMaxWidth(), false)
                    } else {
                        solarTermsPane(Modifier.weight(1f).fillMaxWidth(), false)
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HolidayGroupCard(
    group: HolidayGroup,
    showRoc: Boolean,
    onDateClick: (LocalDate) -> Unit,
) {
    val tokens = LocalDesignTokens.current
    val today = LocalDate.now()
    val rocTemplate = stringResource(R.string.roc_year)
    val beforeRocTemplate = stringResource(R.string.before_roc_year)

    val countdownText = group.firstOffDay?.let { target ->
        val diff = ChronoUnit.DAYS.between(today, target)
        when {
            diff == 0L -> stringResource(R.string.holidays_countdown_today)
            diff > 0L -> stringResource(R.string.holidays_countdown_future, diff)
            else -> stringResource(R.string.holidays_countdown_past, -diff)
        }
    }

    AdaptiveSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = group.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (countdownText != null) {
                val isFuture = (group.firstOffDay?.let { !it.isBefore(today) } == true)
                SmallStatusPill(
                    text = countdownText,
                    containerColor = if (isFuture) MaterialTheme.colorScheme.primaryContainer else tokens.cardContainerElevated,
                    contentColor = if (isFuture) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (group.offDays.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.holidays_off_days_label, group.offDays.size),
                style = MaterialTheme.typography.labelMedium,
                color = tokens.holidayGreen,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                group.offDays.forEach { d ->
                    val label = if (showRoc) {
                        "${d.monthValue}/${d.dayOfMonth} (${LunarAlmanacEngine.formatRocYear(d.year, rocTemplate, beforeRocTemplate)})"
                    } else {
                        "${d.year}/${d.monthValue}/${d.dayOfMonth}"
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onDateClick(d) },
                        shape = RoundedCornerShape(10.dp),
                        color = tokens.holidayGreenContainer,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.holidayGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        if (group.workDays.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.holidays_work_days_label, group.workDays.size),
                style = MaterialTheme.typography.labelMedium,
                color = tokens.workdayRed,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                group.workDays.forEach { d ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onDateClick(d) },
                        shape = RoundedCornerShape(10.dp),
                        color = tokens.workdayRedContainer,
                    ) {
                        Text(
                            text = "${d.year}/${d.monthValue}/${d.dayOfMonth}",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.workdayRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SolarTermRowCard(
    item: SolarTermItem,
    isUpcoming: Boolean,
    showRoc: Boolean,
    onClick: () -> Unit,
) {
    val tokens = LocalDesignTokens.current
    val rocTemplate = stringResource(R.string.roc_year)
    val beforeRocTemplate = stringResource(R.string.before_roc_year)

    val (seasonColor, seasonIcon) = when (item.seasonIndex) {
        0 -> Color(0xFF2E9E5B) to Icons.Rounded.Eco
        1 -> Color(0xFFE86A33) to Icons.Rounded.WbSunny
        2 -> Color(0xFFC98A1C) to Icons.Rounded.FilterDrama
        else -> Color(0xFF3A82D8) to Icons.Rounded.AcUnit
    }

    AdaptiveSurfaceCard(
        contentPadding = 14.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(seasonColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = seasonIcon,
                        contentDescription = null,
                        tint = seasonColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (isUpcoming) {
                            SmallStatusPill(
                                text = stringResource(R.string.solar_term_upcoming),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    val dateStr = if (showRoc) {
                        val roc = LunarAlmanacEngine.formatRocYear(item.date.year, rocTemplate, beforeRocTemplate)
                        "${item.date.year}/${item.date.monthValue}/${item.date.dayOfMonth} ($roc)"
                    } else {
                        "${item.date.year}年${item.date.monthValue}月${item.date.dayOfMonth}日"
                    }
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = "${item.date.monthValue}/${item.date.dayOfMonth}",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = seasonColor,
            )
        }
    }
}

@Composable
fun regionDisplayName(region: HolidayRegion): String = when (region) {
    HolidayRegion.CHINA -> stringResource(R.string.region_china)
    HolidayRegion.HONG_KONG -> stringResource(R.string.region_hongkong)
    HolidayRegion.MACAU -> stringResource(R.string.region_macau)
    HolidayRegion.TAIWAN -> stringResource(R.string.region_taiwan)
}
