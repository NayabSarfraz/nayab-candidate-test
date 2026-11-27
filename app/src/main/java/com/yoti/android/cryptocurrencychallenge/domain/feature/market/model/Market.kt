package com.yoti.android.cryptocurrencychallenge.domain.feature.market.model

import java.math.BigDecimal

data class Market(
    val exchangeId: String,
    val baseId: String,
    val volumeUsd24Hr: BigDecimal,
    val baseSymbol: String,
    val symbolUrl: String,
    val rank: String,
    val price: String,
    val updated: String
)
