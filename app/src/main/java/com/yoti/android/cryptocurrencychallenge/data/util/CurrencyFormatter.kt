package com.yoti.android.cryptocurrencychallenge.data.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/** Single place that turns API amounts into text. */
object CurrencyFormatter {

    // NumberFormat is costly to create and not thread safe: keep one per thread.
    private val usdFormat = object : ThreadLocal<NumberFormat>() {
        override fun initialValue(): NumberFormat = NumberFormat.getCurrencyInstance(Locale.US)
    }

    /**
     * Formats [value] as US dollars, e.g. `$61,534.24`. Sub-dollar amounts keep up to 6 decimals
     * so cheap assets (e.g. DOGE) stay meaningful.
     */
    fun formatUsd(value: BigDecimal): String {
        val format = usdFormat.get()!!
        // Set on every call: the same instance is reused for values that need different precision.
        format.minimumFractionDigits = 2
        format.maximumFractionDigits = if (value.abs() < BigDecimal.ONE) 6 else 2
        return format.format(value)
    }
}
