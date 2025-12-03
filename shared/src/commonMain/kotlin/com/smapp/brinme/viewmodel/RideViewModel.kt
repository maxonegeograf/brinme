package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Location
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.RideStatus
import com.smapp.brinme.data.User
import com.smapp.brinme.data.toIndexes
import com.smapp.brinme.model.RideModel
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.utils.handleException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RideViewModel(
    private val rideModel: RideModel,
    private val userModel: UserModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _rideState = MutableStateFlow(RideState())
    val rideState: StateFlow<RideState> = _rideState.asStateFlow()

    fun refreshCurrentRide() {
        _rideState.value.ride?.let { currentRide ->
            val start = currentRide.points.first()
            val destination = currentRide.points.last()
            loadRideById(currentRide.rideId, start, destination)
        }
    }

    fun loadRideById(id: String, start: Location, destination: Location) {
        coroutineScope.launch {
            _rideState.update { it.copy(isLoading = true, error = null) }

            rideModel.getRide(id).fold(
                onSuccess = { loadedRide ->
                    try {
                        val startIndex = loadedRide.points.indexOf(start)
                        val endIndex = loadedRide.points.indexOf(destination)

                        if (startIndex == -1 || endIndex == -1 || startIndex >= endIndex) {
                            throw Exception("Invalid start or destination points for this ride.")
                        }

                        val slicedRide = loadedRide.toIndexes(startIndex, endIndex)
                        loadRide(slicedRide)
                    } catch (e: Exception) {
                        _rideState.update {
                            it.copy(isLoading = false, error = handleException(e))
                        }
                    }
                },
                onFailure = { exception -> setError(exception) }
            )
        }
    }

    fun loadRide(ride: Ride) {
        val isOwner = isOwner(ride.ownerId)
        _rideState.update {
            it.copy(
                ride = ride,
                driver = null,
                isOwner = isOwner,
                isLoading = true,
                actionState = RideActionState.Idle
            )
        }

        coroutineScope.launch {
            val driver = if (isOwner) userModel.getUser()
            else userModel.getUserById(ride.ownerId).getOrNull()

            if (driver != null) {
                _rideState.update {
                    it.copy(driver = driver, isLoading = false)
                }
            } else {
                _rideState.update {
                    it.copy(isLoading = false, error = ToastMessage.SEARCH_FAILED)
                }
            }
        }
    }

    fun deleteRide(ride: Ride) {
        coroutineScope.launch {
            _rideState.update { it.copy(isLoading = true, error = null) }
            val deletingResult = rideModel.deleteRide(ride)
            val rideId = deletingResult.fold(
                onSuccess = { ride.rideId },
                onFailure = {
                    _rideState.update { s -> s.copy(isLoading = false, error = handleException(it)) }
                    return@launch
                }
            )
            removeFromUserRides(rideId)
        }
    }

    fun startRide(ride: Ride) {
        coroutineScope.launch {
            _rideState.update { it.copy(isLoading = true, error = null) }
            val updatingResult = rideModel.updateStatus(ride.rideId, RideStatus.STARTED.name)
            updatingResult.fold(
                onSuccess = {
                    val updatedRide = ride.copy(status = RideStatus.STARTED.name)
                    _rideState.update {
                        it.copy(
                            ride = updatedRide,
                            isLoading = false,
                            actionState = RideActionState.Started(ToastMessage.RIDE_STARTED)
                        )
                    }
                },
                onFailure = { setError(it) }
            )
        }
    }

    fun endRide(ride: Ride) {
        coroutineScope.launch {
            _rideState.update { it.copy(isLoading = true, error = null) }
            val updatingResult = rideModel.updateStatus(ride.rideId, RideStatus.ENDED.name)
            updatingResult.fold(
                onSuccess = {
                    val updatedRide = ride.copy(status = RideStatus.ENDED.name)
                    _rideState.update {
                        it.copy(
                            ride = updatedRide,
                            isLoading = false,
                            actionState = RideActionState.Ended(ToastMessage.RIDE_ENDED)
                        )
                    }
                },
                onFailure = { setError(it) }
            )
        }
    }

    fun removeFromUserRides(id: String) {
        coroutineScope.launch {
            val user = userModel.getUser()
            val rides = user!!.rides - id

            val savingResult = userModel.updateRides(rides)
            savingResult.fold(
                onSuccess = {
                    _rideState.update {
                        it.copy(
                            isLoading = false,
                            actionState = RideActionState.Deleted(ToastMessage.RIDE_DELETED)
                        )
                    }
                },
                onFailure = { setError(it) }
            )
        }
    }

    fun isOwner(id: String) : Boolean {
        return id == userModel.getUserId()
    }

    private fun setError(exception: Throwable) {
        _rideState.update { it.copy(isLoading = false, error = handleException(exception)) }
    }

    fun setRated() {
        _rideState.update { it.copy(actionState = RideActionState.Rated(ToastMessage.SENDERS_RATED)) }
    }

    fun clearError() {
        _rideState.update { it.copy(isLoading = false, error = null) }
    }

    fun clearActionState() {
        _rideState.update { it.copy(actionState = RideActionState.Idle) }
    }
}

data class RideState(
    val ride: Ride? = null,
    val driver: User? = null,
    val isOwner: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val actionState: RideActionState = RideActionState.Idle
)

sealed class RideActionState {
    object Idle : RideActionState()
    data class Deleted(val message: String) : RideActionState()
    data class Started(val message: String) : RideActionState()
    data class Ended(val message: String) : RideActionState()
    data class Rated(val message: String) : RideActionState()
}