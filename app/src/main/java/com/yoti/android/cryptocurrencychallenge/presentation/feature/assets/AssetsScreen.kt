package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.presentation.components.AppToolbar
import com.yoti.android.cryptocurrencychallenge.presentation.components.ErrorView


@Composable
fun AssetsScreen(
    uiState: AssetsUiState,
    onAction: (AssetsUiAction) -> Unit,
    onAssetClick: (Asset) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppToolbar(title = stringResource(R.string.assets_title))
        when (uiState) {
            AssetsUiState.Loading -> AssetsLoadingView()

            is AssetsUiState.Content -> AssetsList(
                assets = uiState.assets,
                onAssetClick = onAssetClick
            )

            is AssetsUiState.Error -> ErrorView(
                message = uiState.message,
                onRetry = { onAction(AssetsUiAction.Retry) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}


@Preview(showBackground = true, heightDp = 800)
@Composable
private fun AssetsScreenContentPreview() {
    MaterialTheme {
        AssetsScreen(
            uiState = AssetsUiState.Content(PreviewAssets),
            onAction = {},
            onAssetClick = {}
        )
    }
}
