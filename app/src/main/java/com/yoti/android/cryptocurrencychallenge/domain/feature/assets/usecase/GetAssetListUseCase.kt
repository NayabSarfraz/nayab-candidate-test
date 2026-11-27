package com.yoti.android.cryptocurrencychallenge.domain.feature.assets.usecase

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository
import javax.inject.Inject

class GetAssetListUseCase @Inject constructor(
    private val coinRepository: CoinRepository
) {

    suspend operator fun invoke(): Result<List<Asset>> = coinRepository.getAssets(ASSETS_LIMIT)

    companion object {
        const val ASSETS_LIMIT = 20
    }
}
