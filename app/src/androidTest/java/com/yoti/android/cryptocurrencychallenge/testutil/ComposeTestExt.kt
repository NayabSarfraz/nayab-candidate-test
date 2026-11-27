package com.yoti.android.cryptocurrencychallenge.testutil

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText

/** Waits until [text] is on screen, for screens that load from the (fake) repository. */
fun ComposeTestRule.waitForText(text: String, timeoutMillis: Long = 5_000) {
    waitUntil(timeoutMillis) {
        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
}
