package com.yoti.android.cryptocurrencychallenge

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import com.yoti.android.cryptocurrencychallenge.domain.repository.FakeCoinRepository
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

/** Recreating the activity (rotation) keeps the state; nothing is fetched again. */
@HiltAndroidTest
class RotationTest {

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
        scenario = ActivityScenario.launch(HomeActivity::class.java)
    }

    @After
    fun tearDown() {
        scenario?.close()
    }

    @Test
    fun theAssetsListSurvivesRotationWithoutReloading() {
        compose.waitForText("Bitcoin")
        assertEquals(1, repository.assetsRequests.size)

        scenario!!.recreate()
        compose.waitForText("Bitcoin")

        compose.onNodeWithText("Ethereum").assertIsDisplayed()
        assertEquals(1, repository.assetsRequests.size)
    }


    @Test
    fun theMarketsScreenSurvivesRotationWithoutReloading() {
        compose.waitForText("Bitcoin")
        compose.onNodeWithText("Bitcoin").performClick()
        compose.waitForText("Binance")

        scenario!!.recreate()
        compose.waitForText("Binance")

        compose.onNodeWithText("Markets").assertIsDisplayed()
        assertEquals(1, repository.marketBaseIds.size)
    }
}
