package com.yoti.android.cryptocurrencychallenge.presentation.feature.markets

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yoti.android.cryptocurrencychallenge.data.util.GENERIC_COIN_ICON_URL
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketDetails
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketHeader
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketsScreen
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketsUiAction
import com.yoti.android.cryptocurrencychallenge.presentation.feature.market.MarketsUiState
import com.yoti.android.cryptocurrencychallenge.presentation.util.asUiText
import com.yoti.android.cryptocurrencychallenge.testutil.PreviewIconUrlTest
import com.yoti.android.cryptocurrencychallenge.testutil.binanceMarketShown
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MarketsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<MarketsUiAction>()
    private var backClicks = 0

    private fun show(state: MarketsUiState) {
        compose.setContent {
            MaterialTheme {
                MarketsScreen(
                    uiState = state,
                    onAction = { actions += it },
                    onBackClick = { backClicks++ })
            }
        }
    }

    @Test
    fun alwaysShowsTheToolbarWithABackButton() {
        show(MarketsUiState.Loading)

        compose.onNodeWithText("Markets").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backClicks)
    }

    @Test
    fun loadingShowsThePlaceholderAndNoError() {
        show(MarketsUiState.Loading)

        compose.onNodeWithContentDescription("Loading Market").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun dataShowsTheHeaderAndTheMarketDetails() {
        show(MarketsUiState.Data(binanceMarketShown()))

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithText("Binance").assertIsDisplayed()
        compose.onNodeWithContentDescription("Loading Market").assertDoesNotExist()
    }

    @Test
    fun emptyShowsNoMarketsFoundWithoutRetry() {
        show(MarketsUiState.Empty)

        compose.onNodeWithText("No markets found").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun errorShowsTheMessageAndRetrySendsTheAction() {
        show(MarketsUiState.Error(AppError.Server(503).asUiText()))

        compose.onNodeWithText("The service is having problems right now. Please try again in a moment.")
            .assertIsDisplayed()
        compose.onNodeWithText("Retry").performClick()

        assertEquals(listOf(MarketsUiAction.Retry), actions)
    }

    @Test
    fun showsExchangePriceRankAndDate() {
        compose.setContent { MaterialTheme { MarketDetails(market = binanceMarketShown()) } }

        compose.onNodeWithText("Binance").assertIsDisplayed() // capitalized
        compose.onNodeWithText("$60,000.00").assertIsDisplayed()
        compose.onNodeWithText("Rank").assertIsDisplayed()
        compose.onNodeWithText("#1").assertIsDisplayed()
        compose.onNodeWithText("Updated").assertIsDisplayed()
        compose.onNodeWithText("24/11/2026").assertIsDisplayed()
    }

    @Test
    fun headerShowsTheCapitalizedBaseIdAndTheSymbol() {
        compose.setContent { MaterialTheme { MarketHeader(baseId = "bitcoin", baseSymbol = "BTC", symbolUrl = PreviewIconUrlTest) } }

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithText("BTC").assertIsDisplayed()
    }

    @Test
    fun headerWithoutASymbolShowsOnlyTheName() {
        compose.setContent { MaterialTheme { MarketHeader(baseId = "bitcoin", baseSymbol = "", symbolUrl = GENERIC_COIN_ICON_URL) } }

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithText("BTC").assertDoesNotExist()
    }

    @Test
    fun blankPriceRankAndDateShowTheUnavailableDash() {
        compose.setContent {
            MaterialTheme {
                MarketDetails(market = binanceMarketShown().copy(price = "", rank = "", updated = ""))
            }
        }

        compose.onAllNodesWithText("—").assertCountEquals(3)
    }
}
