package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import com.yoti.android.cryptocurrencychallenge.presentation.util.UiText

sealed interface MarketsUiState {

    data object Loading : MarketsUiState

    // The asset is not traded on any market
    data object Empty : MarketsUiState

    data class Data(val market: Market) : MarketsUiState

    data class Error(val message: UiText) : MarketsUiState
}
