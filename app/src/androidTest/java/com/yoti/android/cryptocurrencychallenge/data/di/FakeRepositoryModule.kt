package com.yoti.android.cryptocurrencychallenge.data.di

import com.yoti.android.cryptocurrencychallenge.data.di.RepositoryModule
import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository
import com.yoti.android.cryptocurrencychallenge.domain.repository.FakeCoinRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [RepositoryModule::class])
abstract class FakeRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCoinRepository(fake: FakeCoinRepository): CoinRepository
}
