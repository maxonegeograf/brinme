package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Location
import com.smapp.brinme.data.Request
import com.smapp.brinme.data.RequestStatus
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.User
import com.smapp.brinme.model.RequestModel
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

class RequestViewModel(
    private val requestModel: RequestModel,
    private val userModel: UserModel,
    private val rideModel: RideModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _requestState = MutableStateFlow(RequestState())
    val requestState: StateFlow<RequestState> = _requestState.asStateFlow()

    fun loadMatchingRideRequest(id: String) {
        coroutineScope.launch {
            _requestState.update { it.copy(isLoading = true, error = null) }

            requestModel.getRequest(id).fold(
                onSuccess = { loadedRequest ->
                    _requestState.update {
                        it.copy(
                            isLoading = false,
                            request = loadedRequest,
                            actionState = RequestActionState.RequestExist(true)
                        )
                    }
                },
                onFailure = { exception ->
                    _requestState.update {
                        it.copy(
                            isLoading = false,
                            error = handleException(exception)
                        )
                    }
                }
            )
        }
    }

    fun loadRequester(id: String) {
        coroutineScope.launch {
            _requestState.update { it.copy(isLoading = true, error = null) }
            userModel.getUserById(id).fold(
                onSuccess = { loadedUser ->
                    _requestState.update {
                        it.copy(isLoading = false, requester = loadedUser)
                    }

                },
                onFailure = { exception ->
                    _requestState.update {
                        it.copy(isLoading = false, error = handleException(exception))
                    }
                }
            )
        }
    }

    fun postRequest(
        ride: Ride,
        passengers: Int,
        maxPassengers: Int,
        packages: Int,
        maxPackages: Int,
        origin: Location = ride.points.first(),
        destination: Location = ride.points.last(),
    ) {
        if (!verifyPosting(passengers, maxPassengers, packages, maxPackages)) return

        coroutineScope.launch {
            _requestState.update { it.copy(isLoading = true, error = null) }
            val userId = userModel.getUser()!!.userId
            val request = Request(
                userId = userId,
                rideId = ride.rideId,
                passengers = passengers,
                packages = packages,
                points = listOf(origin, destination)
            )

            val postingResult = requestModel.postRequest(request)
            postingResult.fold(
                onSuccess = {
                    val newRequest = it
                    val rideRequests = ride.requests + newRequest
                    rideModel.updateRequests(request.rideId, rideRequests).fold(
                        onSuccess = {
                            val userRequests = userModel.getUser()!!.requests + newRequest
                            val savingResult = userModel.updateRequests(userRequests)
                            savingResult.fold(
                                onSuccess = {
                                    _requestState.update {
                                        it.copy(
                                            isLoading = false,
                                            actionState = RequestActionState.Requested(ToastMessage.REQUEST_SENT)
                                        )
                                    }
                                },
                                onFailure = {
                                    _requestState.update { s -> s.copy(isLoading = false, error = handleException(it)) }
                                }
                            )
                        },
                        onFailure = { e ->
                            _requestState.update {
                                s -> s.copy(isLoading = false, error = handleException(e))
                            }
                        }
                    )
                },
                onFailure = {
                    _requestState.update { s -> s.copy(isLoading = false, error = handleException(it)) }
                    return@launch
                }
            )
        }
    }

    private fun verifyPosting(
        passengers: Int,
        maxPassengers: Int,
        packages: Int,
        maxPackages: Int
    ) : Boolean {
        if (passengers > maxPassengers || packages > maxPackages) {
            _requestState.update { it.copy(error = ToastMessage.PASSENGER_PACKAGE_LIMIT) }
            return false
        }

        if (passengers == 0 && packages == 0) {
            _requestState.update { it.copy(error = ToastMessage.NO_PASSENGERS_PACKAGES) }
            return false
        }

        return true
    }

    fun cancelRequest(request: Request) {
        coroutineScope.launch {
            _requestState.update { it.copy(isLoading = true, error = null) }
            requestModel.deleteRequest(request.requestId).fold(
                onSuccess = { requestId ->
                    val requests = userModel.getUser()!!.requests - requestId
                    userModel.updateRequests(requests).fold(
                        onSuccess = {
                            _requestState.update {
                                it.copy(
                                    isLoading = false,
                                    actionState = RequestActionState.Cancelled(ToastMessage.REQUEST_CANCELLED)
                                )
                            }
                        },
                        onFailure = { exception -> setError(exception) }
                    )
                },
                onFailure = { exception -> setError(exception) }
            )
        }
    }

    fun cancelAcceptedRequest(request: Request) {
        coroutineScope.launch {
            _requestState.update { it.copy(isLoading = true, error = null) }
            rideModel.removeFromRideSegment(
                requestId = request.requestId,
                rideId = request.rideId,
                from = request.points.first(),
                to = request.points.last(),
                passengers = List(request.passengers) { request.userId },
                packages = List(request.packages) { request.userId }
            ).fold(
                onSuccess = { cancelRequest(request) },
                onFailure = { exception -> setError(exception) }
            )
        }
    }

    fun acceptRequest(request: Request) {
        coroutineScope.launch {
            _requestState.update { it.copy(isLoading = true, error = null) }
            val passengers: List<String> = List(request.passengers) { request.userId }
            val packages: List<String> = List(request.packages) { request.userId }

            rideModel.addToRideSegment(
                id = request.rideId,
                from = request.points.first(),
                to = request.points.last(),
                passengers = passengers,
                packages = packages
            ).fold(
                onSuccess = {
                    requestModel.updateStatus(request.requestId, RequestStatus.ACCEPTED.name).fold(
                        onSuccess = {
                            _requestState.update {
                                it.copy(isLoading = false, actionState = RequestActionState.Accepted(ToastMessage.REQUEST_ACCEPTED))
                            }
                        },
                        onFailure = { exception -> setError(exception) }
                    )
                },
                onFailure = { exception -> setError(exception) }
            )
        }
    }

    fun rejectRequest(request: Request) {
        coroutineScope.launch {
            _requestState.update { it.copy(isLoading = true, error = null) }
            requestModel.updateStatus(request.requestId, RequestStatus.REJECTED.name).fold(
                onSuccess = {
                    _requestState.update {
                        it.copy(isLoading = false, actionState = RequestActionState.Rejected(ToastMessage.REQUEST_REJECTED))
                    }
                },
                onFailure = { exception -> setError(exception) }
            )
        }
    }

    fun findMatchingRequest(rideRequests: List<String>): String? {
        val userRequestsSet = userModel.getUser()!!.requests.toSet()
        val matchingId = rideRequests.firstOrNull { it in userRequestsSet }
        return matchingId
    }

    private fun setError(exception: Throwable) {
        _requestState.update { it.copy(isLoading = false, error = handleException(exception)) }
    }

    fun setRated() {
        _requestState.update { it.copy(actionState = RequestActionState.Rated(ToastMessage.DRIVER_RATED)) }
    }

    fun clearError() {
        _requestState.update { it.copy(isLoading = false, error = null) }
    }

    fun clearActionState() {
        _requestState.update { it.copy(actionState = RequestActionState.Idle) }
    }
}

data class RequestState(
    val request: Request? = null,
    val requester: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val actionState: RequestActionState = RequestActionState.Idle
)

sealed class RequestActionState {
    object Idle : RequestActionState()
    data class RequestExist(val status: Boolean) : RequestActionState()
    data class Requested(val message: String) : RequestActionState()
    data class Cancelled(val message: String) : RequestActionState()
    data class Accepted(val message: String) : RequestActionState()
    data class Rejected(val message: String) : RequestActionState()
    data class Rated(val message: String) : RequestActionState()
}