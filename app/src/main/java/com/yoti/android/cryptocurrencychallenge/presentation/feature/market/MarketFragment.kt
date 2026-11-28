package com.yoti.android.cryptocurrencychallenge.presentation.feature.market

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoti.android.cryptocurrencychallenge.presentation.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MarketFragment : Fragment() {

    private val viewModel: MarketsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            AppTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                MarketsScreen(
                    uiState = uiState,
                    onAction = viewModel::onAction,
                    // Navigation is a UI decision, so it lives here and not in the ViewModel.
                    onBackClick = { parentFragmentManager.popBackStack() }
                )
            }
        }
    }

    companion object {
        fun newInstance(baseId: String) = MarketFragment().apply {
            arguments = bundleOf(MarketsArgs.BASE_ID to baseId)
        }
    }
}