package com.yoti.android.cryptocurrencychallenge

import com.yoti.android.cryptocurrencychallenge.data.network.CoinCapService
import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetsApiResponse
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketsApiData
import retrofit2.Response

/** Service whose answers are set by the test; records every request it receives. */
class FakeCoincapService : CoinCapService {

    var assetsHandler: (limit: Int) -> Response<AssetsApiResponse> =
        { Response.success(AssetsApiResponse(emptyList(), 0L)) }


    val assetCalls = mutableListOf<Int>()

    override suspend fun getAssets(limit: Int): Response<AssetsApiResponse> {
        assetCalls += limit
        return assetsHandler(limit)
    }

    override suspend fun getMarkets(): MarketsApiData {
        return MarketsApiData(emptyList(),0L)
    }

}
