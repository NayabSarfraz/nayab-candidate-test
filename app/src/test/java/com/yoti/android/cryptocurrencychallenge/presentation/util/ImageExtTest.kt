package com.yoti.android.cryptocurrencychallenge.presentation.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageExtTest {

    private val baseUrl = "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color"

    @Test
    fun `a symbol maps to its trimmed lowercase logo url`() {
        assertEquals("$baseUrl/btc.png", symbolToUrl("  BTC "))
    }

    @Test
    fun `a missing symbol gives the generic icon`() {
        assertEquals(GENERIC_COIN_ICON_URL, symbolToUrl(null))
        assertEquals(GENERIC_COIN_ICON_URL, symbolToUrl("  "))
    }

    @Test
    fun `a symbol with invalid characters gives the generic icon`() {
        assertEquals(GENERIC_COIN_ICON_URL, symbolToUrl("A/B"))
    }
}