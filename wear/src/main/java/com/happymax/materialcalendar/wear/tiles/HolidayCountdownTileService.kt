package com.happymax.materialcalendar.wear.tiles

import android.content.Context
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.weight
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.ResourceBuilders.Resources
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.protolayout.material3.Typography
import androidx.wear.protolayout.material3.card
import androidx.wear.protolayout.material3.materialScope
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.background
import androidx.wear.protolayout.modifiers.contentDescription
import androidx.wear.protolayout.modifiers.padding
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.ListenableFuture
import com.happymax.materialcalendar.data.holiday.HolidayRepository
import com.happymax.materialcalendar.data.model.SolarTermItem
import com.happymax.materialcalendar.data.model.UserPreferences
import com.happymax.materialcalendar.data.preferences.PreferencesRepository
import com.happymax.materialcalendar.wear.R
import com.happymax.materialcalendar.wear.WearMainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Wear OS Tile 2: Holiday Countdown & Next 24 Solar Term (假期倒计时与节气资讯方块).
 * Automatically looks across the year boundary (e.g. Dec 31 -> Jan 1 New Year's Day)
 * and follows the user's selected region (CN/HK/MO/TW) and watch theme (Material You / One UI Watch).
 */
class HolidayCountdownTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest,
    ): ListenableFuture<Tile> = CallbackToFutureAdapter.getFuture { completer ->
        serviceScope.launch {
            runCatching {
                val prefs = PreferencesRepository(applicationContext).preferencesFlow.first()
                val holidayRepo = HolidayRepository(applicationContext)
                val today = LocalDate.now()
                runCatching {
                    holidayRepo.ensureYearLoaded(prefs.holidayRegion, today.year)
                    holidayRepo.ensureYearLoaded(prefs.holidayRegion, today.year + 1)
                }

                val upcoming = WearTileDataHelper.findNextUpcomingHoliday(
                    today = today,
                    currentYearGroups = holidayRepo.getHolidayGroups(prefs.holidayRegion, today.year),
                    nextYearGroups = holidayRepo.getHolidayGroups(prefs.holidayRegion, today.year + 1),
                )
                val nextTerm = WearTileDataHelper.findNextSolarTerm(today)

                val layout = renderHolidayCountdownTile(
                    context = applicationContext,
                    deviceParameters = requestParams.deviceConfiguration,
                    prefs = prefs,
                    upcomingHoliday = upcoming,
                    nextSolarTerm = nextTerm,
                )

                Tile.Builder()
                    .setResourcesVersion(RESOURCES_VERSION)
                    .setFreshnessIntervalMillis(WearTileDataHelper.millisUntilNextMidnight())
                    .setTileTimeline(
                        Timeline.Builder()
                            .addTimelineEntry(
                                TimelineEntry.Builder()
                                    .setLayout(
                                        LayoutElementBuilders.Layout.Builder()
                                            .setRoot(layout)
                                            .build()
                                    )
                                    .build()
                            )
                            .build()
                    )
                    .build()
            }.onSuccess { completer.set(it) }
                .onFailure { completer.setException(it) }
        }
        "HolidayCountdownTileRequest"
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest,
    ): ListenableFuture<Resources> = CallbackToFutureAdapter.getFuture { completer ->
        completer.set(
            Resources.Builder()
                .setVersion(RESOURCES_VERSION)
                .build()
        )
        "HolidayCountdownTileResources"
    }

    companion object {
        private const val RESOURCES_VERSION = "1"
    }
}

