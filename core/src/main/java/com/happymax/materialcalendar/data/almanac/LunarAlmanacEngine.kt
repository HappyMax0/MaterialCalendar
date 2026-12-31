package com.happymax.materialcalendar.data.almanac

import com.happymax.materialcalendar.data.model.CalendarEvent
import com.happymax.materialcalendar.data.model.ChineseAlmanacInfo
import com.happymax.materialcalendar.data.model.DayCell
import com.happymax.materialcalendar.data.model.FirstDayOfWeekOption
import com.happymax.materialcalendar.data.model.HolidayDay
import com.happymax.materialcalendar.data.model.SolarTermItem
import com.tyme.lunar.LunarDay
import com.tyme.lunar.LunarMonth
import com.tyme.lunar.LunarYear
import com.tyme.solar.SolarDay
import com.tyme.solar.SolarTerm
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields

object LunarAlmanacEngine {

    private val chineseDigitRegex = Regex("[一二三四五六七八九十零〇两]+")

    fun formatRocYear(year: Int, rocTemplate: String, beforeRocTemplate: String): String {
        val roc = year - 1911
        return if (roc >= 1) {
            String.format(rocTemplate, roc)
        } else {
            String.format(beforeRocTemplate, 1 - roc)
        }
    }

    fun getWeekNumber(date: LocalDate, firstDayOfWeek: DayOfWeek): Int {
        val weekFields = WeekFields.of(firstDayOfWeek, 1)
        return date.get(weekFields.weekOfYear())
    }

