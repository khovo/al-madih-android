package com.lastwave.app.almadih

import org.junit.Assert.assertEquals
import org.junit.Test

class AlmadihTest {
    @Test
    fun searchTreatsAlikeSoundingLettersAsOne() {
        val catalog = MenzumaCatalog.parse("""{"tracks":[["aaaaaaaaaaa","ሠላት ዐለ ሐቢብ",60,[1]]]}""")
        assertEquals(1, catalog.search("ሰላት አለ ሀቢብ").size)
        assertEquals(0, catalog.search("ነቢ").size)
    }

    @Test
    fun favoritesMergeKeepsAddsAndRemovalsFromBothSides() {
        val base = setOf("a", "b", "c")
        val local = setOf("a", "c", "d") // removed b, added d
        assertEquals(Upload(add = setOf("d"), remove = setOf("b")), uploadOf(local, base))
        val server = setOf("a", "d", "e") // c removed elsewhere, e added elsewhere
        assertEquals(Download(add = setOf("e"), remove = setOf("c")), downloadOf(local, base, server))
    }

    @Test
    fun firstSignInRemovesNothing() {
        assertEquals(emptySet<String>(), uploadOf(setOf("a"), emptySet()).remove)
        assertEquals(emptySet<String>(), downloadOf(setOf("a"), emptySet(), setOf("b")).remove)
    }
}
