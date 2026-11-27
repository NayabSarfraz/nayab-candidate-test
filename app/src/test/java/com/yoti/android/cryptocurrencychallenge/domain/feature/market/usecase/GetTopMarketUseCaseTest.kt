package com.yoti.android.cryptocurrencychallenge.domain.feature.market.usecase

import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import com.yoti.android.cryptocurrencychallenge.domain.repository.FakeCoinRepository
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.testutil.PreviewIconUrlTest
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertSame
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.util.TimeZone


class GetTopMarketUseCaseTest {

    private val repository = FakeCoinRepository()
    private val useCase = GetTopMarketUseCase(repository)

    private val originalTimeZone = TimeZone.getDefault()

    // The date is formatted in the device time zone: pin it so the test gives the same result everywhere.
    @Before
    fun setUp() = TimeZone.setDefault(TimeZone.getTimeZone("UTC"))

    @After
    fun tearDown() = TimeZone.setDefault(originalTimeZone)

    private fun market(
        exchangeId: String,
        volume: String,
        price: String = "1",
        updated: String = "1795466262814"
    ) = Market(
        exchangeId = exchangeId,
        baseId = "bitcoin",
        volumeUsd24Hr = BigDecimal(volume),
        baseSymbol = "BTC",
        symbolUrl = PreviewIconUrlTest,
        rank = "1",
        price = price,
        updated = updated
    )

    @Test
    fun `picks the market with the highest volume, not the first or last`() = runBlocking {
        repository.marketResults = mutableListOf(
            Result.success(
                listOf(
                    market("small", volume = "9"),
                    market("biggest", volume = "100"),
                    market("last", volume = "20")
                )
            )
        )

        assertEquals("biggest", useCase("bitcoin").getOrThrow()?.exchangeId)
    }

    @Test
    fun `formats the price and date of the top market`() = runBlocking {
        repository.marketResults = mutableListOf(
            Result.success(
                listOf(
                    market(
                        "binance",
                        volume = "5",
                        price = "61534.236",
                        updated = "1795466262814"
                    )
                )
            )
        )

        val top = useCase("bitcoin").getOrThrow()

        assertEquals("$61,534.24", top?.price)
        assertEquals("23/11/2026", top?.updated)
    }

    @Test
    fun `unreadable price or date become empty text`() = runBlocking {
        repository.marketResults = mutableListOf(
            Result.success(listOf(market("binance", volume = "5", price = "", updated = "")))
        )

        val top = useCase("bitcoin").getOrThrow()

        assertEquals("", top?.price)
        assertEquals("", top?.updated)
    }

    @Test
    fun `no markets succeeds with null`() = runBlocking {
        repository.marketResults = mutableListOf(Result.success(emptyList()))

        assertNull(useCase("bitcoin").getOrThrow())
    }

    @Test
    fun `a repository failure is passed through`() = runBlocking {
        val error = AppError.Network()
        repository.marketResults = mutableListOf(Result.failure(error))

        assertSame(error, useCase("bitcoin").exceptionOrNull())
    }

    @Test
    fun `asks the repository for the asset and the page size`() = runBlocking {
        useCase("ethereum")

        assertEquals(listOf("ethereum"), repository.requestedBaseIds)
        assertEquals(listOf(GetTopMarketUseCase.MARKETS_LIMIT), repository.requestedLimits)
    }
}