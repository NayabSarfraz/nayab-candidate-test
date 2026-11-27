package com.yoti.android.cryptocurrencychallenge.presentation.util


import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorMessageTest {
    private fun idOf(error: Throwable) = (error.asUiText() as UiText.StringResource).id

    @Test
    fun `each AppError maps to its own message`() {
        assertEquals(R.string.error_rate_limited_message, idOf(AppError.RateLimited()))
        assertEquals(R.string.error_network_message, idOf(AppError.Network()))
        assertEquals(R.string.error_client_message, idOf(AppError.Client(403)))
        assertEquals(R.string.error_server_message, idOf(AppError.Server(503)))
        assertEquals(R.string.error_unexpected_message, idOf(AppError.Unexpected()))
    }

    @Test
    fun `an exception that is not an AppError gets the unexpected message`() {
        assertEquals(R.string.error_unexpected_message, idOf(NullPointerException()))
    }
}