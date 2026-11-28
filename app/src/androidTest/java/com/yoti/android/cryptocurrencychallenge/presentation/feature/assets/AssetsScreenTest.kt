package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.testutil.bitcoin
import com.yoti.android.cryptocurrencychallenge.testutil.ethereum
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test


class AssetsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<AssetsUiAction>()
    private val clicked = mutableListOf<Asset>()
    private val idle = LoadState.NotLoading(endOfPaginationReached = false)

    private fun loadStates(refresh: LoadState = idle, append: LoadState = idle) =
        LoadStates(refresh = refresh, prepend = idle, append = append)

    private fun show(assets: PagingData<Asset>) {
        compose.setContent {
            MaterialTheme {
                AssetsScreen(
                    assets = flowOf(assets).collectAsLazyPagingItems(),
                    onAction = { actions += it },
                    onAssetClick = { clicked += it }
                )
            }
        }
    }

    @Test
    fun contentShowsTheAssetsAndReportsClicks() {
        show(PagingData.from(listOf(bitcoin, ethereum), loadStates()))

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithText("Ethereum").assertIsDisplayed()
        compose.onNodeWithText("Ethereum").performClick()

        assertEquals(listOf(ethereum), clicked)
    }

    @Test
    fun loadingShowsThePlaceholdersOnly() {
        show(PagingData.empty(loadStates(refresh = LoadState.Loading)))

        compose.onNodeWithContentDescription("Loading Assets Listing").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun aFirstLoadFailureShowsTheMessageAndRetryOnly() {
        show(PagingData.empty(loadStates(refresh = LoadState.Error(AppError.Network()))))

        compose.onNodeWithText("Can't reach the server. Check your connection and try again.").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed()
        compose.onNodeWithContentDescription("Loading Assets Listing").assertDoesNotExist()
    }

    @Test
    fun retryAfterAFirstLoadFailureSendsTheRetryAction() {
        show(PagingData.empty(loadStates(refresh = LoadState.Error(AppError.Network()))))

        compose.onNodeWithText("Retry").performClick()

        assertEquals(listOf(AssetsUiAction.Retry), actions)
    }

    @Test
    fun loadingTheNextPageShowsASpinnerBelowTheAssets() {
        show(PagingData.from(listOf(bitcoin), loadStates(append = LoadState.Loading)))

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithContentDescription("Loading more assets").assertIsDisplayed()
    }

    @Test
    fun aRateLimitOnTheNextPageKeepsTheAssetsAndShowsTheMessageWithRetry() {
        show(
            PagingData.from(
                listOf(bitcoin, ethereum),
                loadStates(append = LoadState.Error(AppError.RateLimited()))
            )
        )

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithText("Ethereum").assertIsDisplayed()
        compose.onNodeWithText("The service is limiting requests right now. Wait a moment and try again.")
            .assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed()
        compose.onNodeWithContentDescription("Loading Assets Listing").assertDoesNotExist()
    }
}
