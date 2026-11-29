package com.yoti.android.cryptocurrencychallenge.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.yoti.android.cryptocurrencychallenge.data.network.CoinCapService
import com.yoti.android.cryptocurrencychallenge.data.network.ErrorHandler
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.toMarket
import com.yoti.android.cryptocurrencychallenge.data.paging.AssetsPagingSource
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market

import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class CoinRepositoryImpl @Inject constructor(
    private val service: CoinCapService,
    private val errorHandler: ErrorHandler
) : CoinRepository {

    override fun getAssets(): Flow<PagingData<Asset>> {
        val config = PagingConfig(
            pageSize = ASSETS_PAGE_SIZE,
            initialLoadSize = ASSETS_PAGE_SIZE,
            prefetchDistance = ASSETS_PREFETCH_DISTANCE,
            enablePlaceholders = false
        )
        return Pager(config) { AssetsPagingSource(service, errorHandler) }.flow
    }

    override suspend fun getMarkets(baseId: String, limit: Int): Result<List<Market>> {
        return try {
            val response = service.getMarkets(baseId, limit)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data.orEmpty().mapNotNull { it.toMarket() })
            } else {
                Result.failure(errorHandler.handle(response))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(errorHandler.handle(exception))
        }
    }

    private companion object {
        const val ASSETS_PAGE_SIZE = 20
        const val ASSETS_PREFETCH_DISTANCE = 5
    }
}
