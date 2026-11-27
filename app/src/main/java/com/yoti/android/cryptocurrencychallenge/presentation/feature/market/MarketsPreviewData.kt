package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import java.math.BigDecimal

private const val PreviewIconUrl =
    "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png"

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
