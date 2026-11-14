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
    private val credentialStates = PerBooru { booruId ->
        MutableStateFlow(CredentialsCodec.decode(preferences.getString(StoreKeys.credentials(booruId), null)))
    }

    val booruId: StateFlow<String> = currentBooruId

    val ratings: StateFlow<Set<Rating>> = currentRatings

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

    companion object {
        const val DEFAULT_BOORU_ID = "danbooru"
        val DEFAULT_RATINGS: Set<Rating> = setOf(Rating.General, Rating.Sensitive)
    }
}
