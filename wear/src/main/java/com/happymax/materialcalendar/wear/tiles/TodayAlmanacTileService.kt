package com.happymax.materialcalendar.wear.tiles

import android.content.Context
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.weight
import androidx.wear.protolayout.DimensionBuilders.wrap
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.ResourceBuilders.Resources
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.protolayout.material3.Typography
import androidx.wear.protolayout.material3.buttonGroup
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
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.holiday.HolidayRepository
import com.happymax.materialcalendar.data.model.ChineseAlmanacInfo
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
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Wear OS Tile 1: Today Lunar Calendar & Chinese Almanac (今日黄历资讯方块).
 * Displays Gregorian date, Lunar date, GanZhi & Zodiac, holiday/solar term status,
 * side-by-side Yi (宜) / Ji (忌) glance cards, and a curved EdgeButton to open the calendar.
 */
class TodayAlmanacTileService : TileService() {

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
                runCatching { holidayRepo.ensureYearLoaded(prefs.holidayRegion, today.year) }
                val holidayDay = holidayRepo.getHolidayDay(prefs.holidayRegion, today)
                val almanac = LunarAlmanacEngine.getAlmanacInfo(date = today, holidayDay = holidayDay)

                val layout = renderTodayAlmanacTile(
                    context = applicationContext,
                    deviceParameters = requestParams.deviceConfiguration,
                    prefs = prefs,
                    almanac = almanac,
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
        "TodayAlmanacTileRequest"
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest,
    ): ListenableFuture<Resources> = CallbackToFutureAdapter.getFuture { completer ->
        completer.set(
            Resources.Builder()
                .setVersion(RESOURCES_VERSION)
                .build()
        )
        "TodayAlmanacTileResources"
    }

    companion object {
        private const val RESOURCES_VERSION = "1"
    }
}

