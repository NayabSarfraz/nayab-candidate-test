package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import com.yoti.android.cryptocurrencychallenge.presentation.components.ContentCard
import com.yoti.android.cryptocurrencychallenge.presentation.util.capitalizeFirst
import java.math.BigDecimal

internal const val StatTileAlpha = 0.4f

@Composable
fun MarketDetails(
    market: Market,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        MarketSectionLabel(modifier = Modifier.padding(start = 4.dp, bottom = 12.dp))
        ContentCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = market.exchangeId.capitalizeFirst(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TopMarketBadge()
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = market.price.orUnavailable(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(
                        label = stringResource(R.string.rank_title),
                        value = if (market.rank.isBlank()) {
                            stringResource(R.string.value_unavailable)
                        } else {
                            stringResource(R.string.markets_rank_value, market.rank)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = stringResource(R.string.updated_title),
                        value = market.updated.orUnavailable(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/** A blank value (the API did not send it) shows the "not available" dash. */
@Composable
private fun String.orUnavailable(): String = ifBlank { stringResource(R.string.value_unavailable) }

@Composable
private fun TopMarketBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(colorResource(R.color.gold_container))
            .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_star),
            contentDescription = null,
            tint = colorResource(R.color.gold),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = stringResource(R.string.markets_top_market),
            style = MaterialTheme.typography.labelLarge,
            color = colorResource(R.color.on_gold_container)
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = StatTileAlpha))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MarketDetailsPreview() {
    MaterialTheme {
        MarketDetails(
            market = Market(
                exchangeId = "binance",
                baseId = "bitcoin",
                volumeUsd24Hr = BigDecimal.ZERO,
                baseSymbol = "BTC",
                rank = "1",
                price = "\$61,534.24",
                updated = "23/11/2026"
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}
