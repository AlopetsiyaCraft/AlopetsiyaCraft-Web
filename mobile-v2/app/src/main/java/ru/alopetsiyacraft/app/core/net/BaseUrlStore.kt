package ru.alopetsiyacraft.app.core.net

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ru.alopetsiyacraft.app.BuildConfig

private val Context.settingsDataStore by preferencesDataStore(name = "alopetsiya_settings")

/**
 * Base URL is configurable and persisted. Debug builds point at the local dev
 * site (3001); release builds at the production server (3000).
 */
class BaseUrlStore(context: Context) {
    private val dataStore = context.settingsDataStore
    private val key = stringPreferencesKey("base_url")

    val default: String =
        if (BuildConfig.DEBUG) "http://10.0.2.2:3001" else "http://10.0.2.2:3000"

    @Volatile
    var current: String = default
        private set

    val flow: Flow<String> = dataStore.data.map { it[key] ?: default }

    suspend fun load() {
        current = flow.first()
    }

    suspend fun set(value: String) {
        val normalized = normalize(value)
        dataStore.edit { it[key] = normalized }
        current = normalized
    }

    fun normalize(value: String): String {
        val trimmed = value.trim().trimEnd('/')
        if (trimmed.isEmpty()) return default
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
    }
}
