package com.smapp.brinme.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.smapp.brinme.components.NoItemsText
import com.smapp.brinme.components.PartialStarIcon
import com.smapp.brinme.data.Review
import com.smapp.brinme.screens.main.LoadingIndicator
import com.smapp.brinme.viewmodel.UserViewModel
import org.jetbrains.compose.resources.stringResource
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.no_reviews_yet
import brinme.composeapp.generated.resources.reviews

@Composable
fun ReviewsScreen(
    navController: NavController,
    userViewModel: UserViewModel,
    userId: String?
) {
    val reviewListState by userViewModel.reviewListState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(userId) {
        userViewModel.loadReviews(userId)
    }

    LaunchedEffect(reviewListState.error) {
        reviewListState.error?.let {
            snackbarHostState.showSnackbar(it)
            userViewModel.clearReviewError()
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
                text = stringResource(Res.string.reviews),
                style = typography.titleMedium,
                color = color.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (reviewListState.isLoading) {
                LoadingIndicator()
            } else if (reviewListState.reviews.isNotEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = reviewListState.reviews,
                        key = { it.reviewId }
                    ) { review ->
                        ReviewCard(review)
                    }
                }
            } else {
                NoItemsText(stringResource(Res.string.no_reviews_yet))
            }
        }
    }
}

@Composable
fun ReviewCard(review: Review) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = review.raterName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "(${review.raterScore})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = review.date,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(modifier = Modifier.padding(vertical = 8.dp)) {
                repeat(5) { index ->
                    val starValue = (review.score - index).toFloat().coerceIn(0.0f, 1.0f)
                    PartialStarIcon(starValue, 20.dp)
                }
            }
            if (review.review.isNotBlank()) {
                Text(
                    text = review.review,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}