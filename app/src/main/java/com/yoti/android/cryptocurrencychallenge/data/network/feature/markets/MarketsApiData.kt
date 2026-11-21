package com.yoti.android.cryptocurrencychallenge.data.network.feature.markets


import com.google.gson.annotations.SerializedName

data class MarketsApiData(
        @SerializedName("data")
        val marketData: List<MarketData>?,
        @SerializedName("timestamp")
        val timestamp: Long?
)