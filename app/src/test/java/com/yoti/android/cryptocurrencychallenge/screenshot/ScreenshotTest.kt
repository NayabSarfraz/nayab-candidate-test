package com.yoti.android.cryptocurrencychallenge.screenshot

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.feature.assets.AssetsScreen
import com.yoti.android.cryptocurrencychallenge.presentation.feature.assets.AssetsUiState
import com.yoti.android.cryptocurrencychallenge.presentation.feature.assets.PreviewAssets
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketsScreen
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketsUiState
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.PreviewMarket
import com.yoti.android.cryptocurrencychallenge.presentation.theme.AppTheme
import com.yoti.android.cryptocurrencychallenge.presentation.util.asUiText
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

    private fun capture(name: String, content: @Composable () -> Unit) {
        compose.setContent { AppTheme { content() } }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("src/test/snapshots/$name.png")
    }

    @Test
    fun assetsList() = capture("assets_list") {
        AssetsScreen(uiState = AssetsUiState.Content(assets), onAction = {}, onAssetClick = {})
    }

    @Test
    fun assetsLoading() = capture("assets_loading") {
        AssetsScreen(uiState = AssetsUiState.Loading, onAction = {}, onAssetClick = {})
    }

    @Test
    fun assetsError() = capture("assets_error") {
        AssetsScreen(
            uiState = AssetsUiState.Error(AppError.RateLimited().asUiText()),
            onAction = {},
            onAssetClick = {}
        )
    }

    @Test
    fun marketDetails() = capture("market_details") {
        MarketsScreen(
            uiState = MarketsUiState.Data(PreviewMarket.copy(symbolUrl = "")),
            onAction = {},
            onBackClick = {}
        )
    }
}
