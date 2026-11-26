package com.yoti.android.cryptocurrencychallenge.data.network

import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetsApiData
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketsApiData
import retrofit2.http.GET


interface CoinCapService {
    @GET("assets")
    suspend fun getAssets(): AssetsApiData

    @GET("markets")
    suspend fun getMarkets(): MarketsApiData
}