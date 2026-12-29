package com.lastwave.app.almadih

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** The approved menzuma and neshida, as the Al-Madih server lists them. */
data class MenzumaSource(val id: Int, val name: String)

data class MenzumaTrack(
    val videoId: String,
    val title: String,
    val durationSeconds: Int,
    val sourceIds: List<Int>,
) {
    val searchKey: String = fold(title)
}

data class MenzumaCatalog(val sources: List<MenzumaSource>, val tracks: List<MenzumaTrack>) {
    private val sourceNames = sources.associate { it.id to it.name }

    fun artistOf(track: MenzumaTrack): String = sourceNames[track.sourceIds.firstOrNull()] ?: "Al-Madih"

    fun search(query: String, sourceId: Int?): List<MenzumaTrack> {
        val words = fold(query).split(' ').filter { it.isNotBlank() }
        return tracks.filter { track ->
            (sourceId == null || sourceId in track.sourceIds) &&
                words.all { it in track.searchKey || it in fold(artistOf(track)) }
        }
    }

    companion object {
        val EMPTY = MenzumaCatalog(emptyList(), emptyList())

        fun parse(text: String): MenzumaCatalog {
            val root = Json.parseToJsonElement(text).jsonObject
            val sources = root.getValue("sources").jsonArray.map {
                val o = it.jsonObject
                MenzumaSource(o.getValue("id").jsonPrimitive.int, o.getValue("name").jsonPrimitive.content)
            }
            val tracks = root.getValue("tracks").jsonArray.map {
                val row = it.jsonArray
                MenzumaTrack(
                    videoId = row[0].jsonPrimitive.content,
                    title = row[1].jsonPrimitive.content,
                    durationSeconds = row[2].jsonPrimitive.int,
                    sourceIds = row[3].jsonArray.map { id -> id.jsonPrimitive.int },
                )
            }
            return MenzumaCatalog(sources, tracks)
        }
    }
}

// Ethiopic letter families that sound alike are searched as one (ሐ ኀ ኸ → ሀ, ሠ → ሰ, ዐ → አ, ፀ → ጸ).
private val SAME_SOUND = mapOf(0x1210 to 0x1200, 0x1280 to 0x1200, 0x12B8 to 0x1200, 0x1220 to 0x1230, 0x12D0 to 0x12A0, 0x1340 to 0x1338)

internal fun fold(text: String): String = buildString(text.length) {
    for (c in text.lowercase()) {
        val family = c.code and 0x7.inv()
        val target = SAME_SOUND[family]
        append(if (target != null) (target + (c.code - family)).toChar() else c)
    }
}
