package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.presentation.util.UiText
import com.yoti.android.cryptocurrencychallenge.testutil.bitcoin
import com.yoti.android.cryptocurrencychallenge.testutil.ethereum
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test


class AssetsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<AssetsUiAction>()
    private val clicked = mutableListOf<Asset>()

    private fun show(state: AssetsUiState) {
        compose.setContent {
            MaterialTheme {
                AssetsScreen(uiState = state, onAction = { actions += it }, onAssetClick = { clicked += it })
            }
        }
    }

    @Test
    fun contentShowsTheAssetsAndReportsClicks() {
        show(AssetsUiState.Content(listOf(bitcoin, ethereum)))

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithText("Ethereum").assertIsDisplayed()
        compose.onNodeWithText("Ethereum").performClick()

        assertEquals(listOf(ethereum), clicked)
    }


    @Test
    fun loadingShowsThePlaceholdersOnly() {
        show(AssetsUiState.Loading)

        compose.onNodeWithContentDescription("Loading Assets Listing").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun errorShowsTheMessageAndRetryOnly() {
        show(AssetsUiState.Error(UiText.DynamicString("Boom")))

        compose.onNodeWithText("Boom").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed()
        compose.onNodeWithContentDescription("Loading Assets Listing").assertDoesNotExist()
    }

}
