package com.yoti.android.cryptocurrencychallenge.testutil

import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetDto
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketDto
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import okhttp3.ResponseBody
import retrofit2.Response
import java.math.BigDecimal

const val PreviewIconUrlTest =
    "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png"

fun assetDto(id: String?, name: String? = "Name $id", symbol: String? = "S$id") = AssetDto(
    changePercent24Hr = null, explorer = null, id = id, marketCapUsd = null, maxSupply = null,
    name = name, priceUsd = null, rank = null, supply = null, symbol = symbol,
    volumeUsd24Hr = null, vwap24Hr = null
)

fun marketDto(
    exchangeId: String? = "binance",
    baseId: String? = "bitcoin",
    baseSymbol: String? = "BTC",
    rank: String? = "1",
    priceUsd: String? = "61123.569999999999708962",
    volumeUsd24Hr: String? = "1711371820.42",
    updated: Long? = 1795466262814L
) = MarketDto(
    baseId = baseId, baseSymbol = baseSymbol, exchangeId = exchangeId, percentExchangeVolume = null,
    priceQuote = null, priceUsd = priceUsd, quoteId = null, quoteSymbol = null, rank = rank,
    tradesCount24Hr = null, updated = updated, volumeUsd24Hr = volumeUsd24Hr
)

fun asset(id: String) = Asset(
    id = id,
    name = "Name $id",
    symbol = "BTC",
    symbolUrl = "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png"
)

fun market(exchange: String = "binance", volume: String = "100") = Market(
    exchangeId = exchange,
    baseId = "bitcoin",
    volumeUsd24Hr = BigDecimal(volume),
    baseSymbol = "BTC",
    symbolUrl = PreviewIconUrlTest,
    rank = "1",
    price = "1",
    updated = ""

)

/** A failed HTTP response (code must be 400 or more). */
fun <T> httpError(code: Int): Response<T> = Response.error(code, ResponseBody.create(null, ""))
