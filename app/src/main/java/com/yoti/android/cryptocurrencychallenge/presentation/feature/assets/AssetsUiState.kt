package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.presentation.util.UiText

sealed interface AssetsUiState {

    data object Loading : AssetsUiState

    data class Content(val assets: List<Asset>) : AssetsUiState

    data class Error(val message: UiText) : AssetsUiState
}
