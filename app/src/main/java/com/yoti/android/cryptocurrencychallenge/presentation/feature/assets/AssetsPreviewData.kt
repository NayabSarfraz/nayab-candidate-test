package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset


private const val PreviewIconUrl =
    "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png"

internal val PreviewAssets = listOf(
    Asset(id = "bitcoin", name = "Bitcoin", symbolUrl = PreviewIconUrl),
    Asset(id = "ethereum", name = "Ethereum", symbolUrl = PreviewIconUrl),
    Asset(id = "tether", name = "Tether USDt", symbolUrl = PreviewIconUrl)
)