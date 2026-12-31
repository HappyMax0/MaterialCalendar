package com.happymax.materialcalendar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.data.model.DesignThemeStyle

/**
 * Samsung One UI 7 / 8 / 8.5 design specification:
 * - Light mode: soft cool gray canvas (#F2F2F7) + crisp pure white (#FFFFFF) 26.dp Focus Blocks
 * - Dark mode: AMOLED pure black (#000000) canvas + elevated dark charcoal (#17171A) Focus Blocks
 * - Signature Samsung One UI Blue (#0381FE / #3E91FF) & Samsung Calendar Coral-Red (#E53935 / #FF5A5F)
 * - Floating frosted pill navigation bar + extended Viewing Area collapsing header
 */
object OneUiThemeSpec {

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFF0381FE),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE3F0FF),
        onPrimaryContainer = Color(0xFF00326B),
        secondary = Color(0xFF387AFF),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEAF2FF),
        onSecondaryContainer = Color(0xFF002E6E),
        tertiary = Color(0xFFE53935),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFEBEE),
        onTertiaryContainer = Color(0xFF7A0D10),
        background = Color(0xFFF2F2F7),
        onBackground = Color(0xFF010102),
        surface = Color(0xFFF2F2F7),
        onSurface = Color(0xFF010102),
        surfaceVariant = Color(0xFFE9E9EE),
        onSurfaceVariant = Color(0xFF63636A),
        outline = Color(0xFFB5B5BD),
        outlineVariant = Color(0xFFE2E2E8),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFF4F4F8),
        surfaceContainerHighest = Color(0xFFE8E8EE),
    )

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = Color(0xFF3E91FF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF102A4C),
        onPrimaryContainer = Color(0xFFD2E5FF),
        secondary = Color(0xFF5FA3FF),
        onSecondary = Color(0xFF001C3F),
        secondaryContainer = Color(0xFF152942),
        onSecondaryContainer = Color(0xFFD6E6FF),
        tertiary = Color(0xFFFF5E62),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFF441618),
        onTertiaryContainer = Color(0xFFFFD6D7),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFAFAFC),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFFAFAFC),
        surfaceVariant = Color(0xFF252529),
        onSurfaceVariant = Color(0xFF9C9CA4),
        outline = Color(0xFF54545C),
        outlineVariant = Color(0xFF2B2B30),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF17171A),
        surfaceContainer = Color(0xFF1C1C20),
        surfaceContainerHigh = Color(0xFF25252A),
        surfaceContainerHighest = Color(0xFF303036),
    )

    fun colorScheme(darkTheme: Boolean): ColorScheme =
        if (darkTheme) DarkColorScheme else LightColorScheme

    fun designTokens(isDark: Boolean): DesignTokens {
        return DesignTokens(
            style = DesignThemeStyle.SAMSUNG_ONE_UI,
            isDark = isDark,
            cardCornerRadius = 26.dp,
            innerCardCornerRadius = 18.dp,
            pillCornerRadius = 32.dp,
            dayCellCornerRadius = 18.dp,
            groupedOuterCornerRadius = 26.dp,
            groupedInnerCornerRadius = 0.dp,
            screenHorizontalPadding = 12.dp,
            cardContentPadding = 18.dp,
            cardSpacing = 14.dp,
            cardElevation = if (isDark) 0.dp else 1.dp,
            useFloatingPillNav = true,
            useOneUiViewingHeader = true,
            pageBackground = if (isDark) Color(0xFF000000) else Color(0xFFF2F2F7),
            cardContainer = if (isDark) Color(0xFF17171A) else Color(0xFFFFFFFF),
            cardContainerElevated = if (isDark) Color(0xFF232328) else Color(0xFFF6F6FA),
            floatingBarContainer = if (isDark) Color(0xEB1D1D22) else Color(0xF5FFFFFF),
            floatingBarBorder = if (isDark) Color(0x28FFFFFF) else Color(0x14000000),
            dividerColor = if (isDark) Color(0x1FFFFFFF) else Color(0x12000000),
            holidayGreen = if (isDark) Color(0xFF34D37B) else Color(0xFF00A859),
            holidayGreenContainer = if (isDark) Color(0xFF0D2E1C) else Color(0xFFE3F8EC),
            workdayRed = if (isDark) Color(0xFFFF666B) else Color(0xFFE53935),
            workdayRedContainer = if (isDark) Color(0xFF3A1416) else Color(0xFFFFEBEC),
            recommendsGreen = if (isDark) Color(0xFF34D37B) else Color(0xFF00A859),
            recommendsGreenContainer = if (isDark) Color(0xFF0D2E1C) else Color(0xFFE3F8EC),
            avoidsRed = if (isDark) Color(0xFFFF666B) else Color(0xFFE53935),
            avoidsRedContainer = if (isDark) Color(0xFF3A1416) else Color(0xFFFFEBEC),
            weekendText = if (isDark) Color(0xFFFF6B70) else Color(0xFFE53935),
            weekendContainer = if (isDark) Color(0x26FF5E62) else Color(0x14E53935),
            lunarSpecialText = if (isDark) Color(0xFF5FA3FF) else Color(0xFF0381FE),
            todayContainer = if (isDark) Color(0xFF3E91FF) else Color(0xFF0381FE),
            onTodayContainer = Color(0xFFFFFFFF),
            selectedDayContainer = if (isDark) Color(0xFF172D4B) else Color(0xFFE6F1FF),
            selectedDayBorder = if (isDark) Color(0xFF3E91FF) else Color(0xFF0381FE),
            eventDotColor = if (isDark) Color(0xFF3E91FF) else Color(0xFF0381FE),
        )
    }

    val typography = Typography(
        // One UI Extended Viewing Area large light/regular display title
        displaySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Light,
            fontSize = 34.sp,
            lineHeight = 42.sp,
            letterSpacing = (-0.5).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.3).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 21.sp,
            lineHeight = 28.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            lineHeight = 25.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 19.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 23.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 18.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        ),
    )
}
