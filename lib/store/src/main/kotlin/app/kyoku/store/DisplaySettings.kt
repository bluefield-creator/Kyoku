package app.kyoku.store

enum class GridDensity { Compact, Comfortable, Large }

enum class ThumbnailQuality { Standard, High }

enum class ImageQuality { Balanced, Original }

data class DisplaySettings(
    val gridDensity: GridDensity = GridDensity.Comfortable,
    val thumbnailQuality: ThumbnailQuality = ThumbnailQuality.Standard,
    val imageQuality: ImageQuality = ImageQuality.Balanced,
    val autoplayVideos: Boolean = true,
    val startMuted: Boolean = true,
)
