package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.yoti.android.cryptocurrencychallenge.testutil.bitcoin
import org.junit.Rule
import org.junit.Test


class AssetListItemTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsTheNameAndTheSymbol() {
        compose.setContent { MaterialTheme { AssetListItem(asset = bitcoin, onClick = {}) } }

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithText("BTC").assertIsDisplayed()
    }

    @Test
    fun anAssetWithoutASymbolStillShowsItsName() {
        compose.setContent { MaterialTheme { AssetListItem(asset = bitcoin.copy(symbol = ""), onClick = {}) } }

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onNodeWithText("BTC").assertDoesNotExist()
    }
}
