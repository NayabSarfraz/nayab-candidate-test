package com.yoti.android.cryptocurrencychallenge.data.network.feature.assets

import com.yoti.android.cryptocurrencychallenge.data.util.GENERIC_COIN_ICON_URL
import com.yoti.android.cryptocurrencychallenge.testutil.PreviewIconUrlTest
import com.yoti.android.cryptocurrencychallenge.testutil.assetDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AssetDtoMapperTest {

    @Test
    fun `a valid dto maps id, name and symbol`() {
        val asset = assetDto(id = "bitcoin", name = "Bitcoin", symbol = "BTC").toAsset()

        assertEquals("bitcoin", asset?.id)
        assertEquals("Bitcoin", asset?.name)
        assertEquals("BTC", asset?.symbol)
        assertEquals(PreviewIconUrlTest, asset?.symbolUrl)
    }

    @Test
    fun `a missing id gives null`() = assertNull(assetDto(id = null).toAsset())

    @Test
    fun `a missing name gives null`() = assertNull(assetDto(id = "a", name = null).toAsset())

    @Test
    fun `a missing symbol maps to the generic icon`() {
        val asset = assetDto(id = "a", name = "A", symbol = null).toAsset()

        assertEquals("a", asset?.id)
        assertEquals("", asset?.symbol)
        assertEquals(GENERIC_COIN_ICON_URL, asset?.symbolUrl)
    }
}
