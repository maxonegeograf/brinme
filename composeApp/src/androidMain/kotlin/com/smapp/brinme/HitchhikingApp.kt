package com.smapp.brinme

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

class HitchhikingApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createGeneralNotificationChannel()
    }

    private fun NotificationManager.createGeneralNotificationChannel() {
        val generalChannel = NotificationChannel(
            GENERAL_NOTIFICATION_CHANNEL_ID,
            getString(R.string.general_notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )
        this.createNotificationChannel(generalChannel)
    }

    companion object {
        const val GENERAL_NOTIFICATION_CHANNEL_ID = "general"
    }
}