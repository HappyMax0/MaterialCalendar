package com.happymax.materialcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.CalendarEvent
import com.happymax.materialcalendar.data.model.ChineseAlmanacInfo
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.ui.theme.LocalDesignTokens
import java.time.format.DateTimeFormatter

/**
 * Rich Chinese Almanac & Daily Schedule detail panel (ported and enhanced from FluentCalendar's ChineseAlmanac.xaml).
 * Morphs cleanly between Material You tonal cards and Samsung One UI 26dp Focus Blocks.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChineseAlmanacPanel(
    almanac: ChineseAlmanacInfo,
    region: HolidayRegion,
    onOpenFullAlmanac: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    val rocYearTemplate = stringResource(R.string.roc_year)
    val beforeRocTemplate = stringResource(R.string.before_roc_year)
    val rocText = if (region.showRocYear) {
        LunarAlmanacEngine.formatRocYear(almanac.date.year, rocYearTemplate, beforeRocTemplate)
    } else null

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.cardSpacing),
    ) {
        // 1. Primary Lunar & Solar Summary Card
        AdaptiveSurfaceCard(onClick = onOpenFullAlmanac) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = almanac.lunarFullLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (tokens.isOneUi) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        SmallStatusPill(
                            text = stringResource(R.string.almanac_zodiac, almanac.zodiac),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = almanac.sixtyCycleFull,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${almanac.date.year}/${almanac.date.monthValue}/${almanac.date.dayOfMonth} · ${almanac.constellation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (rocText != null) {
                            RocYearBadge(rocYearText = rocText)
                        }
                    }
                }

                if (onOpenFullAlmanac != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.nav_almanac),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            // Festivals & Seasonal Badges (Solar Term, Plum Rain, Dog Day, Nine Day)
            val tags = buildList {
                almanac.lunarFestival?.let { add(it to true) }
                almanac.solarFestival?.let { add(it to true) }
                if (almanac.isExactSolarTermDay) {
                    add("${stringResource(R.string.almanac_solar_term)} · ${almanac.solarTerm}" to true)
                } else {
                    add("${stringResource(R.string.almanac_solar_term)} · ${almanac.solarTerm}" to false)
                }
                almanac.plumRainDay?.let { add(it to false) }
                almanac.dogDay?.let { add(it to false) }
                almanac.nineDay?.let { add(it to false) }
            }

            if (tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tags.forEach { (label, highlight) ->
                        SmallStatusPill(
                            text = label,
                            containerColor = if (highlight) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                tokens.cardContainerElevated
                            },
                            contentColor = if (highlight) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }

        // 2. Legal Holiday / Makeup Workday & Synced Events Card
        val holidayDay = almanac.holidayDay
        if (holidayDay != null || almanac.syncedEvents.isNotEmpty()) {
            AdaptiveSurfaceCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Event,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.events_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (holidayDay != null) {
                    val isOff = holidayDay.isOffDay
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(tokens.innerCardCornerRadius),
                        color = if (isOff) tokens.holidayGreenContainer else tokens.workdayRedContainer,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (isOff) tokens.holidayGreen else tokens.workdayRed),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stringResource(if (isOff) R.string.badge_holiday else R.string.badge_workday),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Text(
                                    text = holidayDay.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isOff) tokens.holidayGreen else tokens.workdayRed,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Text(
                                text = stringResource(if (isOff) R.string.holiday_day_off else R.string.holiday_makeup_work),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isOff) tokens.holidayGreen else tokens.workdayRed,
                            )
                        }
                    }
                }

                if (almanac.syncedEvents.isNotEmpty()) {
                    if (holidayDay != null) Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        almanac.syncedEvents.forEach { ev ->
                            EventRowItem(event = ev)
                        }
                    }
                }
            }
        }

        // 3. Yi (宜) & Ji (忌) Card
        AdaptiveSurfaceCard {
            YiJiRow(
                badgeText = stringResource(R.string.almanac_recommends_short),
                items = almanac.recommends,
                accentColor = tokens.recommendsGreen,
                containerColor = tokens.recommendsGreenContainer,
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.7.dp,
                color = tokens.dividerColor,
            )

            YiJiRow(
                badgeText = stringResource(R.string.almanac_avoids_short),
                items = almanac.avoids,
                accentColor = tokens.avoidsRed,
                containerColor = tokens.avoidsRedContainer,
            )

            if (onOpenFullAlmanac != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenFullAlmanac)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.conversion_jump_almanac),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YiJiRow(
    badgeText: String,
    items: List<String>,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(if (tokens.isOneUi) CircleShape else RoundedCornerShape(10.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = badgeText,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        }

        if (items.isEmpty()) {
            Text(
                text = stringResource(R.string.almanac_none),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
        } else {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(if (tokens.isOneUi) 12.dp else 8.dp),
                        color = tokens.cardContainerElevated,
                    ) {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

private val EventTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun EventRowItem(
    event: CalendarEvent,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    val barColor = event.colorArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
    val timeLabel = if (event.isAllDay) {
        stringResource(R.string.event_all_day)
    } else {
        "${event.start.format(EventTimeFormatter)} – ${event.end.format(EventTimeFormatter)}"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.innerCardCornerRadius),
        color = tokens.cardContainerElevated,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title.ifBlank { stringResource(R.string.event_untitled) },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (event.source.isNotBlank() || event.calendarName.isNotBlank()) {
                        val sourceInfo = listOf(event.source, event.calendarName)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                        Text(
                            text = "· $sourceInfo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (event.location.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
