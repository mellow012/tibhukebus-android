package com.tibhukebus.app.core.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 350000 -> "350,000" (fixed locale so the separator does not change with the phone's language). */
fun formatGrouped(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.US).apply { isGroupingUsed = true }.format(value)

/** 350000 -> "MWK 350,000" */
fun formatMwk(amount: Long): String = "MWK ${formatGrouped(amount)}"

/** 2520 -> "42h", 1950 -> "32h 30m" */
fun formatDuration(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (minutes == 0) "${hours}h" else "${hours}h ${minutes}m"
}

private val shortDate = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val clock = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)

/** 2026-12-19 -> "19 Dec" */
fun formatShortDate(date: LocalDate): String = date.format(shortDate)

/** 08:00 -> "08:00" */
fun formatClock(time: LocalTime): String = time.format(clock)
