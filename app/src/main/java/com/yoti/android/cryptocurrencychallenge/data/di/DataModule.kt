package com.yoti.android.cryptocurrencychallenge.data.di

import com.yoti.android.cryptocurrencychallenge.BuildConfig
import com.yoti.android.cryptocurrencychallenge.data.network.ApiKeyInterceptor
import com.yoti.android.cryptocurrencychallenge.data.network.CoinCapService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object DataModule {
    private const val CALL_TIMEOUT_SECONDS = 15L

    @Provides
    @ApiKey
    fun provideApiKey(): String = BuildConfig.COIN_API_KEY

    @Provides
    @BaseUrl
    fun provideBaseUrl(): String = BuildConfig.COIN_API_BASE_URL

    @Provides
    @Singleton
    fun provideOkHttpClient(apiKeyInterceptor: ApiKeyInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(apiKeyInterceptor)
            .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideCoincapService(
        okHttpClient: OkHttpClient,
        @BaseUrl baseUrl: String
    ): CoinCapService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoinCapService::class.java)
    }
}