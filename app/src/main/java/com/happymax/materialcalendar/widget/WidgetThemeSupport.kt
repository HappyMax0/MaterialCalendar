package com.happymax.materialcalendar.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.toArgb
import com.happymax.materialcalendar.MainActivity
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.model.AppDestination
import com.happymax.materialcalendar.data.model.AppLanguage
import com.happymax.materialcalendar.data.model.ColorThemeMode
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.UserPreferences
import com.happymax.materialcalendar.ui.theme.MaterialYouThemeSpec
import com.happymax.materialcalendar.ui.theme.OneUiThemeSpec
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale

data class WidgetPalette(
    val isDark: Boolean,
    val isOneUi: Boolean,
    @DrawableRes val cardBackgroundDrawable: Int,
    @DrawableRes val innerCardDrawable: Int,
    @DrawableRes val todayPillDrawable: Int,
    val cardBgColor: Int,
    val innerCardBgColor: Int,
    val dividerColor: Int,
    val primaryColor: Int,
    val onPrimaryColor: Int,
    val primaryContainerColor: Int,
    val onPrimaryContainerColor: Int,
    val textPrimaryColor: Int,
    val textSecondaryColor: Int,
    val textMutedColor: Int,
    val weekendTextColor: Int,
    val lunarSpecialTextColor: Int,
    val todayBgColor: Int,
    val todayTextColor: Int,
    val holidayBadgeBgColor: Int,
    val holidayBadgeTextColor: Int,
    val holidayAccentColor: Int,
    val workdayBadgeBgColor: Int,
    val workdayBadgeTextColor: Int,
    val workdayAccentColor: Int,
    val recommendsContainerColor: Int,
    val recommendsAccentColor: Int,
    val avoidsContainerColor: Int,
    val avoidsAccentColor: Int,
)

object WidgetThemeSupport {

