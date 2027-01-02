package com.happymax.materialcalendar.widget

import com.happymax.materialcalendar.data.model.HolidayGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class WidgetDataHelperTest {

    private fun sample2026Groups(): List<HolidayGroup> = listOf(
        HolidayGroup(
            name = "元旦",
            offDays = listOf(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 3)),
            workDays = listOf(LocalDate.of(2026, 1, 4)),
            firstOffDay = LocalDate.of(2026, 1, 1),
        ),
        HolidayGroup(
            name = "春节",
            offDays = (15..23).map { LocalDate.of(2026, 2, it) },
            workDays = listOf(LocalDate.of(2026, 2, 14), LocalDate.of(2026, 2, 28)),
            firstOffDay = LocalDate.of(2026, 2, 15),
        ),
        HolidayGroup(
            name = "清明节",
            offDays = listOf(LocalDate.of(2026, 4, 4), LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 6)),
            workDays = emptyList(),
            firstOffDay = LocalDate.of(2026, 4, 4),
        ),
    )

    private fun sample2027Groups(): List<HolidayGroup> = listOf(
        HolidayGroup(
            name = "元旦",
            offDays = listOf(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 2), LocalDate.of(2027, 1, 3)),
            workDays = emptyList(),
            firstOffDay = LocalDate.of(2027, 1, 1),
        ),
        HolidayGroup(
            name = "春节",
            offDays = (5..11).map { LocalDate.of(2027, 2, it) },
            workDays = emptyList(),
            firstOffDay = LocalDate.of(2027, 2, 5),
        ),
    )

    @Test
    fun computeCountdown_normalWorkday_returnsNextAndFollowingHoliday() {
        val snap = WidgetDataHelper.computeHolidayCountdown(
            today = LocalDate.of(2026, 1, 20),
            currentYearGroups = sample2026Groups(),
            nextYearGroups = sample2027Groups(),
        )

        assertNull(snap.currentHoliday)
        assertEquals(0, snap.currentHolidayRemainingDays)
        assertEquals("春节", snap.nextHoliday?.name)
        assertEquals(26L, snap.daysUntilNext)
        assertEquals("清明节", snap.followingHoliday?.name)
        assertNotNull(snap.nextSolarTerm)
    }

    @Test
    fun computeCountdown_duringActiveHoliday_tracksBothCurrentAndNextHoliday() {
        val snap = WidgetDataHelper.computeHolidayCountdown(
            today = LocalDate.of(2027, 1, 2),
            currentYearGroups = sample2027Groups(),
            nextYearGroups = emptyList(),
        )

        assertEquals("元旦", snap.currentHoliday?.name)
        assertEquals(2, snap.currentHolidayRemainingDays) // Jan 2 and Jan 3
        assertEquals("春节", snap.nextHoliday?.name)
        assertEquals(34L, snap.daysUntilNext)
    }

    @Test
    fun computeCountdown_yearBoundary_crossesIntoNextYear() {
        val snap = WidgetDataHelper.computeHolidayCountdown(
            today = LocalDate.of(2026, 12, 28),
            currentYearGroups = sample2026Groups(),
            nextYearGroups = sample2027Groups(),
        )

        assertNull(snap.currentHoliday)
        assertEquals("元旦", snap.nextHoliday?.name)
        assertEquals(4L, snap.daysUntilNext)
        assertEquals("春节", snap.followingHoliday?.name)
    }

    @Test
    fun formatHelpers_produceConciseDateStrings() {
        assertEquals(
            "1/1",
            WidgetDataHelper.formatDateRange(listOf(LocalDate.of(2026, 1, 1))),
        )
        assertEquals(
            "2/15–2/23",
            WidgetDataHelper.formatDateRange((15..23).map { LocalDate.of(2026, 2, it) }),
        )
        assertEquals(
            "2/14、2/28",
            WidgetDataHelper.formatShortDates(
                listOf(LocalDate.of(2026, 2, 14), LocalDate.of(2026, 2, 28)),
            ),
        )
        assertEquals(
            "祭祀 · 祈福 · 求嗣",
            WidgetDataHelper.formatAlmanacItems(
                items = listOf("祭祀", " 祈福 ", "", "求嗣", "开光"),
                maxCount = 3,
                emptyFallback = "无",
            ),
        )
        assertEquals(
            "无",
            WidgetDataHelper.formatAlmanacItems(
                items = listOf(" ", ""),
                maxCount = 3,
                emptyFallback = "无",
            ),
        )
    }

    @Test
    fun resolveCountdownMode_switchesBetween4x1_2x2_and_4x2() {
        assertEquals(CountdownWidgetMode.BAR_4X1, WidgetDataHelper.resolveCountdownMode(widthDp = 320, heightDp = 64))
        assertEquals(CountdownWidgetMode.BAR_4X1, WidgetDataHelper.resolveCountdownMode(widthDp = 320, heightDp = 120))
        assertEquals(CountdownWidgetMode.COMPACT_2X2, WidgetDataHelper.resolveCountdownMode(widthDp = 150, heightDp = 140))
        assertEquals(CountdownWidgetMode.STANDARD_4X2, WidgetDataHelper.resolveCountdownMode(widthDp = 320, heightDp = 140))
    }
}
