package app.kyoku.store

internal object StoreKeys {
    const val FILE = "kyoku_store"
    const val BOORU = "booru"
    const val RATINGS = "ratings"
    const val GRID_DENSITY = "display.grid_density"
    const val THUMBNAIL_QUALITY = "display.thumbnail_quality"
    const val IMAGE_QUALITY = "display.image_quality"
    const val AUTOPLAY_VIDEOS = "display.autoplay_videos"
    const val START_MUTED = "display.start_muted"
    const val CUSTOM_SOURCES = "sources.custom"
    const val BLACKLIST = "blacklist"
    const val VERIFIED_SITES = "sites.verified"

    fun credentials(booruId: String) = "credentials.$booruId"
    fun history(booruId: String) = "history.$booruId"
    fun saved(booruId: String) = "saved.$booruId"
}
