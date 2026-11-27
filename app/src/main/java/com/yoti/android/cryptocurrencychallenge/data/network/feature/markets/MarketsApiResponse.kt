package com.yoti.android.cryptocurrencychallenge.data.network.feature.markets



data class MarketsApiResponse(
    val data: List<MarketDto>?,
    val timestamp: Long?
)
