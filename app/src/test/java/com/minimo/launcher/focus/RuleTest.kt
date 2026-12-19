package com.minimo.launcher.focus

import java.time.LocalTime
import java.time.ZonedDateTime
import org.junit.Assert.*
import org.junit.Test

class RuleTest {
    private val now = ZonedDateTime.parse("2026-12-19T11:00:00+05:00")
    private val day = now.toLocalDate().toEpochDay()

    @Test fun optionalByDefault() {
        assertFalse(Rule().timed)
        assertNull(Rule().reason(86_400_000, LocalTime.NOON))
        assertEquals(0L, Rule().snoozeMillis(now))
    }

    @Test fun multipleSessionsDoNotCountGaps() {
        val limit = Rule(daily = 10)
        val first = Usage(day, 0).add(now, 240000)
        val second = first.add(now.plusHours(3), 359999)
        assertEquals(599999L, second.millis)
        assertNull(limit.reason(second.millis, LocalTime.NOON))
        assertNotNull(limit.reason(second.millis + 1, LocalTime.NOON))
        assertNotNull(limit.reason(second.millis + 10000, LocalTime.NOON))
    }

    @Test fun midnightDuringPlay() {
        val midnight = now.plusDays(1).withHour(0)
        val exhausted = Usage(day, 900000)
        assertEquals(Usage(day + 1, 0), exhausted.add(midnight, 1000))
        assertEquals(Usage(day + 1, 250), exhausted.add(midnight.plusNanos(250000000), 1000))
    }

    @Test fun independentWindows() {
        val block = Rule(start = 9 * 60, end = 12 * 60, block = true)
        assertNotNull(block.reason(0, LocalTime.of(9, 0)))
        assertNull(block.reason(0, LocalTime.NOON))
        assertEquals(0, block.snoozeMillis(now))
        val quiet = block.copy(quiet = true, block = false)
        assertEquals(3600000L, quiet.snoozeMillis(now))
        assertNull(quiet.reason(0, now.toLocalTime()))
        assertFalse(quiet.timed)
    }

    @Test fun overnightAndDaylightSaving() {
        val rule = Rule(start = 22 * 60, end = 7 * 60, quiet = true)
        assertEquals(0L, rule.snoozeMillis(now))
        assertEquals(8 * 3600000L, rule.snoozeMillis(now.withHour(23)))
        assertEquals(3600000L, rule.snoozeMillis(now.withHour(6)))
        assertEquals(0L, rule.snoozeMillis(now.withHour(7)))
        val spring = ZonedDateTime.parse("2026-03-07T23:00:00-05:00[America/New_York]")
        assertEquals(7 * 3600000L, rule.snoozeMillis(spring))
    }
}
