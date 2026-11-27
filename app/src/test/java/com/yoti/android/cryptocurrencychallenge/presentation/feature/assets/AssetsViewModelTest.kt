package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import app.cash.turbine.test
import com.yoti.android.cryptocurrencychallenge.MainDispatcherRule
import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.usecase.GetAssetListUseCase
import com.yoti.android.cryptocurrencychallenge.domain.repository.FakeCoinRepository
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.util.UiText
import com.yoti.android.cryptocurrencychallenge.testutil.asset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AssetsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeCoinRepository()

    private fun viewModel() = AssetsViewModel(GetAssetListUseCase(repository))

    @Test
    fun `starts Loading and then shows the assets`() = runTest {
        val assets = listOf(asset("bitcoin"), asset("ethereum"))
        repository.assetResults = mutableListOf(Result.success(assets))

        viewModel().uiState.test {
            assertEquals(AssetsUiState.Loading, awaitItem())
            assertEquals(AssetsUiState.Content(assets), awaitItem())
        }
    }

    @Test
    fun `an empty answer shows an empty Content`() = runTest {
        repository.assetResults = mutableListOf(Result.success(emptyList()))

        viewModel().uiState.test {
            assertEquals(AssetsUiState.Loading, awaitItem())
            assertEquals(AssetsUiState.Content(emptyList()), awaitItem())
        }
    }

    @Test
    fun `a failure shows Error with the matching message`() = runTest {
        repository.assetResults = mutableListOf(Result.failure(AppError.RateLimited()))

        viewModel().uiState.test {
            assertEquals(AssetsUiState.Loading, awaitItem())
            val error = awaitItem() as AssetsUiState.Error
            assertEquals(R.string.error_rate_limited_message, (error.message as UiText.StringResource).id)
        }
    }

    @Test
    fun `Retry goes back to Loading and reloads`() = runTest {
        val assets = listOf(asset("bitcoin"))
        repository.assetResults = mutableListOf(
            Result.failure(AppError.Network()),
            Result.success(assets)
        )
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals(AssetsUiState.Loading, awaitItem())
            assertTrue(awaitItem() is AssetsUiState.Error)

            viewModel.onAction(AssetsUiAction.Retry)

            assertEquals(AssetsUiState.Loading, awaitItem())
            assertEquals(AssetsUiState.Content(assets), awaitItem())
        }
        assertEquals(2, repository.requestedAssetLimits.size)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loads once on creation, with a limit of 20`() = runTest {
        viewModel()

        advanceUntilIdle()

        assertEquals(listOf(20), repository.requestedAssetLimits)
    }
}
