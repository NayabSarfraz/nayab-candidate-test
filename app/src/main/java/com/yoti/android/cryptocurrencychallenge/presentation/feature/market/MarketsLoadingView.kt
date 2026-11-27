package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yoti.android.cryptocurrencychallenge.presentation.components.ContentCard

/** Placeholder of [MarketDetails] shown while the market is loading. */
@Composable
fun MarketsLoadingView(modifier: Modifier = Modifier) {
    Column(modifier = modifier.semantics { contentDescription = "Loading Market" }) {
        MarketSectionLabel(modifier = Modifier.padding(start = 4.dp, bottom = 12.dp))
        ContentCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SkeletonBar(width = 110.dp, height = 24.dp)
                    SkeletonBar(width = 110.dp, height = 28.dp)
                }
                Spacer(Modifier.height(8.dp))
                SkeletonBar(width = 170.dp, height = 30.dp)
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SkeletonTile(labelWidth = 40.dp, valueWidth = 36.dp, modifier = Modifier.weight(1f))
                    SkeletonTile(labelWidth = 60.dp, valueWidth = 100.dp, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SkeletonTile(labelWidth: Dp, valueWidth: Dp, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = StatTileAlpha))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        SkeletonBar(width = labelWidth, height = 12.dp)
        Spacer(Modifier.height(8.dp))
        SkeletonBar(width = valueWidth, height = 20.dp)
    }
}

@Composable
private fun SkeletonBar(width: Dp, height: Dp) {
    Box(
        Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(percent = 50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    )
}

@Preview(showBackground = true)
@Composable
private fun MarketsLoadingViewPreview() {
    MaterialTheme { MarketsLoadingView(modifier = Modifier.padding(16.dp)) }
}
