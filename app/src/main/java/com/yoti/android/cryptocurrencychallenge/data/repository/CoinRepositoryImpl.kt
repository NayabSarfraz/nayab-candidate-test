package com.yoti.android.cryptocurrencychallenge.data.repository

import com.yoti.android.cryptocurrencychallenge.data.network.CoinCapService
import com.yoti.android.cryptocurrencychallenge.data.network.ErrorHandler
import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.toAsset
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.toMarket
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market

import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class CoinRepositoryImpl @Inject constructor(
    private val service: CoinCapService,
    private val errorHandler: ErrorHandler
) : CoinRepository {

    override suspend fun getAssets(limit: Int): Result<List<Asset>> {
        return try {
            val response = service.getAssets(limit)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data.orEmpty().mapNotNull { it.toAsset() })
            } else {
                Result.failure(errorHandler.handle(response))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(errorHandler.handle(e))
        }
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(errorHandler.handle(e))
        }
    }
}
