package com.yoti.android.cryptocurrencychallenge.domain.repository

import androidx.paging.PagingData
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Repository whose answers are set by the test; records how it was called. */
class FakeCoinRepository : CoinRepository {

    /** Answers for successive getMarkets calls; the last one repeats. */
    var marketResults: MutableList<Result<List<Market>>> = mutableListOf(Result.success(emptyList()))
    val requestedBaseIds = mutableListOf<String>()
    val requestedLimits = mutableListOf<Int>()

    var assetsRequests = 0

    override fun getAssets(): Flow<PagingData<Asset>> {
        assetsRequests++
        return flowOf(PagingData.empty())
    }

    override suspend fun getMarkets(baseId: String, limit: Int): Result<List<Market>> {
        requestedBaseIds += baseId
        requestedLimits += limit
        val index = (requestedBaseIds.size - 1).coerceAtMost(marketResults.lastIndex)
        return marketResults[index]
    }

}
