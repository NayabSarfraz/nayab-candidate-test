package com.yoti.android.cryptocurrencychallenge.data.network

import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetsApiResponse
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketsApiResponse
import retrofit2.Response

/** Service whose answers are set by the test; records every request it receives. */
class FakeCoincapService : CoinCapService {

    var assetsHandler: (limit: Int, offset: Int) -> Response<AssetsApiResponse> =
        { _, _ -> Response.success(AssetsApiResponse(emptyList(), 0L)) }

    var marketsHandler: (baseId: String, limit: Int) -> Response<MarketsApiResponse> =
        { _, _ -> Response.success(MarketsApiResponse(emptyList(), 0L)) }

    val assetCalls = mutableListOf<Pair<Int, Int>>()
    val marketCalls = mutableListOf<Pair<String, Int>>()

    override suspend fun getAssets(limit: Int, offset: Int): Response<AssetsApiResponse> {
        assetCalls += limit to offset
        return assetsHandler(limit, offset)
    }

    override suspend fun getMarkets(baseId: String, limit: Int): Response<MarketsApiResponse> {
        marketCalls += baseId to limit
        return marketsHandler(baseId, limit)
    }
}
