package com.smapp.brinme.data

data class Ride(
    val rideId: String = "",
    val ownerId: String = "",
    val points: List<Location> = emptyList(),
    val times: List<String> = emptyList(),
    val rideSegments: List<RideSegment> = emptyList(),
    val requests: List<String> = emptyList(),
    val plate: String = "",
    val comment: String = "",
    val status: String = RideStatus.IDLE.name
)

data class RideSegment(
    val passengers: List<String> = emptyList(),
    val packages: List<String> = emptyList(),
    val maxPassengers: Int = 0,
    val maxPackages: Int = 0,
    val passengerPrice: Int = 0,
    val packagePrice: Int = 0,
    val currency: String = "",
)

data class RideStartPoint(
    val rideId: String = "",
    val date: String = "",
    val location: Location = Location(),
    val hash: String = "",
    val index: Int = 0
)

enum class RideStatus {
    IDLE,
    STARTED,
    ENDED,
    RATED
}

fun Ride.toIndexes(startIndex: Int, endIndex: Int): Ride {
    val safeEnd = minOf(endIndex, points.lastIndex)
    val trimmedPoints = points.subList(startIndex, safeEnd + 1)
    val trimmedTimes = times.subList(startIndex, safeEnd + 1)
    val trimmedSegments = rideSegments.filterIndexed { i, _ -> i in startIndex until safeEnd }

    return this.copy(
        points = trimmedPoints,
        times = trimmedTimes,
        rideSegments = trimmedSegments
    )
}