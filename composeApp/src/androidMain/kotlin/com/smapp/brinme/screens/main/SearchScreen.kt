package com.smapp.brinme.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.Routes
import com.smapp.brinme.utils.Times.getToday
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.DateSelection
import com.smapp.brinme.components.HelloText
import com.smapp.brinme.components.LocationSearchField
import com.smapp.brinme.components.MainBackgroundImage
import com.smapp.brinme.components.PassPackageSelection
import com.smapp.brinme.data.Location
import com.smapp.brinme.viewmodel.LoadRidesViewModel
import com.smapp.brinme.viewmodel.SearchLocationViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchScreen(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    loadRidesViewModel: LoadRidesViewModel,
    searchLocationViewModel: SearchLocationViewModel
) {
    var startLocation by remember { mutableStateOf<Location?>(null) }
    var startQuery by remember { mutableStateOf("") }
    var destinationLocation by remember { mutableStateOf<Location?>(null) }
    var destinationQuery by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(getToday()) }

    val searchRidesState by loadRidesViewModel.searchRideState.collectAsState()
    val startLocationState by searchLocationViewModel.autocompleteSuggestions.collectAsState()
    val destinationLocationState by searchLocationViewModel.autocompleteSuggestions.collectAsState()
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(searchRidesState.error) {
        searchRidesState.error?.let {
            snackbarHostState.showSnackbar(it)
            loadRidesViewModel.clearSearchError()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MainBackgroundImage()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HelloText(loadRidesViewModel.getName())

                Text(
                    text = stringResource(Res.string.where_going),
                    style = typography.titleMedium,
                    color = color.onBackground
                )
            }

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
                        LocationSearchField(
                            query = startQuery,
                            onQueryChange = { startQuery = it },
                            placeholderText = stringResource(Res.string.origin_placeholder),
                            searchState = startLocationState,
                            onLocationSelected = { location -> startLocation = location },
                            searchLocationViewModel = searchLocationViewModel
                        )

                        HorizontalDivider(thickness = 2.dp, color = color.onSurfaceVariant)

                        LocationSearchField(
                            query = destinationQuery,
                            onQueryChange = { destinationQuery = it },
                            placeholderText = stringResource(Res.string.destination_placeholder),
                            searchState = destinationLocationState,
                            onLocationSelected = { location -> destinationLocation = location },
                            searchLocationViewModel = searchLocationViewModel
                        )

                        HorizontalDivider(thickness = 2.dp, color = color.onSurfaceVariant)

                        DateSelection(
                            date = selectedDate,
                            onDateChange = { selectedDate = it }
                        )

                        PassPackageSelection()
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                BlueFilledButton(
                    text = stringResource(Res.string.search_button),
                    onClick = {
                        if (!searchRidesState.isLoading) {
                            loadRidesViewModel.searchRides(
                                startLocation,
                                destinationLocation,
                                selectedDate.toString())
                        }
                        navController.navigate(Routes.SEARCH_RESULTS)
                    }
                )
            }
        }
    }
}
