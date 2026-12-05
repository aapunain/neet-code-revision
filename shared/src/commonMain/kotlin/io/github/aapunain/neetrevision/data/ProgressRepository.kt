package io.github.aapunain.neetrevision.data

import io.github.aapunain.neetrevision.model.ProgressData

/**
 * Progress loaded from storage.
 *
 * @property version Opaque storage version used for optimistic concurrency (GitHub blob SHA).
 *   Null when nothing has been stored yet.
 */
data class ProgressSnapshot(
    val data: ProgressData,
    val version: String?,
)

/** Storage for [ProgressData]. Implementations must be safe to swap without touching UI code. */
interface ProgressRepository {
    /** Loads progress. [token] is optional for reads; it raises rate limits and allows private repos. */
    suspend fun load(token: String?): ProgressSnapshot

    /**
     * Saves [data] if storage is still at [expectedVersion].
     *
     * @return the new version.
     * @throws ProgressException.Conflict if storage changed since [expectedVersion].
     */
    suspend fun save(
        data: ProgressData,
        expectedVersion: String?,
        token: String,
        message: String,
    ): String

    /** Checks that [token] is valid and grants access to the progress repository. */
    suspend fun verifyToken(token: String)
}

/** Storage failures, mapped to user-facing messages by the presentation layer. */
sealed class ProgressException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {
    class Unauthorized(
        message: String,
    ) : ProgressException(message)

    class Conflict : ProgressException("Progress was changed elsewhere")

    class RateLimited : ProgressException("GitHub API rate limit reached")

    class Network(
        cause: Throwable,
    ) : ProgressException("Network error: ${cause.message}", cause)

    class Unexpected(
        message: String,
    ) : ProgressException(message)
}

/** Persists the write token on the current device. */
interface TokenStore {
    fun read(): String?

    fun write(token: String?)
}