internal fun renderHolidayCountdownTile(
    context: Context,
    deviceParameters: DeviceParameters,
    prefs: UserPreferences,
    upcomingHoliday: UpcomingHolidaySnapshot?,
    nextSolarTerm: SolarTermItem?,
): LayoutElement {
    val palette = WearTileThemeSupport.paletteFor(prefs.designThemeStyle, prefs.accentPreset)
    val regionTitle = WearTileThemeSupport.regionLabel(context, prefs.holidayRegion)
    val openHolidaysClick = WearTileThemeSupport.launchWatchActivityClickable(
        context = context,
        clickableId = "open_holidays",
        targetPage = WearMainActivity.PAGE_HOLIDAYS,
    )

    val countdownText = when {
        upcomingHoliday == null -> "—"
        upcomingHoliday.daysUntil == 0L -> context.getString(R.string.wear_tile_today_badge)
        else -> context.getString(R.string.wear_tile_days_left, upcomingHoliday.daysUntil)
    }

    val holidayTitle = upcomingHoliday?.group?.name
        ?: context.getString(R.string.wear_tile_no_upcoming)

    val holidaySubtitle = upcomingHoliday?.let { snap ->
        val first = snap.group.firstOffDay
        val last = snap.group.offDays.lastOrNull()
        val range = if (first != null && last != null) {
            if (first == last) "${first.monthValue}/${first.dayOfMonth}"
            else "${first.monthValue}/${first.dayOfMonth}–${last.monthValue}/${last.dayOfMonth}"
        } else ""
        val offLabel = context.getString(R.string.wear_holidays_days_off, snap.group.offDays.size)
        if (range.isNotBlank()) "$range · $offLabel" else offLabel
    }.orEmpty()

    val solarTermLine = nextSolarTerm?.let { term ->
        context.getString(R.string.wear_tile_next_term, term.name, "${term.date.monthValue}/${term.date.dayOfMonth}")
    }.orEmpty()

    return materialScope(
        context = context,
        deviceConfiguration = deviceParameters,
        allowDynamicTheme = palette.allowDynamicTheme,
        defaultColorScheme = palette.colorScheme,
    ) {
        primaryLayout(
            titleSlot = {
                text(
                    text = regionTitle.layoutString,
                    typography = Typography.TITLE_SMALL,
                    color = colorScheme.primary,
                    maxLines = 1,
                )
            },
            mainSlot = {
                val mainCol = LayoutElementBuilders.Column.Builder()
                    .setWidth(expand())
                    .setHeight(expand())
                    .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                    .addContent(
                        card(
                            onClick = openHolidaysClick,
                            modifier = LayoutModifier
                                .background(palette.heroCardBg)
                                .contentDescription("$holidayTitle $countdownText"),
                            width = expand(),
                            height = weight(1.55f),
                            contentPadding = padding(horizontal = 10f, vertical = 6f),
                        ) {
                            val heroCol = LayoutElementBuilders.Column.Builder()
                                .setWidth(expand())
                                .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                                .addContent(
                                    text(
                                        text = holidayTitle.layoutString,
                                        typography = Typography.TITLE_MEDIUM,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                )
                                .addContent(
                                    text(
                                        text = countdownText.layoutString,
                                        typography = Typography.DISPLAY_SMALL,
                                        color = palette.holidayAccent,
                                        maxLines = 1,
                                    )
                                )
                            if (holidaySubtitle.isNotBlank()) {
                                heroCol.addContent(
                                    text(
                                        text = holidaySubtitle.layoutString,
                                        typography = Typography.BODY_EXTRA_SMALL,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                )
                            }
                            heroCol.build()
                        }
                    )
                if (solarTermLine.isNotBlank()) {
                    mainCol.addContent(
                        LayoutElementBuilders.Spacer.Builder()
                            .setHeight(dp(4f))
                            .build()
                    )
                    mainCol.addContent(
                        card(
                            onClick = openHolidaysClick,
                            modifier = LayoutModifier
                                .background(palette.secondaryCardBg)
                                .contentDescription(solarTermLine),
                            width = expand(),
                            height = weight(0.7f),
                            contentPadding = padding(horizontal = 10f, vertical = 4f),
                        ) {
                            text(
                                text = solarTermLine.layoutString,
                                typography = Typography.LABEL_SMALL,
                                color = colorScheme.primary,
                                maxLines = 1,
                            )
                        }
                    )
                }
                mainCol.build()
            },
            bottomSlot = {
                textEdgeButton(
                    onClick = openHolidaysClick,
                    modifier = LayoutModifier.contentDescription(context.getString(R.string.wear_tile_open_holidays)),
                ) {
                    text(
                        text = context.getString(R.string.wear_tile_open_holidays).layoutString,
                        maxLines = 1,
                    )
                }
            },
        )
    }
}
