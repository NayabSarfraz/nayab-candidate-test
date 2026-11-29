package com.yoti.android.cryptocurrencychallenge.presentation.feature.assets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.yoti.android.cryptocurrencychallenge.R
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.presentation.components.ContentCard
import com.yoti.android.cryptocurrencychallenge.presentation.components.SymbolAvatar
import com.yoti.android.cryptocurrencychallenge.presentation.util.PreviewAssets
import com.yoti.android.cryptocurrencychallenge.presentation.util.asUiText


@Composable
fun AssetsList(
    assets: LazyPagingItems<Asset>, onAssetClick: (Asset) -> Unit, modifier: Modifier = Modifier
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomInset),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(count = assets.itemCount) { index ->
            assets[index]?.let { asset ->
                ContentCard(modifier = Modifier.fillMaxWidth()) {
                    AssetListItem(asset = asset, onClick = { onAssetClick(asset) })
                }
            }
        }
        when (val append = assets.loadState.append) {
            is LoadState.Loading -> item { AssetsAppendLoading() }
            is LoadState.Error -> item {
                AssetsAppendError(message = append.error.asUiText(), onRetry = { assets.retry() })
            }
            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
fun AssetListItem(
    asset: Asset, onClick: () -> Unit, modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SymbolAvatar(symbolUrl = asset.symbolUrl)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = asset.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (asset.symbol.isNotBlank()) {
                Text(
                    text = asset.symbol,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AssetListItemPreview() {
    MaterialTheme {
        AssetListItem(asset = PreviewAssets.first(), onClick = {})
    }
}
