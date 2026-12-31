package com.happymax.materialcalendar.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.MaterialAccentPreset

object MaterialYouThemeSpec {

    fun colorScheme(
        context: Context,
        darkTheme: Boolean,
        useDynamicColor: Boolean,
        preset: MaterialAccentPreset,
    ): ColorScheme {
        if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        return when (preset) {
            MaterialAccentPreset.OCEAN_BLUE -> if (darkTheme) OceanBlueDark else OceanBlueLight
            MaterialAccentPreset.SAGE_TEAL -> if (darkTheme) SageTealDark else SageTealLight
            MaterialAccentPreset.TERRACOTTA -> if (darkTheme) TerracottaDark else TerracottaLight
            MaterialAccentPreset.IRIS_VIOLET -> if (darkTheme) IrisVioletDark else IrisVioletLight
        }
    }

    fun designTokens(colorScheme: ColorScheme, isDark: Boolean): DesignTokens {
        return DesignTokens(
            style = DesignThemeStyle.MATERIAL_YOU,
            isDark = isDark,
            cardCornerRadius = 20.dp,
            innerCardCornerRadius = 14.dp,
            pillCornerRadius = 28.dp,
            dayCellCornerRadius = 14.dp,
            groupedOuterCornerRadius = 22.dp,
            groupedInnerCornerRadius = 6.dp,
            screenHorizontalPadding = 16.dp,
            cardContentPadding = 16.dp,
            cardSpacing = 12.dp,
            cardElevation = 0.dp,
            useFloatingPillNav = false,
            useOneUiViewingHeader = false,
            pageBackground = colorScheme.surface,
            cardContainer = colorScheme.surfaceContainerLow,
            cardContainerElevated = colorScheme.surfaceContainerHigh,
            floatingBarContainer = colorScheme.surfaceContainer,
            floatingBarBorder = colorScheme.outlineVariant.copy(alpha = 0.4f),
            dividerColor = colorScheme.outlineVariant.copy(alpha = 0.5f),
            holidayGreen = if (isDark) Color(0xFF7BDC95) else Color(0xFF146C2E),
            holidayGreenContainer = if (isDark) Color(0xFF123820) else Color(0xFFD7F5DE),
            workdayRed = if (isDark) Color(0xFFFFB4AB) else Color(0xFFBA1A1A),
            workdayRedContainer = if (isDark) Color(0xFF4D1816) else Color(0xFFFFDAD6),
            recommendsGreen = if (isDark) Color(0xFF80DCA1) else Color(0xFF136F36),
            recommendsGreenContainer = if (isDark) Color(0xFF133622) else Color(0xFFDDF5E4),
            avoidsRed = if (isDark) Color(0xFFFFB4AB) else Color(0xFFB3261E),
            avoidsRedContainer = if (isDark) Color(0xFF4C1817) else Color(0xFFFCE2E0),
            weekendText = if (isDark) Color(0xFFFF7A80) else Color(0xFFD32F2F),
            weekendContainer = if (isDark) Color(0x28FF6B70) else Color(0x16D32F2F),
            lunarSpecialText = colorScheme.primary,
            todayContainer = colorScheme.primary,
            onTodayContainer = colorScheme.onPrimary,
            selectedDayContainer = colorScheme.secondaryContainer,
            selectedDayBorder = colorScheme.primary,
            eventDotColor = colorScheme.primary,
        )
    }

    val typography = Typography(
        displaySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.25).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            lineHeight = 34.sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.1.sp,
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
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
            lineHeight = 20.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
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

