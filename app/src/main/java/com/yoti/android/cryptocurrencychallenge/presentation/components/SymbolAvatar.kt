package com.yoti.android.cryptocurrencychallenge.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import com.yoti.android.cryptocurrencychallenge.presentation.util.GENERIC_COIN_ICON_URL
import com.yoti.android.cryptocurrencychallenge.presentation.util.symbolToUrl

/** Round logo of the coin with this [symbol]; coins without a logo get the generic coin icon. */
@Composable
fun SymbolAvatar(
    symbol: String?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val shape = modifier
        .size(size)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant)
    SubcomposeAsyncImage(
        model = symbolToUrl(symbol),
        contentDescription = null,
        error = { AsyncImage(model = GENERIC_COIN_ICON_URL, contentDescription = null) },
        modifier = shape
    )
}
