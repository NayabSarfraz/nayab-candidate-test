package com.yoti.android.cryptocurrencychallenge

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.HomeActivity
import com.yoti.android.cryptocurrencychallenge.testutil.bitcoin
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

/** The whole screen against a fake repository: a failure, then Retry, then the assets. */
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

    private fun waitForText(text: String) {
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun retryAfterAFailureShowsTheAssets() {
        repository.assetsError = AppError.Network()
        scenario = ActivityScenario.launch(HomeActivity::class.java)
        waitForText("Retry")

        repository.assetsError = null
        repository.assets = listOf(bitcoin)
        compose.onNodeWithText("Retry").performClick()

        waitForText("Bitcoin")
        compose.onNodeWithText("Bitcoin").assertIsDisplayed()
        compose.onAllNodesWithText("Retry").assertCountEquals(0)
        assertEquals(2, repository.assetsRequests.size)
    }
}