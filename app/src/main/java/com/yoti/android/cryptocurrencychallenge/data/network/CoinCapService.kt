package com.yoti.android.cryptocurrencychallenge.data.network

import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetsApiResponse
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketsApiData
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query


interface CoinCapService {
    @GET("assets")
    suspend fun getAssets(
        @Query("limit") limit: Int
    ): Response<AssetsApiResponse>

    @GET("markets")
    suspend fun getMarkets(): MarketsApiData
}