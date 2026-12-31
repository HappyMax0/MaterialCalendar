package com.happymax.materialcalendar.data.holiday

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Lightweight RFC 5545 iCalendar (.ics) VEVENT parser ported from FluentCalendar,
 * extended with LOCATION and DESCRIPTION for user calendar subscriptions.
 */
object IcsParser {

    data class IcsEvent(
        val uid: String = "",
        val summary: String = "",
        val description: String = "",
        val location: String = "",
        val start: LocalDateTime = LocalDate.MIN.atStartOfDay(),
        val endExclusive: LocalDateTime = LocalDate.MIN.atStartOfDay(),
        val isAllDay: Boolean = true,
        val isCancelled: Boolean = false,
    )

    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")

    fun parse(text: String): List<IcsEvent> {
        val result = mutableListOf<IcsEvent>()
        if (text.isBlank()) return result

        // Unfold RFC 5545 folded lines (lines starting with space or tab belong to previous line)
        val lines = mutableListOf<String>()
        val normalized = text.replace("\r\n", "\n").replace('\r', '\n')
        for (raw in normalized.split('\n')) {
            if (raw.isNotEmpty() && (raw[0] == ' ' || raw[0] == '\t') && lines.isNotEmpty()) {
                lines[lines.lastIndex] = lines.last() + raw.substring(1)
            } else {
                lines.add(raw)
            }
        }

        var inEvent = false
        var uid = ""
        var summary = ""
        var description = ""
        var location = ""
        var isCancelled = false
        var start: LocalDateTime? = null
        var startIsAllDay = true
        var end: LocalDateTime? = null
        var endHasTime = false

        for (line in lines) {
            if (line.equals("BEGIN:VEVENT", ignoreCase = true)) {
                inEvent = true
                uid = ""
                summary = ""
                description = ""
                location = ""
                isCancelled = false
                start = null
                startIsAllDay = true
                end = null
                endHasTime = false
                continue
            }

            if (line.equals("END:VEVENT", ignoreCase = true)) {
                val validStart = start
                if (inEvent && validStart != null) {
                    val computedEnd = if (end != null && end.isAfter(validStart)) {
                        if (startIsAllDay) {
                            val endDate = end.toLocalDate()
                            val adjusted = if (endHasTime && (end.hour != 0 || end.minute != 0 || end.second != 0)) {
                                endDate.plusDays(1)
                            } else {
                                endDate
                            }
                            adjusted.atStartOfDay()
                        } else {
                            end
                        }
                    } else {
                        if (startIsAllDay) {
                            validStart.toLocalDate().plusDays(1).atStartOfDay()
                        } else {
                            validStart.plusHours(1)
                        }
                    }

                    result.add(
                        IcsEvent(
                            uid = uid.ifEmpty { "${summary}_${validStart}" },
                            summary = summary,
                            description = description,
                            location = location,
                            start = validStart,
                            endExclusive = computedEnd,
                            isAllDay = startIsAllDay,
                            isCancelled = isCancelled,
                        )
                    )
                }
                inEvent = false
                continue
            }

            if (!inEvent) continue

            val colon = line.indexOf(':')
            if (colon <= 0) continue

            val rawName = line.substring(0, colon)
            val value = line.substring(colon + 1)
            val semicolon = rawName.indexOf(';')
            val name = if (semicolon >= 0) rawName.substring(0, semicolon) else rawName

            when (name.uppercase()) {
                "UID" -> uid = value.trim()
                "SUMMARY" -> summary = unescape(value)
                "DESCRIPTION" -> description = unescape(value)
                "LOCATION" -> location = unescape(value)
                "STATUS" -> isCancelled = value.trim().equals("CANCELLED", ignoreCase = true)
                "DTSTART" -> {
                    parseDateTime(value)?.let { (dt, hasTime) ->
                        start = dt
                        startIsAllDay = !hasTime
                    }
                }
                "DTEND" -> {
                    parseDateTime(value)?.let { (dt, hasTime) ->
                        end = dt
                        endHasTime = hasTime
                    }
                }
            }
        }

        return result
    }

    private fun parseDateTime(rawValue: String): Pair<LocalDateTime, Boolean>? {
        val value = rawValue.trim()
        if (value.length < 8) return null
        val year = value.substring(0, 4).toIntOrNull() ?: return null
        val month = value.substring(4, 6).toIntOrNull() ?: return null
        val day = value.substring(6, 8).toIntOrNull() ?: return null

        val date = runCatching { LocalDate.of(year, month, day) }.getOrNull() ?: return null
        val hasTime = value.length >= 15 && value[8] == 'T'
        if (!hasTime) return date.atStartOfDay() to false

        val isUtc = value.endsWith("Z", ignoreCase = true)
        val clean = value.trimEnd('Z', 'z').take(15)
        val parsed = runCatching { LocalDateTime.parse(clean, dateTimeFormatter) }.getOrNull()
            ?: return date.atStartOfDay() to false

        val local = if (isUtc) {
            Instant.from(parsed.atZone(ZoneId.of("UTC"))).atZone(ZoneId.systemDefault()).toLocalDateTime()
        } else {
            parsed
        }
        return local to true
    }

    private fun unescape(value: String): String {
        if (!value.contains('\\')) return value.trim()
        val sb = StringBuilder(value.length)
        var i = 0
        while (i < value.length) {
            val c = value[i]
            if (c == '\\' && i + 1 < value.length) {
                val next = value[++i]
                sb.append(if (next == 'n' || next == 'N') '\n' else next)
            } else {
                sb.append(c)
            }
            i++
        }
        return sb.toString().trim()
    }
}
