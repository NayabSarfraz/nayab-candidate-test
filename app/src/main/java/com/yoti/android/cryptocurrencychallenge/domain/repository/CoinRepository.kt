package com.yoti.android.cryptocurrencychallenge.domain.repository

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset


interface CoinRepository {
    suspend fun getAssets(limit: Int): Result<List<Asset>>
}