internal fun renderTodayAlmanacTile(
    context: Context,
    deviceParameters: DeviceParameters,
    prefs: UserPreferences,
    almanac: ChineseAlmanacInfo,
): LayoutElement {
    val palette = WearTileThemeSupport.paletteFor(prefs.designThemeStyle, prefs.accentPreset)
    val today = almanac.date
    val locale = Locale.getDefault()
    val isEnglish = locale.language.equals("en", ignoreCase = true)

    val titleText = if (isEnglish) {
        today.format(DateTimeFormatter.ofPattern("MMM d · EEE", locale))
    } else {
        "${today.monthValue}月${today.dayOfMonth}日 周${WearTileThemeSupport.weekdayLabel(context, today.dayOfWeek)}"
    }

    val subBadge = buildString {
        almanac.holidayDay?.let { h ->
            val kind = context.getString(if (h.isOffDay) R.string.wear_day_off else R.string.wear_makeup_work)
            append("${h.name}·$kind")
        } ?: almanac.lunarFestival?.let { f ->
            append(f)
        } ?: almanac.solarFestival?.let { f ->
            append(f)
        } ?: append("${context.getString(R.string.wear_solar_term)} ${almanac.solarTerm}")
        append(" · ${almanac.sixtyCycleYear} ${almanac.zodiac}")
    }

    val yiSummary = almanac.recommends.take(2).joinToString(" ").ifBlank { context.getString(R.string.wear_none) }
    val jiSummary = almanac.avoids.take(2).joinToString(" ").ifBlank { context.getString(R.string.wear_none) }

    val openCalendarClick = WearTileThemeSupport.launchWatchActivityClickable(
        context = context,
        clickableId = "open_calendar",
        targetPage = WearMainActivity.PAGE_CALENDAR,
    )
    val openAlmanacClick = WearTileThemeSupport.launchWatchActivityClickable(
        context = context,
        clickableId = "open_almanac",
        targetPage = WearMainActivity.PAGE_ALMANAC,
    )

    return materialScope(
        context = context,
        deviceConfiguration = deviceParameters,
        allowDynamicTheme = palette.allowDynamicTheme,
        defaultColorScheme = palette.colorScheme,
    ) {
        primaryLayout(
            titleSlot = {
                text(
                    text = titleText.layoutString,
                    typography = Typography.TITLE_SMALL,
                    color = colorScheme.primary,
                    maxLines = 1,
                )
            },
            mainSlot = {
                LayoutElementBuilders.Column.Builder()
                    .setWidth(expand())
                    .setHeight(expand())
                    .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                    .addContent(
                        card(
                            onClick = openAlmanacClick,
                            modifier = LayoutModifier
                                .background(palette.heroCardBg)
                                .contentDescription(almanac.lunarFullLabel),
                            width = expand(),
                            height = weight(1.25f),
                            contentPadding = padding(horizontal = 10f, vertical = 6f),
                        ) {
                            LayoutElementBuilders.Column.Builder()
                                .setWidth(expand())
                                .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                                .addContent(
                                    text(
                                        text = almanac.lunarFullLabel.layoutString,
                                        typography = Typography.TITLE_LARGE,
                                        color = palette.lunarAccent,
                                        maxLines = 1,
                                    )
                                )
                                .addContent(
                                    LayoutElementBuilders.Spacer.Builder()
                                        .setHeight(dp(2f))
                                        .build()
                                )
                                .addContent(
                                    text(
                                        text = subBadge.layoutString,
                                        typography = Typography.BODY_EXTRA_SMALL,
                                        color = when {
                                            almanac.holidayDay?.isOffDay == true -> palette.holidayAccent
                                            almanac.holidayDay != null -> palette.workdayAccent
                                            else -> colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                    )
                                )
                                .build()
                        }
                    )
                    .addContent(
                        LayoutElementBuilders.Spacer.Builder()
                            .setHeight(dp(4f))
                            .build()
                    )
                    .addContent(
                        buttonGroup(
                            height = weight(1f),
                        ) {
                            buttonGroupItem {
                                card(
                                    onClick = openAlmanacClick,
                                    modifier = LayoutModifier
                                        .background(palette.yiCardBg)
                                        .contentDescription(yiSummary),
                                    width = expand(),
                                    height = expand(),
                                    contentPadding = padding(horizontal = 6f, vertical = 4f),
                                ) {
                                    LayoutElementBuilders.Column.Builder()
                                        .setWidth(expand())
                                        .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                                        .addContent(
                                            text(
                                                text = context.getString(R.string.wear_yi_short).layoutString,
                                                typography = Typography.LABEL_SMALL,
                                                color = palette.holidayAccent,
                                                maxLines = 1,
                                            )
                                        )
                                        .addContent(
                                            text(
                                                text = yiSummary.layoutString,
                                                typography = Typography.BODY_EXTRA_SMALL,
                                                color = colorScheme.onSurface,
                                                maxLines = 1,
                                            )
                                        )
                                        .build()
                                }
                            }
                            buttonGroupItem {
                                card(
                                    onClick = openAlmanacClick,
                                    modifier = LayoutModifier
                                        .background(palette.jiCardBg)
                                        .contentDescription(jiSummary),
                                    width = expand(),
                                    height = expand(),
                                    contentPadding = padding(horizontal = 6f, vertical = 4f),
                                ) {
                                    LayoutElementBuilders.Column.Builder()
                                        .setWidth(expand())
                                        .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                                        .addContent(
                                            text(
                                                text = context.getString(R.string.wear_ji_short).layoutString,
                                                typography = Typography.LABEL_SMALL,
                                                color = palette.workdayAccent,
                                                maxLines = 1,
                                            )
                                        )
                                        .addContent(
                                            text(
                                                text = jiSummary.layoutString,
                                                typography = Typography.BODY_EXTRA_SMALL,
                                                color = colorScheme.onSurface,
                                                maxLines = 1,
                                            )
                                        )
                                        .build()
                                }
                            }
                        }
                    )
                    .build()
            },
            bottomSlot = {
                textEdgeButton(
                    onClick = openCalendarClick,
                    modifier = LayoutModifier.contentDescription(context.getString(R.string.wear_tile_open_calendar)),
                ) {
                    text(
                        text = context.getString(R.string.wear_tile_open_calendar).layoutString,
                        maxLines = 1,
                    )
                }
            },
        )
    }
}
