package com.smapp.brinme.screens.main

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.Routes
import com.smapp.brinme.components.ArrowForwardIcon
import com.smapp.brinme.components.BlueTextButton
import com.smapp.brinme.components.CancelRideButton
import com.smapp.brinme.components.ConfirmationDialog
import com.smapp.brinme.components.NoItemsText
import com.smapp.brinme.data.RequestStatus
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.RideStatus
import com.smapp.brinme.screens.CancelRequestRow
import com.smapp.brinme.screens.RequestStatusBox
import com.smapp.brinme.utils.GreenAccepted
import com.smapp.brinme.utils.Times
import com.smapp.brinme.utils.getReadableDate
import com.smapp.brinme.utils.getReadableTime
import com.smapp.brinme.utils.getTravelTime
import com.smapp.brinme.viewmodel.LoadRidesViewModel
import com.smapp.brinme.viewmodel.RequestActionState
import com.smapp.brinme.viewmodel.RequestViewModel
import com.smapp.brinme.viewmodel.RideActionState
import com.smapp.brinme.viewmodel.RideViewModel
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RidesScreen(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    loadRidesViewModel: LoadRidesViewModel,
    rideViewModel: RideViewModel,
    requestViewModel: RequestViewModel
) {
    val ridesState by loadRidesViewModel.ridesState.collectAsState()
    val rideState by rideViewModel.rideState.collectAsState()
    val requestState by requestViewModel.requestState.collectAsState()
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(Unit) {
        loadRidesViewModel.getUserRides()
    }

    LaunchedEffect(ridesState.error) {
        ridesState.error?.let {
            snackbarHostState.showSnackbar(it)
            loadRidesViewModel.clearError()
        }
    }

    LaunchedEffect(rideState.error) {
        rideState.error?.let {
            snackbarHostState.showSnackbar(it)
            rideViewModel.clearError()
        }
    }

    LaunchedEffect(requestState.error) {
        requestState.error?.let {
            snackbarHostState.showSnackbar(it)
            requestViewModel.clearError()
        }
    }

    LaunchedEffect(rideState.actionState) {
        when (val actionState = rideState.actionState) {
            is RideActionState.Deleted -> {
                snackbarHostState.showSnackbar(actionState.message)
                loadRidesViewModel.getUserRides()
                rideViewModel.clearActionState()
            }
            else -> {}
        }
    }

    LaunchedEffect(requestState.actionState) {
        when (val actionState = requestState.actionState) {
            is RequestActionState.Cancelled -> {
                snackbarHostState.showSnackbar(actionState.message)
                loadRidesViewModel.getUserRides()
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
            text = stringResource(Res.string.upcoming_rides),
            style = typography.titleMedium,
            color = color.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (ridesState.isLoading) { LoadingIndicator() }
        else {
            val rides = ridesState.rides
            if (rides.isNotEmpty()) {
                rides.forEach { ride ->
                    val onRideClick = {
                        rideViewModel.loadRide(ride)
                        navController.navigate(Routes.RIDE_MAP)
                    }
                    val onDeleteClick = { rideViewModel.deleteRide(ride) }

                    DriverRideCard(ride, onRideClick, onDeleteClick)

                    if (ride.rideId != rides.last().rideId) Spacer(Modifier.height(24.dp))
                }
            } else NoItemsText(stringResource(Res.string.no_upcoming_rides))
        }

        BlueTextButton(
            text = stringResource(Res.string.my_requests_button),
            onClick = { navController.navigate(Routes.REQUESTS) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun DriverRideCard(
    ride: Ride,
    onRideClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .then(Modifier.clickable { onRideClick() }),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        ItineraryRow(ride)

        HorizontalDivider()

        if (ride.status == RideStatus.IDLE.name && Times.isTimeInFuture(ride.times.first())) {
            CancelRideRow { onCancelClick() }
        } else CancelRideRow()
    }
}

@Composable
fun RequesterRideCard(
    ride: Ride,
    onRideClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .then(Modifier.clickable { onRideClick() }),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        ItineraryRow(ride)

        HorizontalDivider()

        CancelRequestRow(RequestStatus.ACCEPTED.name) { onCancelClick() }
    }
}

@Composable
fun PastRideCard(ride: Ride) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) { ItineraryRow(ride) }
}

@Composable
fun ItineraryRow(ride: Ride) {
    val typography = MaterialTheme.typography
    val color = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .wrapContentHeight()
            .height(IntrinsicSize.Max)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = getReadableDate(ride.times.first(), stringArrayResource(Res.array.months_short_names)),
                style = typography.titleSmall,
                color = color.onSurface
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = ride.points.firstOrNull()?.name ?: "",
                style = typography.titleMedium,
                color = color.primary
            )

            Text(
                text = getReadableTime(ride.times.first()),
                style = typography.titleMedium,
                color = color.onSurface
            )
        }

        Column(
            modifier = Modifier.weight(0.33f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = getTravelTime(ride.times.first(), ride.times.last(), stringResource(Res.string.hour_short), stringResource(Res.string.minute_short)),
                style = typography.titleSmall,
                color = color.onSurfaceVariant
            )

            ArrowForwardIcon()
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = getReadableDate(ride.times.last(), stringArrayResource(Res.array.months_short_names)),
                style = typography.titleSmall,
                color = color.onSurface
            )

            Spacer(Modifier.height(16.dp))

            Text(
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                text = ride.points.last().name,
                style = typography.titleMedium,
                color = color.primary
            )

            Text(
                text = getReadableTime(ride.times.last()),
                style = typography.titleMedium,
                color = color.onSurface
            )
        }
    }
}

@Composable
fun CancelRideRow(onClick: (() -> Unit)? = null) {
    var showConfirmationDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(48.dp)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RequestStatusBox(stringResource(Res.string.you_are_driver), GreenAccepted)

        Spacer(modifier = Modifier.weight(1f))

        onClick?.let {
            CancelRideButton { showConfirmationDialog = true }

            if (showConfirmationDialog) {
                ConfirmationDialog(
                    onDismissClick = { showConfirmationDialog = false },
                    onConfirmClick = onClick
                )
            }
        }
    }
}