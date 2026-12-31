package com.happymax.materialcalendar

import com.happymax.materialcalendar.data.holiday.HolidaySources
import com.happymax.materialcalendar.data.holiday.IcsParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class IcsParserTest {

    @Test
    fun parse_unfoldsLinesAndParsesAllDayAndTimedEvents() {
        val sampleIcs = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:hk-2026-01
            SUMMARY:農曆年初一
             (公眾假期)
            DTSTART;VALUE=DATE:20260217
            DTEND;VALUE=DATE:20260220
            END:VEVENT
            BEGIN:VEVENT
            UID:meeting-1
            SUMMARY:Design Review\, One UI
            LOCATION:Room 302
            DTSTART:20260510T093000
            DTEND:20260510T110000
            END:VEVENT
            BEGIN:VEVENT
            UID:cancelled-1
            SUMMARY:Old Event
            STATUS:CANCELLED
            DTSTART;VALUE=DATE:20260511
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val events = IcsParser.parse(sampleIcs)
        assertEquals(3, events.size)

        val first = events[0]
        assertEquals("農曆年初一(公眾假期)", first.summary)
        assertTrue(first.isAllDay)
        assertEquals(LocalDate.of(2026, 2, 17), first.start.toLocalDate())
        assertEquals(LocalDate.of(2026, 2, 20), first.endExclusive.toLocalDate())

        val second = events[1]
        assertEquals("Design Review, One UI", second.summary)
        assertEquals("Room 302", second.location)
        assertFalse(second.isAllDay)
        assertEquals(9, second.start.hour)
        assertEquals(30, second.start.minute)

        assertTrue(events[2].isCancelled)
    }

    @Test
    fun icsToHolidayData_filtersMacauExemptAndStripsTrailingNotes() {
        val macauIcs = """
            BEGIN:VCALENDAR
            BEGIN:VEVENT
            SUMMARY:國慶日 (強制性公眾假期)
            DTSTART;VALUE=DATE:20261001
            DTEND;VALUE=DATE:20261002
            END:VEVENT
            BEGIN:VEVENT
            SUMMARY:聖誕節前日 (豁免上班)
            DTSTART;VALUE=DATE:20261224
            DTEND;VALUE=DATE:20261225
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val data = HolidaySources.icsToHolidayData(macauIcs, isMacau = true)
        assertNotNull(data)
        assertEquals(1, data!!.size)
        assertEquals(2026, data[0].year)
        assertEquals(1, data[0].days.size)
        assertEquals("國慶日", data[0].days[0].name)
        assertEquals("2026-10-01", data[0].days[0].date)
        assertTrue(data[0].days[0].isOffDay)
    }
}
