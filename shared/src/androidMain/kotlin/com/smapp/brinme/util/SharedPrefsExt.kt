package com.smapp.brinme.util

import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

inline fun <reified T> SharedPreferences.flowForKey(key: String) = callbackFlow {
    val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, prefsKey ->
        if (key == prefsKey) {
            val value = getValueForType<T>(key)
            trySend(value)
        }
    }
    registerOnSharedPreferenceChangeListener(listener)
    if (contains(key)) {
        val value = getValueForType<T>(key)
        send(value)
    }
    awaitClose { unregisterOnSharedPreferenceChangeListener(listener) }
}

inline fun <reified T> SharedPreferences.getValueForType(key: String): T {
    return when (T::class) {
        String::class -> getString(key, "")
        Int::class -> getInt(key, 0)
        Long::class -> getLong(key, 0L)
        Float::class -> getFloat(key, 0f)
        else -> error("Operation is not supported by Shared Preferences.")
    } as T
}
