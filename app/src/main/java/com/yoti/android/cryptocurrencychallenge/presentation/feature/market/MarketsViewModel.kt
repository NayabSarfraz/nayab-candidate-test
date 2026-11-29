package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.usecase.GetTopMarketUseCase
import com.yoti.android.cryptocurrencychallenge.presentation.util.asUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MarketsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTopMarket: GetTopMarketUseCase
) : ViewModel() {

    /** Received from fragment arguments */
    private val baseId: String = checkNotNull(savedStateHandle.get<String>(MarketsArgs.BASE_ID)) {
        "Missing fragment argument: " + MarketsArgs.BASE_ID
    }

    private val _uiState = MutableStateFlow<MarketsUiState>(MarketsUiState.Loading)
    val uiState: StateFlow<MarketsUiState> = _uiState.asStateFlow()

    init {
        loadMarket()
    }

    fun onAction(action: MarketsUiAction) {
        when (action) {
            MarketsUiAction.Retry -> loadMarket()
        }
    }

    private fun loadMarket() {
        _uiState.value = MarketsUiState.Loading
        viewModelScope.launch {
            getTopMarket(baseId).fold(
                onSuccess = { market ->
                    _uiState.value = market?.let { MarketsUiState.Data(it) } ?: MarketsUiState.Empty
                },
                onFailure = { error ->
                    _uiState.value = MarketsUiState.Error(error.asUiText())
                }
            )
        }
    }
}
