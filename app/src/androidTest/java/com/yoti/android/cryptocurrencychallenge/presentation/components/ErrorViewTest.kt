package com.yoti.android.cryptocurrencychallenge.presentation.components

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.presentation.util.UiText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test


class ErrorViewTest {
    @get:Rule
    val androidComposeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun retryCallsTheCallbackOnce() {
        var retries = 0
        androidComposeTestRule.setContent {
            MaterialTheme {
                ErrorView(
                    message = UiText.DynamicString("x"),
                    onRetry = { retries++ })
            }
        }

        androidComposeTestRule.onNodeWithText("Retry").performClick()

        assertEquals(1, retries)
    }

    @Test
    fun withoutOnRetryThereIsNoRetryButton() {
        val message = androidComposeTestRule.activity.getString(R.string.error_generic)
        val retry = androidComposeTestRule.activity.getString(R.string.retry)

        androidComposeTestRule.setContent {
            MaterialTheme {
                ErrorView(message = UiText.StringResource(R.string.error_generic))
            }
        }

        androidComposeTestRule.onNodeWithText(message).assertIsDisplayed()
        androidComposeTestRule.onNodeWithText(retry).assertDoesNotExist()
    }
}