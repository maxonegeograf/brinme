package com.smapp.brinme.viewmodel

import com.smapp.brinme.appinfo.AppInfoProvider
import com.smapp.brinme.data.Theme
import com.smapp.brinme.locale.Language
import com.smapp.brinme.locale.LanguageProvider
import com.smapp.brinme.locale.LanguageStorage
import com.smapp.brinme.storage.NotificationStorage
import com.smapp.brinme.storage.AppSettingsStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val settingsStorage: AppSettingsStorage,
    private val appInfoProvider: AppInfoProvider,
    private val languageProvider: LanguageProvider,
    private val languageStorage: LanguageStorage,
    private val notificationStorage: NotificationStorage,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main),
) {

    private val _settingsState = MutableStateFlow(SettingsState.Initial)
    val settingsState: StateFlow<SettingsState> = _settingsState.asStateFlow()

    fun initialize() {
        val selectedLanguage = languageProvider.getSelectedLanguage()
        val languageIndex = languageProvider.getAllLanguages().indexOfFirst { language ->
            language.code == selectedLanguage.code
        }

        _settingsState.update {
            it.copy(
                appName = appInfoProvider.getAppName(),
                appVersion = appInfoProvider.getAppVersion(),
                languageOptions = languageProvider.getAllLanguages().map { language -> language.title },
                languageIndex = if (languageIndex == -1) 0 else languageIndex
            )
        }

        loadAppSettings()
    }

    fun loadAppSettings() {
        _settingsState.update { it.copy(isLoading = true) }
        settingsStorage.appSettings
            .onEach { appSettings ->
                val themeIndex = when (appSettings.theme) {
                    Theme.Light -> 1
                    Theme.Dark -> 2
                    else -> 0
                }
                _settingsState.update {
                    it.copy(isLoading = false, themeIndex = themeIndex)
                }
            }
            .launchIn(coroutineScope)
    }

    fun setThemeIndex(index: Int) {
        _settingsState.update { it.copy(themeIndex = index) }
        val theme = when (index) {
            1 -> Theme.Light
            2 -> Theme.Dark
            else -> Theme.Auto
        }
        settingsStorage.saveUiMode(theme)
    }

    fun setLanguageIndex(index: Int) {
        _settingsState.update { it.copy(languageIndex = index) }
        languageStorage.saveLanguage(languageProvider.getAllLanguages()[index].code)
    }

    fun enableNotifications() {
        notificationStorage.saveNotificationsEnabled(true)
    }

    fun disableNotifications() {
        notificationStorage.saveNotificationsEnabled(false)
    }
}

data class SettingsState(
    val isLoading: Boolean,
    val themeIndex: Int,
    val languageOptions: List<String>,
    val languageIndex: Int,
    val appName: String,
    val appVersion: String,
) {
    companion object {
        val Initial = SettingsState(
            isLoading = true,
            themeIndex = 0,
            languageOptions = Language.entries.map { it.title },
            languageIndex = 0,
            appName = "Brinme",
            appVersion = "1.0"
        )
    }
}
