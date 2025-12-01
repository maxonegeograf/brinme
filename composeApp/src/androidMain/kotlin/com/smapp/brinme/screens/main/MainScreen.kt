package com.smapp.brinme.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.smapp.brinme.BottomNavBar
import com.smapp.brinme.Routes
import com.smapp.brinme.viewmodel.AuthViewModel
import com.smapp.brinme.viewmodel.LoadRidesViewModel
import com.smapp.brinme.viewmodel.PostRideViewModel
import com.smapp.brinme.viewmodel.RequestViewModel
import com.smapp.brinme.viewmodel.RideViewModel
import com.smapp.brinme.viewmodel.UserViewModel
import com.smapp.brinme.viewmodel.SearchLocationViewModel

@Composable
fun MainScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel,
    searchLocationViewModel: SearchLocationViewModel,
    postRideViewModel: PostRideViewModel,
    loadRidesViewModel: LoadRidesViewModel,
    rideViewModel: RideViewModel,
    requestViewModel: RequestViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val pagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f,
        pageCount = { 4 }
    )

    LaunchedEffect(Unit) {
        if (userViewModel.getUser() == null) {
            navController.navigate(Routes.AUTHENTICATION) { popUpTo(0) }
            return@LaunchedEffect
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(pagerState = pagerState)
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 10.dp))
        }
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { page ->
            when (page) {
                0 -> SearchScreen(navController, snackbarHostState, loadRidesViewModel, searchLocationViewModel)
                1 -> PostScreen(navController, snackbarHostState, searchLocationViewModel, postRideViewModel, pagerState)
                2 -> RidesScreen(navController, snackbarHostState, loadRidesViewModel, rideViewModel, requestViewModel)
                3 -> ProfileScreen(navController, snackbarHostState, authViewModel, userViewModel)
            }
        }
    }
}

@Composable
fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}
