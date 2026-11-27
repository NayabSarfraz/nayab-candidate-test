package com.yoti.android.cryptocurrencychallenge.domain.feature.market.usecase

import com.yoti.android.cryptocurrencychallenge.data.util.CurrencyFormatter
import com.yoti.android.cryptocurrencychallenge.data.util.DateFormatter
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import com.yoti.android.cryptocurrencychallenge.domain.repository.CoinRepository
import javax.inject.Inject

/**
 * Finds the market with the highest volume transacted in the last 24 hours for an asset and
 * returns it with its price and update date formatted for display. Succeeds with null when the
 * asset has no markets.
 *
 * The top market is picked from the raw values first and only that one is formatted, so the other
 * (up to 99) markets never pay for the formatting.
 *
 * Only the first [MARKETS_LIMIT] markets are requested, so the result is the true top market only
 * because the API returns markets ordered by volume (highest first). The explicit maximum below
 * keeps this correct if the order inside that page ever changes, but not if the API stopped
 * sorting by volume (the best market could then be outside the page).
 */
class GetTopMarketUseCase @Inject constructor(
    private val coinRepository: CoinRepository
) {

    suspend operator fun invoke(baseId: String): Result<Market?> =
        coinRepository.getMarkets(baseId = baseId, limit = MARKETS_LIMIT)
            .map { markets -> markets.maxByOrNull { it.volumeUsd24Hr }?.formatted() }

    private fun Market.formatted() = copy(
        price = price.toBigDecimalOrNull()?.let { CurrencyFormatter.formatUsd(it) }.orEmpty(),
        updated = updated.toLongOrNull()?.let { DateFormatter.format(it, DateFormatter.DAY_MONTH_YEAR) }.orEmpty()
    )

    companion object {
        const val MARKETS_LIMIT = 100
    }
}
