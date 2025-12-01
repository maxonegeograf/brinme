package com.smapp.brinme.data

import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(
    val theme: Theme,
) {
    companion object {
        val Default = AppSettings(
            theme = Theme.Auto
        )
    }
}

enum class Theme {
    Auto,
    Light,
    Dark;
}

