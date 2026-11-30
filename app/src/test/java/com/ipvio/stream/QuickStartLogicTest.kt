package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class QuickStartLogicTest {
    private fun item(id: String) = Item(id = id, kind = Kind.MOVIE, title = id, year = null, url = "http://x/$id", logo = null, group = "g")

    @Test fun resumeComesFirstThenFavouritesThenMyListEachOnce() {
        val byId = listOf("a", "b", "c", "d").associateWith { item(it) }
        val r = QuickStartLogic.pick(byId, listOf("c"), listOf("a", "c"), listOf("b", "a", "missing"))
        assertEquals(listOf("c", "a", "b"), r.map { it.id })
    }

    @Test fun neverMoreThanTheCap() {
        val byId = (1..300).map { "i$it" }.associateWith { item(it) }
        assertEquals(10, QuickStartLogic.pick(byId, byId.keys.toList(), emptyList(), emptyList(), cap = 10).size)
    }

    @Test fun oneFilePerProfileAndPlaylist() {
        assertEquals("quick_home_p0_42.bin", QuickStartLogic.fileName(0, 42))
        assertEquals("quick_home_p2_-7.bin", QuickStartLogic.fileName(2, -7))
    }
}
