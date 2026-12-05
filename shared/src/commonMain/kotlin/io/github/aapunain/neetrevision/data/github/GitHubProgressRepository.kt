package io.github.aapunain.neetrevision.data.github

import io.github.aapunain.neetrevision.data.ProgressException
import io.github.aapunain.neetrevision.data.ProgressJson
import io.github.aapunain.neetrevision.data.ProgressRepository
import io.github.aapunain.neetrevision.data.ProgressSnapshot
import io.github.aapunain.neetrevision.model.ProgressData
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.utils.io.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64

/** Where the progress file lives. */
data class GitHubConfig(
    val owner: String,
    val repo: String,
    val branch: String,
    val path: String,
    val apiBaseUrl: String = "https://api.github.com",
) {
    companion object {
        val Default = GitHubConfig(owner = "aapunain", repo = "neet-code-revision", branch = "main", path = "data/progress.json")
    }
}

/**
 * Stores progress as a JSON file committed to a GitHub repository via the Contents API.
 * Reads work without a token (public repo); writes need a fine-grained token with Contents read/write.
 *
 * @param cacheBuster returns a value that changes per request, so browsers never serve a stale cached GET.
 */
class GitHubProgressRepository(
    private val client: HttpClient,
    private val config: GitHubConfig = GitHubConfig.Default,
    private val cacheBuster: () -> String,
) : ProgressRepository {
    private val contentsUrl get() = "${config.apiBaseUrl}/repos/${config.owner}/${config.repo}/contents/${config.path}"

    override suspend fun load(token: String?): ProgressSnapshot {
        val response =
            request {
                client.get(contentsUrl) {
                    gitHubHeaders(token)
                    parameter("ref", config.branch)
                    parameter("cb", cacheBuster())
                }
            }
        if (response.status == HttpStatusCode.NotFound) return ProgressSnapshot(ProgressData(), version = null)
        response.ensureSuccess()
        val file = json.decodeFromString<ContentsFile>(response.bodyAsText())
        val text = Base64.Mime.decode(file.content).decodeToString()
        return ProgressSnapshot(ProgressJson.decode(text), version = file.sha)
    }

    override suspend fun save(
        data: ProgressData,
        expectedVersion: String?,
        token: String,
        message: String,
    ): String {
        val body =
            PutContentsRequest(
                message = message,
                content = Base64.encode(ProgressJson.encode(data).encodeToByteArray()),
                sha = expectedVersion,
                branch = config.branch,
            )
        val response =
            request {
                client.put(contentsUrl) {
                    gitHubHeaders(token)
                    contentType(ContentType.Application.Json)
                    setBody(json.encodeToString(PutContentsRequest.serializer(), body))
                }
            }
        // 409: SHA mismatch. 422: SHA missing/invalid because the file was created or changed elsewhere.
        if (response.status == HttpStatusCode.Conflict || response.status == HttpStatusCode.UnprocessableEntity) {
            throw ProgressException.Conflict()
        }
        response.ensureSuccess()
        return json.decodeFromString<PutContentsResponse>(response.bodyAsText()).content.sha
    }

    override suspend fun verifyToken(token: String) {
        val response =
            request {
                client.get("${config.apiBaseUrl}/repos/${config.owner}/${config.repo}") {
                    gitHubHeaders(token)
                    parameter("cb", cacheBuster())
                }
            }
        if (response.status == HttpStatusCode.NotFound) {
            throw ProgressException.Unauthorized("Token has no access to ${config.owner}/${config.repo}")
        }
        response.ensureSuccess()
    }

    private suspend fun request(block: suspend () -> HttpResponse): HttpResponse =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: ProgressException) {
            throw e
        } catch (e: Exception) {
            throw ProgressException.Network(e)
        }

    private fun HttpRequestBuilder.gitHubHeaders(token: String?) {
        header(HttpHeaders.Accept, "application/vnd.github+json")
        header("X-GitHub-Api-Version", "2022-11-28")
        if (!token.isNullOrBlank()) header(HttpHeaders.Authorization, "Bearer $token")
    }

    private suspend fun HttpResponse.ensureSuccess() {
        if (status.value in 200..299) return
        when {
            status == HttpStatusCode.Unauthorized -> {
                throw ProgressException.Unauthorized("GitHub token is invalid or expired")
            }

            (status == HttpStatusCode.Forbidden || status == HttpStatusCode.TooManyRequests) &&
                headers["x-ratelimit-remaining"] == "0" -> {
                throw ProgressException.RateLimited()
            }

            status == HttpStatusCode.Forbidden -> {
                throw ProgressException.Unauthorized("GitHub token lacks permission (needs Contents: Read and write)")
            }

            else -> {
                throw ProgressException.Unexpected("GitHub API error ${status.value}: ${bodyAsText().take(200)}")
            }
        }
    }

    @Serializable
    private class ContentsFile(
        val sha: String,
        val content: String,
    )

    @Serializable
    private class PutContentsRequest(
        val message: String,
        val content: String,
        val sha: String?,
        val branch: String,
    )

    @Serializable
    private class PutContentsResponse(
        val content: ContentRef,
    )

    @Serializable
    private class ContentRef(
        val sha: String,
    )

    private companion object {
        val json =
            Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            }
    }
}
