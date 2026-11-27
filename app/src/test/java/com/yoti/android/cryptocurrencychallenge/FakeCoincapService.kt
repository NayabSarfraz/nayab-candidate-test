package com.yoti.android.cryptocurrencychallenge

import com.yoti.android.cryptocurrencychallenge.data.network.CoinCapService
import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetsApiResponse
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketsApiResponse
import retrofit2.Response

/** Service whose answers are set by the test; records every request it receives. */
class FakeCoincapService : CoinCapService {

    var assetsHandler: (limit: Int) -> Response<AssetsApiResponse> =
        { Response.success(AssetsApiResponse(emptyList(), 0L)) }

    var marketsHandler: (baseId: String, limit: Int) -> Response<MarketsApiResponse> =
        { _, _ -> Response.success(MarketsApiResponse(emptyList(), 0L)) }

    val assetCalls = mutableListOf<Int>()
    val marketCalls = mutableListOf<Pair<String, Int>>()

    override suspend fun getAssets(limit: Int): Response<AssetsApiResponse> {
        assetCalls += limit
        return assetsHandler(limit)
    }

    override suspend fun getMarkets(baseId: String, limit: Int): Response<MarketsApiResponse> {
        marketCalls += baseId to limit
        return marketsHandler(baseId, limit)
    }
}
