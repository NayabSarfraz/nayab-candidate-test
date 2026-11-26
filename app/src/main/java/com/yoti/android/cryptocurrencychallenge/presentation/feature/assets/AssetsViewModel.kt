package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.usecase.GetAssetListUseCase
import com.yoti.android.cryptocurrencychallenge.presentation.util.asUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AssetsViewModel @Inject constructor(
    private val getAssets: GetAssetListUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AssetsUiState>(AssetsUiState.Loading)
    val uiState: StateFlow<AssetsUiState> = _uiState.asStateFlow()

    init {
        loadAssets()
    }

    fun onAction(action: AssetsUiAction) {
        when (action) {
            AssetsUiAction.Retry -> loadAssets()
        }
    }

    private fun loadAssets() {
        _uiState.value = AssetsUiState.Loading
        viewModelScope.launch {
            getAssets().fold(
                onSuccess = { assets -> _uiState.value = AssetsUiState.Content(assets) },
                onFailure = { error -> _uiState.value = AssetsUiState.Error(error.asUiText()) }
            )
        }
    }
}
