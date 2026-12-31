package com.happymax.materialcalendar.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.happymax.materialcalendar.data.model.DesignThemeStyle

@Immutable
data class DesignTokens(
    val style: DesignThemeStyle,
    val isDark: Boolean,

    // Geometry & Spacing
    val cardCornerRadius: Dp,
    val innerCardCornerRadius: Dp,
    val pillCornerRadius: Dp,
    val dayCellCornerRadius: Dp,
    val groupedOuterCornerRadius: Dp,
    val groupedInnerCornerRadius: Dp,
    val screenHorizontalPadding: Dp,
    val cardContentPadding: Dp,
    val cardSpacing: Dp,
    val cardElevation: Dp,
    val useFloatingPillNav: Boolean,
    val useOneUiViewingHeader: Boolean,

    // Surface Hierarchy
    val pageBackground: Color,
    val cardContainer: Color,
    val cardContainerElevated: Color,
    val floatingBarContainer: Color,
    val floatingBarBorder: Color,
    val dividerColor: Color,

    // Calendar & Almanac Semantic Colors
    val holidayGreen: Color,
    val holidayGreenContainer: Color,
    val workdayRed: Color,
    val workdayRedContainer: Color,
    val recommendsGreen: Color,
    val recommendsGreenContainer: Color,
    val avoidsRed: Color,
    val avoidsRedContainer: Color,
    val weekendText: Color,
    val weekendContainer: Color,
    val lunarSpecialText: Color,
    val todayContainer: Color,
    val onTodayContainer: Color,
    val selectedDayContainer: Color,
    val selectedDayBorder: Color,
    val eventDotColor: Color,
) {
    val isOneUi: Boolean get() = style == DesignThemeStyle.SAMSUNG_ONE_UI
    val isMaterialYou: Boolean get() = style == DesignThemeStyle.MATERIAL_YOU
}

val LocalDesignTokens = staticCompositionLocalOf<DesignTokens> {
    error("LocalDesignTokens not provided. Wrap your UI in MaterialCalendarTheme.")
}
