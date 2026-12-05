package io.github.aapunain.neetrevision.data

import kotlinx.browser.localStorage

/** Keeps the GitHub token in this browser's localStorage. It is never sent anywhere except api.github.com. */
class LocalStorageTokenStore(
    private val key: String = "neet-code-revision.github-token",
) : TokenStore {
    override fun read(): String? = localStorage.getItem(key)?.takeIf { it.isNotBlank() }

    override fun write(token: String?) {
        if (token.isNullOrBlank()) localStorage.removeItem(key) else localStorage.setItem(key, token)
    }
}
