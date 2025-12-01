package com.smapp.brinme.data

data class Request(
    val requestId: String = "",
    val userId: String = "",
    val rideId: String = "",
    val passengers: Int = 0,
    val packages: Int = 0,
    val points: List<Location> = emptyList(),
    val status: String = RequestStatus.PENDING.name
)

enum class RequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    RATED
}