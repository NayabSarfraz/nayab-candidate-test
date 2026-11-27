package com.yoti.android.cryptocurrencychallenge

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository

/** Repository whose answers are set by the test; records how it was called. */
class FakeCoinRepository : CoinRepository {

    /** Answers for successive getAssets calls; the last one repeats. */
    var assetResults: MutableList<Result<List<Asset>>> = mutableListOf(Result.success(emptyList()))
    val requestedAssetLimits = mutableListOf<Int>()
    override suspend fun getAssets(limit: Int): Result<List<Asset>> {
        requestedAssetLimits += limit
        val index = (requestedAssetLimits.size - 1).coerceAtMost(assetResults.lastIndex)
        return assetResults[index]
    }

}
