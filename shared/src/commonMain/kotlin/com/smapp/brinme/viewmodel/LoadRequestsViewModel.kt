package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Request
import com.smapp.brinme.data.RequestStatus
import com.smapp.brinme.model.RequestModel
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.utils.handleException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoadRequestsViewModel(
    private val requestModel: RequestModel,
    private val userModel: UserModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _requestsState = MutableStateFlow(RequestsState())
    val requestsState: StateFlow<RequestsState> = _requestsState.asStateFlow()

    private val _rideRequestsState = MutableStateFlow(RideRequestsState())
    val rideRequestsState: StateFlow<RideRequestsState> = _rideRequestsState.asStateFlow()

    fun getUserRequests() {
        coroutineScope.launch {
            _requestsState.update { it.copy(isLoading = true, error = null) }
            try {
                val requestIds = userModel.getUser()?.requests ?: emptyList()
                val result = requestModel.getRequestsByIds(requestIds)
                result.fold(
                    onSuccess = { loadedRequests ->
                        _requestsState.update {
                            it.copy(requests = loadedRequests, isLoading = false)
                        }
                    },
                    onFailure = { exception -> throw exception }
                )
            } catch (e: Exception) {
                _requestsState.update { it.copy(isLoading = false, error = handleException(e)) }
            }
        }
    }

    private fun fetchRideRequests(
        requestIds: List<String>,
        filterPredicate: ((Request) -> Boolean)? = null
    ) {
        coroutineScope.launch {
            _rideRequestsState.update { it.copy(isLoading = true, error = null) }
            requestModel.getRequestsByIds(requestIds).fold(
                onSuccess = { loadedRequests ->
                    val filteredRequests = if (filterPredicate != null) {
                        loadedRequests.filter(filterPredicate)
                    } else {
                        loadedRequests
                    }

                    _rideRequestsState.update {
                        it.copy(requests = filteredRequests, isLoading = false)
                    }
                },
                onFailure = { e ->
                    _rideRequestsState.update {
                        it.copy(isLoading = false, error = handleException(e))
                    }
                }
            )
        }
    }

    fun getRideRequests(requestIds: List<String>) {
        fetchRideRequests(requestIds)
    }

    fun getAcceptedRideRequests(requestIds: List<String>) {
        fetchRideRequests(requestIds) { request ->
            request.status == RequestStatus.ACCEPTED.name
        }
    }

    fun clearError() {
        _requestsState.update { it.copy(isLoading = false, error = null) }
    }

    fun clearLoadError() {
        _rideRequestsState.update { it.copy(isLoading = false, error = null) }
    }
}

data class RequestsState(
    val requests: List<Request> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class RideRequestsState(
    val requests: List<Request> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
