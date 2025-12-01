package com.smapp.brinme.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smapp.brinme.components.NoItemsText
import com.smapp.brinme.viewmodel.NotificationViewModel
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.my_requests
import brinme.composeapp.generated.resources.no_notifications
import org.jetbrains.compose.resources.stringResource
import java.util.Collections.emptyList

@Composable
fun NotificationsScreen(notificationViewModel: NotificationViewModel) {
    var notifications by remember { mutableStateOf<List<String>>(emptyList()) }

    val isLoading = true
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(Unit) {
        //notificationViewModel.getNotifications()
    }

    /*
    LaunchedEffect(requestsState) {
        when (requestsState) {
            is NotificationsGettingState.Success -> {
                notifications = (requestsState as NotificationsGettingState.Success).requests
                notificationViewModel.resetNotificationsGettingState()
            }

            is NotificationsGettingState.Error -> {
                snackbarHostState.showSnackbar((requestsState as NotificationsGettingState.Error).message)
                notificationViewModel.resetNotificationsGettingState()
            }

            else -> {}
        }
    }

     */

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp)
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        Text(
            text = stringResource(Res.string.my_requests),
            style = typography.titleMedium,
            color = color.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (notifications.isNotEmpty()) {
            /*
            notifications.forEach { (notification) ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = color.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {

                    }
                }
            }

             */
        } else {
            NoItemsText(text = stringResource(Res.string.no_notifications))
        }

        Spacer(Modifier.height(24.dp))
    }
}