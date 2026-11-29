package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.usecase.GetAssetListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class AssetsViewModel @Inject constructor(
    private val getAssetList: GetAssetListUseCase
) : ViewModel() {

    private val loadAttempt = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val assets: Flow<PagingData<Asset>> = loadAttempt
        .flatMapLatest { getAssetList() }
        .cachedIn(viewModelScope)

    fun onAction(action: AssetsUiAction) {
        when (action) {
            AssetsUiAction.Retry -> loadAttempt.update { it + 1 }
        }
    }
}
