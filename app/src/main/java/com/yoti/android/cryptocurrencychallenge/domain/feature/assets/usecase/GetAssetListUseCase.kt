package com.yoti.android.cryptocurrencychallenge.domain.feature.assets.usecase

import androidx.paging.PagingData
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAssetListUseCase @Inject constructor(
    private val coinRepository: CoinRepository
) {

    operator fun invoke(): Flow<PagingData<Asset>> = coinRepository.getAssets()
}
