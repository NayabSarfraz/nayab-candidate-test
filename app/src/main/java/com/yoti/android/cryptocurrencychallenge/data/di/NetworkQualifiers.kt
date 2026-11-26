package com.yoti.android.cryptocurrencychallenge.data.di

import javax.inject.Qualifier

/** Qualifies the CoinCap API key [String] (sourced from `BuildConfig.COIN_API_KEY`). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiKey

/** Qualifies the CoinCap API base url [String] (sourced from `BuildConfig.COIN_API_BASE_URL`). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseUrl
