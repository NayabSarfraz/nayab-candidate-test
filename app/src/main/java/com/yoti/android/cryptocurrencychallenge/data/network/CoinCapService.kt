package com.yoti.android.cryptocurrencychallenge.data.network

import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetsApiResponse
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketsApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query


interface CoinCapService {
    @GET("assets")
    suspend fun getAssets(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): Response<AssetsApiResponse>

    @GET("markets")
    suspend fun getMarkets(
        @Query("baseId") baseId: String,
        @Query("limit") limit: Int
    ): Response<MarketsApiResponse>
}