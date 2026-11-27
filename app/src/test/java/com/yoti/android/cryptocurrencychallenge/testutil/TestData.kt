package com.yoti.android.cryptocurrencychallenge.testutil

import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetDto
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import okhttp3.ResponseBody
import retrofit2.Response

const val PreviewIconUrlTest =
    "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png"

fun assetDto(id: String?, name: String? = "Name $id", symbol: String? = "S$id") = AssetDto(
    changePercent24Hr = null, explorer = null, id = id, marketCapUsd = null, maxSupply = null,
    name = name, priceUsd = null, rank = null, supply = null, symbol = symbol,
    volumeUsd24Hr = null, vwap24Hr = null
)
fun asset(id: String) = Asset(id = id, name = "Name $id", symbolUrl = "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/btc.png")

/** A failed HTTP response (code must be 400 or more). */
fun <T> httpError(code: Int): Response<T> = Response.error(code, ResponseBody.create(null, ""))
