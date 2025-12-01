package com.smapp.brinme.locale

interface LanguageProvider {
    fun getSelectedLanguage(): Language
    fun getAllLanguages(): List<Language>
}
