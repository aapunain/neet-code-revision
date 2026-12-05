package io.github.aapunain.neetrevision.ui

import androidx.compose.runtime.Composable
import io.github.aapunain.neetrevision.presentation.TrackerViewModel
import io.github.aapunain.neetrevision.ui.theme.NeetCodeTheme

/** Root composable shared by every platform. Platform entry points build the [TrackerViewModel]. */
@Composable
fun App(viewModel: TrackerViewModel) {
    NeetCodeTheme {
        TrackerScreen(viewModel)
    }
}
