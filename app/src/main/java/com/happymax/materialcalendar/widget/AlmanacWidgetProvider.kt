package com.happymax.materialcalendar.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.holiday.HolidayRepository
import com.happymax.materialcalendar.data.model.AppDestination
import com.happymax.materialcalendar.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Home screen Today's Chinese Almanac Widget ("今日老黄历").
 * Displays solar date, prominent lunar date, GanZhi & zodiac, auspicious (宜) & avoid (忌)
 * items, twelve officers (建星), five elements (五行), solar term, and holiday badge ("休"/"班").
 * Adapts automatically between 4×2 standard and 2×2 compact sizes and follows Material You / One UI themes.
 */
class AlmanacWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        scope.launch {
            try {
                updateWidgets(context.applicationContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        val pendingResult = goAsync()
        scope.launch {
            try {
                updateWidgets(context.applicationContext, appWidgetManager, intArrayOf(appWidgetId))
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == ACTION_FORCE_REFRESH
        ) {
            val manager = AppWidgetManager.getInstance(context.applicationContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(context.applicationContext, AlmanacWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            val pendingResult = goAsync()
            scope.launch {
                try {
                    updateWidgets(context.applicationContext, manager, ids)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private suspend fun updateWidgets(
        appContext: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val prefs = PreferencesRepository(appContext).preferencesFlow.first()
        val localizedCtx = WidgetThemeSupport.localizedContext(appContext, prefs.language)
        val palette = WidgetThemeSupport.resolvePalette(localizedCtx, prefs)
        val holidayRepo = HolidayRepository(localizedCtx)
        val today = LocalDate.now()

        runCatching {
            holidayRepo.ensureYearLoaded(prefs.holidayRegion, today.year)
        }
        val todayHoliday = holidayRepo.getHolidayDay(prefs.holidayRegion, today)
        val almanac = LunarAlmanacEngine.getAlmanacInfo(date = today, holidayDay = todayHoliday)

        val locale = localizedCtx.resources.configuration.locales[0] ?: Locale.getDefault()
        val isZh = locale.language.equals("zh", ignoreCase = true)
        val isWeekend = today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY
        val weekdayShort = if (isZh) {
            localizedCtx.getString(R.string.widget_almanac_weekday_prefix) +
                WidgetThemeSupport.weekdayLabel(localizedCtx, today.dayOfWeek)
        } else {
            WidgetThemeSupport.weekdayLabel(localizedCtx, today.dayOfWeek)
        }

        val solarText = if (isZh) {
            "${today.monthValue}月${today.dayOfMonth}日"
        } else {
            today.format(DateTimeFormatter.ofPattern("MMM d", locale))
        }
        val lunarText = almanac.lunarMonthName + almanac.lunarDayName
        val zodiacLabel = localizedCtx.getString(R.string.almanac_zodiac, almanac.zodiac)
        val noneText = localizedCtx.getString(R.string.almanac_none)

        val holidayBadgeStr = localizedCtx.getString(R.string.widget_badge_holiday)
        val workdayBadgeStr = localizedCtx.getString(R.string.widget_badge_workday)

        val metaParts = buildList {
            if (almanac.duty.isNotBlank()) {
                add(if (isZh) "${almanac.duty}日" else almanac.duty)
            }
            if (almanac.fiveElements.isNotBlank()) {
                add(almanac.fiveElements)
            }
            val special = almanac.lunarFestival
                ?: almanac.solarFestival
                ?: almanac.solarTerm.takeIf { it.isNotBlank() }
            if (!special.isNullOrBlank()) {
                add(special)
            }
        }
        val metaLine = metaParts.joinToString(" · ")

        for (widgetId in appWidgetIds) {
            val rv = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val compactRv = buildAlmanacRemoteViews(
                    appContext = appContext,
                    localizedCtx = localizedCtx,
                    palette = palette,
                    today = today,
                    todayHoliday = todayHoliday,
                    almanac = almanac,
                    solarText = solarText,
                    lunarText = lunarText,
                    weekdayShort = weekdayShort,
                    zodiacLabel = zodiacLabel,
                    isWeekend = isWeekend,
                    noneText = noneText,
                    holidayBadgeStr = holidayBadgeStr,
                    workdayBadgeStr = workdayBadgeStr,
                    metaLine = metaLine,
                    widgetId = widgetId,
                    isCompact = true,
                )
                val wideRv = buildAlmanacRemoteViews(
                    appContext = appContext,
                    localizedCtx = localizedCtx,
                    palette = palette,
                    today = today,
                    todayHoliday = todayHoliday,
                    almanac = almanac,
                    solarText = solarText,
                    lunarText = lunarText,
                    weekdayShort = weekdayShort,
                    zodiacLabel = zodiacLabel,
                    isWeekend = isWeekend,
                    noneText = noneText,
                    holidayBadgeStr = holidayBadgeStr,
                    workdayBadgeStr = workdayBadgeStr,
                    metaLine = metaLine,
                    widgetId = widgetId,
                    isCompact = false,
                )
                RemoteViews(
                    mapOf(
                        SizeF(110f, 96f) to compactRv,
                        SizeF(230f, 96f) to wideRv,
                    ),
                )
            } else {
                val options = appWidgetManager.getAppWidgetOptions(widgetId)
                val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 240)
                buildAlmanacRemoteViews(
                    appContext = appContext,
                    localizedCtx = localizedCtx,
                    palette = palette,
                    today = today,
                    todayHoliday = todayHoliday,
                    almanac = almanac,
                    solarText = solarText,
                    lunarText = lunarText,
                    weekdayShort = weekdayShort,
                    zodiacLabel = zodiacLabel,
                    isWeekend = isWeekend,
                    noneText = noneText,
                    holidayBadgeStr = holidayBadgeStr,
                    workdayBadgeStr = workdayBadgeStr,
                    metaLine = metaLine,
                    widgetId = widgetId,
                    isCompact = minWidthDp < 230,
                )
            }

            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }

    private fun buildAlmanacRemoteViews(
        appContext: Context,
        localizedCtx: Context,
        palette: WidgetPalette,
        today: LocalDate,
        todayHoliday: com.happymax.materialcalendar.data.model.HolidayDay?,
        almanac: com.happymax.materialcalendar.data.model.ChineseAlmanacInfo,
        solarText: String,
        lunarText: String,
        weekdayShort: String,
        zodiacLabel: String,
        isWeekend: Boolean,
        noneText: String,
        holidayBadgeStr: String,
        workdayBadgeStr: String,
        metaLine: String,
        widgetId: Int,
        isCompact: Boolean,
    ): RemoteViews {
        val layoutRes = if (isCompact) {
            R.layout.widget_almanac_compact
        } else {
            R.layout.widget_almanac
        }
        val rv = RemoteViews(appContext.packageName, layoutRes)

        // Outer card background
        rv.setImageViewResource(R.id.widget_almanac_bg, palette.cardBackgroundDrawable)
        rv.setInt(R.id.widget_almanac_bg, "setColorFilter", palette.cardBgColor)

        // Inner cards (wide layout only)
        if (!isCompact) {
            rv.setImageViewResource(R.id.widget_almanac_date_bg, palette.innerCardDrawable)
            rv.setInt(R.id.widget_almanac_date_bg, "setColorFilter", palette.innerCardBgColor)

            rv.setImageViewResource(R.id.widget_almanac_yi_bg, palette.innerCardDrawable)
            rv.setInt(R.id.widget_almanac_yi_bg, "setColorFilter", palette.recommendsContainerColor)

            rv.setImageViewResource(R.id.widget_almanac_ji_bg, palette.innerCardDrawable)
            rv.setInt(R.id.widget_almanac_ji_bg, "setColorFilter", palette.avoidsContainerColor)
        }

        // Solar date & holiday badge
        rv.setTextViewText(R.id.widget_almanac_solar, solarText)
        rv.setTextColor(R.id.widget_almanac_solar, palette.textSecondaryColor)

        if (todayHoliday != null) {
            rv.setViewVisibility(R.id.widget_almanac_holiday_badge, View.VISIBLE)
            if (todayHoliday.isOffDay) {
                rv.setTextViewText(R.id.widget_almanac_holiday_badge, holidayBadgeStr)
                rv.setInt(R.id.widget_almanac_holiday_badge, "setBackgroundResource", R.drawable.widget_badge_holiday_bg)
            } else {
                rv.setTextViewText(R.id.widget_almanac_holiday_badge, workdayBadgeStr)
                rv.setInt(R.id.widget_almanac_holiday_badge, "setBackgroundResource", R.drawable.widget_badge_workday_bg)
            }
        } else {
            rv.setViewVisibility(R.id.widget_almanac_holiday_badge, View.GONE)
        }

        // Lunar date
        rv.setTextViewText(R.id.widget_almanac_lunar, lunarText)
        rv.setTextColor(R.id.widget_almanac_lunar, palette.primaryColor)

        // Weekday + Zodiac
        val weekdayDisplay = if (isCompact) weekdayShort else "$weekdayShort · $zodiacLabel"
        rv.setTextViewText(R.id.widget_almanac_weekday, weekdayDisplay)
        rv.setTextColor(
            R.id.widget_almanac_weekday,
            if (isWeekend) palette.weekendTextColor else palette.textSecondaryColor,
        )

        // GanZhi
        val ganZhiText = if (isCompact) {
            "${almanac.sixtyCycleDay}日"
        } else {
            "${almanac.sixtyCycleYear}年 ${almanac.sixtyCycleDay}日"
        }
        rv.setTextViewText(R.id.widget_almanac_ganzhi, ganZhiText)
        rv.setTextColor(R.id.widget_almanac_ganzhi, palette.textSecondaryColor)

        // Yi (Auspicious) & Ji (Avoid)
        val maxItems = if (isCompact) 3 else 5
        val yiText = WidgetDataHelper.formatAlmanacItems(almanac.recommends, maxItems, noneText)
        val jiText = WidgetDataHelper.formatAlmanacItems(almanac.avoids, maxItems, noneText)

        rv.setTextViewText(R.id.widget_almanac_yi_badge, localizedCtx.getString(R.string.almanac_recommends_short))
        rv.setTextViewText(R.id.widget_almanac_yi_text, yiText)
        rv.setTextColor(R.id.widget_almanac_yi_text, palette.textPrimaryColor)

        rv.setTextViewText(R.id.widget_almanac_ji_badge, localizedCtx.getString(R.string.almanac_avoids_short))
        rv.setTextViewText(R.id.widget_almanac_ji_text, jiText)
        rv.setTextColor(R.id.widget_almanac_ji_text, palette.textPrimaryColor)

        // Meta line
        rv.setTextViewText(R.id.widget_almanac_meta, metaLine)
        rv.setTextColor(R.id.widget_almanac_meta, palette.textSecondaryColor)

        // Tap widget to open OldAlmanacScreen for today
        rv.setOnClickPendingIntent(
            R.id.widget_almanac_root,
            WidgetThemeSupport.openAppPendingIntent(
                context = appContext,
                requestCode = widgetId * 100 + 95,
                destination = AppDestination.ALMANAC,
                date = today,
            ),
        )
        return rv
    }

    companion object {
        const val ACTION_FORCE_REFRESH = "com.happymax.materialcalendar.widget.ACTION_ALMANAC_REFRESH"

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun requestUpdateAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, AlmanacWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            val intent = Intent(appContext, AlmanacWidgetProvider::class.java).apply {
                action = ACTION_FORCE_REFRESH
            }
            appContext.sendBroadcast(intent)
        }
    }
}
