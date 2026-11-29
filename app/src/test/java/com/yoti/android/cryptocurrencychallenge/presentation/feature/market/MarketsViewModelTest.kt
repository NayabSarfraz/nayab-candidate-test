package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.yoti.android.cryptocurrencychallenge.MainDispatcherRule
import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.usecase.GetTopMarketUseCase
import com.yoti.android.cryptocurrencychallenge.domain.repository.FakeCoinRepository
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.util.UiText
import com.yoti.android.cryptocurrencychallenge.testutil.market
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test


class MarketsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeCoinRepository()

    private fun viewModel(baseId: String = "bitcoin") = MarketsViewModel(
        savedStateHandle = SavedStateHandle(mapOf(MarketsArgs.BASE_ID to baseId)),
        getTopMarket = GetTopMarketUseCase(repository)
    )

    @Test
    fun `starts Loading and then shows the top market`() = runTest {
        val top = market(exchange = "top", volume = "500")
        repository.marketResults = mutableListOf(Result.success(listOf(market(volume = "1"), top)))

        viewModel().uiState.test {
            assertEquals(MarketsUiState.Loading, awaitItem())
            assertEquals("top", (awaitItem() as MarketsUiState.Data).market.exchangeId)
        }
    }

    @Test
    fun `an asset without markets shows Empty`() = runTest {
        repository.marketResults = mutableListOf(Result.success(emptyList()))

        viewModel().uiState.test {
            assertEquals(MarketsUiState.Loading, awaitItem())
            assertEquals(MarketsUiState.Empty, awaitItem())
        }
    }

    @Test
    fun `a failure shows Error with the matching message`() = runTest {
        repository.marketResults = mutableListOf(Result.failure(AppError.RateLimited()))

        viewModel().uiState.test {
            assertEquals(MarketsUiState.Loading, awaitItem())
            val error = awaitItem() as MarketsUiState.Error
            assertEquals(
                R.string.error_rate_limited_message,
                (error.message as UiText.StringResource).id
            )
        }
    }

    @Test
    fun `Retry goes back to Loading and reloads`() = runTest {
        val top = market(exchange = "top")
        repository.marketResults = mutableListOf(
            Result.failure(AppError.Network()),
            Result.success(listOf(top))
        )
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals(MarketsUiState.Loading, awaitItem())
            assertTrue(awaitItem() is MarketsUiState.Error)

            viewModel.onAction(MarketsUiAction.Retry)

            assertEquals(MarketsUiState.Loading, awaitItem())
            assertEquals("top", (awaitItem() as MarketsUiState.Data).market.exchangeId)
        }
        assertEquals(2, repository.requestedBaseIds.size)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `requests the markets of the base id it was given`() = runTest {
        viewModel(baseId = "ethereum")

        advanceUntilIdle()

        assertEquals(listOf("ethereum"), repository.requestedBaseIds)
    }

    @Test
    fun `a missing base id argument fails fast with a clear message`() {
        val error = assertThrows(IllegalStateException::class.java) {
            MarketsViewModel(SavedStateHandle(), GetTopMarketUseCase(repository))
        }

        assertTrue(error.message!!.contains(MarketsArgs.BASE_ID))
    }
}