package app.kyoku.viewer

import app.kyoku.BuildConfig

internal val MediaHeaders: Map<String, String> = mapOf("User-Agent" to "Kyoku/${BuildConfig.VERSION_NAME}")
