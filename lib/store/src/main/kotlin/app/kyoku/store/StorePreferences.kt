package app.kyoku.store

import android.content.Context
import android.content.SharedPreferences

internal fun Context.storePreferences(): SharedPreferences =
    applicationContext.getSharedPreferences(StoreKeys.FILE, Context.MODE_PRIVATE)
