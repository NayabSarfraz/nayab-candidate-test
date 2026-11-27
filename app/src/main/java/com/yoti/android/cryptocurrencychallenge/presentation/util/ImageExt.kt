package com.yoti.android.cryptocurrencychallenge.presentation.util


private const val COIN_ICONS_URL =
    "https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color"

/** spothq's icon for cryptocurrencies that are missing logo. */
const val GENERIC_COIN_ICON_URL = "$COIN_ICONS_URL/generic.png"

/** Logo url for a ticker symbol, e.g. BTC -> .../btc.png. A missing or invalid symbol gives the generic icon. */
fun symbolToUrl(symbol: String?): String {
    val clean = symbol?.trim()?.lowercase()
    if (clean.isNullOrEmpty() || !clean.all { it.isLetterOrDigit() }) return GENERIC_COIN_ICON_URL
    return "$COIN_ICONS_URL/$clean.png"
}
