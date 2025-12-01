package com.smapp.brinme.model

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.smapp.brinme.data.Location
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.RideStartPoint
import com.smapp.brinme.data.getDistanceKm
import com.smapp.brinme.utils.DatabaseNaming
import kotlinx.coroutines.tasks.await
import java.util.Collections.emptyList

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class RideModel {
    private val database = FirebaseFirestore.getInstance()
    private val rideCollection = database.collection(DatabaseNaming.RIDES)
    private val requestCollection = database.collection(DatabaseNaming.REQUESTS)
    private val startPointsCollection = database.collection(DatabaseNaming.START_POINTS)

    actual suspend fun searchRideStartPoints(
        hashes: List<String>,
        start: Location,
        date: String,
        radius: Double
    ): Result<List<RideStartPoint>> {
        return runCatching {
            val querySnapshot = startPointsCollection
                .whereIn("hash", hashes)
                .whereEqualTo("date", date)
                .get()
                .await()

            querySnapshot.toObjects(RideStartPoint::class.java).filter {
                getDistanceKm(start, it.location) <= radius
            }
        }
    }

    actual suspend fun getRidesByIds(ids: List<String>): Result<List<Ride>> {
        return runCatching {
            if (ids.isEmpty()) return@runCatching emptyList()

            val snapshot = rideCollection.whereIn("__name__", ids).get().await()

            snapshot.documents
                .map { it.toObject(Ride::class.java) }
                .filterNotNull()
        }
    }

    actual suspend fun postRide(
        ride: Ride,
        startPoints: List<RideStartPoint>
    ): Result<String> {
        return runCatching {
            val rideRef = rideCollection.document()
            val rideId = rideRef.id

            val batch = database.batch()

            val rideWithId = ride.copy(rideId = rideId)
            batch.set(rideRef, rideWithId)

            for (startPoint in startPoints) {
                val segmentWithId = startPoint.copy(rideId = rideId)
                val segmentRef = startPointsCollection.document()
                batch.set(segmentRef, segmentWithId)
            }

            batch.commit().await()

            rideId
        }
    }

    actual suspend fun getRide(id: String): Result<Ride> {
        return runCatching {
            val snapshot = rideCollection.document(id).get().await()
            snapshot.toObject(Ride::class.java) ?: throw Exception("Ride not found")
        }
    }

    actual suspend fun addToRideSegment(
        id: String,
        from: Location,
        to: Location,
        passengers: List<String>,
        packages: List<String>
    ): Result<Unit> {
        Log.d("addToRideSegment", "addToRideSegment: $id, $from, $to, $passengers, $packages")
        return runCatching {
            val rideRef = rideCollection.document(id)

            database.runTransaction { transaction ->
                val snapshot = transaction.get(rideRef)
                val ride = snapshot.toObject(Ride::class.java) ?: throw Exception("Ride not found")
                val startIndex = ride.points.indexOf(from)
                val endIndex = ride.points.indexOf(to)

                if (startIndex == -1 || endIndex == -1) {
                    throw Exception("Start or End location not found in ride points")
                }

                val newSegments = ride.rideSegments.toMutableList()

                for (i in startIndex until endIndex) {
                    val oldSegment = newSegments[i]

                    val newPassengers = oldSegment.passengers + passengers
                    val newPackages = oldSegment.packages + packages

                    if (newPassengers.size > oldSegment.maxPassengers ||
                        newPackages.size > oldSegment.maxPackages
                    ) {
                        Log.d(
                            "addToRideSegment",
                            "addToRideSegment: $oldSegment.maxPassengers, $oldSegment.maxPackages, $newPassengers"
                        )
                        throw Exception("Segment is over capacity")
                    }

                    newSegments[i] = oldSegment.copy(
                        passengers = newPassengers,
                        packages = newPackages
                    )
                }

                transaction.update(rideRef, DatabaseNaming.RIDE_SEGMENTS, newSegments)
            }.await()
        }
    }

    actual suspend fun removeFromRideSegment(
        requestId: String,
        rideId: String,
        from: Location,
        to: Location,
        passengers: List<String>,
        packages: List<String>
    ): Result<Unit> {
        return runCatching {
            val rideRef = rideCollection.document(rideId)

            database.runTransaction { transaction ->
                val snapshot = transaction.get(rideRef)
                val ride = snapshot.toObject(Ride::class.java) ?: throw Exception("Ride not found")
                val startIndex = ride.points.indexOf(from)
                val endIndex = ride.points.indexOf(to)

                if (startIndex == -1 || endIndex == -1) {
                    throw Exception("Start or End location not found in ride points")
                }

                val newSegments = ride.rideSegments.toMutableList()

                for (i in startIndex until endIndex) {
                    val oldSegment = newSegments[i]

                    val newPassengers = oldSegment.passengers - passengers
                    val newPackages = oldSegment.packages - packages

                    newSegments[i] = oldSegment.copy(
                        passengers = newPassengers,
                        packages = newPackages
                    )
                }

                val currentRequests = ride.requests ?: emptyList()
                val newRequests = currentRequests - requestId

                transaction.update(rideRef, mapOf(
                    DatabaseNaming.RIDE_SEGMENTS to newSegments,
                    DatabaseNaming.RIDE_REQUESTS to newRequests
                ))
            }.await()
        }
    }

    actual suspend fun updateRequests(id: String, requests: List<String>): Result<Unit> {
        return runCatching {
            rideCollection.document(id).update(DatabaseNaming.RIDE_REQUESTS, requests).await()
        }
    }

    actual suspend fun updateStatus(rideId: String, status: String): Result<Unit> {
        return runCatching {
            rideCollection.document(rideId).update(DatabaseNaming.RIDE_STATUS, status).await()
        }
    }

    actual suspend fun deleteRide(ride: Ride): Result<Unit> {
        return runCatching {
            val requestIdsToDelete = ride.requests
            val batch = database.batch()

            batch.delete(rideCollection.document(ride.rideId))
            for (requestId in requestIdsToDelete) {
                val requestRef = requestCollection.document(requestId)
                batch.delete(requestRef)
            }
            val startPointsQuery = startPointsCollection.whereEqualTo("rideId", ride.rideId)
            val startPointsSnapshot = startPointsQuery.get().await()

            for (startPointDoc in startPointsSnapshot.documents) {
                batch.delete(startPointDoc.reference)
            }

            batch.commit().await()
        }
    }
}