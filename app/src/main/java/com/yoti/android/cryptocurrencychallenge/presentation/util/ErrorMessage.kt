package com.yoti.android.cryptocurrencychallenge.presentation.util

import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError

/** The message shown on an error screen for this failure. */
fun Throwable.asUiText(): UiText = when (this) {
    is AppError.RateLimited -> UiText.StringResource(R.string.error_rate_limited_message)
    is AppError.Network -> UiText.StringResource(R.string.error_network_message)
    is AppError.Client -> UiText.StringResource(R.string.error_client_message)
    is AppError.Server -> UiText.StringResource(R.string.error_server_message)
    // AppError.Unexpected and anything that is not an AppError.
    else -> UiText.StringResource(R.string.error_unexpected_message)
}
