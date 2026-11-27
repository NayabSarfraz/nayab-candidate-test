package com.yoti.android.cryptocurrencychallenge.data.network.feature.markets

import com.yoti.android.cryptocurrencychallenge.data.util.symbolToUrl
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market


data class MarketDto(
    val baseId: String?,
    val baseSymbol: String?,
    val exchangeId: String?,
    val percentExchangeVolume: Any?,
    val priceQuote: String?,
    val priceUsd: String?,
    val quoteId: String?,
    val quoteSymbol: String?,
    val rank: String?,
    val tradesCount24Hr: Any?,
    val updated: Long?,
    val volumeUsd24Hr: String?
)

fun MarketDto.toMarket(): Market? {
    // Only these three decide whether the market can be used (and ranked by volume).
    val exchangeId = exchangeId ?: return null
    val baseId = baseId ?: return null
    val volumeUsd24Hr = volumeUsd24Hr?.toBigDecimalOrNull() ?: return null
    return Market(
        exchangeId = exchangeId,
        baseId = baseId,
        volumeUsd24Hr = volumeUsd24Hr,
        baseSymbol = baseSymbol.orEmpty(),
        symbolUrl = symbolToUrl(baseSymbol),
        rank = rank?.takeIf { it.toIntOrNull() != null }.orEmpty(),
        price = priceUsd?.takeIf { it.toBigDecimalOrNull() != null }.orEmpty(),
        updated = updated?.toString().orEmpty()
    )
}