package app.kyoku.search

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class TagSuggestionsTest {
    private val input = MutableSharedFlow<String?>(extraBufferCapacity = 16)
    private val names = mutableListOf<List<String>>()

    private fun TestScope.collectFrom(booru: FakeBooru) {
        backgroundScope.launch {
            input.suggestedTags(booru).collect { suggestions -> names += suggestions.map { it.tag.name } }
        }
        runCurrent()
    }

    private fun TestScope.type(prefix: String?) {
        input.tryEmit(prefix)
        runCurrent()
    }

    private fun TestScope.elapse(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    @Test
    fun `asks the booru only after typing pauses`() = runTest {
        val booru = FakeBooru()
        collectFrom(booru)

        type("ca")
        elapse(100)
        type("cat")
        elapse(199)
        assertEquals(emptyList(), booru.started)

        elapse(1)
        assertEquals(listOf("cat"), booru.started)
        assertEquals(listOf(listOf("cat")), names)
    }

    @Test
    fun `cancels the running request when a newer prefix arrives`() = runTest {
        val booru = FakeBooru(latencyMillis = 500)
        collectFrom(booru)

        type("ca")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)
        elapse(100)
        type("cat")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)
        assertEquals(listOf("ca", "cat"), booru.started)

        elapse(500)
        assertEquals(listOf("cat"), booru.completed)
        assertEquals(listOf(listOf("cat")), names)
    }

    @Test
    fun `clears at once and cancels the request when the token disappears`() = runTest {
        val booru = FakeBooru(latencyMillis = 500)
        collectFrom(booru)

        type("cat")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)
        type(null)
        elapse(1_000)

        assertEquals(emptyList(), booru.completed)
        assertEquals(listOf(emptyList()), names)
    }

    @Test
    fun `does not ask again for the same prefix`() = runTest {
        val booru = FakeBooru()
        collectFrom(booru)

        type("cat")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)
        type("cat")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)

        assertEquals(listOf("cat"), booru.started)
    }

    @Test
    fun `shows nothing and keeps working after a network failure`() = runTest {
        val booru = FakeBooru(respond = { prefix ->
            if (prefix == "bad") throw IOException("offline") else listOf(FakeBooru.suggestion(prefix))
        })
        collectFrom(booru)

        type("bad")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)
        type("good")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)

        assertEquals(listOf(emptyList(), listOf("good")), names)
    }

    @Test
    fun `keeps at most eight suggestions`() = runTest {
        val booru = FakeBooru(respond = { prefix -> List(12) { FakeBooru.suggestion("$prefix$it") } })
        collectFrom(booru)

        type("cat")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)

        assertEquals(MAX_SUGGESTIONS, names.single().size)
        assertEquals("cat0", names.single().first())
    }

    @Test
    fun `drops suggestions repeating a tag name`() = runTest {
        val booru = FakeBooru(respond = { listOf("cat", "dog", "cat").map { FakeBooru.suggestion(it) } })
        collectFrom(booru)

        type("ca")
        elapse(SUGGESTION_DEBOUNCE_MILLIS)

        assertEquals(listOf(listOf("cat", "dog")), names)
    }
}
