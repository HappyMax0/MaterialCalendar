package com.happymax.materialcalendar.wear.tiles

import android.content.Context
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ResourceBuilders.Resources
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import androidx.wear.tooling.preview.devices.WearDevices
import androidx.wear.tiles.tooling.preview.Preview
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.MaterialAccentPreset
import com.happymax.materialcalendar.data.model.UserPreferences
import java.time.LocalDate

@Preview(device = WearDevices.LARGE_ROUND, name = "Almanac Tile · Material You")
fun previewTodayAlmanacTileMaterialYou(context: Context): TilePreviewData {
    val date = LocalDate.of(2026, 2, 17)
    val almanac = LunarAlmanacEngine.getAlmanacInfo(date)
    return TilePreviewData(
        onTileResourceRequest = { Resources.Builder().setVersion("1").build() },
        onTileRequest = { req ->
            val root = renderTodayAlmanacTile(
                context = context,
                deviceParameters = req.deviceConfiguration,
                prefs = UserPreferences(
                    designThemeStyle = DesignThemeStyle.MATERIAL_YOU,
                    accentPreset = MaterialAccentPreset.OCEAN_BLUE,
                ),
                almanac = almanac,
            )
            TilePreviewHelper.singleTimelineEntryTileBuilder(root).build()
        },
    )
}

@Preview(device = WearDevices.LARGE_ROUND, name = "Almanac Tile · One UI Watch")
fun previewTodayAlmanacTileOneUi(context: Context): TilePreviewData {
    val date = LocalDate.of(2026, 2, 17)
    val almanac = LunarAlmanacEngine.getAlmanacInfo(date)
    return TilePreviewData(
        onTileResourceRequest = { Resources.Builder().setVersion("1").build() },
        onTileRequest = { req ->
            val root = renderTodayAlmanacTile(
                context = context,
                deviceParameters = req.deviceConfiguration,
                prefs = UserPreferences(designThemeStyle = DesignThemeStyle.SAMSUNG_ONE_UI),
                almanac = almanac,
            )
            TilePreviewHelper.singleTimelineEntryTileBuilder(root).build()
        },
    )
}

@Preview(device = WearDevices.LARGE_ROUND, name = "Holiday Tile · One UI Watch")
fun previewHolidayCountdownTileOneUi(context: Context): TilePreviewData {
    val sampleGroup = HolidayGroup(
        name = "春节",
        offDays = (15..23).map { LocalDate.of(2026, 2, it) },
        workDays = listOf(LocalDate.of(2026, 2, 14), LocalDate.of(2026, 2, 28)),
        firstOffDay = LocalDate.of(2026, 2, 15),
    )
    val nextTerm = WearTileDataHelper.findNextSolarTerm(LocalDate.of(2026, 2, 1))
    return TilePreviewData(
        onTileResourceRequest = { Resources.Builder().setVersion("1").build() },
        onTileRequest = { req ->
            val root = renderHolidayCountdownTile(
                context = context,
                deviceParameters = req.deviceConfiguration,
                prefs = UserPreferences(
                    designThemeStyle = DesignThemeStyle.SAMSUNG_ONE_UI,
                    holidayRegion = HolidayRegion.CHINA,
                ),
                upcomingHoliday = UpcomingHolidaySnapshot(sampleGroup, 14L),
                nextSolarTerm = nextTerm,
            )
            TilePreviewHelper.singleTimelineEntryTileBuilder(root).build()
        },
    )
}