    private val OceanBlueLight = lightColorScheme(
        primary = Color(0xFF1A5CC8),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD9E2FF),
        onPrimaryContainer = Color(0xFF001944),
        secondary = Color(0xFF565E71),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDAE2F9),
        onSecondaryContainer = Color(0xFF131C2B),
        tertiary = Color(0xFFB33B53),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFD9DE),
        onTertiaryContainer = Color(0xFF3F0014),
        background = Color(0xFFF9F9FF),
        onBackground = Color(0xFF191C20),
        surface = Color(0xFFF9F9FF),
        onSurface = Color(0xFF191C20),
        surfaceVariant = Color(0xFFE1E2EC),
        onSurfaceVariant = Color(0xFF44474F),
        outline = Color(0xFF74777F),
        outlineVariant = Color(0xFFC4C6D0),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF3F3FA),
        surfaceContainer = Color(0xFFEDEDF4),
        surfaceContainerHigh = Color(0xFFE7E8EE),
        surfaceContainerHighest = Color(0xFFE1E2E9),
    )

    private val OceanBlueDark = darkColorScheme(
        primary = Color(0xFFAFC6FF),
        onPrimary = Color(0xFF002D6F),
        primaryContainer = Color(0xFF00429C),
        onPrimaryContainer = Color(0xFFD9E2FF),
        secondary = Color(0xFFBEC6DC),
        onSecondary = Color(0xFF283041),
        secondaryContainer = Color(0xFF3E4759),
        onSecondaryContainer = Color(0xFFDAE2F9),
        tertiary = Color(0xFFFFB2BE),
        onTertiary = Color(0xFF660825),
        tertiaryContainer = Color(0xFF8E223C),
        onTertiaryContainer = Color(0xFFFFD9DE),
        background = Color(0xFF111318),
        onBackground = Color(0xFFE2E2E9),
        surface = Color(0xFF111318),
        onSurface = Color(0xFFE2E2E9),
        surfaceVariant = Color(0xFF44474F),
        onSurfaceVariant = Color(0xFFC4C6D0),
        outline = Color(0xFF8E9099),
        outlineVariant = Color(0xFF44474F),
        surfaceContainerLowest = Color(0xFF0C0E13),
        surfaceContainerLow = Color(0xFF191C20),
        surfaceContainer = Color(0xFF1D2024),
        surfaceContainerHigh = Color(0xFF282A2F),
        surfaceContainerHighest = Color(0xFF33353A),
    )

    private val SageTealLight = lightColorScheme(
        primary = Color(0xFF0D6B5E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFA3F2E2),
        onPrimaryContainer = Color(0xFF00201B),
        secondary = Color(0xFF4A635E),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCCE8E1),
        onSecondaryContainer = Color(0xFF06201B),
        tertiary = Color(0xFFB44C32),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFDBD2),
        onTertiaryContainer = Color(0xFF3C0800),
        background = Color(0xFFF5FBF8),
        onBackground = Color(0xFF171D1B),
        surface = Color(0xFFF5FBF8),
        onSurface = Color(0xFF171D1B),
        surfaceVariant = Color(0xFFDAE5E1),
        onSurfaceVariant = Color(0xFF3F4946),
        outline = Color(0xFF6F7976),
        outlineVariant = Color(0xFFBEC9C5),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEFF5F2),
        surfaceContainer = Color(0xFFE9EFEC),
        surfaceContainerHigh = Color(0xFFE3EAE7),
        surfaceContainerHighest = Color(0xFFDDE4E1),
    )

    private val SageTealDark = darkColorScheme(
        primary = Color(0xFF87D6C6),
        onPrimary = Color(0xFF003730),
        primaryContainer = Color(0xFF005046),
        onPrimaryContainer = Color(0xFFA3F2E2),
        secondary = Color(0xFFB1CCC5),
        onSecondary = Color(0xFF1C3530),
        secondaryContainer = Color(0xFF334B46),
        onSecondaryContainer = Color(0xFFCCE8E1),
        tertiary = Color(0xFFFFB5A1),
        onTertiary = Color(0xFF621402),
        tertiaryContainer = Color(0xFF8D321B),
        onTertiaryContainer = Color(0xFFFFDBD2),
        background = Color(0xFF0E1513),
        onBackground = Color(0xFFDDE4E1),
        surface = Color(0xFF0E1513),
        onSurface = Color(0xFFDDE4E1),
        surfaceVariant = Color(0xFF3F4946),
        onSurfaceVariant = Color(0xFFBEC9C5),
        outline = Color(0xFF899390),
        outlineVariant = Color(0xFF3F4946),
        surfaceContainerLowest = Color(0xFF090F0E),
        surfaceContainerLow = Color(0xFF171D1B),
        surfaceContainer = Color(0xFF1B211F),
        surfaceContainerHigh = Color(0xFF252B29),
        surfaceContainerHighest = Color(0xFF303634),
    )

    private val TerracottaLight = lightColorScheme(
        primary = Color(0xFFA43A22),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDAD2),
        onPrimaryContainer = Color(0xFF3B0900),
        secondary = Color(0xFF77574E),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFDAD0),
        onSecondaryContainer = Color(0xFF2C150F),
        tertiary = Color(0xFF6B5D2F),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFF5E1A7),
        onTertiaryContainer = Color(0xFF231A00),
        background = Color(0xFFFFF8F6),
        onBackground = Color(0xFF231917),
        surface = Color(0xFFFFF8F6),
        onSurface = Color(0xFF231917),
        surfaceVariant = Color(0xFFF5DDD8),
        onSurfaceVariant = Color(0xFF53433F),
        outline = Color(0xFF85736E),
        outlineVariant = Color(0xFFD8C2BC),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFF1ED),
        surfaceContainer = Color(0xFFFCEAE5),
        surfaceContainerHigh = Color(0xFFF6E4DF),
        surfaceContainerHighest = Color(0xFFF1DFDA),
    )

    private val TerracottaDark = darkColorScheme(
        primary = Color(0xFFFFB4A3),
        onPrimary = Color(0xFF621200),
        primaryContainer = Color(0xFF83240E),
        onPrimaryContainer = Color(0xFFFFDAD2),
        secondary = Color(0xFFE7BDB2),
        onSecondary = Color(0xFF442A23),
        secondaryContainer = Color(0xFF5D3F38),
        onSecondaryContainer = Color(0xFFFFDAD0),
        tertiary = Color(0xFFD8C58D),
        onTertiary = Color(0xFF3A2F05),
        tertiaryContainer = Color(0xFF52461A),
        onTertiaryContainer = Color(0xFFF5E1A7),
        background = Color(0xFF1A110F),
        onBackground = Color(0xFFF1DFDA),
        surface = Color(0xFF1A110F),
        onSurface = Color(0xFFF1DFDA),
        surfaceVariant = Color(0xFF53433F),
        onSurfaceVariant = Color(0xFFD8C2BC),
        outline = Color(0xFFA08C87),
        outlineVariant = Color(0xFF53433F),
        surfaceContainerLowest = Color(0xFF140C0A),
        surfaceContainerLow = Color(0xFF231917),
        surfaceContainer = Color(0xFF271D1B),
        surfaceContainerHigh = Color(0xFF322825),
        surfaceContainerHighest = Color(0xFF3D322F),
    )

    private val IrisVioletLight = lightColorScheme(
        primary = Color(0xFF6550A6),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE9DDFF),
        onPrimaryContainer = Color(0xFF20055E),
        secondary = Color(0xFF625B71),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE8DEF8),
        onSecondaryContainer = Color(0xFF1E192B),
        tertiary = Color(0xFF9C3E61),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFD9E3),
        onTertiaryContainer = Color(0xFF3E001D),
        background = Color(0xFFFDF7FF),
        onBackground = Color(0xFF1D1B20),
        surface = Color(0xFFFDF7FF),
        onSurface = Color(0xFF1D1B20),
        surfaceVariant = Color(0xFFE7E0EC),
        onSurfaceVariant = Color(0xFF49454F),
        outline = Color(0xFF7A757F),
        outlineVariant = Color(0xFFCAC4D0),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F2FA),
        surfaceContainer = Color(0xFFF2ECF4),
        surfaceContainerHigh = Color(0xFFECE6F0),
        surfaceContainerHighest = Color(0xFFE6E0E9),
    )

    private val IrisVioletDark = darkColorScheme(
        primary = Color(0xFFD0BCFF),
        onPrimary = Color(0xFF361F74),
        primaryContainer = Color(0xFF4D378C),
        onPrimaryContainer = Color(0xFFE9DDFF),
        secondary = Color(0xFFCCC2DC),
        onSecondary = Color(0xFF332D41),
        secondaryContainer = Color(0xFF4A4458),
        onSecondaryContainer = Color(0xFFE8DEF8),
        tertiary = Color(0xFFFFB0C9),
        onTertiary = Color(0xFF620D33),
        tertiaryContainer = Color(0xFF7F264A),
        onTertiaryContainer = Color(0xFFFFD9E3),
        background = Color(0xFF141218),
        onBackground = Color(0xFFE6E0E9),
        surface = Color(0xFF141218),
        onSurface = Color(0xFFE6E0E9),
        surfaceVariant = Color(0xFF49454F),
        onSurfaceVariant = Color(0xFFCAC4D0),
        outline = Color(0xFF948F99),
        outlineVariant = Color(0xFF49454F),
        surfaceContainerLowest = Color(0xFF0F0D13),
        surfaceContainerLow = Color(0xFF1D1B20),
        surfaceContainer = Color(0xFF211F26),
        surfaceContainerHigh = Color(0xFF2B2930),
        surfaceContainerHighest = Color(0xFF36343B),
    )
}
