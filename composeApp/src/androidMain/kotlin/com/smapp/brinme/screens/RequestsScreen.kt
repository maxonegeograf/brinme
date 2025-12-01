package com.smapp.brinme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.Routes
import com.smapp.brinme.components.CancelRequestButton
import com.smapp.brinme.components.ConfirmationDialog
import com.smapp.brinme.components.NoItemsText
import com.smapp.brinme.components.PackageIcon
import com.smapp.brinme.components.PassengerIcon
import com.smapp.brinme.components.XText
import com.smapp.brinme.data.Request
import com.smapp.brinme.data.RequestStatus
import com.smapp.brinme.screens.main.LoadingIndicator
import com.smapp.brinme.utils.GreenAccepted
import com.smapp.brinme.utils.RedDeclined
import com.smapp.brinme.utils.YellowPending
import com.smapp.brinme.viewmodel.LoadRequestsViewModel
import com.smapp.brinme.viewmodel.RequestActionState
import com.smapp.brinme.viewmodel.RequestViewModel
import com.smapp.brinme.viewmodel.RideViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun RequestsScreen(
    navController: NavController,
    loadRequestsViewModel: LoadRequestsViewModel,
    requestViewModel: RequestViewModel,
    rideViewModel: RideViewModel
) {
    val requestsState by loadRequestsViewModel.requestsState.collectAsState()
    val requestState by requestViewModel.requestState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(Unit) {
        loadRequestsViewModel.getUserRequests()
    }

    LaunchedEffect(requestsState.error) {
        requestsState.error?.let {
            snackbarHostState.showSnackbar(it)
            loadRequestsViewModel.clearError()
        }
    }

    LaunchedEffect(requestState.error) {
        requestState.error?.let {
            snackbarHostState.showSnackbar(it)
            requestViewModel.clearError()
        }
    }

    LaunchedEffect(requestState.actionState) {
        when (val actionState = requestState.actionState) {
            is RequestActionState.Cancelled -> {
                snackbarHostState.showSnackbar(actionState.message)
                loadRequestsViewModel.getUserRequests()
                requestViewModel.clearActionState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp)
    ) {
        Text(
            text = stringResource(Res.string.my_requests),
            style = typography.titleMedium,
            color = color.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (requestsState.isLoading) { LoadingIndicator() }

        if (requestsState.requests.isNotEmpty()) {
            requestsState.requests.forEach { request ->
                val onCancelClick: () -> Unit = if (request.status == RequestStatus.ACCEPTED.name) {
                    { requestViewModel.cancelAcceptedRequest(request) }
                } else { { requestViewModel.cancelRequest(request) } }

                MyRequestCard(
                    request = request,
                    onRequestClick = {
                        rideViewModel.loadRideById(request.rideId, request.points.first(), request.points.last())
                        navController.navigate(Routes.RIDE_MAP)
                    },
                    onCancelClick = onCancelClick
                )

                Spacer(Modifier.height(24.dp))
            }
        } else {
            NoItemsText(text = stringResource(Res.string.no_requests))
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun MyRequestCard(
    request: Request,
    onRequestClick: () -> Unit,
    onCancelClick: () -> Unit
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

        CancelRequestRow(request.status) { onCancelClick() }
    }
}

@Composable
fun RequestInfoRow(request: Request) {
    val passengers = request.passengers
    val packages = request.packages

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.your_request) + ": ",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.weight(1f))

        RequestInfoPart(passengers.toString()) { PassengerIcon() }

        Spacer(modifier = Modifier.width(16.dp))

        RequestInfoPart(packages.toString()) { PackageIcon() }
    }
}

@Composable
fun RequestInfoPart(
    text: String,
    composable: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(8.dp),
            textAlign = TextAlign.Center
        )

        XText()

        composable()
    }
}

@Composable
fun CancelRequestRow(
    status: String,
    onCancelClick: (() -> Unit)? = null
) {
    var showConfirmationDialog by remember { mutableStateOf(false) }
    val (text, backgroundColor) = when (status) {
        RequestStatus.ACCEPTED.name -> {
            stringResource(Res.string.accepted) to GreenAccepted
        }

        RequestStatus.REJECTED.name -> {
            stringResource(Res.string.rejected) to RedDeclined
        }

        else -> {
            stringResource(Res.string.pending) to YellowPending
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(start = 24.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RequestStatusBox(text, backgroundColor)

        Spacer(modifier = Modifier.weight(1f))

        if (onCancelClick != null) CancelRequestButton { showConfirmationDialog = true }
    }

    if (showConfirmationDialog) {
        ConfirmationDialog(
            onDismissClick = { showConfirmationDialog = false },
            onConfirmClick = onCancelClick!!
        )
    }
}

@Composable
fun RequestStatusBox(
    text: String,
    backgroundColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor.copy(alpha = 0.2f))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}