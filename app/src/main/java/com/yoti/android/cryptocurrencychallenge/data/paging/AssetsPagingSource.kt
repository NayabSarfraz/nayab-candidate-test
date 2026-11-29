package com.yoti.android.cryptocurrencychallenge.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.yoti.android.cryptocurrencychallenge.data.network.CoinCapService
import com.yoti.android.cryptocurrencychallenge.data.network.ErrorHandler
import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.toAsset
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import kotlin.coroutines.cancellation.CancellationException

class AssetsPagingSource(
    private val service: CoinCapService,
    private val errorHandler: ErrorHandler
) : PagingSource<Int, Asset>() {

    override fun getRefreshKey(state: PagingState<Int, Asset>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Asset> {
        val offset = params.key ?: 0
        return try {
            val response = service.getAssets(limit = params.loadSize, offset = offset)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val rows = body.data.orEmpty()
                LoadResult.Page(
                    data = rows.mapNotNull { it.toAsset() },
                    prevKey = null,
                    nextKey = if (rows.size < params.loadSize) null else offset + rows.size
                )
            } else {
                LoadResult.Error(errorHandler.handle(response))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            LoadResult.Error(errorHandler.handle(exception))
        }
    }
}
