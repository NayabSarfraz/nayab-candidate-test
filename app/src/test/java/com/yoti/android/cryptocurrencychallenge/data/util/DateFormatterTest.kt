package com.yoti.android.cryptocurrencychallenge.data.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class DateFormatterTest {

    private val epoch = 1795466262814L // 2026-11-23 20:37 UTC

    @Test
    fun `formats the date in the requested time zone`() {
        assertEquals(
            "23/11/2026",
            DateFormatter.format(epoch, DateFormatter.DAY_MONTH_YEAR, TimeZone.getTimeZone("UTC"))
        )
        // Same instant is already the next day in Tokyo: the cached format must pick up the new zone.
        assertEquals(
            "24/11/2026",
            DateFormatter.format(epoch, DateFormatter.DAY_MONTH_YEAR, TimeZone.getTimeZone("Asia/Tokyo"))
        )
    }

    @Test
    fun `supports other patterns`() {
        assertEquals("2026-11-23", DateFormatter.format(epoch, "yyyy-MM-dd", TimeZone.getTimeZone("UTC")))
    }

    @Test
    fun `the cached format does not leak the pattern between calls`() {
        val utc = TimeZone.getTimeZone("UTC")
        DateFormatter.format(epoch, "yyyy-MM-dd", utc)

        assertEquals("23/11/2026", DateFormatter.format(epoch, DateFormatter.DAY_MONTH_YEAR, utc))
    }
}
