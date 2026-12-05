package io.github.aapunain.neetrevision.data

import io.github.aapunain.neetrevision.model.ProgressData
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

/** Canonical JSON format of `data/progress.json`. Pretty-printed so commits produce readable diffs. */
object ProgressJson {
    @OptIn(ExperimentalSerializationApi::class)
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            prettyPrint = true
            prettyPrintIndent = "  "
        }

    fun encode(data: ProgressData): String = json.encodeToString(ProgressData.serializer(), data) + "\n"

    fun decode(text: String): ProgressData = json.decodeFromString(ProgressData.serializer(), text)
}
