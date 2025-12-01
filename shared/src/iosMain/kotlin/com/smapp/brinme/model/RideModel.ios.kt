package com.smapp.brinme.model

import com.smapp.brinme.data.Ride

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class RideModel {
    actual suspend fun searchRides(
        start: String,
        destination: String
    ): Result<List<Ride>> {
        TODO("Not yet implemented")
    }

    actual suspend fun postRide(ride: Ride): Result<Ride> {
        TODO("Not yet implemented")
    }

    actual suspend fun updateRide(ride: Ride): Result<Ride> {
        TODO("Not yet implemented")
    }

    actual suspend fun deleteRide(ride: Ride): Result<Ride> {
        TODO("Not yet implemented")
    }

    actual suspend fun getRide(id: String): Result<Ride> {
        TODO("Not yet implemented")
    }
}