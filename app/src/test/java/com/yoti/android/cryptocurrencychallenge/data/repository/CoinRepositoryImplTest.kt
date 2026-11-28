package com.yoti.android.cryptocurrencychallenge.data.repository

import com.yoti.android.cryptocurrencychallenge.data.network.ErrorHandler
import com.yoti.android.cryptocurrencychallenge.data.network.FakeCoincapService
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.MarketsApiResponse
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.testutil.httpError
import com.yoti.android.cryptocurrencychallenge.testutil.marketDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class CoinRepositoryImplTest {

    private val service = FakeCoincapService()
    private val repository = CoinRepositoryImpl(service, ErrorHandler())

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
