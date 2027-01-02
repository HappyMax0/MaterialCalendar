package com.happymax.materialcalendar.widget

import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.data.model.SolarTermItem
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Snapshot computed for the Next Holiday Countdown home screen widget.
 *
 * When [today] falls inside an active holiday (e.g. Jan 2 during Jan 1–3 New Year holiday),
 * [currentHoliday] captures the active holiday with [currentHolidayRemainingDays] (inclusive of today),
 * while [nextHoliday] still points to the next upcoming holiday strictly after [today].
 */
data class HolidayCountdownSnapshot(
    val currentHoliday: HolidayGroup? = null,
    val currentHolidayRemainingDays: Int = 0,
    val nextHoliday: HolidayGroup? = null,
    val daysUntilNext: Long? = null,
    val followingHoliday: HolidayGroup? = null,
    val nextSolarTerm: SolarTermItem? = null,
)

enum class CountdownWidgetMode {
    BAR_4X1,
    COMPACT_2X2,
    STANDARD_4X2,
}

object WidgetDataHelper {

    fun resolveCountdownMode(widthDp: Int, heightDp: Int): CountdownWidgetMode {
        return when {
            heightDp in 1..128 -> CountdownWidgetMode.BAR_4X1
            widthDp in 1..199 -> CountdownWidgetMode.COMPACT_2X2
            else -> CountdownWidgetMode.STANDARD_4X2
        }
    }

    fun computeHolidayCountdown(
        today: LocalDate,
        currentYearGroups: List<HolidayGroup>,
        nextYearGroups: List<HolidayGroup>,
    ): HolidayCountdownSnapshot {
        val sortedGroups = (currentYearGroups + nextYearGroups)
            .filter { it.offDays.isNotEmpty() && it.firstOffDay != null }
            .sortedBy { it.firstOffDay }

        val activeHoliday = sortedGroups.firstOrNull { group ->
            val first = group.offDays.first()
            val last = group.offDays.last()
            !today.isBefore(first) && !today.isAfter(last)
        }

        val remainingDays = if (activeHoliday != null) {
            val last = activeHoliday.offDays.last()
            (ChronoUnit.DAYS.between(today, last).toInt() + 1).coerceAtLeast(1)
        } else {
            0
        }

        val upcomingCandidates = sortedGroups.filter { group ->
            val first = group.firstOffDay ?: return@filter false
            if (activeHoliday != null) {
                first.isAfter(today) && group != activeHoliday
            } else {
                !first.isBefore(today)
            }
        }

        val next = upcomingCandidates.firstOrNull()
        val following = upcomingCandidates.getOrNull(1)
        val daysUntil = next?.firstOffDay?.let { first ->
            ChronoUnit.DAYS.between(today, first).coerceAtLeast(0L)
        }

        val nextTerm = findNextSolarTerm(today)

        return HolidayCountdownSnapshot(
            currentHoliday = activeHoliday,
            currentHolidayRemainingDays = remainingDays,
            nextHoliday = next,
            daysUntilNext = daysUntil,
            followingHoliday = following,
            nextSolarTerm = nextTerm,
        )
    }

    fun findNextSolarTerm(today: LocalDate): SolarTermItem? {
        val terms = LunarAlmanacEngine.getSolarTermsForYear(today.year) +
            LunarAlmanacEngine.getSolarTermsForYear(today.year + 1)
        return terms.firstOrNull { !it.date.isBefore(today) }
    }

    fun formatDateRange(offDays: List<LocalDate>): String {
        val first = offDays.firstOrNull() ?: return ""
        val last = offDays.lastOrNull() ?: first
        return if (first == last) {
            "${first.monthValue}/${first.dayOfMonth}"
        } else {
            "${first.monthValue}/${first.dayOfMonth}–${last.monthValue}/${last.dayOfMonth}"
        }
    }

    fun formatShortDates(dates: List<LocalDate>, separator: String = "、"): String {
        return dates.joinToString(separator) { "${it.monthValue}/${it.dayOfMonth}" }
    }

    fun formatAlmanacItems(
        items: List<String>,
        maxCount: Int,
        emptyFallback: String,
        separator: String = " · ",
    ): String {
        val cleaned = items.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.isEmpty()) return emptyFallback
        return cleaned.take(maxCount).joinToString(separator)
    }
}
