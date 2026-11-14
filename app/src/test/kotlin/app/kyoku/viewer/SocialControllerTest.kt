package app.kyoku.viewer

import app.kyoku.booru.SocialStatus
import app.kyoku.booru.Vote
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SocialControllerTest {
    private val post = testPost(id = 9)
    private val signedIn = MutableStateFlow(true)

    private fun TestScope.controller(social: FakeSocial): SocialController {
        val controller = SocialController(social, signedIn, backgroundScope)
        runCurrent()
        return controller
    }

    private fun TestScope.collectEvents(controller: SocialController): List<SocialEvent> {
        val events = mutableListOf<SocialEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { controller.events.collect(events::add) }
        return events
    }

    @Test
    fun `load stores the status of a signed in user`() = runTest {
        val social = FakeSocial(SocialStatus(favorited = true, vote = Vote.Down))
        val controller = controller(social)

        controller.load(post)

        assertEquals(SocialState(SocialStatus(favorited = true, vote = Vote.Down)), controller.states.value[post.id])
    }

    @Test
    fun `load skips signed out users`() = runTest {
        signedIn.value = false
        val social = FakeSocial()
        val controller = controller(social)

        controller.load(post)

        assertEquals(emptyList(), social.calls)
        assertNull(controller.states.value[post.id])
    }

    @Test
    fun `load reads each post once`() = runTest {
        val social = FakeSocial()
        val controller = controller(social)

        controller.load(post)
        controller.load(post)

        assertEquals(listOf("status"), social.calls)
    }

    @Test
    fun `load failure leaves the status unknown`() = runTest {
        val social = FakeSocial().apply { statusFailure = IOException("offline") }
        val controller = controller(social)

        controller.load(post)

        assertNull(controller.states.value[post.id])
    }

    @Test
    fun `favorite is applied before the request finishes`() = runTest {
        val social = FakeSocial().apply { gate = CompletableDeferred() }
        val controller = controller(social)
        controller.load(post)

        controller.toggleFavorite(post)
        runCurrent()

        assertEquals(true, controller.states.value.getValue(post.id).current.favorited)
        social.gate?.complete(Unit)
        runCurrent()
        assertEquals(listOf("status", "favorite:true", "status"), social.calls)
    }

    @Test
    fun `favorite rereads the status because the server also votes`() = runTest {
        val social = FakeSocial()
        val controller = controller(social)
        controller.load(post)

        controller.toggleFavorite(post)
        runCurrent()

        val state = controller.states.value.getValue(post.id)
        assertEquals(SocialStatus(favorited = true, vote = Vote.Up), state.current)
        assertEquals(1, state.favoritesDelta)
        assertEquals(1, state.scoreDelta)
    }

    @Test
    fun `failed favorite rolls back and reports the reason`() = runTest {
        val social = FakeSocial().apply { failure = IOException("Rate limited") }
        val controller = controller(social)
        val events = collectEvents(controller)
        controller.load(post)

        controller.toggleFavorite(post)
        runCurrent()

        assertEquals(SocialState(SocialStatus()), controller.states.value.getValue(post.id))
        assertEquals(listOf<SocialEvent>(SocialEvent.Failed("Rate limited")), events)
    }

    @Test
    fun `voting the same direction twice removes the vote`() = runTest {
        val social = FakeSocial()
        val controller = controller(social)
        controller.load(post)

        controller.vote(post, Vote.Up)
        runCurrent()
        controller.vote(post, Vote.Up)
        runCurrent()

        assertEquals(listOf("status", "vote:Up", "vote:None"), social.calls)
        assertEquals(Vote.None, controller.states.value.getValue(post.id).current.vote)
    }

    @Test
    fun `voting the other direction replaces the vote`() = runTest {
        val social = FakeSocial(SocialStatus(vote = Vote.Up))
        val controller = controller(social)
        controller.load(post)

        controller.vote(post, Vote.Down)
        runCurrent()

        val state = controller.states.value.getValue(post.id)
        assertEquals(Vote.Down, state.current.vote)
        assertEquals(-2, state.scoreDelta)
    }

    @Test
    fun `failed vote rolls back`() = runTest {
        val social = FakeSocial().apply { failure = IOException("Denied") }
        val controller = controller(social)
        controller.load(post)

        controller.vote(post, Vote.Down)
        runCurrent()

        assertEquals(Vote.None, controller.states.value.getValue(post.id).current.vote)
    }

    @Test
    fun `taps are ignored while a request is running`() = runTest {
        val social = FakeSocial().apply { gate = CompletableDeferred() }
        val controller = controller(social)
        controller.load(post)

        controller.vote(post, Vote.Up)
        runCurrent()
        controller.vote(post, Vote.Down)
        controller.toggleFavorite(post)
        social.gate?.complete(Unit)
        runCurrent()

        assertEquals(listOf("status", "vote:Up"), social.calls)
    }

    @Test
    fun `signed out taps ask for a sign in without a request`() = runTest {
        signedIn.value = false
        val social = FakeSocial()
        val controller = controller(social)
        val events = collectEvents(controller)

        controller.toggleFavorite(post)
        controller.vote(post, Vote.Up)
        runCurrent()

        assertEquals(emptyList(), social.calls)
        assertEquals(listOf(SocialEvent.SignInRequired, SocialEvent.SignInRequired), events)
    }

    @Test
    fun `a tap before the status is known reads it first`() = runTest {
        val social = FakeSocial(SocialStatus(favorited = true))
        val controller = controller(social)

        controller.toggleFavorite(post)
        runCurrent()

        assertEquals(listOf("status", "favorite:false", "status"), social.calls)
        assertEquals(false, controller.states.value.getValue(post.id).current.favorited)
    }

    @Test
    fun `signing out forgets cached statuses`() = runTest {
        val controller = controller(FakeSocial())
        controller.load(post)

        signedIn.value = false
        runCurrent()

        assertEquals(emptyMap(), controller.states.value)
    }
}
