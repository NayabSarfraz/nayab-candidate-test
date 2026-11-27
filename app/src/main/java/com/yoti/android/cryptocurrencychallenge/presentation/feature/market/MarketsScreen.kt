package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.feature.market.model.Market
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.presentation.components.AppToolbar
import com.yoti.android.cryptocurrencychallenge.presentation.components.ErrorView
import com.yoti.android.cryptocurrencychallenge.presentation.util.UiText
import com.yoti.android.cryptocurrencychallenge.presentation.util.asUiText
import java.math.BigDecimal

@Composable
fun MarketsScreen(
    uiState: MarketsUiState,
    onAction: (MarketsUiAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppToolbar(
            title = stringResource(R.string.markets_title),
            onBackClick = onBackClick
        )
        when (uiState) {
            MarketsUiState.Loading -> MarketsLoadingView(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp)
            )

            is MarketsUiState.Data -> {
                MarketHeader(
                    baseId = uiState.market.baseId,
                    baseSymbol = uiState.market.baseSymbol,
                    modifier = Modifier.padding(20.dp)
                )
                MarketDetails(
                    market = uiState.market,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            MarketsUiState.Empty -> ErrorView(
                message = UiText.StringResource(R.string.markets_empty_title),
                icon = R.drawable.ic_search,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )

            is MarketsUiState.Error -> ErrorView(
                message = uiState.message,
                onRetry = { onAction(MarketsUiAction.Retry) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun MarketsScreenDataPreview() {
    MaterialTheme {
        MarketsScreen(
            uiState = MarketsUiState.Data(
                Market(
                    exchangeId = "binance",
                    baseId = "bitcoin",
                    volumeUsd24Hr = BigDecimal.ZERO,
                    baseSymbol = "BTC",
                    rank = "1",
                    price = "\$61,534.24",
                    updated = "23/11/2026"
                )
            ),
            onAction = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun MarketsScreenEmptyPreview() {
    MaterialTheme {
        MarketsScreen(uiState = MarketsUiState.Empty, onAction = {}, onBackClick = {})
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun MarketsScreenErrorPreview() {
    MaterialTheme {
        MarketsScreen(
            uiState = MarketsUiState.Error(AppError.Network().asUiText()),
            onAction = {},
            onBackClick = {}
        )
    }
}
