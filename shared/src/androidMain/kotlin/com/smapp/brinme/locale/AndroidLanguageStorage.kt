package com.smapp.brinme.locale

import android.app.Activity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

class AndroidLanguageStorage(private val activity: Activity) : LanguageStorage {

    override fun saveLanguage(languageCode: String) {
        activity.runOnUiThread {
            val appLocale = LocaleListCompat.forLanguageTags(languageCode)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }
}
