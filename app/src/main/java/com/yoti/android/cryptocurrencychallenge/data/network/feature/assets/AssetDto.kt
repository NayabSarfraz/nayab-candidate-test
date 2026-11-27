package com.yoti.android.cryptocurrencychallenge.data.network.feature.assets


import com.yoti.android.cryptocurrencychallenge.data.util.symbolToUrl
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset

data class AssetDto(
    val changePercent24Hr: String?,
    val explorer: String?,
    val id: String?,
    val marketCapUsd: String?,
    val maxSupply: String?,
    val name: String?,
    val priceUsd: String?,
    val rank: String?,
    val supply: String?,
    val symbol: String?,
    val volumeUsd24Hr: String?,
    val vwap24Hr: String?
)

fun AssetDto.toAsset(): Asset? {
    val id = id ?: return null
    val name = name ?: return null
    // The symbol is optional, so an asset without one is still shown.
    return Asset(id = id, name = name, symbol = symbol.orEmpty(), symbolUrl = symbolToUrl(symbol))
}
