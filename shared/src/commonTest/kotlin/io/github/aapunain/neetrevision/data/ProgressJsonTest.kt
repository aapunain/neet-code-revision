package io.github.aapunain.neetrevision.data

import io.github.aapunain.neetrevision.model.ProgressData
import io.github.aapunain.neetrevision.model.Revision
import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressJsonTest {
    @Test
    fun roundTrips() {
        val data = ProgressData(revisions = listOf(Revision(1, "2025-01-01T00:00:00Z", listOf("a", "b"))))
        assertEquals(data, ProgressJson.decode(ProgressJson.encode(data)))
    }

    @Test
    fun encodesStablePrettyFormat() {
        val text = ProgressJson.encode(ProgressData(revisions = listOf(Revision(1, "2025-01-01T00:00:00Z", listOf("a")))))
        val expected =
            """
            {
              "schemaVersion": 1,
              "revisions": [
                {
                  "number": 1,
                  "startedAt": "2025-01-01T00:00:00Z",
                  "completed": [
                    "a"
                  ]
                }
              ]
            }
            """.trimIndent() + "\n"
        assertEquals(expected, text)
    }

    @Test
    fun ignoresUnknownKeysAndFillsDefaults() {
        val data = ProgressJson.decode("""{"future":true,"revisions":[{"number":1,"startedAt":"x"}]}""")
        assertEquals(ProgressData(schemaVersion = 1, revisions = listOf(Revision(1, "x"))), data)
    }
}
