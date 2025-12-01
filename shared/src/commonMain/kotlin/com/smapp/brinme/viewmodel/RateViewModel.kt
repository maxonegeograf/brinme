package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.RequestStatus
import com.smapp.brinme.data.Review
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.RideStatus
import com.smapp.brinme.data.User
import com.smapp.brinme.model.RequestModel
import com.smapp.brinme.model.RideModel
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.utils.handleException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class RateViewModel(
    private val userModel: UserModel,
    private val rideModel: RideModel,
    private val requestModel: RequestModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _reviewState = MutableStateFlow(ReviewState())
    val reviewState: StateFlow<ReviewState> = _reviewState.asStateFlow()

    fun loadUsersToRate(ride: Ride, driver: User) {
        coroutineScope.launch {
            _reviewState.update { it.copy(isLoading = true, error = null) }
            try {
                val users: List<User>
                if (driver.userId != userModel.getUser()!!.userId) {
                    users = listOf(driver)
                } else {
                    val passengerIds = ride.rideSegments
                        .flatMap { it.passengers }
                        .distinct()
                    users = if (passengerIds.isEmpty()) emptyList()
                    else userModel.getUsersByIds(passengerIds).getOrThrow()
                }
                _reviewState.update { it.copy(isLoading = false, usersToRate = users) }
            } catch (e: Exception) {
                _reviewState.update {
                    it.copy(isLoading = false, error = handleException(e))
                }
            }
        }
    }

    fun updateScore(userId: String, rating: Int) {
        _reviewState.update { currentState ->
            val updatedRatings = currentState.scores.toMutableMap().apply { put(userId, rating) }
            currentState.copy(scores = updatedRatings)
        }
    }

    fun updateReview(userId: String, comment: String) {
        _reviewState.update { currentState ->
            val updatedReviews = currentState.reviews.toMutableMap().apply { put(userId, comment) }
            currentState.copy(reviews = updatedReviews)
        }
    }

    @OptIn(ExperimentalTime::class)
    fun submitReviews(ride: Ride) {
        val currentRatings = _reviewState.value.scores
        val currentReviews = _reviewState.value.reviews
        val usersRated = _reviewState.value.usersToRate

        if (usersRated.isEmpty()) return

        coroutineScope.launch {
            _reviewState.update { it.copy(isLoading = true, error = null) }
            try {
                val rater = userModel.getUser() ?: throw Exception("User not authenticated")
                val raterName = "${rater.firstName} ${rater.lastName}".trim()
                val raterScore =
                    if (rater.scores.isNotEmpty()) String.format("%.1f", rater.scores.average())
                    else "0"
                val reviewsToSubmit = mutableListOf<Pair<Review, String>>()
                val currentDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()

                usersRated.forEach { userToRate ->
                    val ratedUserId = userToRate.userId
                    val scoreValue = currentRatings[ratedUserId]
                    val reviewText = currentReviews[ratedUserId] ?: ""

                    if (scoreValue != null) {
                        val review = Review(
                            raterName = raterName,
                            raterScore = raterScore,
                            score = scoreValue,
                            date = currentDate,
                            review = reviewText
                        )
                        reviewsToSubmit.add(review to ratedUserId)
                    }
                }

                if (reviewsToSubmit.isNotEmpty()) {
                    userModel.submitReviews(reviewsToSubmit).getOrThrow()
                    if (rater.userId == ride.ownerId) {
                        rideModel.updateStatus(ride.rideId, RideStatus.RATED.name)
                    } else {
                        for (requestId in ride.requests) {
                            requestModel.updateStatus(requestId, RequestStatus.RATED.name)
                        }
                    }
                }

                _reviewState.update { it.copy(submitted = true, isLoading = false) }
            } catch (e: Exception) {
                _reviewState.update { it.copy(isLoading = false, error = handleException(e)) }
            }
        }
    }

    fun clearError() {
        _reviewState.update { it.copy(error = null) }
    }

    fun resetReviewState() {
        _reviewState.update { ReviewState() }
    }
}

data class ReviewState(
    val usersToRate: List<User> = emptyList(),
    val scores: Map<String, Int> = emptyMap(),
    val reviews: Map<String, String> = emptyMap(),
    val submitted: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)