    fun getOrderedWeekDays(firstDayOfWeek: FirstDayOfWeekOption): List<DayOfWeek> {
        return if (firstDayOfWeek == FirstDayOfWeekOption.MONDAY) {
            listOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY,
            )
        } else {
            listOf(
                DayOfWeek.SUNDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
            )
        }
    }

    fun getWeekStart(date: LocalDate, firstDayOfWeek: DayOfWeek): LocalDate {
        val offset = (date.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
        return date.minusDays(offset.toLong())
    }

    fun getWeekDates(date: LocalDate, firstDayOfWeek: DayOfWeek): List<LocalDate> {
        val start = getWeekStart(date, firstDayOfWeek)
        return (0L..6L).map { start.plusDays(it) }
    }

    /**
     * Builds the 42-day (6x7) month grid matching FluentCalendar's layout.
     */
    fun buildMonthGrid(
        yearMonth: YearMonth,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek,
        showWeekNumbers: Boolean,
        holidayLookup: (LocalDate) -> HolidayDay?,
        eventsLookup: (LocalDate) -> List<CalendarEvent>,
    ): List<DayCell> {
        val firstOfMonth = yearMonth.atDay(1)
        val leadingDays = (firstOfMonth.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
        val gridStart = firstOfMonth.minusDays(leadingDays.toLong())

        return (0 until 42).map { index ->
            val date = gridStart.plusDays(index.toLong())
            buildDayCell(
                date = date,
                targetMonth = yearMonth,
                today = today,
                firstDayOfWeek = firstDayOfWeek,
                showWeekNumbers = showWeekNumbers,
                holidayLookup = holidayLookup,
                eventsLookup = eventsLookup,
            )
        }
    }

    fun buildDayCell(
        date: LocalDate,
        targetMonth: YearMonth,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek,
        showWeekNumbers: Boolean,
        holidayLookup: (LocalDate) -> HolidayDay?,
        eventsLookup: (LocalDate) -> List<CalendarEvent>,
    ): DayCell {
        val solarDay = SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth)
        val lunarDay = solarDay.lunarDay

        val lunarFestival = lunarDay.festival?.name
        val solarFestival = solarDay.festival?.name?.let { cleanSolarFestivalName(it) }
        val exactTerm = getExactSolarTermName(solarDay)

        val (lunarLabel, isSpecial) = when {
            !lunarFestival.isNullOrBlank() -> lunarFestival to true
            !exactTerm.isNullOrBlank() -> exactTerm to true
            !solarFestival.isNullOrBlank() -> solarFestival to true
            lunarDay.day == 1 -> lunarDay.lunarMonth.name to true
            else -> lunarDay.name to false
        }

        val holiday = holidayLookup(date)
        val events = eventsLookup(date)
        val weekNo = getWeekNumber(date, firstDayOfWeek)

        return DayCell(
            date = date,
            lunarLabel = lunarLabel,
            isSpecialLunarLabel = isSpecial,
            weekNumber = weekNo,
            showWeekNumber = showWeekNumbers && date.dayOfWeek == firstDayOfWeek,
            isToday = date == today,
            isCurrentMonth = date.year == targetMonth.year && date.monthValue == targetMonth.monthValue,
            isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY,
            isHoliday = holiday?.isOffDay == true,
            isWorkdayOverride = holiday != null && !holiday.isOffDay && holiday.name.isNotBlank(),
            holidayName = holiday?.name?.takeIf { it.isNotBlank() },
            hasSyncedEvents = events.isNotEmpty(),
            eventCount = events.size,
        )
    }

    fun getAlmanacInfo(
        date: LocalDate,
        holidayDay: HolidayDay? = null,
        syncedEvents: List<CalendarEvent> = emptyList(),
    ): ChineseAlmanacInfo {
        val solarDay = SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth)
        val lunarDay = solarDay.lunarDay
        val lunarMonth = lunarDay.lunarMonth
        val lunarYear = lunarMonth.lunarYear
        val sixtyCycleDay = solarDay.sixtyCycleDay
        val daySixtyCycle = lunarDay.sixtyCycle

        val solarFestival = solarDay.festival?.name
        val lunarFestival = lunarDay.festival?.name
        val exactTerm = getExactSolarTermName(solarDay)
        val currentTerm = solarDay.term.name

        val recommends = lunarDay.recommends.map { it.name }
        val avoids = lunarDay.avoids.map { it.name }

        val goodGods = mutableListOf<String>()
        val badGods = mutableListOf<String>()
        for (god in lunarDay.gods) {
            if (god.luck.name == "吉") {
                goodGods.add(god.name)
            } else {
                badGods.add(god.name)
            }
        }

        val pengZu = daySixtyCycle.pengZu
        val pengZuText = "${pengZu.pengZuHeavenStem}  ${pengZu.pengZuEarthBranch}"

        val zodiac = lunarYear.sixtyCycle.earthBranch.zodiac.name
        val sixtyCycleYear = sixtyCycleDay.year.name
        val sixtyCycleMonth = sixtyCycleDay.month.name
        val sixtyCycleDayName = sixtyCycleDay.name

        return ChineseAlmanacInfo(
            date = date,
            lunarYear = lunarDay.year,
            lunarMonth = lunarMonth.month,
            isLeapMonth = lunarMonth.isLeap,
            lunarDayNum = lunarDay.day,
            lunarMonthName = lunarMonth.name,
            lunarDayName = lunarDay.name,
            lunarFullLabel = "${lunarMonth.name} ${lunarDay.name}",
            zodiac = zodiac,
            sixtyCycleYear = sixtyCycleYear,
            sixtyCycleMonth = sixtyCycleMonth,
            sixtyCycleDay = sixtyCycleDayName,
            sixtyCycleFull = sixtyCycleDay.toString(),
            solarFestival = solarFestival,
            lunarFestival = lunarFestival,
            solarTerm = exactTerm ?: currentTerm,
            isExactSolarTermDay = exactTerm != null,
            constellation = solarDay.constellation.toString(),
            plumRainDay = solarDay.plumRainDay?.toString(),
            dogDay = solarDay.dogDay?.toString(),
            nineDay = solarDay.nineDay?.toString(),
            recommends = recommends,
            avoids = avoids,
            goodGods = goodGods,
            badGods = badGods,
            pengZu = pengZuText,
            fetusDay = lunarDay.fetusDay.toString(),
            fiveElements = daySixtyCycle.sound.name,
            nineStar = lunarDay.nineStar.toString(),
            duty = lunarDay.duty.name,
            twentyEightStar = lunarDay.twentyEightStar.toString(),
            holidayDay = holidayDay,
            syncedEvents = syncedEvents,
        )
    }

    /**
     * Returns all 24 solar terms occurring within the given Gregorian year, sorted chronologically.
     */
    fun getSolarTermsForYear(year: Int): List<SolarTermItem> {
        val seen = linkedMapOf<String, SolarTermItem>()
        for (y in listOf(year - 1, year, year + 1)) {
            for (index in 0 until 24) {
                val term = SolarTerm.fromIndex(y, index)
                val sd = term.solarDay
                if (sd.year == year) {
                    val date = LocalDate.of(sd.year, sd.month, sd.day)
                    val key = "${term.name}_${date}"
                    if (!seen.containsKey(key)) {
                        seen[key] = SolarTermItem(
                            name = term.name,
                            date = date,
                            index = index,
                            seasonIndex = seasonForMonth(date.monthValue),
                        )
                    }
                }
            }
        }
        return seen.values.sortedBy { it.date }
    }

    fun getLeapMonthOfLunarYear(lunarYear: Int): Int {
        return runCatching { LunarYear.fromYear(lunarYear).leapMonth }.getOrDefault(0)
    }

    fun getLunarMonthDayCount(lunarYear: Int, month: Int, isLeap: Boolean): Int {
        val signedMonth = if (isLeap) -month else month
        return runCatching { LunarMonth.fromYm(lunarYear, signedMonth).dayCount }.getOrDefault(29)
    }

    fun lunarToSolar(lunarYear: Int, month: Int, isLeap: Boolean, day: Int): LocalDate? {
        return runCatching {
            val maxDays = getLunarMonthDayCount(lunarYear, month, isLeap)
            val safeDay = day.coerceIn(1, maxDays)
            val signedMonth = if (isLeap) -month else month
            val solar = LunarDay.fromYmd(lunarYear, signedMonth, safeDay).solarDay
            LocalDate.of(solar.year, solar.month, solar.day)
        }.getOrNull()
    }

    fun solarToLunar(date: LocalDate): Triple<Int, Int, Int> {
        val lunar = SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth).lunarDay
        val lunarMonth = lunar.lunarMonth
        val signedMonth = if (lunarMonth.isLeap) -lunarMonth.month else lunarMonth.month
        return Triple(lunar.year, signedMonth, lunar.day)
    }

    fun countWeekdaysBetween(start: LocalDate, end: LocalDate): Long {
        val (from, to) = if (!start.isAfter(end)) start to end else end to start
        val totalDays = ChronoUnit.DAYS.between(from, to)
        if (totalDays <= 0) return 0
        val fullWeeks = totalDays / 7
        val remainder = (totalDays % 7).toInt()
        var weekdays = fullWeeks * 5
        var cursor = from.plusDays(fullWeeks * 7)
        repeat(remainder) {
            if (cursor.dayOfWeek != DayOfWeek.SATURDAY && cursor.dayOfWeek != DayOfWeek.SUNDAY) {
                weekdays++
            }
            cursor = cursor.plusDays(1)
        }
        return weekdays
    }

    private fun getExactSolarTermName(solarDay: SolarDay): String? {
        val term = solarDay.term
        val termSolar = term.solarDay
        return if (
            termSolar.year == solarDay.year &&
            termSolar.month == solarDay.month &&
            termSolar.day == solarDay.day
        ) {
            term.name
        } else {
            null
        }
    }

    private fun cleanSolarFestivalName(raw: String): String {
        val cleaned = raw.replace(chineseDigitRegex, "").trim()
        return cleaned.ifEmpty { raw }
    }

    private fun seasonForMonth(month: Int): Int = when (month) {
        2, 3, 4 -> 0 // Spring
        5, 6, 7 -> 1 // Summer
        8, 9, 10 -> 2 // Autumn
        else -> 3 // Winter
    }
}
