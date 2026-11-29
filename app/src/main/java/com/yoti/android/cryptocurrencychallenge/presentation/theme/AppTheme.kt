package com.yoti.android.cryptocurrencychallenge.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.yoti.android.cryptocurrencychallenge.R

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = colorResource(R.color.purple_500),
        onPrimary = colorResource(R.color.white),
        secondary = colorResource(R.color.teal_200),
        background = colorResource(R.color.white),
        surface = colorResource(R.color.white),
        surfaceVariant = colorResource(R.color.gray_100),
        onSurfaceVariant = colorResource(R.color.gray_600),
        outlineVariant = colorResource(R.color.gray_300)
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}
