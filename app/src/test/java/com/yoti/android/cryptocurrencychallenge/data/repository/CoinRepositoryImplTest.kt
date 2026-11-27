package com.yoti.android.cryptocurrencychallenge.data.repository

import com.yoti.android.cryptocurrencychallenge.data.network.ErrorHandler
import com.yoti.android.cryptocurrencychallenge.data.network.FakeCoincapService
import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetsApiResponse
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketsApiResponse
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.testutil.assetDto
import com.yoti.android.cryptocurrencychallenge.testutil.httpError
import com.yoti.android.cryptocurrencychallenge.testutil.marketDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class CoinRepositoryImplTest {

    private val service = FakeCoincapService()
    private val repository = CoinRepositoryImpl(service, ErrorHandler())

    @Test
    fun `assets success maps the rows and drops invalid ones`() = runBlocking {
        service.assetsHandler = {
            Response.success(
                AssetsApiResponse(
                    listOf(
                        assetDto("bitcoin"),
                        assetDto(null),
                        assetDto("ethereum")
                    ), 0L
                )
            )
        }

        val result = repository.getAssets(20)

        assertEquals(listOf("bitcoin", "ethereum"), result.getOrThrow().map { it.id })
    }

    @Test
    fun `assets passes the limit to the service`() = runBlocking {
        repository.getAssets(20)

        assertEquals(listOf(20), service.assetCalls)
    }

    @Test
    fun `assets null data gives an empty list`() = runBlocking {
        service.assetsHandler = { Response.success(AssetsApiResponse(null, null)) }

        assertEquals(emptyList<Any>(), repository.getAssets(20).getOrThrow())
    }

    @Test
    fun `assets rate limit gives a RateLimited failure`() = runBlocking {
        service.assetsHandler = { httpError(429) }

        assertTrue(repository.getAssets(20).exceptionOrNull() is AppError.RateLimited)
    }

    @Test
    fun `assets response without a body is Unexpected`() = runBlocking {
        service.assetsHandler = { Response.success<AssetsApiResponse>(null) }

        assertTrue(repository.getAssets(20).exceptionOrNull() is AppError.Unexpected)
    }

    @Test
    fun `assets IOException gives a Network failure`() = runBlocking {
        service.assetsHandler = { throw IOException("offline") }

        assertTrue(repository.getAssets(20).exceptionOrNull() is AppError.Network)
    }

    @Test
    fun `assets cancellation is rethrown, not turned into a failure`() = runBlocking {
        service.assetsHandler = { throw CancellationException("cancelled") }

        try {
            repository.getAssets(20)
            fail("CancellationException should have propagated")
        } catch (expected: CancellationException) {
            // coroutines must be able to cancel
        }
    }

    @Test
    fun `markets success maps the rows and drops invalid ones`() = runBlocking {
        service.marketsHandler = { _, _ ->
            Response.success(
                MarketsApiResponse(
                    listOf(
                        marketDto(exchangeId = "binance"),
                        marketDto(exchangeId = null),
                        marketDto(exchangeId = "okx")
                    ),
                    0L
                )
            )
        }

        val result = repository.getMarkets("bitcoin", 100)

        assertEquals(listOf("binance", "okx"), result.getOrThrow().map { it.exchangeId })
    }

    @Test
    fun `markets passes the base id and limit to the service`() = runBlocking {
        repository.getMarkets("ethereum", 100)

        assertEquals(listOf("ethereum" to 100), service.marketCalls)
    }

    @Test
    fun `markets failed response gives a typed failure`() = runBlocking {
        service.marketsHandler = { _, _ -> httpError(429) }

        assertTrue(repository.getMarkets("bitcoin", 100).exceptionOrNull() is AppError.RateLimited)
    }



}
