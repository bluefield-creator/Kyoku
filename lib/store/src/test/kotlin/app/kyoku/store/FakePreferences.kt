package app.kyoku.store

import android.content.SharedPreferences

class FakePreferences : SharedPreferences {
    private val committed = mutableMapOf<String, Any?>()

    var applyCount = 0
        private set

    var commitCount = 0
        private set

    val keys: Set<String> get() = committed.keys

    override fun getAll(): Map<String, *> = committed.toMap()

    override fun getString(key: String, defValue: String?): String? = committed[key] as String? ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? =
        committed[key] as Set<String>? ?: defValues

    override fun getInt(key: String, defValue: Int): Int = committed[key] as Int? ?: defValue

    override fun getLong(key: String, defValue: Long): Long = committed[key] as Long? ?: defValue

    override fun getFloat(key: String, defValue: Float): Float = committed[key] as Float? ?: defValue

    override fun getBoolean(key: String, defValue: Boolean): Boolean = committed[key] as Boolean? ?: defValue

    override fun contains(key: String): Boolean = key in committed

    override fun edit(): SharedPreferences.Editor = FakeEditor()

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) = Unit

    private inner class FakeEditor : SharedPreferences.Editor {
        private val staged = mutableMapOf<String, Any?>()
        private val removed = mutableSetOf<String>()
        private var cleared = false

        override fun putString(key: String, value: String?) = stage(key, value)

        override fun putStringSet(key: String, values: Set<String>?) = stage(key, values?.toSet())

        override fun putInt(key: String, value: Int) = stage(key, value)

        override fun putLong(key: String, value: Long) = stage(key, value)

        override fun putFloat(key: String, value: Float) = stage(key, value)

        override fun putBoolean(key: String, value: Boolean) = stage(key, value)

        override fun remove(key: String): SharedPreferences.Editor {
            staged.remove(key)
            removed += key
            return this
        }

        override fun clear(): SharedPreferences.Editor {
            cleared = true
            return this
        }

        override fun commit(): Boolean {
            commitCount++
            flush()
            return true
        }

        override fun apply() {
            applyCount++
            flush()
        }

        private fun stage(key: String, value: Any?): SharedPreferences.Editor {
            removed -= key
            staged[key] = value
            return this
        }

        private fun flush() {
            if (cleared) committed.clear()
            removed.forEach(committed::remove)
            committed.putAll(staged)
        }
    }
}
