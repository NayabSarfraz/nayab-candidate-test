package com.yoti.android.cryptocurrencychallenge

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import com.yoti.android.cryptocurrencychallenge.domain.repository.FakeCoinRepository
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.HomeActivity
import com.yoti.android.cryptocurrencychallenge.testutil.binanceMarket
import com.yoti.android.cryptocurrencychallenge.testutil.bitcoin
import com.yoti.android.cryptocurrencychallenge.testutil.ethereum
import com.yoti.android.cryptocurrencychallenge.testutil.waitForText
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

/** The whole app flow against a fake repository: failure, Retry, assets, a market, and back to the list. */
@HiltAndroidTest
class AssetsFlowTest {

    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val compose = createEmptyComposeRule()

    @Inject
    lateinit var repository: FakeCoinRepository

    private var scenario: ActivityScenario<HomeActivity>? = null

    @Before
    fun setUp() {
        hilt.inject()
    }

    @After
    fun tearDown() {
        scenario?.close()
    }

    @Test
    fun fullJourneyFromAFailureToTheMarketAndBack() {
        repository.assetsError = AppError.Network()
        repository.marketResult = Result.success(listOf(binanceMarket()))
        scenario = ActivityScenario.launch(HomeActivity::class.java)
        compose.waitForText("Retry")

        repository.assetsError = null
        repository.assets = listOf(bitcoin, ethereum)
        compose.onNodeWithText("Retry").performClick()
        compose.waitForText("Bitcoin")

        compose.onNodeWithText("Bitcoin").performClick()
        compose.waitForText("Binance")
        compose.onNodeWithText("$60,000.00").assertIsDisplayed()

        compose.onNodeWithContentDescription("Back").performClick()
        compose.waitForText("Crypto Assets")
        compose.onNodeWithText("Ethereum").assertIsDisplayed()

        assertEquals(2, repository.assetsRequests.size)
        assertEquals(listOf("bitcoin"), repository.marketBaseIds)
    }
}