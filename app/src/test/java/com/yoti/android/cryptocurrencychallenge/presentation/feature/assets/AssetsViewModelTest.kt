package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import com.yoti.android.cryptocurrencychallenge.MainDispatcherRule
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.usecase.GetAssetListUseCase
import com.yoti.android.cryptocurrencychallenge.domain.repository.FakeCoinRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AssetsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule(UnconfinedTestDispatcher())

    private val repository = FakeCoinRepository()
    private fun viewModel() = AssetsViewModel(GetAssetListUseCase(repository))

    @Test
    fun `starts loading the assets once`() = runTest {
        val viewModel = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.assets.collect { } }

        assertEquals(1, repository.assetsRequests)
    }

    @Test
    fun `Retry starts loading the assets again`() = runTest {
        val viewModel = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.assets.collect { } }

        viewModel.onAction(AssetsUiAction.Retry)
        testScheduler.runCurrent()

        assertEquals(2, repository.assetsRequests)
    }
}
