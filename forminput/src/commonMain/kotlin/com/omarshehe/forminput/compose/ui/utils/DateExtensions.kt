package com.omarshehe.forminput.compose.ui.utils

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

public object DateUtils {
    public const val DATE_FORMAT: String = "yyyy-MM-dd"
    public const val TIME_FORMAT: String = "HH:mm"
    public const val DATE_TIME_FORMAT: String = "yyyy-MM-dd HH:mm"
    public const val DATE_DISPLAY_FORMAT: String = "dd MMM yyyy"
    public const val DATE_TIME_DISPLAY_FORMAT: String = "dd MMM yyyy  HH:mm"
}

/**
 * Formats [utcMillis] with a `SimpleDateFormat`-style [pattern] (`yyyy`, `MMM`, `dd`, `HH`, `mm`) in UTC, using the
 * device language for names such as month abbreviations. Only the display formats need this; stored values use the
 * fixed formats above.
 */
internal expect fun formatUtcMillisPattern(utcMillis: Long, pattern: String): String

/** The reverse of [formatUtcMillisPattern]: UTC millis of [text] read with [pattern], or null when it does not match. May be lenient. */
internal expect fun parseUtcMillisPattern(text: String, pattern: String): Long?

/** Shows the stored `yyyy-MM-dd` [raw] in [pattern]; a value that is not a date is returned as it is. */
internal fun formatDisplayDate(raw: String, pattern: String): String =
    raw.dateToUtcMillis()?.let { formatUtcMillisPattern(it, pattern) } ?: raw

/**
 * Reads typed [text] in [pattern] and returns the stored `yyyy-MM-dd` date, or null. The platform parsers can be lenient
 * (month 13 rolls into next year), so the text is accepted only when formatting the result gives back exactly [text]. A year
 * outside 0000-9999 is refused too: it would be stored as `+92026-12-01`, which is not a `yyyy-MM-dd` value.
 */
internal fun parseDisplayDate(text: String, pattern: String): String? {
    val millis = parseUtcMillisPattern(text, pattern) ?: return null
    if (formatUtcMillisPattern(millis, pattern) != text) return null
    return millis.utcMillisToDate().takeIf { it.length == DATE_FORMAT_LENGTH }
}

private const val DATE_FORMAT_LENGTH = 10

private const val MILLIS_PER_MINUTE = 60_000L
private val timeRegex = Regex("^(\\d{2}):(\\d{2})$")
private val dateTimeRegex = Regex("^(\\d{4}-\\d{2}-\\d{2}) (\\d{2}):(\\d{2})$")

/** Parses `yyyy-MM-dd` into UTC-midnight millis, which is what Material date pickers select and expect. */
internal fun String.dateToUtcMillis(): Long? =
    try {
        LocalDate.parse(trim()).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    } catch (e: IllegalArgumentException) {
        null
    }

/** The `yyyy-MM-dd` date of [this] in UTC. */
internal fun Long.utcMillisToDate(): String = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date.toString()

internal fun Long.utcYear(): Int = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).year

/** The device's current calendar day as UTC-midnight millis, the form Material date pickers expect. */
public fun todayUtcMidnightMillis(): Long = todayUtcMidnightMillis(TimeZone.currentSystemDefault())

internal fun todayUtcMidnightMillis(zone: TimeZone): Long = localDayAsUtcMillis(nowMillis(), zone)

/** The calendar day of [instantMillis] in [zone], as UTC-midnight millis. */
internal fun localDayAsUtcMillis(instantMillis: Long, zone: TimeZone): Long =
    Instant.fromEpochMilliseconds(instantMillis).toLocalDateTime(zone).date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

internal fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

/** The device's current local hour and minute. */
internal fun currentLocalHourMinute(zone: TimeZone = TimeZone.currentSystemDefault()): Pair<Int, Int> {
    val time = Clock.System.now().toLocalDateTime(zone)
    return time.hour to time.minute
}

/** Parses `HH:mm` into (hour, minute), or null when it is not a valid 24-hour time. */
internal fun String.toHourMinute(): Pair<Int, Int>? {
    val match = timeRegex.matchEntire(this) ?: return null
    val hour = match.groupValues[1].toInt()
    val minute = match.groupValues[2].toInt()
    return if (hour in 0..23 && minute in 0..59) hour to minute else null
}

internal fun formatHourMinute(hour: Int, minute: Int): String = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

internal data class DateTimeParts(val dateUtcMillis: Long, val hour: Int, val minute: Int)

/** Parses `yyyy-MM-dd HH:mm`. */
internal fun String.toDateTimeParts(): DateTimeParts? {
    val match = dateTimeRegex.matchEntire(this) ?: return null
    val date = match.groupValues[1].dateToUtcMillis() ?: return null
    val (hour, minute) = "${match.groupValues[2]}:${match.groupValues[3]}".toHourMinute() ?: return null
    return DateTimeParts(date, hour, minute)
}

internal fun formatDateTime(dateUtcMillis: Long, hour: Int, minute: Int): String =
    "${dateUtcMillis.utcMillisToDate()} ${formatHourMinute(hour, minute)}"

/** [dateUtcMillis] plus a time of day, as UTC millis (used for the display format). */
internal fun dateTimeUtcMillis(dateUtcMillis: Long, hour: Int, minute: Int): Long =
    dateUtcMillis + (hour * 60L + minute) * MILLIS_PER_MINUTE
