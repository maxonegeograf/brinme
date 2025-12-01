package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Location
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.getDistanceKm
import com.smapp.brinme.model.RideModel
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.utils.handleException
import com.github.davidmoten.geo.GeoHash
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlin.time.ExperimentalTime

class LoadRidesViewModel(
    private val rideModel: RideModel,
    private val userModel: UserModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _ridesState = MutableStateFlow(RidesState())
    val ridesState: StateFlow<RidesState> = _ridesState.asStateFlow()

    private val _searchRideState = MutableStateFlow(SearchRidesState())
    val searchRideState: StateFlow<SearchRidesState> = _searchRideState.asStateFlow()

    @OptIn(ExperimentalTime::class)
    fun getUserRides() {
        coroutineScope.launch {
            _ridesState.update { it.copy(rides = emptyList(), isLoading = true, error = null) }
            try {
                val rideIds = userModel.getUser()!!.rides
                val rides = rideIds.mapNotNull { rideId -> rideModel.getRide(rideId).getOrNull() }

                val ridesWithDateTime = rides.map { it to LocalDateTime.parse(it.times.first()) }
                val sortedRides = ridesWithDateTime.sortedBy { it.second }

                _ridesState.update {
                    it.copy(
                        isLoading = false,
                        rides = sortedRides.map { it.first }
                    )
                }
            } catch (e: Exception) {
                _ridesState.update {
                    it.copy(
                        isLoading = false,
                        error = handleException(e)
                    )
                }
            }
        }
    }

    fun searchRides(
        start: Location?,
        destination: Location?,
        date: String,
        radius: Double = 25.0
    ) {
        if (start == null || destination == null) {
            _searchRideState.update { it.copy(error = ToastMessage.SELECT_ALL_LOCATIONS) }
            return
        }

        coroutineScope.launch {
            _searchRideState.update { it.copy(rides = emptyList(), isLoading = true, error = null) }

            val centerGeohash = GeoHash.encodeHash(start.latitude, start.longitude, 5)
            val hashes = listOf(centerGeohash) + GeoHash.neighbours(centerGeohash)

            val startPointsResult = rideModel.searchRideStartPoints(hashes, start, date, radius)

            startPointsResult.fold(
                onSuccess = { candidateStartPoint ->
                    if (candidateStartPoint.isEmpty()) {
                        _searchRideState.update { it.copy(isLoading = false, error = ToastMessage.NO_RIDES_FOUND) }
                        return@launch
                    }

                    val rideIds = candidateStartPoint.map { it.rideId }.distinct()
                    val ridesResult = rideModel.getRidesByIds(rideIds)

                    ridesResult.fold(
                        onSuccess = { candidateRides ->
                            val finalRides = candidateRides.mapNotNull { ride ->
                                val matchedSegment =
                                    candidateStartPoint.firstOrNull { it.rideId == ride.rideId }

                                if (matchedSegment != null) {
                                    val startIndex = matchedSegment.index
                                    val relativeEndIndex = ride.points.drop(startIndex + 1)
                                        .indexOfFirst { pointAfterStart ->
                                            getDistanceKm(destination, pointAfterStart) <= radius
                                        }

                                    if (relativeEndIndex != -1) {
                                        val endIndex = startIndex + 1 + relativeEndIndex
                                        RideWithIndexes(
                                            ride = ride,
                                            startIndex = startIndex,
                                            endIndex = endIndex
                                        )
                                    } else null
                                } else null
                            }

                            if (finalRides.isEmpty()) {
                                _searchRideState.update { it.copy(isLoading = false, error = ToastMessage.NO_RIDES_FOUND) }
                            } else {
                                _searchRideState.update { it.copy(isLoading = false, rides = finalRides) }
                            }
                        },
                        onFailure = {
                            _searchRideState.update { it.copy(isLoading = false, error = (it.error ?: ToastMessage.SEARCH_FAILED)) }
                        }
                    )
                },
                onFailure = {
                    _searchRideState.update { it.copy(isLoading = false, error = (it.error ?: ToastMessage.SEARCH_FAILED)) }
                }
            )
        }
    }

    fun clearError() {
        _ridesState.update { it.copy(isLoading = false, error = null) }
    }

    fun clearSearchError() {
        _searchRideState.update { it.copy(isLoading = false, error = null) }
    }

    fun getName() : String {
        return userModel.getUser()!!.firstName
    }
}

data class RidesState(
    val rides: List<Ride> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class SearchRidesState(
    val rides: List<RideWithIndexes> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class RideWithIndexes(
    val ride: Ride,
    val startIndex: Int,
    val endIndex: Int
)
