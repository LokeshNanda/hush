package dev.hush.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ListMoveTest {
    @Test fun `move up swaps with previous`() =
        assertEquals(listOf("b", "a", "c"), listOf("a", "b", "c").move(1, -1))
    @Test fun `move down swaps with next`() =
        assertEquals(listOf("a", "c", "b"), listOf("a", "b", "c").move(1, +1))
    @Test fun `move past either end is a no-op`() {
        assertEquals(listOf("a", "b"), listOf("a", "b").move(0, -1))
        assertEquals(listOf("a", "b"), listOf("a", "b").move(1, +1))
    }
    @Test fun `out-of-range index is a no-op`() =
        assertEquals(listOf("a"), listOf("a").move(5, -1))
}
