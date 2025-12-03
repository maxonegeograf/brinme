package com.smapp.brinme.screens

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import com.smapp.brinme.Routes
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.CancelRideButton
import com.smapp.brinme.components.CarPlateCard
import com.smapp.brinme.components.CommentCard
import com.smapp.brinme.components.ConfirmationDialog
import com.smapp.brinme.components.DriverInfoCard
import com.smapp.brinme.components.EndButton
import com.smapp.brinme.components.ItineraryCard
import com.smapp.brinme.components.LinkListButton
import com.smapp.brinme.components.MapImage
import com.smapp.brinme.components.NumberInputTextField
import com.smapp.brinme.components.PackageIcon
import com.smapp.brinme.components.ProfileDialog
import com.smapp.brinme.components.RateButton
import com.smapp.brinme.components.SpacePriceCard
import com.smapp.brinme.components.StartButton
import com.smapp.brinme.components.XText
import com.smapp.brinme.data.RequestStatus
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.RideStatus
import com.smapp.brinme.screens.main.LoadingIndicator
import com.smapp.brinme.utils.Times
import com.smapp.brinme.utils.calculateSpaces
import com.smapp.brinme.utils.getStaticMap
import com.smapp.brinme.viewmodel.ChatViewModel
import com.smapp.brinme.viewmodel.RequestActionState
import com.smapp.brinme.viewmodel.RequestViewModel
import com.smapp.brinme.viewmodel.RideActionState
import com.smapp.brinme.viewmodel.RideViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun RideMapScreen(
    navController: NavController,
    rideViewModel: RideViewModel,
    requestViewModel: RequestViewModel,
    chatViewModel: ChatViewModel
) {
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val rideState by rideViewModel.rideState.collectAsState()
    val requestState by requestViewModel.requestState.collectAsState()
    val ride = rideState.ride
    val driver = rideState.driver
    val lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                rideViewModel.refreshCurrentRide()
                requestViewModel.refreshCurrentRequest()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(ride) {
        if (ride != null) {
            previewBitmap = getStaticMap(
                ride.points.first().latitude, ride.points.first().longitude,
                ride.points.last().latitude, ride.points.last().longitude,
            )
        }
    }

    LaunchedEffect(requestState.error) {
        requestState.error?.let {
            snackbarHostState.showSnackbar(it)
            requestViewModel.clearError()
        }
    }

    LaunchedEffect(rideState.error) {
        rideState.error?.let {
            snackbarHostState.showSnackbar(it)
            rideViewModel.clearError()
        }
    }

    LaunchedEffect(requestState.actionState) {
        when (val actionState = requestState.actionState) {
            is RequestActionState.Requested -> {
                snackbarHostState.showSnackbar(actionState.message)
                navController.navigate(Routes.REQUESTS) {
                    popUpTo(Routes.RIDE_MAP) { inclusive = true }
                }
                requestViewModel.clearActionState()
            }
            is RequestActionState.Cancelled -> {
                snackbarHostState.showSnackbar(actionState.message)
                requestViewModel.clearActionState()
            }
            is RequestActionState.Rated -> {
                snackbarHostState.showSnackbar(actionState.message)
                requestViewModel.clearActionState()
            }
            else -> {}
        }
    }

    LaunchedEffect(rideState.actionState) {
        when (val actionState = rideState.actionState) {
            is RideActionState.Deleted -> {
                snackbarHostState.showSnackbar(actionState.message)
                navController.popBackStack()
                rideViewModel.clearActionState()
            }
            is RideActionState.Started -> {
                snackbarHostState.showSnackbar(actionState.message)
                rideViewModel.clearActionState()
            }
            is RideActionState.Ended -> {
                snackbarHostState.showSnackbar(actionState.message)
                rideViewModel.clearActionState()
            }
            is RideActionState.Rated -> {
                snackbarHostState.showSnackbar(actionState.message)
                rideViewModel.clearActionState()
            }
            else -> {}
        }
    }

    if (ride == null || driver == null) { LoadingIndicator() }
    else {
        var onChatClick = {}
        if (chatViewModel.getUserId() != driver.userId) onChatClick = {
            chatViewModel.initChat(driver)
            navController.navigate(Routes.CHAT)
        }
        val onReviewsClick = {
            navController.navigate(Routes.REVIEWS.replace("{userId}", chatViewModel.getUserId()))
        }

        if (showProfileDialog) {
            ProfileDialog(driver, onChatClick, onReviewsClick) { showProfileDialog = false }
        }

        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            },
            bottomBar = {
                if (rideViewModel.isOwner(ride.ownerId)) RideActionCard(navController, rideViewModel, ride)
                else RequestActionCard(navController, requestViewModel, ride)
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                MapImage(previewBitmap)

                DriverInfoCard(
                    user = driver,
                    onClick = { showProfileDialog = true },
                    onChatClick = onChatClick
                )

                ItineraryCard(ride) { navController.navigate(Routes.RIDE_REQUESTS.replace("{type}", "accepted")) }

                if (chatViewModel.getUserId() == driver.userId) LinkListButton(
                    amount = ride.requests.size,
                    text = stringResource(Res.string.requests_button),
                    modifier = Modifier.offset(y = (-10).dp)) {
                    navController.navigate(Routes.RIDE_REQUESTS.replace("{type}", "all"))
                }

                SpacePriceCard { PriceSpaceRow(ride.rideSegments) }

                CarPlateCard(ride.plate)

                if (ride.comment.isNotEmpty()) CommentCard(ride.comment)

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun RideActionCard(
    navController: NavController,
    rideViewModel: RideViewModel,
    ride: Ride
) {
    var showConfirmationDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                when (ride.status) {
                    RideStatus.RATED.name -> {
                        StatusRow(stringResource(Res.string.senders_rated))
                    }
                    RideStatus.ENDED.name -> {
                        RateButton(
                            text = stringResource(Res.string.rate_senders),
                            onClick = { navController.navigate(Routes.RATE) }
                        )
                    }
                    RideStatus.STARTED.name if Times.isTimeInPast(ride.times.last()) -> {
                        EndButton { rideViewModel.endRide(ride) }
                    }
                    RideStatus.STARTED.name if Times.isTimeInFuture(ride.times.last()) -> {
                        StatusRow(stringResource(Res.string.ongoing))
                    }
                    RideStatus.IDLE.name if Times.isTimeInPast(ride.times.first()) -> {
                        StartButton { rideViewModel.startRide(ride) }
                    }
                    RideStatus.IDLE.name -> {
                        CancelRideButton { showConfirmationDialog = true }
                    }
                }
            }
        }
    }

    if (showConfirmationDialog) {
        ConfirmationDialog(
            onDismissClick = { showConfirmationDialog = false },
            onConfirmClick = { rideViewModel.deleteRide(ride) }
        )
    }
}

