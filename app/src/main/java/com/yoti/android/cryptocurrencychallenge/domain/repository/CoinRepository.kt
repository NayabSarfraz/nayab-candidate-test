package com.yoti.android.cryptocurrencychallenge.domain.repository

import androidx.paging.PagingData
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import kotlinx.coroutines.flow.Flow


interface CoinRepository {
    fun getAssets(): Flow<PagingData<Asset>>
    suspend fun getMarkets(baseId: String, limit: Int): Result<List<Market>>
}
