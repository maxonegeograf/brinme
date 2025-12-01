package com.smapp.brinme.model

import com.smapp.brinme.data.Location
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.RideStartPoint

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class RideModel {
    suspend fun searchRideStartPoints(hashes: List<String>, start: Location, date: String, radius: Double): Result<List<RideStartPoint>>
    suspend fun postRide(ride: Ride, startPoints: List<RideStartPoint>): Result<String>
    suspend fun getRide(id: String): Result<Ride>
    suspend fun getRidesByIds(ids: List<String>): Result<List<Ride>>
    suspend fun addToRideSegment(id: String, from: Location, to: Location, passengers: List<String>, packages: List<String>): Result<Unit>
    suspend fun removeFromRideSegment(requestId: String, rideId: String, from: Location, to: Location, passengers: List<String>, packages: List<String>): Result<Unit>
    suspend fun updateRequests(id: String, requests: List<String>): Result<Unit>
    suspend fun updateStatus(rideId: String, status: String): Result<Unit>
    suspend fun deleteRide(ride: Ride): Result<Unit>
}