@Composable
fun RequestActionCard(
    navController: NavController,
    requestViewModel: RequestViewModel,
    ride: Ride
) {
    var packages by remember { mutableIntStateOf(0) }

    val requestState by requestViewModel.requestState.collectAsState()
    val requestButtonText = if (requestState.isLoading) stringResource(Res.string.loading)
    else stringResource(Res.string.request_button)

    LaunchedEffect(ride.requests) {
        requestViewModel.findMatchingRequest(ride.requests)?.let {
            requestViewModel.loadMatchingRideRequest(it)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .padding(vertical = 20.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (requestState.isLoading) LoadingIndicator()
            else {
                if (requestState.actionState is RequestActionState.RequestExist) {
                    requestState.request?.let {
                        RequestInfoRow(it)

                        if (it.status == RequestStatus.RATED.name) {
                            StatusRow(stringResource(Res.string.driver_rated))
                        } else if (it.status == RequestStatus.ACCEPTED.name) {
                            if (ride.status == RideStatus.IDLE.name) {
                                CancelRequestRow(it.status) { requestViewModel.cancelAcceptedRequest(it) }
                            }

                            if (ride.status == RideStatus.STARTED.name) {
                                StatusRow(stringResource(Res.string.ongoing))
                            }

                            if (ride.status == RideStatus.ENDED.name) RateButton(
                                text = stringResource(Res.string.rate_driver),
                                onClick = { navController.navigate(Routes.RATE) }
                            )
                        } else {
                            CancelRequestRow(it.status) { requestViewModel.cancelRequest(it) }

                            if (ride.status == RideStatus.STARTED.name) {
                                StatusRow(stringResource(Res.string.ongoing))
                            }
                        }
                    }
                } else when (ride.status) {
                    RideStatus.IDLE.name -> {
                        CreateRequestRow(
                            packages = packages,
                            onPackagesInput = { packages = it }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val freePackages = calculateSpaces(ride.rideSegments)
                        BlueFilledButton(
                            text = requestButtonText,
                            onClick = {
                                requestViewModel.postRequest(
                                    ride, packages, freePackages
                                )
                            }
                        )
                    }

                    RideStatus.STARTED.name -> { StatusRow(stringResource(Res.string.ongoing)) }

                    else -> { StatusRow(stringResource(Res.string.ended)) }
                }
            }
        }
    }
}

@Composable
fun CreateRequestRow(
    packages: Int = 0,
    onPackagesInput: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            NumberInputTextField(packages, onPackagesInput, 44.dp)

            XText()

            PackageIcon()
        }
    }
}

@Composable
fun StatusRow(text: String) {
    Text(
        text = text,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(8.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}