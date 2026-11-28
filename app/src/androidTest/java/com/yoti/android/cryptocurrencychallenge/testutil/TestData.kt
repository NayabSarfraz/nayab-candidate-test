package com.yoti.android.cryptocurrencychallenge.testutil

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import java.math.BigDecimal

const val PreviewIconUrlTest =
    "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png"

val bitcoin = Asset(id = "bitcoin", name = "Bitcoin", symbol = "BTC", symbolUrl = PreviewIconUrlTest)
val ethereum = Asset(id = "ethereum", name = "Ethereum", symbol = "ETH", symbolUrl = PreviewIconUrlTest)

fun asset(index: Int) = Asset(
    id = "asset$index",
    name = "Name $index",
    symbol = "S$index",
    symbolUrl = PreviewIconUrlTest
)


/** What the (fake) repository returns: values as the API sends them. */
fun binanceMarket() = Market(
    exchangeId = "binance",
    baseId = "bitcoin",
    volumeUsd24Hr = BigDecimal("1000"),
    baseSymbol = "BTC",
    symbolUrl = PreviewIconUrlTest,
    rank = "1",
    price = "60000",
    updated = "1795466262814"
)

/** What the Markets screen receives from the use case: price and date already formatted. */
fun binanceMarketShown() = binanceMarket().copy(price = "$60,000.00", updated = "24/11/2026")
