package io.github.aapunain.neetrevision.data.github

import io.github.aapunain.neetrevision.data.ProgressException
import io.github.aapunain.neetrevision.data.ProgressJson
import io.github.aapunain.neetrevision.model.ProgressData
import io.github.aapunain.neetrevision.model.Revision
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GitHubProgressRepositoryTest {
    private val config = GitHubConfig(owner = "o", repo = "r", branch = "main", path = "data/progress.json")
    private val sample = ProgressData(revisions = listOf(Revision(1, "2025-01-01T00:00:00Z", listOf("a"))))
    private val requests = mutableListOf<HttpRequestData>()

    private fun repository(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        GitHubProgressRepository(
            client =
                HttpClient(
                    MockEngine { request ->
                        requests += request
                        handler(request)
                    },
                ),
            config = config,
            cacheBuster = { "42" },
        )

    private fun MockRequestHandleScope.json(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        extraHeaders: Map<String, String> = emptyMap(),
    ) = respond(
        body,
        status,
        headersOf(*(mapOf(HttpHeaders.ContentType to "application/json") + extraHeaders).map { it.key to listOf(it.value) }.toTypedArray()),
    )

    @Test
    fun loadDecodesBase64ContentWithLineBreaks() =
        runTest {
            val encoded = Base64.encode(ProgressJson.encode(sample).encodeToByteArray()).chunked(60).joinToString("\n")
            val repo = repository { json("""{"sha":"abc","content":"${encoded.replace("\n", "\\n")}","encoding":"base64"}""") }

            val snapshot = repo.load(token = null)

            assertEquals(sample, snapshot.data)
            assertEquals("abc", snapshot.version)
            val url = requests.single().url
            assertEquals("/repos/o/r/contents/data/progress.json", url.encodedPath)
            assertEquals("main", url.parameters["ref"])
            assertEquals("42", url.parameters["cb"])
            assertNull(requests.single().headers[HttpHeaders.Authorization])
        }

    @Test
    fun loadTreatsMissingFileAsEmpty() =
        runTest {
            val snapshot = repository { json("""{"message":"Not Found"}""", HttpStatusCode.NotFound) }.load("t")
            assertEquals(ProgressData(), snapshot.data)
            assertNull(snapshot.version)
            assertEquals("Bearer t", requests.single().headers[HttpHeaders.Authorization])
        }

    @Test
    fun saveSendsShaBranchAndEncodedContent() =
        runTest {
            val repo = repository { json("""{"content":{"sha":"new"},"commit":{}}""", HttpStatusCode.OK) }

            val version = repo.save(sample, expectedVersion = "old", token = "t", message = "msg")

            assertEquals("new", version)
            val request = requests.single()
            assertEquals(HttpMethod.Put, request.method)
            val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
            assertEquals("old", body["sha"]?.jsonPrimitive?.content)
            assertEquals("main", body["branch"]?.jsonPrimitive?.content)
            assertEquals("msg", body["message"]?.jsonPrimitive?.content)
            val content = Base64.decode(body.getValue("content").jsonPrimitive.content).decodeToString()
            assertEquals(sample, ProgressJson.decode(content))
        }

    @Test
    fun saveOmitsShaWhenCreatingFile() =
        runTest {
            val repo = repository { json("""{"content":{"sha":"new"}}""", HttpStatusCode.Created) }
            repo.save(sample, expectedVersion = null, token = "t", message = "msg")
            val body = Json.parseToJsonElement((requests.single().body as TextContent).text).jsonObject
            assertTrue("sha" !in body)
        }

    @Test
    fun saveConflictIsReported() =
        runTest {
            for (status in listOf(HttpStatusCode.Conflict, HttpStatusCode.UnprocessableEntity)) {
                val repo = repository { json("""{"message":"sha mismatch"}""", status) }
                assertFailsWith<ProgressException.Conflict> { repo.save(sample, "old", "t", "msg") }
            }
        }

    @Test
    fun authAndRateLimitErrorsAreMapped() =
        runTest {
            assertFailsWith<ProgressException.Unauthorized> {
                repository { json("{}", HttpStatusCode.Unauthorized) }.load("bad")
            }
            assertFailsWith<ProgressException.Unauthorized> {
                repository { json("{}", HttpStatusCode.Forbidden) }.save(sample, "v", "t", "m")
            }
            assertFailsWith<ProgressException.RateLimited> {
                repository { json("{}", HttpStatusCode.Forbidden, mapOf("x-ratelimit-remaining" to "0")) }.load(null)
            }
        }

    @Test
    fun networkFailuresAreWrapped() =
        runTest {
            assertFailsWith<ProgressException.Network> {
                repository { throw IllegalStateException("offline") }.load(null)
            }
        }

    @Test
    fun verifyTokenRejectsInaccessibleRepository() =
        runTest {
            assertFailsWith<ProgressException.Unauthorized> {
                repository { json("{}", HttpStatusCode.NotFound) }.verifyToken("t")
            }
            repository { json("""{"full_name":"o/r"}""") }.verifyToken("t")
            assertEquals("/repos/o/r", requests.last().url.encodedPath)
        }
}
