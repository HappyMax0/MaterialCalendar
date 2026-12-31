package com.happymax.materialcalendar.ui.screens.almanac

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.ChineseAlmanacInfo
import com.happymax.materialcalendar.ui.MaterialCalendarViewModel
import com.happymax.materialcalendar.ui.adaptive.FoldableTwoPaneLayout
import com.happymax.materialcalendar.ui.components.ActionIconPill
import com.happymax.materialcalendar.ui.components.AdaptiveDatePickerModal
import com.happymax.materialcalendar.ui.components.AdaptiveGroupedSection
import com.happymax.materialcalendar.ui.components.AdaptivePageHeader
import com.happymax.materialcalendar.ui.components.AdaptiveSurfaceCard
import com.happymax.materialcalendar.ui.components.RocYearBadge
import com.happymax.materialcalendar.ui.components.SmallStatusPill
import com.happymax.materialcalendar.ui.components.YiJiRow
import com.happymax.materialcalendar.ui.screens.calendar.weekdayShortLabel
import com.happymax.materialcalendar.ui.theme.LocalDesignTokens
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OldAlmanacScreen(
    viewModel: MaterialCalendarViewModel,
    contentPadding: PaddingValues,
) {
    val prefs by viewModel.preferences.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val holidayStore by viewModel.holidayStore.collectAsState()
    val tokens = LocalDesignTokens.current
    var showDatePicker by remember { mutableStateOf(false) }

    val almanac = remember(selectedDate, prefs.holidayRegion, holidayStore) {
        viewModel.getAlmanacInfo(selectedDate)
    }

    val rocTemplate = stringResource(R.string.roc_year)
    val beforeRocTemplate = stringResource(R.string.before_roc_year)
    val rocText = if (prefs.holidayRegion.showRocYear) {
        LunarAlmanacEngine.formatRocYear(selectedDate.year, rocTemplate, beforeRocTemplate)
    } else null

    if (showDatePicker) {
        AdaptiveDatePickerModal(
            initialDate = selectedDate,
            onDateSelected = { viewModel.selectDate(it) },
            onDismiss = { showDatePicker = false },
        )
    }

    val primaryScroll = rememberScrollState()
    val secondaryScroll = rememberScrollState()
    val compactScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.pageBackground)
    ) {
        AdaptivePageHeader(
            title = stringResource(R.string.nav_almanac),
            subtitle = "${almanac.lunarFullLabel} · ${almanac.sixtyCycleFull}",
            isCollapsed = compactScroll.value > 60 || primaryScroll.value > 60,
            actions = {
                ActionIconPill(
                    onClick = { showDatePicker = true },
                    contentDescription = stringResource(R.string.action_pick_date),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = stringResource(R.string.action_pick_date),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                ActionIconPill(
                    onClick = { viewModel.jumpToToday() },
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
                    onClick = { viewModel.stepAlmanacDay(-1) },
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
                    onClick = { viewModel.stepAlmanacDay(1) },
                    contentDescription = stringResource(R.string.action_next),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.action_next),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            },
        )

        val heroAndYiJi: @Composable () -> Unit = {
            AlmanacHeroCard(
                almanac = almanac,
                rocText = rocText,
                onPickDate = { showDatePicker = true },
            )
            AdaptiveSurfaceCard {
                YiJiRow(
                    badgeText = stringResource(R.string.almanac_recommends_short),
                    items = almanac.recommends,
                    accentColor = tokens.recommendsGreen,
                    containerColor = tokens.recommendsGreenContainer,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    thickness = 0.7.dp,
                    color = tokens.dividerColor,
                )
                YiJiRow(
                    badgeText = stringResource(R.string.almanac_avoids_short),
                    items = almanac.avoids,
                    accentColor = tokens.avoidsRed,
                    containerColor = tokens.avoidsRedContainer,
                )
            }
        }

        val deitiesAndDetails: @Composable () -> Unit = {
            AdaptiveGroupedSection(
                items = listOf(
                    {
                        AlmanacDetailRow(
                            label = stringResource(R.string.almanac_good_gods),
                            value = almanac.goodGods.joinToString("、").ifBlank { stringResource(R.string.almanac_none) },
                            labelColor = tokens.recommendsGreen,
                        )
                    },
                    {
                        AlmanacDetailRow(
                            label = stringResource(R.string.almanac_bad_gods),
                            value = almanac.badGods.joinToString("、").ifBlank { stringResource(R.string.almanac_none) },
                            labelColor = tokens.avoidsRed,
                        )
                    },
                    {
                        AlmanacDetailRow(
                            label = stringResource(R.string.almanac_fetus_god),
                            value = almanac.fetusDay,
                            labelColor = MaterialTheme.colorScheme.primary,
                        )
                    },
                    {
                        AlmanacDetailRow(
                            label = stringResource(R.string.almanac_pengzu),
                            value = almanac.pengZu,
                            labelColor = MaterialTheme.colorScheme.tertiary,
                        )
                    },
                    {
                        AlmanacDetailRow(
                            label = stringResource(R.string.almanac_five_elements),
                            value = almanac.fiveElements,
                            labelColor = MaterialTheme.colorScheme.primary,
                        )
                    },
                    {
                        AlmanacDetailRow(
                            label = stringResource(R.string.almanac_nine_star),
                            value = almanac.nineStar,
                            labelColor = MaterialTheme.colorScheme.primary,
                        )
                    },
                    {
                        AlmanacDetailRow(
                            label = stringResource(R.string.almanac_duty),
                            value = "${almanac.duty}执位",
                            labelColor = MaterialTheme.colorScheme.primary,
                        )
                    },
                    {
                        AlmanacDetailRow(
                            label = stringResource(R.string.almanac_twenty_eight_star),
                            value = almanac.twentyEightStar,
                            labelColor = MaterialTheme.colorScheme.primary,
                        )
                    },
                )
            )
        }

        FoldableTwoPaneLayout(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = tokens.screenHorizontalPadding),
            primaryPane = { mod ->
                Column(
                    modifier = mod
                        .verticalScroll(primaryScroll)
                        .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                    verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
                ) {
                    heroAndYiJi()
                }
            },
            secondaryPane = { mod ->
                Column(
                    modifier = mod
                        .verticalScroll(secondaryScroll)
                        .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                    verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
                ) {
                    deitiesAndDetails()
                }
            },
            compactContent = { mod ->
                Column(
                    modifier = mod
                        .verticalScroll(compactScroll)
                        .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
                    verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
                ) {
                    heroAndYiJi()
                    deitiesAndDetails()
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlmanacHeroCard(
    almanac: ChineseAlmanacInfo,
    rocText: String?,
    onPickDate: () -> Unit,
) {
    val tokens = LocalDesignTokens.current
    val d = almanac.date

    AdaptiveSurfaceCard(onClick = onPickDate) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${d.year}年${d.monthValue}月${d.dayOfMonth}日 · 周${weekdayShortLabel(d.dayOfWeek)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (rocText != null) {
                    RocYearBadge(rocYearText = rocText)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = almanac.lunarFullLabel,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = if (tokens.isOneUi) tokens.avoidsRed else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Three GanZhi Pillars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GanZhiPillarChip(
                    label = "年柱",
                    value = "${almanac.sixtyCycleYear} (${almanac.zodiac})",
                    modifier = Modifier.weight(1f),
                )
                GanZhiPillarChip(
                    label = "月柱",
                    value = almanac.sixtyCycleMonth,
                    modifier = Modifier.weight(1f),
                )
                GanZhiPillarChip(
                    label = "日柱",
                    value = almanac.sixtyCycleDay,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SmallStatusPill(
                    text = almanac.constellation,
                    containerColor = tokens.cardContainerElevated,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SmallStatusPill(
                    text = "${stringResource(R.string.almanac_solar_term)} · ${almanac.solarTerm}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                almanac.lunarFestival?.let {
                    SmallStatusPill(
                        text = it,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                almanac.solarFestival?.let {
                    SmallStatusPill(
                        text = it,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                almanac.plumRainDay?.let {
                    SmallStatusPill(it, tokens.cardContainerElevated, MaterialTheme.colorScheme.onSurfaceVariant)
                }
                almanac.dogDay?.let {
                    SmallStatusPill(it, tokens.cardContainerElevated, MaterialTheme.colorScheme.onSurfaceVariant)
                }
                almanac.nineDay?.let {
                    SmallStatusPill(it, tokens.cardContainerElevated, MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun GanZhiPillarChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.innerCardCornerRadius),
        color = tokens.cardContainerElevated,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AlmanacDetailRow(
    label: String,
    value: String,
    labelColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = labelColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 1.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
        )
    }
}
