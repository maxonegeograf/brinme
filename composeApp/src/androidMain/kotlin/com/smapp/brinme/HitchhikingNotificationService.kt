package com.smapp.brinme

import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.smapp.brinme.storage.AndroidNotificationStorage
import com.smapp.brinme.storage.NotificationStorage

class HitchhikingNotificationService : FirebaseMessagingService() {

    private val notificationManager: NotificationManager
        get() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private val notificationStorage: NotificationStorage
        get() = AndroidNotificationStorage.Factory.getInstance(this)

    override fun onNewToken(token: String) {
        Log.d("FCM", "onNewToken: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        if (!notificationStorage.areNotificationsEnabled()) {
            return
        }

        message.notification?.let {
            showNotification(it.title, it.body)
        }
    }

    private fun showNotification(title: String?, body: String?) {
        val notification =
            NotificationCompat.Builder(this, HitchhikingApp.GENERAL_NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_delete) // TODO: Replace with custom icon
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        private const val NOTIFICATION_ID = 123
    }
}