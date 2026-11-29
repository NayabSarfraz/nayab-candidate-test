package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yoti.android.cryptocurrencychallenge.presentation.components.SymbolAvatar
import com.yoti.android.cryptocurrencychallenge.presentation.util.PreviewMarket
import com.yoti.android.cryptocurrencychallenge.presentation.util.capitalizeFirst

/** The asset these markets belong to, taken from the market itself. */
@Composable
fun MarketHeader(
    baseId: String,
    baseSymbol: String,
    symbolUrl: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SymbolAvatar(symbolUrl = symbolUrl, size = 48.dp)
        Column {
            Text(
                text = baseId.capitalizeFirst(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (baseSymbol.isNotBlank()) {
                Text(
                    text = baseSymbol,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MarketHeaderPreview() {
    MaterialTheme { MarketHeader(baseId = "bitcoin", baseSymbol = "BTC", symbolUrl = PreviewMarket.symbolUrl) }
}
