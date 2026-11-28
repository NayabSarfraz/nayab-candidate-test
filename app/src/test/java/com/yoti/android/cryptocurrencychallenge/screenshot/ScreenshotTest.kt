package com.yoti.android.cryptocurrencychallenge.screenshot

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.feature.assets.AssetsScreen
import com.yoti.android.cryptocurrencychallenge.presentation.feature.assets.PreviewAssets
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketsScreen
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketsUiState
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.PreviewMarket
import com.yoti.android.cryptocurrencychallenge.presentation.theme.AppTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = Application::class)
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val assets = PreviewAssets.map { it.copy(symbolUrl = "") }
    private val idle = LoadState.NotLoading(endOfPaginationReached = false)

    private fun loadStates(refresh: LoadState = idle, append: LoadState = idle) =
        LoadStates(refresh = refresh, prepend = idle, append = append)

    private fun capture(name: String, content: @Composable () -> Unit) {
        compose.setContent { AppTheme { content() } }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("src/test/snapshots/$name.png")
    }

    private fun captureAssets(name: String, data: PagingData<Asset>) = capture(name) {
        AssetsScreen(
            assets = flowOf(data).collectAsLazyPagingItems(),
            onAction = {},
            onAssetClick = {}
        )
    }

    @Test
    fun assetsList() = captureAssets("assets_list", PagingData.from(assets, loadStates()))

    @Test
    fun assetsLoading() = captureAssets(
        "assets_loading",
        PagingData.empty(loadStates(refresh = LoadState.Loading))
    )

    @Test
    fun assetsError() = captureAssets(
        "assets_error",
        PagingData.empty(loadStates(refresh = LoadState.Error(AppError.RateLimited())))
    )

    @Test
    fun assetsRateLimitedWhileScrolling() = captureAssets(
        "assets_rate_limited_at_end",
        PagingData.from(assets, loadStates(append = LoadState.Error(AppError.RateLimited())))
    )

    @Test
    fun marketDetails() = capture("market_details") {
        MarketsScreen(
            uiState = MarketsUiState.Data(PreviewMarket.copy(symbolUrl = "")),
            onAction = {},
            onBackClick = {}
        )
    }
}