    fun localizedContext(context: Context, language: AppLanguage): Context {
        if (language == AppLanguage.AUTO) return context
        val locale = Locale.forLanguageTag(language.tag)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun resolvePalette(context: Context, prefs: UserPreferences): WidgetPalette {
        val systemNight = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val isDark = when (prefs.colorThemeMode) {
            ColorThemeMode.SYSTEM -> systemNight
            ColorThemeMode.LIGHT -> false
            ColorThemeMode.DARK -> true
        }

        return when (prefs.designThemeStyle) {
            DesignThemeStyle.SAMSUNG_ONE_UI -> {
                val scheme = OneUiThemeSpec.colorScheme(isDark)
                val tokens = OneUiThemeSpec.designTokens(isDark)
                WidgetPalette(
                    isDark = isDark,
                    isOneUi = true,
                    cardBackgroundDrawable = R.drawable.widget_bg_oneui,
                    innerCardDrawable = R.drawable.widget_inner_oneui,
                    todayPillDrawable = R.drawable.widget_today_oneui,
                    cardBgColor = tokens.cardContainer.toArgb(),
                    innerCardBgColor = tokens.cardContainerElevated.toArgb(),
                    dividerColor = tokens.dividerColor.toArgb(),
                    primaryColor = scheme.primary.toArgb(),
                    onPrimaryColor = scheme.onPrimary.toArgb(),
                    primaryContainerColor = scheme.primaryContainer.toArgb(),
                    onPrimaryContainerColor = scheme.onPrimaryContainer.toArgb(),
                    textPrimaryColor = scheme.onSurface.toArgb(),
                    textSecondaryColor = scheme.onSurfaceVariant.toArgb(),
                    textMutedColor = scheme.onSurfaceVariant.copy(alpha = 0.42f).toArgb(),
                    weekendTextColor = tokens.weekendText.toArgb(),
                    lunarSpecialTextColor = tokens.lunarSpecialText.toArgb(),
                    todayBgColor = tokens.todayContainer.toArgb(),
                    todayTextColor = tokens.onTodayContainer.toArgb(),
                    holidayBadgeBgColor = tokens.holidayGreen.toArgb(),
                    holidayBadgeTextColor = 0xFFFFFFFF.toInt(),
                    holidayAccentColor = tokens.holidayGreen.toArgb(),
                    workdayBadgeBgColor = tokens.workdayRed.toArgb(),
                    workdayBadgeTextColor = 0xFFFFFFFF.toInt(),
                    workdayAccentColor = tokens.workdayRed.toArgb(),
                    recommendsContainerColor = tokens.recommendsGreenContainer.toArgb(),
                    recommendsAccentColor = tokens.recommendsGreen.toArgb(),
                    avoidsContainerColor = tokens.avoidsRedContainer.toArgb(),
                    avoidsAccentColor = tokens.avoidsRed.toArgb(),
                )
            }

            DesignThemeStyle.MATERIAL_YOU -> {
                val scheme = MaterialYouThemeSpec.colorScheme(
                    context = context,
                    darkTheme = isDark,
                    useDynamicColor = prefs.useDynamicColor,
                    preset = prefs.accentPreset,
                )
                val tokens = MaterialYouThemeSpec.designTokens(scheme, isDark)
                WidgetPalette(
                    isDark = isDark,
                    isOneUi = false,
                    cardBackgroundDrawable = R.drawable.widget_bg_m3,
                    innerCardDrawable = R.drawable.widget_inner_m3,
                    todayPillDrawable = R.drawable.widget_today_m3,
                    cardBgColor = tokens.cardContainer.toArgb(),
                    innerCardBgColor = tokens.cardContainerElevated.toArgb(),
                    dividerColor = tokens.dividerColor.toArgb(),
                    primaryColor = scheme.primary.toArgb(),
                    onPrimaryColor = scheme.onPrimary.toArgb(),
                    primaryContainerColor = scheme.primaryContainer.toArgb(),
                    onPrimaryContainerColor = scheme.onPrimaryContainer.toArgb(),
                    textPrimaryColor = scheme.onSurface.toArgb(),
                    textSecondaryColor = scheme.onSurfaceVariant.toArgb(),
                    textMutedColor = scheme.onSurfaceVariant.copy(alpha = 0.42f).toArgb(),
                    weekendTextColor = tokens.weekendText.toArgb(),
                    lunarSpecialTextColor = tokens.lunarSpecialText.toArgb(),
                    todayBgColor = tokens.todayContainer.toArgb(),
                    todayTextColor = tokens.onTodayContainer.toArgb(),
                    holidayBadgeBgColor = if (isDark) 0xFF1F6E3D.toInt() else 0xFF146C2E.toInt(),
                    holidayBadgeTextColor = 0xFFFFFFFF.toInt(),
                    holidayAccentColor = tokens.holidayGreen.toArgb(),
                    workdayBadgeBgColor = if (isDark) 0xFFB3261E.toInt() else 0xFFC62828.toInt(),
                    workdayBadgeTextColor = 0xFFFFFFFF.toInt(),
                    workdayAccentColor = tokens.workdayRed.toArgb(),
                    recommendsContainerColor = tokens.recommendsGreenContainer.toArgb(),
                    recommendsAccentColor = tokens.recommendsGreen.toArgb(),
                    avoidsContainerColor = tokens.avoidsRedContainer.toArgb(),
                    avoidsAccentColor = tokens.avoidsRed.toArgb(),
                )
            }
        }
    }

    fun regionShortLabel(context: Context, region: HolidayRegion): String = when (region) {
        HolidayRegion.CHINA -> context.getString(R.string.region_china)
        HolidayRegion.HONG_KONG -> context.getString(R.string.widget_region_hk_short)
        HolidayRegion.MACAU -> context.getString(R.string.widget_region_mo_short)
        HolidayRegion.TAIWAN -> context.getString(R.string.region_taiwan)
    }

    fun weekdayLabel(context: Context, dow: DayOfWeek): String = when (dow) {
        DayOfWeek.SUNDAY -> context.getString(R.string.week_sun)
        DayOfWeek.MONDAY -> context.getString(R.string.week_mon)
        DayOfWeek.TUESDAY -> context.getString(R.string.week_tue)
        DayOfWeek.WEDNESDAY -> context.getString(R.string.week_wed)
        DayOfWeek.THURSDAY -> context.getString(R.string.week_thu)
        DayOfWeek.FRIDAY -> context.getString(R.string.week_fri)
        DayOfWeek.SATURDAY -> context.getString(R.string.week_sat)
    }

    fun openAppPendingIntent(
        context: Context,
        requestCode: Int,
        destination: AppDestination,
        date: LocalDate? = null,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_INITIAL_DESTINATION, destination.name)
            if (date != null) {
                putExtra(MainActivity.EXTRA_INITIAL_DATE, date.toString())
            }
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

object WidgetUpdater {
    fun refreshAllWidgets(context: Context) {
        val appContext = context.applicationContext
        CalendarAppWidgetProvider.requestUpdateAll(appContext)
        HolidayCountdownWidgetProvider.requestUpdateAll(appContext)
        AlmanacWidgetProvider.requestUpdateAll(appContext)
    }
}
