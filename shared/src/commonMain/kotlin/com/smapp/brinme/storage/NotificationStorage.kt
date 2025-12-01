package com.smapp.brinme.storage

interface NotificationStorage {
    fun areNotificationsEnabled(): Boolean
    fun saveNotificationsEnabled(value: Boolean)
}