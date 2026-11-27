package com.yoti.android.cryptocurrencychallenge.data.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Single place that turns API timestamps into text.
 */
object DateFormatter {

    /** e.g. 23/11/2026 */
    const val DAY_MONTH_YEAR = "dd/MM/yyyy"

    // SimpleDateFormat is costly to create and not thread safe: keep one per thread.
    private val dateFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat(DAY_MONTH_YEAR, Locale.US)
    }

    /** Formats [epochMillis] with [pattern] (a [SimpleDateFormat] pattern) in [timeZone]. */
    fun format(
        epochMillis: Long,
        pattern: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val format = dateFormat.get()!!
        // Set on every call: the same instance is reused with different patterns and time zones.
        format.applyPattern(pattern)
        format.timeZone = timeZone
        return format.format(Date(epochMillis))
    }
}
