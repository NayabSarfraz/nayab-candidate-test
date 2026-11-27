package com.yoti.android.cryptocurrencychallenge.domain.repository

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market


interface CoinRepository {
    suspend fun getAssets(limit: Int): Result<List<Asset>>
    suspend fun getMarkets(baseId: String, limit: Int): Result<List<Market>>
}
