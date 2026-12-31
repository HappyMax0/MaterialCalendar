package com.happymax.materialcalendar.wear

import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.wear.tiles.WearTileDataHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WearTileDataHelperTest {

    @Test
    fun findNextUpcomingHoliday_rollsOverToNextYearInLateDecember() {
        val today = LocalDate.of(2026, 12, 31)
        val currentYear = listOf(
            HolidayGroup(
                name = "国庆节",
                offDays = (1..7).map { LocalDate.of(2026, 10, it) },
                workDays = emptyList(),
                firstOffDay = LocalDate.of(2026, 10, 1),
            )
        )
        val nextYear = listOf(
            HolidayGroup(
                name = "元旦",
                offDays = (1..3).map { LocalDate.of(2027, 1, it) },
                workDays = emptyList(),
                firstOffDay = LocalDate.of(2027, 1, 1),
            )
        )

        val snapshot = WearTileDataHelper.findNextUpcomingHoliday(today, currentYear, nextYear)
        assertNotNull(snapshot)
        assertEquals("元旦", snapshot!!.group.name)
        assertEquals(1L, snapshot.daysUntil)
    }

    @Test
    fun findNextUpcomingHoliday_returnsZeroDaysDuringActiveHoliday() {
        val today = LocalDate.of(2026, 2, 17)
        val groups = listOf(
            HolidayGroup(
                name = "春节",
                offDays = (15..23).map { LocalDate.of(2026, 2, it) },
                workDays = emptyList(),
                firstOffDay = LocalDate.of(2026, 2, 15),
            )
        )

        val snapshot = WearTileDataHelper.findNextUpcomingHoliday(today, groups, emptyList())
        assertNotNull(snapshot)
        assertEquals("春节", snapshot!!.group.name)
        assertEquals(0L, snapshot.daysUntil)
    }

    @Test
    fun findNextSolarTerm_findsNextYearXiaohanAfterWinterSolstice() {
        val today = LocalDate.of(2026, 12, 31)
        val nextTerm = WearTileDataHelper.findNextSolarTerm(today)
        assertNotNull(nextTerm)
        assertEquals("小寒", nextTerm!!.name)
        assertEquals(2027, nextTerm.date.year)
    }

    @Test
    fun millisUntilNextMidnight_isAlwaysPositiveAndUnder25Hours() {
        val now = LocalDateTime.of(2026, 12, 31, 23, 59, 30)
        val ms = WearTileDataHelper.millisUntilNextMidnight(now)
        assertTrue(ms in 60_000L..90_000_000L)
    }
}
