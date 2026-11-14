package app.kyoku.store

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class QueryListTest {
    @Test
    fun `pushes the newest query to the front`() {
        val list = QueryList().push("cat").push("dog").push("bird")

        assertEquals(listOf("bird", "dog", "cat"), list.items)
    }

    @Test
    fun `drops the oldest query past the capacity`() {
        val list = (1..5).fold(QueryList(capacity = 3)) { acc, n -> acc.push("q$n") }

        assertEquals(listOf("q5", "q4", "q3"), list.items)
    }

    @Test
    fun `moves a repeated query to the front`() {
        val list = QueryList().push("cat").push("dog").push("bird").push("cat")

        assertEquals(listOf("cat", "bird", "dog"), list.items)
    }

    @Test
    fun `deduplicates ignoring case and keeps the latest spelling`() {
        val list = QueryList().push("Cat").push("dog").push("CAT")

        assertEquals(listOf("CAT", "dog"), list.items)
    }

    @Test
    fun `trims queries before storing`() {
        val list = QueryList().push("  cat  ").push("cat")

        assertEquals(listOf("cat"), list.items)
    }

    @Test
    fun `ignores blank queries`() {
        val list = QueryList().push("cat")

        assertSame(list, list.push(""))
        assertSame(list, list.push("   "))
        assertSame(list, list.push("\n\t"))
    }

    @Test
    fun `removes a query ignoring case`() {
        val list = QueryList().push("cat").push("dog").remove("CAT")

        assertEquals(listOf("dog"), list.items)
    }

    @Test
    fun `removing an unknown query changes nothing`() {
        val list = QueryList().push("cat")

        assertEquals(list, list.remove("dog"))
    }

    @Test
    fun `contains ignores case and surrounding blanks`() {
        val list = QueryList().push("cat")

        assertTrue(list.contains(" CAT "))
        assertFalse(list.contains("dog"))
        assertFalse(list.contains(""))
    }

    @Test
    fun `toggle adds a missing query and removes a present one`() {
        val added = QueryList().push("dog").toggle("cat")
        val removed = added.toggle("CAT")

        assertEquals(listOf("cat", "dog"), added.items)
        assertEquals(listOf("dog"), removed.items)
    }

    @Test
    fun `toggle ignores blank queries`() {
        val list = QueryList().push("cat")

        assertEquals(list, list.toggle("  "))
    }

    @Test
    fun `unbounded by default`() {
        val list = (1..500).fold(QueryList()) { acc, n -> acc.push("q$n") }

        assertEquals(500, list.items.size)
    }
}
