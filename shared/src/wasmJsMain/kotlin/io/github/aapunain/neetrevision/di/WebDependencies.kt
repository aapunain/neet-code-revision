package io.github.aapunain.neetrevision.di

import io.github.aapunain.neetrevision.data.LocalStorageTokenStore
import io.github.aapunain.neetrevision.data.github.GitHubConfig
import io.github.aapunain.neetrevision.data.github.GitHubProgressRepository
import io.github.aapunain.neetrevision.presentation.TrackerViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Manual dependency wiring for the web app. Each platform gets its own small factory like this. */
object WebDependencies {
    @OptIn(ExperimentalTime::class)
    fun trackerViewModel(scope: CoroutineScope): TrackerViewModel =
        TrackerViewModel(
            repository =
                GitHubProgressRepository(
                    client = HttpClient(Js),
                    config = GitHubConfig.Default,
                    cacheBuster = {
                        Clock.System
                            .now()
                            .toEpochMilliseconds()
                            .toString()
                    },
                ),
            tokenStore = LocalStorageTokenStore(),
            scope = scope,
            nowIso = { Clock.System.now().toString() },
        )
}
