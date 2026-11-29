package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.presentation.components.AppToolbar
import com.yoti.android.cryptocurrencychallenge.presentation.components.ErrorView
import com.yoti.android.cryptocurrencychallenge.presentation.util.PreviewAssets
import com.yoti.android.cryptocurrencychallenge.presentation.util.asUiText
import kotlinx.coroutines.flow.flowOf


@Composable
fun AssetsScreen(
    assets: LazyPagingItems<Asset>,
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
        when (val refresh = assets.loadState.refresh) {
            is LoadState.Loading if assets.itemCount == 0 -> AssetsLoadingView()
            is LoadState.Error if assets.itemCount == 0 -> ErrorView(
                message = refresh.error.asUiText(),
                onRetry = { onAction(AssetsUiAction.Retry) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )

            else -> AssetsList(
                assets = assets,
                onAssetClick = onAssetClick
            )
        }
    }
}


@Preview(showBackground = true, heightDp = 800)
@Composable
private fun AssetsScreenContentPreview() {
    MaterialTheme {
        AssetsScreen(
            assets = flowOf(PagingData.from(PreviewAssets)).collectAsLazyPagingItems(),
            onAction = {},
            onAssetClick = {}
        )
    }
}
