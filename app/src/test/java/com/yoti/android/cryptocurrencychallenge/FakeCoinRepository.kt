package com.yoti.android.cryptocurrencychallenge

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository

/** Repository whose answers are set by the test; records how it was called. */
class FakeCoinRepository : CoinRepository {

    /** Answers for successive getAssets calls; the last one repeats. */
    var assetResults: MutableList<Result<List<Asset>>> = mutableListOf(Result.success(emptyList()))
    val requestedAssetLimits = mutableListOf<Int>()

    /** Answers for successive getMarkets calls; the last one repeats. */
    var marketResults: MutableList<Result<List<Market>>> = mutableListOf(Result.success(emptyList()))
    val requestedBaseIds = mutableListOf<String>()
    val requestedLimits = mutableListOf<Int>()

    override suspend fun getAssets(limit: Int): Result<List<Asset>> {
        requestedAssetLimits += limit
        val index = (requestedAssetLimits.size - 1).coerceAtMost(assetResults.lastIndex)
        return assetResults[index]
    }
    override suspend fun getMarkets(baseId: String, limit: Int): Result<List<Market>> {
        requestedBaseIds += baseId
        requestedLimits += limit
        val index = (requestedBaseIds.size - 1).coerceAtMost(marketResults.lastIndex)
        return marketResults[index]
    }

}
