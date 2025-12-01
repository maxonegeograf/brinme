package com.smapp.brinme.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.NoItemsText
import com.smapp.brinme.components.PlaceholderText
import com.smapp.brinme.components.StarIconButton
import com.smapp.brinme.components.textFieldLightColors
import com.smapp.brinme.data.User
import com.smapp.brinme.screens.main.LoadingIndicator
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.viewmodel.RateViewModel
import com.smapp.brinme.viewmodel.RequestViewModel
import com.smapp.brinme.viewmodel.RideViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun RateScreen(
    navController: NavController,
    rideViewModel: RideViewModel,
    requestViewModel: RequestViewModel,
    rateViewModel: RateViewModel
) {
    val rideState by rideViewModel.rideState.collectAsState()
    val reviewState by rateViewModel.reviewState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val ride = rideState.ride
    val driver = rideState.driver
    val usersToRate = reviewState.usersToRate
    val scores = reviewState.scores
    val reviews = reviewState.reviews
    val typography = MaterialTheme.typography
    val color = MaterialTheme.colorScheme

    LaunchedEffect(ride, driver) {
        if (ride != null && driver != null) {
            rateViewModel.loadUsersToRate(ride, driver)
        }
    }

    LaunchedEffect(reviewState.error) {
        reviewState.error?.let {
            snackbarHostState.showSnackbar(it)
            rateViewModel.clearError()
        }
    }

    LaunchedEffect(reviewState.submitted) {
        if (reviewState.submitted) {
            snackbarHostState.showSnackbar(ToastMessage.REVIEWS_SUBMITTED)
            if (rideViewModel.isOwner(driver!!.userId)) rideViewModel.setRated()
            else requestViewModel.setRated()
            //TODO make sure is actually set to rated
            navController.popBackStack()
            rateViewModel.resetReviewState()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(Res.string.rate_and_review),
                style = typography.titleLarge,
                color = color.onBackground,
                modifier = Modifier.padding(vertical = 24.dp, horizontal = 16.dp)
            )

            Text(
                text = stringResource(Res.string.you_can_review),
                style = typography.titleSmall,
                color = color.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (reviewState.isLoading) LoadingIndicator()

                if (usersToRate.isNotEmpty()) {
                    usersToRate.forEach { user ->
                        UserRatingCard(
                            user = user,
                            currentScore = scores[user.userId] ?: 0,
                            currentReview = reviews[user.userId] ?: "",
                            onScoreChange = { newScore ->
                                rateViewModel.updateScore(user.userId, newScore)
                            },
                            onReviewChange = { newReview ->
                                rateViewModel.updateReview(user.userId, newReview)
                            }
                        )

                        Spacer(Modifier.height(24.dp))
                    }
                } else {
                    NoItemsText(text = stringResource(Res.string.no_users_to_rate))
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    BlueFilledButton(
                        text = stringResource(Res.string.submit_button),
                        onClick = { rateViewModel.submitReviews(ride!!) }
                    )
                }
            }
        }
    }
}

@Composable
fun UserRatingCard(
    user: User,
    currentScore: Int,
    currentReview: String,
    onScoreChange: (Int) -> Unit,
    onReviewChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .height(56.dp)
                    .padding(horizontal = 24.dp, vertical = 4.dp)
            ) {
                UserInfoRow(user = user)
            }

            HorizontalDivider()

            RatingInputRow(
                rating = currentScore,
                onRatingChanged = onScoreChange
            )

            HorizontalDivider()

            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                value = currentReview,
                singleLine = true,
                onValueChange = onReviewChange,
                placeholder = { PlaceholderText(stringResource(Res.string.review_placeholder)) },
                colors = textFieldLightColors(),
                textStyle = MaterialTheme.typography.titleMedium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )
            )
        }
    }
}

@Composable
fun RatingInputRow(
    rating: Int,
    onRatingChanged: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.rate) + ":",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { index ->
                StarIconButton(
                    rating = rating,
                    index = index,
                    onRatingChanged = onRatingChanged
                )
            }
        }
    }
}
