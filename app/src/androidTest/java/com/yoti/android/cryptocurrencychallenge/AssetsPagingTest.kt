package com.yoti.android.cryptocurrencychallenge

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ActivityScenario
import com.yoti.android.cryptocurrencychallenge.domain.repository.FakeCoinRepository
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.HomeActivity
import com.yoti.android.cryptocurrencychallenge.testutil.asset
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
class AssetsPagingTest {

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
        repository.assets = (0 until 45).map { asset(it) }
    }

    @After
    fun tearDown() {
        scenario?.close()
    }

    private fun launch() {
        scenario = ActivityScenario.launch(HomeActivity::class.java)
    }

    private fun scrollTo(index: Int) {
        compose.onNode(hasScrollAction()).performScrollToIndex(index)
    }

    private fun scrollToIndexWhenAvailable(index: Int, text: String) {
        compose.waitUntil(timeoutMillis = 5_000) {
            runCatching { scrollTo(index) }
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun onlyTheFirstPageIsLoadedUntilTheUserScrollsNearTheEnd() {
        launch()
        compose.waitForText("Name 0")

        assertEquals(listOf(0), repository.assetsRequests.toList())
    }

    @Test
    fun scrollingToTheEndLoadsTheNextPage() {
        launch()
        compose.waitForText("Name 0")

        scrollTo(19)
        scrollToIndexWhenAvailable(25, "Name 25")

        assertEquals(listOf(0, 20), repository.assetsRequests.take(2))
    }

    @Test
    fun aRateLimitWhileScrollingShowsTheMessageAtTheEndAndRetryLoadsTheNextPage() {
        repository.assetsError = AppError.RateLimited()
        repository.assetsErrorFromOffset = 20
        launch()
        compose.waitForText("Name 0")

        scrollTo(19)
        scrollToIndexWhenAvailable(20, "The service is limiting requests right now. Wait a moment and try again.")
        compose.onNodeWithText("Name 19").assertExists()

        repository.assetsError = null
        compose.onNodeWithText("Retry").performClick()

        scrollToIndexWhenAvailable(21, "Name 21")
    }
}
