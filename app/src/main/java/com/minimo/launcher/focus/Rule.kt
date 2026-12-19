package com.minimo.launcher.focus

import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.Duration

/** Minutes on the local clock. The end is exclusive, including for overnight windows. */
data class Rule(
    val daily: Int = 0,
    val remind: Int = 0,
    val start: Int = 0,
    val end: Int = 0,
    val quiet: Boolean = false,
    val block: Boolean = false,
    val opens: Int = 0
) {
    val timed get() = daily > 0 || remind > 0 || block

    fun inside(now: LocalTime): Boolean {
        val minute = now.hour * 60 + now.minute
        return if (start < end) minute in start until end
        else start != end && (minute >= start || minute < end)
    }

    fun snoozeMillis(now: ZonedDateTime): Long {
        if (!quiet || !inside(now.toLocalTime())) return 0
        val date = if (now.toLocalTime().toSecondOfDay() / 60 >= end)
            now.toLocalDate().plusDays(1) else now.toLocalDate()
        val until = date.atTime(end / 60, end % 60).atZone(now.zone)
        return Duration.between(now, until).toMillis().coerceAtLeast(0)
    }

    fun reason(used: Long, now: LocalTime): String? = when {
        daily > 0 && used >= daily * 60000L -> "Daily limit reached. Time resets at midnight."
        block && inside(now) -> "Focus hours are on until " + LocalTime.of(end / 60, end % 60)
        else -> null
    }
}

// Intervals are measured on a monotonic clock. Only the part after local midnight
// is charged to the new day when a session spans midnight.
data class Usage(val day: Long, val millis: Long) {
    fun add(now: ZonedDateTime, elapsed: Long): Usage {
        val date = now.toLocalDate()
        val today = date.toEpochDay()
        val sinceMidnight = Duration.between(date.atStartOfDay(now.zone), now).toMillis()
        return Usage(today, (if (today == day) millis else 0L) + elapsed.coerceIn(0L, sinceMidnight))
    }
}
