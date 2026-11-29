package com.yoti.android.cryptocurrencychallenge.presentation.util

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import java.math.BigDecimal

private const val PreviewIconUrl = "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png"

internal val PreviewAssets = listOf(
    Asset(id = "bitcoin", name = "Bitcoin", symbol = "BTC", symbolUrl = PreviewIconUrl),
    Asset(id = "ethereum", name = "Ethereum", symbol = "ETH", symbolUrl = PreviewIconUrl),
    Asset(id = "tether", name = "Tether USDt", symbol = "USDT", symbolUrl = PreviewIconUrl)
)

internal val PreviewMarket = Market(
    exchangeId = "binance",
    baseId = "bitcoin",
    volumeUsd24Hr = BigDecimal.ZERO,
    baseSymbol = "BTC",
    symbolUrl = PreviewIconUrl,
    rank = "1",
    price = "\$61,534.24",
    updated = "23/11/2026"
)
