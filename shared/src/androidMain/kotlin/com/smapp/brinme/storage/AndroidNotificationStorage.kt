package com.smapp.brinme.storage

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

class AndroidNotificationStorage(context: Context) : NotificationStorage {

    private val prefs: SharedPreferences = context
        .getSharedPreferences(NAME_NOTIFICATION_PREFS, Context.MODE_PRIVATE)

    override fun areNotificationsEnabled(): Boolean {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, false)
    }

    @SuppressLint("UseKtx")
    override fun saveNotificationsEnabled(value: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, value).apply()
    }

    object Factory {
        @Volatile
        private var instance: AndroidNotificationStorage? = null

        fun getInstance(context: Context): AndroidNotificationStorage =
            instance ?: synchronized(this) {
                instance ?: AndroidNotificationStorage(context.applicationContext).also {
                    instance = it
                }
            }
    }

    private companion object {
        private const val NAME_NOTIFICATION_PREFS = "notification_prefs"
        private const val KEY_NOTIFICATIONS_ENABLED = "are_notifications_enabled"
    }
}