package com.smapp.brinme.storage

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import com.smapp.brinme.data.AppSettings
import com.smapp.brinme.data.Theme
import com.smapp.brinme.util.flowForKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

@SuppressLint("UseKtx")
class AndroidAppSettingsStorage(context: Context) : AppSettingsStorage {

    private val prefs: SharedPreferences = context
        .getSharedPreferences(NAME_SETTINGS_PREFS, Context.MODE_PRIVATE)

    init {
        if (prefs.all.isEmpty()) {
            prefs.edit().putString(KEY_APP_SETTINGS, Json.encodeToString(AppSettings.Default)).apply()
        }
    }

    override val appSettings: Flow<AppSettings> = prefs
        .flowForKey<String>(KEY_APP_SETTINGS)
        .map { runCatching { Json.decodeFromString<AppSettings>(it) }.getOrDefault(AppSettings.Default) }

    override fun saveUiMode(theme: Theme) {
        val settings = readSettings()?.copy(theme = theme) ?: AppSettings.Default.copy(theme = theme)
        writeSettings(settings)
    }

    override fun clearSettings() {
        prefs.edit().remove(KEY_APP_SETTINGS).apply()
    }

    override fun readSettings(): AppSettings? =
        prefs.getString(KEY_APP_SETTINGS, null)?.let {
            runCatching { Json.decodeFromString<AppSettings>(it) }.getOrNull()
        }

    override fun writeSettings(settings: AppSettings) {
        prefs.edit().putString(KEY_APP_SETTINGS, Json.encodeToString(settings)).apply()
    }

    object Factory {
        @Volatile private var instance: AndroidAppSettingsStorage? = null

        fun getInstance(context: Context): AndroidAppSettingsStorage =
            instance ?: synchronized(this) {
                instance ?: AndroidAppSettingsStorage(context.applicationContext).also { instance = it }
            }
    }

    private companion object {
        private const val NAME_SETTINGS_PREFS = "settings_prefs"
        private const val KEY_APP_SETTINGS = "app_settings"
    }
}
