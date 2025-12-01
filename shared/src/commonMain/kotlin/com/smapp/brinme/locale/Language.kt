package com.smapp.brinme.locale

enum class Language(val title: String, val code: String) {
    EN("EN", "en"),
    PL("PL", "pl"),
    RU("RU", "ru"),
    BY("BY", "be"),
    UA("UA", "uk");

    companion object {

        fun forLanguageCode(code: String): Language? {
            return entries.firstOrNull { it.code == code }
        }

        val DEFAULT = EN
    }
}
