package com.smapp.brinme.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.Routes
import com.smapp.brinme.components.AcceptRequestButton
import com.smapp.brinme.components.ArrowRightIcon
import com.smapp.brinme.components.ConfirmationDialog
import com.smapp.brinme.components.NoItemsText
import com.smapp.brinme.components.ProfileDialog
import com.smapp.brinme.components.RejectRequestButton
import com.smapp.brinme.data.Request
import com.smapp.brinme.data.RequestStatus
import com.smapp.brinme.screens.main.LoadingIndicator
import com.smapp.brinme.viewmodel.ChatViewModel
import com.smapp.brinme.viewmodel.LoadRequestsViewModel
import com.smapp.brinme.viewmodel.RequestViewModel
import com.smapp.brinme.viewmodel.RideViewModel
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.no_requests
import brinme.composeapp.generated.resources.ride_requests
import org.jetbrains.compose.resources.stringResource
import com.smapp.brinme.viewmodel.RequestActionState

@Composable
fun RideRequestsScreen(
    navController: NavController,
    loadRequestsViewModel: LoadRequestsViewModel,
    requestViewModel: RequestViewModel,
    rideViewModel: RideViewModel,
    chatViewModel: ChatViewModel,
    dataType: String
) {
    var showProfileDialog by remember { mutableStateOf(false) }
    val requestsState by loadRequestsViewModel.rideRequestsState.collectAsState()
    val requestState by requestViewModel.requestState.collectAsState()
    val rideState by rideViewModel.rideState.collectAsState()
    val requester = requestState.requester
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(Unit) {
        rideState.ride?.let {
            if (dataType == "all") loadRequestsViewModel.getRideRequests(it.requests)
            else loadRequestsViewModel.getAcceptedRideRequests(it.requests)
        }
    }

    LaunchedEffect(requestState.error) {
        requestState.error?.let {
            snackbarHostState.showSnackbar(it)
            requestViewModel.clearError()
        }
    }

    LaunchedEffect(requestsState.error) {
        requestsState.error?.let {
            snackbarHostState.showSnackbar(it)
            loadRequestsViewModel.clearLoadError()
        }
    }

    LaunchedEffect(requestState.actionState) {
        when (val actionState = requestState.actionState) {
            is RequestActionState.Accepted -> {
                snackbarHostState.showSnackbar(actionState.message)
                requestViewModel.clearActionState()
            }
            is RequestActionState.Rejected -> {
                snackbarHostState.showSnackbar(actionState.message)
                requestViewModel.clearActionState()
            }
            else -> {}
        }
    }

    if (showProfileDialog && requester != null) {
        var onChatClick = {}
        if (chatViewModel.getUserId() != requester.userId) onChatClick = {
            chatViewModel.initChat(requester)
            navController.navigate(Routes.CHAT)
        }
        ProfileDialog(
            user = requester,
            onChatClick = onChatClick
        ) {
            showProfileDialog = false
        }
    }

    Scaffold(snackbarHost = {
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.padding(bottom = 10.dp)
        )
    }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(32.dp)
        ) {
            Text(
                text = stringResource(Res.string.ride_requests),
                style = typography.titleMedium,
                color = color.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (requestsState.isLoading) { LoadingIndicator() }

            val requests = requestsState.requests
            if (requests.isNotEmpty()) {
                requests.forEach { request ->
                    var (onAccept, onReject) = {} to {}
                    if (request.status == RequestStatus.PENDING.name) {
                        onAccept = { requestViewModel.acceptRequest(request) }
                        onReject = { requestViewModel.rejectRequest(request) }
                    }

                    ReceivedRequestCard(
                        request = request,
                        onRequestClick = {
                            requestViewModel.loadRequester(request.userId)
                            showProfileDialog = true
                        },
                        onAccept = onAccept,
                        onReject = onReject
                    )

                    if (request.requestId != requests.last().requestId) Spacer(Modifier.height(24.dp))
                }
            } else NoItemsText(stringResource(Res.string.no_requests))
        }
    }
}

@Composable
fun ReceivedRequestCard(
    request: Request,
    onRequestClick: () -> Unit,
    onAccept: () -> Unit = {},
    onReject: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRequestClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        DirectionRow(request)

        HorizontalDivider()

        RequestInfoRow(request)

        HorizontalDivider()

        if (request.status == RequestStatus.ACCEPTED.name) {
            CancelRequestRow(request.status)
        } else {
            AcceptRejectRequestRow(
                onAccept = { onAccept() },
                onReject = { onReject() }
            )
        }
    }
}

@Composable
fun DirectionRow(request: Request) {
    Row(
        modifier = Modifier
            .wrapContentHeight()
            .height(IntrinsicSize.Max)
            .padding(vertical = 12.dp, horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = request.points.firstOrNull()?.name ?: "",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Column(
            modifier = Modifier.weight(0.33f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ArrowRightIcon()
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                text = request.points.lastOrNull()?.name ?: "—",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AcceptRejectRequestRow(
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var action = onAccept

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            AcceptRequestButton {
                action = onAccept
                showConfirmationDialog = true
            }
        }

        VerticalDivider(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            RejectRequestButton {
                action = onReject
                showConfirmationDialog = true
            }
        }
    }

    if (showConfirmationDialog) {
        ConfirmationDialog(
            onDismissClick = { showConfirmationDialog = false },
            onConfirmClick = {
                action()
                showConfirmationDialog = false
            }
        )
    }
}
