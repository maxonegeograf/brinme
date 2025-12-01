package com.smapp.brinme.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.Routes
import com.smapp.brinme.components.PackageIcon
import com.smapp.brinme.components.PassengerIcon
import com.smapp.brinme.components.XText
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.RideSegment
import com.smapp.brinme.data.toIndexes
import com.smapp.brinme.screens.main.ItineraryRow
import com.smapp.brinme.screens.main.LoadingIndicator
import com.smapp.brinme.utils.calculatePrices
import com.smapp.brinme.utils.calculateSpaces
import com.smapp.brinme.viewmodel.LoadRidesViewModel
import com.smapp.brinme.viewmodel.RideViewModel
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.free
import brinme.composeapp.generated.resources.search_results
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchResultsScreen(
    navController: NavController,
    loadRidesViewModel: LoadRidesViewModel,
    rideViewModel: RideViewModel
) {
    val searchRidesState by loadRidesViewModel.searchRideState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(searchRidesState.error) {
        searchRidesState.error?.let {
            snackbarHostState.showSnackbar(it)
            loadRidesViewModel.clearError()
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
                .padding(padding)
                .padding(32.dp)
        ) {
            Text(
                text = stringResource(Res.string.search_results),
                style = typography.titleMedium,
                color = color.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (searchRidesState.isLoading) {
                    item { LoadingIndicator() }
                }

                if (searchRidesState.rides.isNotEmpty()) {
                    items(
                        items = searchRidesState.rides,
                        key = { it.ride.rideId }
                    ) { rideWithIndexes ->
                        val ride = rideWithIndexes.ride.toIndexes(
                            rideWithIndexes.startIndex, rideWithIndexes.endIndex
                        )
                        SearchResultCard(ride) {
                            rideViewModel.loadRide(ride)
                            navController.navigate(Routes.RIDE_MAP)
                        }
                    }
                } else {
                    return@LazyColumn
                }
            }
        }
    }
}

@Composable
fun SearchResultCard(
    ride: Ride,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .then(Modifier.clickable { onClick() }),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        ItineraryRow(ride)

        HorizontalDivider()

        PriceSpaceRow(ride.rideSegments)
    }
}

@Composable
fun PriceSpaceRow(segments: List<RideSegment>) {
    val (freeSeats, freePackages) = calculateSpaces(segments)
    val (passengerPrice, packagePrice) = calculatePrices(segments)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (freeSeats > 0) PriceSpaceText(freeSeats, passengerPrice) { PassengerIcon() }

            Spacer(modifier = Modifier.height(8.dp))

            if (freePackages > 0) PriceSpaceText(freePackages, packagePrice) { PackageIcon() }
        }
    }
}

@Composable
fun PriceSpaceText(
    space: Int,
    price: String,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text = "$space",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = " " + stringResource(Res.string.free),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        XText()

        icon()

        Spacer(modifier = Modifier.weight(1f))

        XText()

        Text(
            text = price,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
