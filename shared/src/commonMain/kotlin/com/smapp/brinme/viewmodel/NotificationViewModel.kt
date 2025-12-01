package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> get() = _notifications

    fun addNotification(notification: Notification) {
        coroutineScope.launch {
            _notifications.value += notification
        }
    }

    fun clearNotifications() {
        coroutineScope.launch {
            _notifications.value = emptyList()
        }
    }
}
