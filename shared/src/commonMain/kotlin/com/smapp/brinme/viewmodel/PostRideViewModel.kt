package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Location
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.RideSegment
import com.smapp.brinme.data.RideStartPoint
import com.smapp.brinme.model.RideModel
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.utils.handleException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.github.davidmoten.geo.GeoHash
import com.smapp.brinme.data.SegmentState
import com.smapp.brinme.data.StopState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDateTime

class PostRideViewModel(
    private val rideModel: RideModel,
    private val userModel: UserModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _postRideState = MutableStateFlow<PostRideState>(PostRideState.Idle)
    val postRideState: StateFlow<PostRideState> = _postRideState

    fun postRide(
        origin: StopState,
        stops: List<StopState>,
        segments: List<SegmentState>,
        allowedPostTime: LocalDateTime,
        plate: String,
        comment: String
    ) {
        if (!validatePosting(origin, stops, segments, allowedPostTime, plate, comment)) return

        val allPoints = listOf(origin) + stops
        val locations = allPoints.mapNotNull { it.location }
        val times = allPoints.map { it.dateTime.toString() }

        coroutineScope.launch {
            _postRideState.value = PostRideState.Loading
            val owner = userModel.getUser().takeIf { it != null } ?: run {
                _postRideState.value = PostRideState.Error(ToastMessage.NOT_AUTHENTICATED)
                return@launch
            }
            val rideSegments = segments.map {
                RideSegment(
                    passengers = emptyList(),
                    packages = emptyList(),
                    maxPassengers = it.passengers,
                    maxPackages = it.packages,
                    passengerPrice = it.passengerPrice,
                    packagePrice = it.packagePrice,
                    currency = it.currency
                )
            }

            val ride = Ride(
                ownerId = owner.userId,
                points = locations,
                times = times,
                rideSegments = rideSegments,
                requests = emptyList(),
                plate = plate,
                comment = comment
            )

            val searchPoints = locations
                .dropLast(1)
                .mapIndexed { index, location ->
                    val date = times.getOrNull(index)?.take(10) ?: ""
                    RideStartPoint(
                        date = date,
                        location = location,
                        hash = getLocationGeohash(location),
                        index = index
                    )
                }

            val postingResult = rideModel.postRide(ride, searchPoints)
            val rideId = postingResult.fold(
                onSuccess = { it },
                onFailure = {
                    _postRideState.value = PostRideState.Error(handleException(it))
                    return@launch
                }
            )

            val rides = owner.rides + rideId
            val savingResult = userModel.updateRides(rides)
            _postRideState.value = savingResult.fold(
                onSuccess = { PostRideState.Posted(rideId) },
                onFailure = { PostRideState.Error(handleException(it)) }
            )
        }
    }

    private fun validatePosting(
        origin: StopState,
        stops: List<StopState>,
        segments: List<SegmentState>,
        allowedPostTime: LocalDateTime,
        plate: String,
        comment: String
    ): Boolean {
        val allStops = listOf(origin) + stops
        if (allStops.any { it.location == null }) {
            _postRideState.value = PostRideState.Error(ToastMessage.SELECT_ALL_LOCATIONS)
            return false
        }

        val allDateTimes = allStops.map { it.dateTime }
        if (allDateTimes.any { false } || allDateTimes.first() < allowedPostTime) {
            _postRideState.value = PostRideState.Error(ToastMessage.WRONG_RIDE_TIME)
            return false
        }

        val isSequential = allDateTimes.zipWithNext().all { (current, next) -> next > current }
        if (!isSequential) {
            _postRideState.value = PostRideState.Error(ToastMessage.TIMES_NOT_SEQUENTIAL)
            return false
        }

        if (segments.any { it.passengers == 0 && it.packages == 0 }) {
            _postRideState.value = PostRideState.Error(ToastMessage.SELECT_AT_LEAST_ONE)
            return false
        }

        if (segments.any { it.passengers > 3 || it.packages > 9}) {
            _postRideState.value = PostRideState.Error(ToastMessage.PASSENGER_PACKAGE_LIMIT)
        }

        if (segments.any {
            it.passengers > 0 && it.passengerPrice == 0 ||
            it.packages > 0 && it.packagePrice == 0
        }) {
            _postRideState.value = PostRideState.Error(ToastMessage.INVALID_PRICE)
            return false
        }

        if (plate.length > 12 || plate.isEmpty()) {
            _postRideState.value = PostRideState.Error(ToastMessage.INVALID_PLATE_NUMBER)
            return false
        }

        if (comment.length > 100) {
            _postRideState.value = PostRideState.Error(ToastMessage.COMMENT_TOO_LONG)
            return false
        }

        return true
    }

    private fun getLocationGeohash(location: Location, length: Int = 5): String {
        return GeoHash.encodeHash(location.latitude, location.longitude, length)
    }

    fun resetPostRideState() {
        _postRideState.value = PostRideState.Idle
    }
}

sealed class PostRideState {
    object Idle : PostRideState()
    object Loading : PostRideState()
    data class Error(val message: String) : PostRideState()
    data class Posted(val ride: String) : PostRideState()
}