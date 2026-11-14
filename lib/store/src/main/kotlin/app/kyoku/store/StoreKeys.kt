package app.kyoku.store

internal object StoreKeys {
    const val FILE = "kyoku_store"
    const val BOORU = "booru"
    const val RATINGS = "ratings"

    fun credentials(booruId: String) = "credentials.$booruId"
    fun history(booruId: String) = "history.$booruId"
    fun saved(booruId: String) = "saved.$booruId"
}
