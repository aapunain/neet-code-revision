package io.github.aapunain.neetrevision

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import io.github.aapunain.neetrevision.di.WebDependencies
import io.github.aapunain.neetrevision.ui.App
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import org.w3c.dom.events.Event

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val viewModel = WebDependencies.trackerViewModel(MainScope())

    // Warn before closing the tab while an edit is still waiting to be committed.
    window.addEventListener("beforeunload", { event: Event ->
        if (viewModel.hasUnsavedChanges) event.preventDefault()
    })

    document.getElementById("loading")?.remove()
    ComposeViewport(document.body!!) {
        App(viewModel)
    }
}
