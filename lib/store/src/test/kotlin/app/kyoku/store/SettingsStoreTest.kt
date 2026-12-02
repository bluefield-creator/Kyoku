package app.kyoku.store

import app.kyoku.booru.Credentials
import app.kyoku.booru.Rating
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class SettingsStoreTest {
    private val preferences = FakePreferences()
    private val settings = SettingsStore(preferences)

    @Test
    fun `defaults to danbooru`() {
        assertEquals("danbooru", settings.booruId.value)
    }

    @Test
    fun `remembers the chosen booru`() {
        settings.setBooru("gelbooru")

        assertEquals("gelbooru", settings.booruId.value)
        assertEquals("gelbooru", SettingsStore(preferences).booruId.value)
    }

    @Test
    fun `ignores a blank booru`() {
        settings.setBooru("  ")

        assertEquals("danbooru", settings.booruId.value)
        assertEquals(0, preferences.applyCount)
    }

    @Test
    fun `defaults to general and sensitive ratings`() {
        assertEquals(setOf(Rating.General, Rating.Sensitive), settings.ratings.value)
    }

    @Test
    fun `remembers the chosen ratings`() {
        settings.setRatings(setOf(Rating.Questionable, Rating.Explicit))

        assertEquals(setOf(Rating.Questionable, Rating.Explicit), settings.ratings.value)
        assertEquals(setOf(Rating.Questionable, Rating.Explicit), SettingsStore(preferences).ratings.value)
    }

    @Test
    fun `never stores an empty rating set`() {
        settings.setRatings(setOf(Rating.Explicit))
        settings.setRatings(emptySet())

        assertEquals(setOf(Rating.Explicit), settings.ratings.value)
        assertEquals(setOf(Rating.Explicit), SettingsStore(preferences).ratings.value)
        assertEquals(1, preferences.applyCount)
    }

    @Test
    fun `falls back to the default ratings when the stored set is unusable`() {
        preferences.edit().putStringSet(StoreKeys.RATINGS, setOf("Unknown")).apply()

        assertEquals(SettingsStore.DEFAULT_RATINGS, SettingsStore(preferences).ratings.value)
    }

    @Test
    fun `copies the rating set it is given`() {
        val chosen = mutableSetOf(Rating.General)
        settings.setRatings(chosen)
        chosen += Rating.Explicit

        assertEquals(setOf(Rating.General), settings.ratings.value)
    }

    @Test
    fun `starts signed out`() {
        assertNull(settings.credentials("danbooru"))
        assertNull(settings.credentialsFlow("danbooru").value)
    }

    @Test
    fun `sign in is visible to the synchronous read and the flow`() {
        val credentials = Credentials("nene", "secret")
        val flow = settings.credentialsFlow("danbooru")

        settings.signIn("danbooru", credentials)

        assertEquals(credentials, settings.credentials("danbooru"))
        assertEquals(credentials, flow.value)
    }

    @Test
    fun `sign out clears the credentials and the stored key`() {
        settings.signIn("danbooru", Credentials("nene", "secret"))
        settings.signOut("danbooru")

        assertNull(settings.credentials("danbooru"))
        assertNull(SettingsStore(preferences).credentials("danbooru"))
        assertFalse(StoreKeys.credentials("danbooru") in preferences.keys)
    }

    @Test
    fun `scopes credentials per booru`() {
        settings.signIn("danbooru", Credentials("nene", "one"))
        settings.signIn("gelbooru", Credentials("momo", "two"))
        settings.signOut("danbooru")

        assertNull(settings.credentials("danbooru"))
        assertEquals(Credentials("momo", "two"), settings.credentials("gelbooru"))
    }

    @Test
    fun `credentials survive a restart`() {
        settings.signIn("danbooru", Credentials("nene", "secret"))

        assertEquals(Credentials("nene", "secret"), SettingsStore(preferences).credentials("danbooru"))
    }

    @Test
    fun `a corrupt stored credential reads as signed out`() {
        preferences.edit().putString(StoreKeys.credentials("danbooru"), "garbage").apply()

        assertNull(SettingsStore(preferences).credentials("danbooru"))
    }

    @Test
    fun `remembers display settings`() {
        val display = DisplaySettings(
            gridDensity = GridDensity.Large,
            thumbnailQuality = ThumbnailQuality.High,
            imageQuality = ImageQuality.Original,
            autoplayVideos = false,
            startMuted = false,
        )

        settings.setDisplay(display)

        assertEquals(display, settings.display.value)
        assertEquals(display, SettingsStore(preferences).display.value)
    }

    @Test
    fun `an unknown stored quality reads as the default`() {
        preferences.edit().putString(StoreKeys.IMAGE_QUALITY, "Ultra").apply()

        assertEquals(ImageQuality.Balanced, SettingsStore(preferences).display.value.imageQuality)
    }

    @Test
    fun `remembers custom sources`() {
        val source = CustomSource("custom:booru.example", "Example", "https://booru.example/")

        settings.addSource(source)

        assertEquals(listOf(source), SettingsStore(preferences).customSources.value)
    }

    @Test
    fun `removing the active source signs out and falls back to danbooru`() {
        val source = CustomSource("custom:booru.example", "Example", "https://booru.example/")
        settings.addSource(source)
        settings.setBooru(source.id)
        settings.signIn(source.id, Credentials("nene", "secret"))

        settings.removeSource(source.id)

        val reloaded = SettingsStore(preferences)
        assertEquals("danbooru", reloaded.booruId.value)
        assertNull(reloaded.credentials(source.id))
        assertEquals(emptyList(), reloaded.customSources.value)
    }

    @Test
    fun `remembers a cleaned blacklist`() {
        settings.setBlacklist(listOf("  spider   insect ", "", "guro", "guro"))

        assertEquals(listOf("spider insect", "guro"), SettingsStore(preferences).blacklist.value)
    }

    @Test
    fun `remembers verified sites`() {
        settings.verifySite("booru.example", VerifiedSite("Mozilla/5.0", 42))

        assertEquals(mapOf("booru.example" to VerifiedSite("Mozilla/5.0", 42)), SettingsStore(preferences).verifiedSites.value)
    }

    @Test
    fun `writes asynchronously`() {
        settings.setBooru("gelbooru")
        settings.setRatings(setOf(Rating.General))
        settings.signIn("gelbooru", Credentials("nene", "secret"))
        settings.signOut("gelbooru")

        assertEquals(4, preferences.applyCount)
        assertEquals(0, preferences.commitCount)
    }
}
