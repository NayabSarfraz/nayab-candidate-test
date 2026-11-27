package com.yoti.android.cryptocurrencychallenge.testutil

import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset

 const val PreviewIconUrlTest =
    "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png"

val bitcoin = Asset(id = "bitcoin", name = "Bitcoin", symbolUrl = PreviewIconUrlTest)
val ethereum = Asset(id = "ethereum", name = "Ethereum", symbolUrl = PreviewIconUrlTest)


