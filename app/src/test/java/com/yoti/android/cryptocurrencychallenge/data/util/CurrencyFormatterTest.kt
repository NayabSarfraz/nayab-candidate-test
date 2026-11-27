package com.yoti.android.cryptocurrencychallenge.data.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CurrencyFormatterTest {

    @Test
    fun `formats dollars with two decimals`() {
        assertEquals("$61,534.24", CurrencyFormatter.formatUsd(BigDecimal("61534.236")))
    }

    @Test
    fun `keeps up to six decimals below one dollar`() {
        assertEquals("$0.05684", CurrencyFormatter.formatUsd(BigDecimal("0.056840000000000002")))
    }

    @Test
    fun `the cached formatter does not leak precision between calls`() {
        CurrencyFormatter.formatUsd(BigDecimal("0.0568"))

        assertEquals("$61,534.24", CurrencyFormatter.formatUsd(BigDecimal("61534.236")))
    }
}
