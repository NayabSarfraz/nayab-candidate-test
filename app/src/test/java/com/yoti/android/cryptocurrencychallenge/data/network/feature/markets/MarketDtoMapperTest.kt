package com.yoti.android.cryptocurrencychallenge.data.network.feature.markets

import com.yoti.android.cryptocurrencychallenge.data.util.GENERIC_COIN_ICON_URL
import com.yoti.android.cryptocurrencychallenge.testutil.PreviewIconUrlTest
import com.yoti.android.cryptocurrencychallenge.testutil.marketDto
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test
import java.math.BigDecimal

class MarketDtoMapperTest {

    @Test
    fun `a valid dto maps every field, price and update time as raw text`() {
        val market = marketDto(
            priceUsd = "61123.569999999999708962",
            updated = 1795466262814L
        ).toMarket()!!

        assertEquals("binance", market.exchangeId)
        assertEquals("bitcoin", market.baseId)
        assertEquals("BTC", market.baseSymbol)
        assertEquals(PreviewIconUrlTest, market.symbolUrl)
        assertEquals("1", market.rank)
        assertEquals("61123.569999999999708962", market.price)
        assertEquals("1795466262814", market.updated)
    }

    @Test
    fun `volume stays numeric so the top market can be chosen`() {
        val market = marketDto(volumeUsd24Hr = "1711371820.423295736312866211").toMarket()!!

        assertEquals(BigDecimal("1711371820.423295736312866211"), market.volumeUsd24Hr)
    }

    @Test
    fun `only exchange, base id and volume are required`() {
        assertNull(marketDto(exchangeId = null).toMarket())
        assertNull(marketDto(baseId = null).toMarket())
        assertNull(marketDto(volumeUsd24Hr = null).toMarket())
        assertNull(marketDto(volumeUsd24Hr = "").toMarket())
        assertNull(marketDto(volumeUsd24Hr = "abc").toMarket())
    }

    @Test
    fun `missing optional fields still map, as empty text`() {
        val market = marketDto(baseSymbol = null, rank = null, priceUsd = null, updated = null).toMarket()!!

        assertEquals("binance", market.exchangeId)
        assertEquals("", market.baseSymbol)
        assertEquals(GENERIC_COIN_ICON_URL, market.symbolUrl)
        assertEquals("", market.rank)
        assertEquals("", market.price)
        assertEquals("", market.updated)
    }

    @Test
    fun `unreadable rank or price become empty instead of dropping the market`() {
        val market = marketDto(rank = "first", priceUsd = "abc").toMarket()!!

        assertEquals("", market.rank)
        assertEquals("", market.price)
    }
}