package com.happymax.materialcalendar.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalDateTime

enum class AppDestination {
    CALENDAR,
    ALMANAC,
    HOLIDAYS,
    TOOLBOX,
    SETTINGS,
}

enum class CalendarViewMode {
    MONTH,
    WEEK,
    DAY,
}

@Serializable
data class HolidayDay(
    val name: String = "",
    val date: String = "", // yyyy-MM-dd
    val isOffDay: Boolean = true,
) {
    fun toLocalDate(): LocalDate? = runCatching { LocalDate.parse(date) }.getOrNull()
}

@Serializable
data class HolidayData(
    @SerialName("\$schema")
    val schema: String? = null,
    @SerialName("\$id")
    val id: String? = null,
    val year: Int = 0,
    val papers: List<String> = emptyList(),
    val days: List<HolidayDay> = emptyList(),
)

data class HolidayGroup(
    val name: String,
    val offDays: List<LocalDate>,
    val workDays: List<LocalDate>,
    val firstOffDay: LocalDate?,
)

data class SolarTermItem(
    val name: String,
    val date: LocalDate,
    val index: Int,
    val seasonIndex: Int, // 0=Spring, 1=Summer, 2=Autumn, 3=Winter
)

data class CalendarEvent(
    val id: String,
    val title: String,
    val description: String = "",
    val location: String = "",
    val start: LocalDateTime,
    val end: LocalDateTime,
    val isAllDay: Boolean = false,
    val source: String = "",
    val calendarName: String = "",
    val colorArgb: Long? = null,
    val isHoliday: Boolean = false,
    val isMakeupWorkday: Boolean = false,
) {
    fun coversDate(date: LocalDate): Boolean {
        val startDate = start.toLocalDate()
        val lastDate = if (!end.isAfter(start)) {
            startDate
        } else if (end.hour == 0 && end.minute == 0 && end.second == 0) {
            end.toLocalDate().minusDays(1)
        } else {
            end.toLocalDate()
        }
        return !date.isBefore(startDate) && !date.isAfter(lastDate)
    }
}

data class DayCell(
    val date: LocalDate,
    val lunarLabel: String,
    val isSpecialLunarLabel: Boolean = false,
    val weekNumber: Int = 0,
    val showWeekNumber: Boolean = false,
    val isToday: Boolean = false,
    val isCurrentMonth: Boolean = true,
    val isWeekend: Boolean = false,
    val isHoliday: Boolean = false,
    val isWorkdayOverride: Boolean = false,
    val holidayName: String? = null,
    val hasSyncedEvents: Boolean = false,
    val eventCount: Int = 0,
)

data class ChineseAlmanacInfo(
    val date: LocalDate,
    val lunarYear: Int,
    val lunarMonth: Int,
    val isLeapMonth: Boolean,
    val lunarDayNum: Int,
    val lunarMonthName: String,
    val lunarDayName: String,
    val lunarFullLabel: String,
    val zodiac: String,
    val sixtyCycleYear: String,
    val sixtyCycleMonth: String,
    val sixtyCycleDay: String,
    val sixtyCycleFull: String,
    val solarFestival: String?,
    val lunarFestival: String?,
    val solarTerm: String,
    val isExactSolarTermDay: Boolean,
    val constellation: String,
    val plumRainDay: String?,
    val dogDay: String?,
    val nineDay: String?,
    val recommends: List<String>,
    val avoids: List<String>,
    val goodGods: List<String>,
    val badGods: List<String>,
    val pengZu: String,
    val fetusDay: String,
    val fiveElements: String,
    val nineStar: String,
    val duty: String,
    val twentyEightStar: String,
    val holidayDay: HolidayDay? = null,
    val syncedEvents: List<CalendarEvent> = emptyList(),
)

@Serializable
data class IcsSubscription(
    val id: String,
    val name: String,
    val url: String,
    val enabled: Boolean = true,
)
