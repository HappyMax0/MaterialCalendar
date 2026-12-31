package com.happymax.materialcalendar

import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class LunarAlmanacEngineTest {

    @Test
    fun buildMonthGrid_alwaysProduces42CellsStartingOnConfiguredFirstDay() {
        val ym = YearMonth.of(2026, 5)
        val sundayGrid = LunarAlmanacEngine.buildMonthGrid(
            yearMonth = ym,
            today = LocalDate.of(2026, 5, 1),
            firstDayOfWeek = DayOfWeek.SUNDAY,
            showWeekNumbers = true,
            holidayLookup = { null },
            eventsLookup = { emptyList() },
        )
        assertEquals(42, sundayGrid.size)
        assertEquals(DayOfWeek.SUNDAY, sundayGrid.first().date.dayOfWeek)
        assertTrue(sundayGrid.first().showWeekNumber)

        val mondayGrid = LunarAlmanacEngine.buildMonthGrid(
            yearMonth = ym,
            today = LocalDate.of(2026, 5, 1),
            firstDayOfWeek = DayOfWeek.MONDAY,
            showWeekNumbers = false,
            holidayLookup = { null },
            eventsLookup = { emptyList() },
        )
        assertEquals(42, mondayGrid.size)
        assertEquals(DayOfWeek.MONDAY, mondayGrid.first().date.dayOfWeek)
    }

    @Test
    fun getAlmanacInfo_populatesTraditionalChineseAlmanacFields() {
        val springFestival2026 = LocalDate.of(2026, 2, 17)
        val info = LunarAlmanacEngine.getAlmanacInfo(springFestival2026)

        assertEquals(2026, info.lunarYear)
        assertEquals(1, info.lunarMonth)
        assertEquals(1, info.lunarDayNum)
        assertEquals("初一", info.lunarDayName)
        assertEquals("春节", info.lunarFestival)
        assertTrue(info.sixtyCycleFull.isNotBlank())
        assertTrue(info.pengZu.isNotBlank())
        assertTrue(info.fetusDay.isNotBlank())
        assertTrue(info.fiveElements.isNotBlank())
        assertTrue(info.recommends.isNotEmpty() || info.avoids.isNotEmpty())
    }

    @Test
    fun getSolarTermsForYear_returns24ChronologicalTermsWithinYear() {
        val terms = LunarAlmanacEngine.getSolarTermsForYear(2026)
        assertEquals(24, terms.size)
        assertTrue(terms.all { it.date.year == 2026 })
        assertEquals("小寒", terms.first().name)
        assertEquals("冬至", terms.last().name)
        for (i in 1 until terms.size) {
            assertTrue(terms[i].date.isAfter(terms[i - 1].date))
        }
    }

    @Test
    fun bidirectionalLunarSolarConversion_handlesLeapMonths() {
        // 2025 has a leap 6th month (闰六月)
        assertEquals(6, LunarAlmanacEngine.getLeapMonthOfLunarYear(2025))
        val solar = LunarAlmanacEngine.lunarToSolar(2025, 6, isLeap = true, day = 1)
        assertNotNull(solar)
        assertEquals(LocalDate.of(2025, 7, 25), solar)

        val (ly, signedLm, ld) = LunarAlmanacEngine.solarToLunar(solar!!)
        assertEquals(2025, ly)
        assertEquals(-6, signedLm) // Negative month indicates leap month
        assertEquals(1, ld)
    }

    @Test
    fun formatRocYear_matchesTaiwanConvention() {
        assertEquals("民国 115 年", LunarAlmanacEngine.formatRocYear(2026, "民国 %d 年", "民国前 %d 年"))
        assertEquals("民国 1 年", LunarAlmanacEngine.formatRocYear(1912, "民国 %d 年", "民国前 %d 年"))
        assertEquals("民国前 1 年", LunarAlmanacEngine.formatRocYear(1911, "民国 %d 年", "民国前 %d 年"))
    }

    @Test
    fun countWeekdaysBetween_countsMondayThroughFridayCorrectly() {
        // 2026-06-01 (Mon) to 2026-06-08 (Mon) = 7 days -> 5 weekdays
        assertEquals(
            5L,
            LunarAlmanacEngine.countWeekdaysBetween(
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 8),
            )
        )
    }
}
