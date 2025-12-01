package com.smapp.brinme.storage

import com.smapp.brinme.data.AppSettings
import com.smapp.brinme.data.Theme
import kotlinx.coroutines.flow.Flow

interface AppSettingsStorage {
    val appSettings: Flow<AppSettings>
    fun readSettings(): AppSettings?
    fun writeSettings(settings: AppSettings)
    fun clearSettings()
    fun saveUiMode(theme: Theme)
}
