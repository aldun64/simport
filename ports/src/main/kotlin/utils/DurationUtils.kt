package com.group7.utils

import java.text.DecimalFormat
import kotlin.math.absoluteValue
import kotlin.time.Duration
import kotlin.time.DurationUnit

val DurationUnit.suffix
    get() =
        when (this) {
            DurationUnit.NANOSECONDS -> "ns"
            DurationUnit.MICROSECONDS -> "µs"
            DurationUnit.MILLISECONDS -> "ms"
            DurationUnit.SECONDS -> "s"
            DurationUnit.MINUTES -> "min"
            DurationUnit.HOURS -> "h"
            DurationUnit.DAYS -> "d"
        }

private val durationUnits =
    listOf(
        DurationUnit.DAYS,
        DurationUnit.HOURS,
        DurationUnit.MINUTES,
        DurationUnit.SECONDS,
        DurationUnit.MILLISECONDS,
        DurationUnit.MICROSECONDS,
        DurationUnit.NANOSECONDS,
    )

fun Duration.toStringWithBestUnit(dp: Int = 4): String {
    val formatter = DecimalFormat("#." + "#".repeat(dp))
    for (unit in durationUnits) {
        // Check if the absolute magnitude is at least 1 of this unit
        if (absoluteValue.toDouble(unit) >= 1.0 || unit == durationUnits.last()) {
            return "${formatter.format(this.toDouble(unit))}${unit.suffix}"
        }
    }

    error("Unreachable")
}

fun Number.toRateStringWithBestUnit(duration: Duration, dp: Int = 4): String {
    if (duration == Duration.ZERO) {
        return "0/d"
    }

    val formatter = DecimalFormat("#." + "#".repeat(dp))
    for (unit in durationUnits.asReversed()) {
        val value = this.toDouble() / duration.toDouble(unit)
        // Check if the absolute magnitude is at least 1 of this unit
        if (value.absoluteValue >= 1.0 || unit == durationUnits.first()) {
            return "${formatter.format(value)}/${unit.suffix}"
        }
    }

    error("Unreachable")
}
