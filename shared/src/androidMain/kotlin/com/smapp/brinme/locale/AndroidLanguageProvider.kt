package com.smapp.brinme.locale

import androidx.appcompat.app.AppCompatDelegate

class AndroidLanguageProvider : LanguageProvider {

    override fun getSelectedLanguage(): Language {
        val languageCode = AppCompatDelegate.getApplicationLocales()
            .toLanguageTags()
            .lowercase()
            .trim()
        return Language.forLanguageCode(languageCode) ?: Language.DEFAULT
    }

    override fun getAllLanguages(): List<Language> {
        return Language.entries.toList()
    }
}
