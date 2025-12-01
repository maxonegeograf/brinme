package com.smapp.brinme.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.BlueTextButton
import com.smapp.brinme.components.CancelIconButton
import com.smapp.brinme.components.DateTimeSelection
import com.smapp.brinme.components.LocationSearchField
import com.smapp.brinme.components.SpacePriceField
import com.smapp.brinme.components.TextFieldWithLabel
import com.smapp.brinme.data.SegmentState
import com.smapp.brinme.data.StopState
import com.smapp.brinme.utils.Times.getAllowedPostTime
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.viewmodel.PostRideState
import com.smapp.brinme.viewmodel.PostRideViewModel
import com.smapp.brinme.viewmodel.SearchLocationViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun PostScreen(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    searchLocationViewModel: SearchLocationViewModel,
    postRideViewModel: PostRideViewModel,
    pagerState: PagerState
) {
    var origin by remember { mutableStateOf(StopState()) }
    val segments = remember { mutableStateListOf<SegmentState>() }
    val stops = remember { mutableStateListOf<StopState>() }
    var plate by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }

    val ridePostingState by postRideViewModel.postRideState.collectAsState()
    val isLoading = ridePostingState is PostRideState.Loading
    val postButtonText = if (isLoading) stringResource(Res.string.loading) else stringResource(Res.string.post_button)
    val startLocationState by searchLocationViewModel.autocompleteSuggestions.collectAsState()
    val stopLocationState by searchLocationViewModel.autocompleteSuggestions.collectAsState()
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(Unit) {
        if (segments.isEmpty()) segments.add(SegmentState())
        if (stops.isEmpty()) stops.add(StopState())
    }

    LaunchedEffect(ridePostingState) {
        when (ridePostingState) {
            is PostRideState.Posted -> {
                pagerState.animateScrollToPage(2)
                snackbarHostState.showSnackbar(ToastMessage.RIDE_POSTED)
                postRideViewModel.resetPostRideState()
            }

            is PostRideState.Error -> {
                snackbarHostState.showSnackbar((ridePostingState as PostRideState.Error).message)
                postRideViewModel.resetPostRideState()
            }

            else -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = stringResource(Res.string.post_ride),
            style = typography.titleLarge,
            color = color.onBackground,
            modifier = Modifier.padding(vertical = 24.dp, horizontal = 16.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = color.tertiaryContainer),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LocationSearchField(
                        query = origin.query,
                        onQueryChange = { origin = origin.copy(query = it) },
                        placeholderText = stringResource(Res.string.origin_placeholder),
                        searchState = startLocationState,
                        onLocationSelected = { origin = origin.copy(location = it) },
                        searchLocationViewModel = searchLocationViewModel
                    )

                    HorizontalDivider(thickness = 2.dp, color = color.onSurfaceVariant)

                    DateTimeSelection(
                        dateTime = origin.dateTime,
                        onDateTimeChange = { origin = origin.copy(dateTime = it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (stops.size < 3) {
                BlueTextButton(
                    text = stringResource(Res.string.add_stop_button),
                    onClick = {
                        stops.add(stops.lastIndex, StopState())
                        segments.add(segments.lastIndex, SegmentState())
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            for (index in stops.indices) {
                SpacePriceField(
                    text = stringResource(Res.string.passengers),
                    amount = segments[index].passengers,
                    onAmountChange = { segments[index] = segments[index].copy(passengers = it) },
                    price = segments[index].passengerPrice,
                    onPriceChange = { segments[index] = segments[index].copy(passengerPrice = it) },
                    currency = segments[index].currency,
                    onCurrencyChange = { segments[index] = segments[index].copy(currency = it) }
                )

                Spacer(modifier = Modifier.height(2.dp))

                SpacePriceField(
                    text = stringResource(Res.string.packages),
                    amount = segments[index].packages,
                    onAmountChange = { segments[index] = segments[index].copy(packages = it) },
                    price = segments[index].packagePrice,
                    onPriceChange = { segments[index] = segments[index].copy(packagePrice = it) },
                    currency = segments[index].currency,
                    onCurrencyChange = { segments[index] = segments[index].copy(currency = it) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = color.tertiaryContainer),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val placeholder =
                                        if (index == stops.lastIndex) stringResource(Res.string.destination_placeholder)
                                        else stringResource(Res.string.stop_placeholder) + " ${index + 1}"
                                    LocationSearchField(
                                        query = stops[index].query,
                                        onQueryChange = { stops[index] = stops[index].copy(query = it) },
                                        placeholderText = placeholder,
                                        searchState = stopLocationState,
                                        onLocationSelected = { stops[index] = stops[index].copy(location = it) },
                                        searchLocationViewModel = searchLocationViewModel
                                    )
                                }

                                if (index != stops.lastIndex) {
                                    CancelIconButton(
                                        onClick = {
                                            stops.removeAt(index)
                                            segments.removeAt(index)
                                        }
                                    )
                                }
                            }

                            HorizontalDivider(thickness = 2.dp, color = color.onSurfaceVariant)

                            DateTimeSelection(
                                dateTime = stops[index].dateTime,
                                onDateTimeChange = { stops[index] = stops[index].copy(dateTime = it) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            TextFieldWithLabel(
                label = stringResource(Res.string.car_plate_label),
                value = plate,
                onValueChange = { plate = it },
                placeholderText = stringResource(Res.string.example_plate_placeholder),
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextFieldWithLabel(
                label = stringResource(Res.string.comment_label),
                value = comment,
                onValueChange = { comment = it },
                placeholderText = stringResource(Res.string.may_leave_comment_placeholder),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                BlueFilledButton(
                    text = postButtonText,
                    onClick = {
                        if (!isLoading) {
                            postRideViewModel.postRide(origin, stops, segments, getAllowedPostTime(), plate, comment)
                        }
                    }
                )
            }
        }
    }
}
