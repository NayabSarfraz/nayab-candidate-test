package com.yoti.android.cryptocurrencychallenge.data.network.feature.assets


import com.google.gson.annotations.SerializedName

data class AssetsApiData(
        @SerializedName("data")
        val assetData: List<AssetData>?,
        @SerializedName("timestamp")
        val timestamp: Long?
)