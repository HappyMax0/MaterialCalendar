package com.happymax.materialcalendar.wear.ui

import androidx.compose.runtime.Composable
import androidx.wear.compose.ui.tooling.preview.WearPreviewLargeRound
import androidx.wear.compose.ui.tooling.preview.WearPreviewSmallRound
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.FirstDayOfWeekOption
import com.happymax.materialcalendar.data.model.MaterialAccentPreset
import com.happymax.materialcalendar.data.model.UserPreferences
import com.happymax.materialcalendar.wear.theme.WearMaterialCalendarTheme
import java.time.LocalDate
import java.time.YearMonth

@WearPreviewLargeRound
@Composable
fun PreviewWearMonthMaterialYou() {
    val date = LocalDate.of(2026, 2, 17)
    val ym = YearMonth.from(date)
    val cells = LunarAlmanacEngine.buildMonthGrid(
        yearMonth = ym,
        today = date,
        firstDayOfWeek = FirstDayOfWeekOption.SUNDAY.dayOfWeek,
        showWeekNumbers = false,
        holidayLookup = { null },
        eventsLookup = { emptyList() },
    )
    val almanac = LunarAlmanacEngine.getAlmanacInfo(date)
    WearMaterialCalendarTheme(DesignThemeStyle.MATERIAL_YOU, MaterialAccentPreset.OCEAN_BLUE) {
        WearMonthCalendarPage(
            displayedMonth = ym,
            selectedDate = date,
            cells = cells,
            almanac = almanac,
            prefs = UserPreferences(designThemeStyle = DesignThemeStyle.MATERIAL_YOU),
            onSelectDay = {},
            onPrevMonth = {},
            onNextMonth = {},
            onJumpToday = {},
            onOpenAlmanac = {},
        )
    }
}

@WearPreviewSmallRound
@Composable
fun PreviewWearMonthOneUiWatch() {
    val date = LocalDate.of(2026, 2, 17)
    val ym = YearMonth.from(date)
    val cells = LunarAlmanacEngine.buildMonthGrid(
        yearMonth = ym,
        today = date,
        firstDayOfWeek = FirstDayOfWeekOption.SUNDAY.dayOfWeek,
        showWeekNumbers = false,
        holidayLookup = { null },
        eventsLookup = { emptyList() },
    )
    val almanac = LunarAlmanacEngine.getAlmanacInfo(date)
    WearMaterialCalendarTheme(DesignThemeStyle.SAMSUNG_ONE_UI, MaterialAccentPreset.OCEAN_BLUE) {
        WearMonthCalendarPage(
            displayedMonth = ym,
            selectedDate = date,
            cells = cells,
            almanac = almanac,
            prefs = UserPreferences(designThemeStyle = DesignThemeStyle.SAMSUNG_ONE_UI),
            onSelectDay = {},
            onPrevMonth = {},
            onNextMonth = {},
            onJumpToday = {},
            onOpenAlmanac = {},
        )
    }
}
