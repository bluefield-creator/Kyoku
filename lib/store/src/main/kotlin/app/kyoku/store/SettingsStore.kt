package app.kyoku.store

import android.content.Context
import android.content.SharedPreferences
import app.kyoku.booru.Credentials
import app.kyoku.booru.Rating
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsStore internal constructor(private val preferences: SharedPreferences) {
    constructor(context: Context) : this(context.storePreferences())

    private val currentBooruId = MutableStateFlow(readBooruId())
    private val currentRatings = MutableStateFlow(readRatings())
    private val currentDisplay = MutableStateFlow(readDisplay())
    private val currentSources = MutableStateFlow(SiteRecordsCodec.decodeSources(preferences.getString(StoreKeys.CUSTOM_SOURCES, null)))
    private val currentBlacklist = MutableStateFlow(StringListCodec.decode(preferences.getString(StoreKeys.BLACKLIST, null)))
    private val currentSites = MutableStateFlow(SiteRecordsCodec.decodeSites(preferences.getString(StoreKeys.VERIFIED_SITES, null)))
    private val credentialStates = PerBooru { booruId ->
        MutableStateFlow(CredentialsCodec.decode(preferences.getString(StoreKeys.credentials(booruId), null)))
    }

    val booruId: StateFlow<String> = currentBooruId

    val ratings: StateFlow<Set<Rating>> = currentRatings

    val display: StateFlow<DisplaySettings> = currentDisplay

    val customSources: StateFlow<List<CustomSource>> = currentSources

    val blacklist: StateFlow<List<String>> = currentBlacklist

    val verifiedSites: StateFlow<Map<String, VerifiedSite>> = currentSites

    fun credentials(booruId: String): Credentials? = credentialStates[booruId].value

    fun credentialsFlow(booruId: String): StateFlow<Credentials?> = credentialStates[booruId]

    @Synchronized
    fun setBooru(id: String) {
        if (id.isBlank() || id == currentBooruId.value) return
        currentBooruId.value = id
        preferences.edit().putString(StoreKeys.BOORU, id).apply()
    }

    @Synchronized
    fun setRatings(ratings: Set<Rating>) {
        if (ratings.isEmpty() || ratings == currentRatings.value) return
        currentRatings.value = ratings.toSet()
        preferences.edit().putStringSet(StoreKeys.RATINGS, ratings.mapTo(HashSet()) { it.name }).apply()
    }

    @Synchronized
    fun setDisplay(display: DisplaySettings) {
        if (display == currentDisplay.value) return
        currentDisplay.value = display
        preferences.edit()
            .putString(StoreKeys.GRID_DENSITY, display.gridDensity.name)
            .putString(StoreKeys.THUMBNAIL_QUALITY, display.thumbnailQuality.name)
            .putString(StoreKeys.IMAGE_QUALITY, display.imageQuality.name)
            .putBoolean(StoreKeys.AUTOPLAY_VIDEOS, display.autoplayVideos)
            .putBoolean(StoreKeys.START_MUTED, display.startMuted)
            .apply()
    }

    @Synchronized
    fun setBlacklist(entries: List<String>) {
        val cleaned = entries.map { it.trim().replace(Whitespace, " ") }.filter(String::isNotEmpty).distinct()
        if (cleaned == currentBlacklist.value) return
        currentBlacklist.value = cleaned
        preferences.edit().putString(StoreKeys.BLACKLIST, StringListCodec.encode(cleaned)).apply()
    }

    @Synchronized
    fun addSource(source: CustomSource) {
        val sources = currentSources.value.filterNot { it.id == source.id } + source
        currentSources.value = sources
        preferences.edit().putString(StoreKeys.CUSTOM_SOURCES, SiteRecordsCodec.encodeSources(sources)).apply()
    }

    @Synchronized
    fun removeSource(id: String) {
        val sources = currentSources.value.filterNot { it.id == id }
        if (sources.size == currentSources.value.size) return
        currentSources.value = sources
        credentialStates[id].value = null
        if (currentBooruId.value == id) currentBooruId.value = DEFAULT_BOORU_ID
        preferences.edit()
            .putString(StoreKeys.CUSTOM_SOURCES, SiteRecordsCodec.encodeSources(sources))
            .remove(StoreKeys.credentials(id))
            .putString(StoreKeys.BOORU, currentBooruId.value)
            .apply()
    }

    @Synchronized
    fun verifySite(domain: String, site: VerifiedSite) {
        val sites = currentSites.value + (domain to site)
        currentSites.value = sites
        preferences.edit().putString(StoreKeys.VERIFIED_SITES, SiteRecordsCodec.encodeSites(sites)).apply()
    }

    @Synchronized
    fun signIn(booruId: String, credentials: Credentials) {
        credentialStates[booruId].value = credentials
        preferences.edit().putString(StoreKeys.credentials(booruId), CredentialsCodec.encode(credentials)).apply()
    }

    @Synchronized
    fun signOut(booruId: String) {
        credentialStates[booruId].value = null
        preferences.edit().remove(StoreKeys.credentials(booruId)).apply()
    }

    private fun readBooruId(): String = preferences.getString(StoreKeys.BOORU, null) ?: DEFAULT_BOORU_ID

    private fun readRatings(): Set<Rating> {
        val names = preferences.getStringSet(StoreKeys.RATINGS, null) ?: return DEFAULT_RATINGS
        return Rating.entries.filterTo(HashSet()) { it.name in names }.ifEmpty { DEFAULT_RATINGS }
    }

    private fun readDisplay(): DisplaySettings {
        val defaults = DisplaySettings()
        return DisplaySettings(
            gridDensity = readEnum(StoreKeys.GRID_DENSITY, defaults.gridDensity),
            thumbnailQuality = readEnum(StoreKeys.THUMBNAIL_QUALITY, defaults.thumbnailQuality),
            imageQuality = readEnum(StoreKeys.IMAGE_QUALITY, defaults.imageQuality),
            autoplayVideos = preferences.getBoolean(StoreKeys.AUTOPLAY_VIDEOS, defaults.autoplayVideos),
            startMuted = preferences.getBoolean(StoreKeys.START_MUTED, defaults.startMuted),
        )
    }

    private inline fun <reified E : Enum<E>> readEnum(key: String, default: E): E {
        val name = preferences.getString(key, null)
        return enumValues<E>().firstOrNull { it.name == name } ?: default
    }

    companion object {
        private val Whitespace = Regex("\\s+")
        const val DEFAULT_BOORU_ID = "danbooru"
        val DEFAULT_RATINGS: Set<Rating> = setOf(Rating.General, Rating.Sensitive)
    }
}
