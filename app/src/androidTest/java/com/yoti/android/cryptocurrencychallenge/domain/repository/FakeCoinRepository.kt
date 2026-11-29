package com.yoti.android.cryptocurrencychallenge.domain.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject
import javax.inject.Singleton

/** Replaces the real repository in the instrumented tests: answers set by the test. */
@Singleton
class FakeCoinRepository @Inject constructor() : CoinRepository {

    @Volatile
    var assets: List<Asset> = emptyList()

    /** When set, loading the assets from [assetsErrorFromOffset] on fails with it. */
    @Volatile
    var assetsError: Throwable? = null

    @Volatile
    var assetsErrorFromOffset: Int = 0

    @Volatile
    var marketResult: Result<List<Market>> = Result.success(emptyList())

    /** The offset of every assets page that was requested. */
    val assetsRequests = CopyOnWriteArrayList<Int>()
    val marketBaseIds = CopyOnWriteArrayList<String>()

    override fun getAssets(): Flow<PagingData<Asset>> {
        val config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false
        )
        return Pager(config) { AssetsPages() }.flow
    }

    override suspend fun getMarkets(baseId: String, limit: Int): Result<List<Market>> {
        marketBaseIds += baseId
        return marketResult
    }

    private inner class AssetsPages : PagingSource<Int, Asset>() {

        override fun getRefreshKey(state: PagingState<Int, Asset>): Int? = null

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Asset> {
            val offset = params.key ?: 0
            assetsRequests += offset
            val error = assetsError
            if (error != null && offset >= assetsErrorFromOffset) return LoadResult.Error(error)
            val page = assets.drop(offset).take(params.loadSize)
            val nextOffset = offset + page.size
            return LoadResult.Page(page, null, if (nextOffset < assets.size) nextOffset else null)
        }
    }

    private companion object {
        const val PAGE_SIZE = 20
        const val PREFETCH_DISTANCE = 5
    }
}
