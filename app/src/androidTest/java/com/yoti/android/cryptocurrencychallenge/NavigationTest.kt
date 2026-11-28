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

@HiltAndroidTest
class NavigationTest {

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
        repository.assets = listOf(bitcoin, ethereum)
        repository.marketResult = Result.success(listOf(binanceMarket()))
    }

    @After
    fun tearDown() {
        scenario?.close()
    }

    private fun launch() {
        scenario = ActivityScenario.launch(HomeActivity::class.java)
    }

    @Test
    fun tappingAnAssetOpensItsMarketsAndLoadsThemByBaseId() {
        launch()
        compose.waitForText("Bitcoin")

        compose.onNodeWithText("Bitcoin").performClick()
        compose.waitForText("Binance")

        compose.onNodeWithText("Markets").assertIsDisplayed()
        compose.onNodeWithText("$60,000.00").assertIsDisplayed()
        assertEquals(listOf("bitcoin"), repository.marketBaseIds)
    }

    @Test
    fun theToolbarBackButtonReturnsToTheList() {
        launch()
        compose.waitForText("Bitcoin")
        compose.onNodeWithText("Bitcoin").performClick()
        compose.waitForText("Binance")

        compose.onNodeWithContentDescription("Back").performClick()
        compose.waitForText("Crypto Assets")

        compose.onNodeWithText("Ethereum").assertIsDisplayed()
    }

    @Test
    fun theSystemBackButtonReturnsToTheList() {
        launch()
        compose.waitForText("Ethereum")
        compose.onNodeWithText("Ethereum").performClick()
        compose.waitForText("Binance")

        scenario!!.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForText("Crypto Assets")

        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
    }

    @Test
    fun aMarketsFailureShowsTheErrorAndRetryLoadsAgain() {
        repository.marketResult = Result.failure(AppError.Network())
        launch()
        compose.waitForText("Bitcoin")
        compose.onNodeWithText("Bitcoin").performClick()
        compose.waitForText("Retry")

        repository.marketResult = Result.success(listOf(binanceMarket()))
        compose.onNodeWithText("Retry").performClick()
        compose.waitForText("Binance")

        assertEquals(listOf("bitcoin", "bitcoin"), repository.marketBaseIds)
    }
}
