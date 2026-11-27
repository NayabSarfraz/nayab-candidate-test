package com.yoti.android.cryptocurrencychallenge

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject
import javax.inject.Singleton

/** Replaces the real repository in the instrumented tests: answers set by the test. */
@Singleton
class FakeCoinRepository @Inject constructor() : CoinRepository {

    @Volatile
    var assets: List<Asset> = emptyList()

    /** When set, getAssets fails with it instead of returning [assets]. */
    @Volatile
    var assetsError: Throwable? = null


    val assetsRequests = CopyOnWriteArrayList<Int>()

    override suspend fun getAssets(limit: Int): Result<List<Asset>> {
        assetsRequests += limit
        return assetsError?.let { Result.failure(it) } ?: Result.success(assets)
    }

    override suspend fun getMarkets(baseId: String, limit: Int): Result<List<Market>> =
        Result.success(emptyList())

}
