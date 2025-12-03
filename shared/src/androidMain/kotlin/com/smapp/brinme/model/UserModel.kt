package com.smapp.brinme.model

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.storage
import com.smapp.brinme.data.Profile
import com.smapp.brinme.data.Review
import com.smapp.brinme.data.User
import com.smapp.brinme.media.ImageUploader
import com.smapp.brinme.utils.DatabaseNaming
import com.smapp.brinme.storage.UserSessionManager
import com.smapp.brinme.storage.UserStorage
import kotlinx.coroutines.tasks.await

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class UserModel(
    private val storage: UserStorage,
    private val imageUploader: ImageUploader
) {
    private val database = FirebaseFirestore.getInstance()
    private val userCollection = database.collection(DatabaseNaming.USERS)
    private val reviewCollection = database.collection(DatabaseNaming.REVIEWS)
    private val auth = FirebaseAuth.getInstance()

    actual fun getUserId(): String {
        return auth.currentUser?.uid ?: ""
    }

    actual fun getUser(): User? {
        return UserSessionManager.user ?: storage.getUser()
    }

    actual fun saveUser(user: User) {
        storage.saveUser(user)
        UserSessionManager.user = user
    }

    actual fun clearUser() {
        storage.clearUser()
        UserSessionManager.user = null
    }

    actual suspend fun getUserById(userId: String): Result<User> {
        return runCatching {
            val snapshot = userCollection.document(userId).get().await()
            snapshot.toObject(User::class.java) ?: throw Exception("User not found")
        }
    }

    actual suspend fun getUsersByIds(userIds: List<String>): Result<List<User>> {
        return runCatching {
            if (userIds.isEmpty()) {
                return@runCatching emptyList<User>()
            }

            val snapshot = userCollection.whereIn("__name__", userIds).get().await()
            snapshot.documents
                .map { it.toObject(User::class.java) }
                .filterNotNull()
        }
    }

    actual suspend fun getReviewsByIds(reviewIds: List<String>): Result<List<Review>> {
        return runCatching {
            if (reviewIds.isEmpty()) {
                return@runCatching emptyList<Review>()
            }

            val snapshot = reviewCollection.whereIn("__name__", reviewIds).get().await()
            snapshot.documents
                .map { it.toObject(Review::class.java) }
                .filterNotNull()
        }
    }

    actual suspend fun uploadProfileImage(data: ByteArray): Result<String> {
        return runCatching {
            val compressedData = imageUploader.compressImage(data, 800, 70)
            imageUploader.uploadProfileImage(getUserId(), compressedData)
        }
    }

    actual suspend fun uploadDocumentImage(data: ByteArray, documentName: String): Result<String> {
        return runCatching {
            val compressedData = imageUploader.compressDocument(data, 80)
            imageUploader.uploadDocumentImage(getUserId(), compressedData, documentName)
        }
    }

    actual suspend fun uploadMediaLink(link: String): Result<Unit> {
        return runCatching {
            val userId = getUserId()
            val storageRef = Firebase.storage.reference.child("$userId/link.txt")
            val data = link.toByteArray()

            storageRef.putBytes(data).await()
        }
    }

    actual suspend fun updateRides(rides: List<String>): Result<Unit> {
        return runCatching {
            userCollection.document(getUserId()).update(DatabaseNaming.USER_RIDES, rides).await()
            getUser()?.let { saveUser(it.copy(rides = rides)) }
        }
    }

    actual suspend fun updateRequests(requests: List<String>): Result<Unit> {
        return runCatching {
            userCollection.document(getUserId()).update(DatabaseNaming.USER_REQUESTS, requests).await()
            getUser()?.let { saveUser(it.copy(requests = requests)) }
        }
    }

    actual suspend fun updateProfile(profile: Profile): Result<Unit> {
        return runCatching {
            userCollection.document(getUserId()).update(DatabaseNaming.USER_PROFILE, profile).await()
            getUser()?.let { saveUser(it.copy(profile = profile)) }
        }
    }

    actual suspend fun submitReviews(reviewsWithUsers: List<Pair<Review, String>>): Result<Unit> {
        return runCatching {
            val batch = database.batch()

            reviewsWithUsers.forEach { reviewWithUser ->
                val reviewRef = reviewCollection.document()
                val newReviewId = reviewRef.id
                val review = reviewWithUser.first
                val userId = reviewWithUser.second
                val reviewWithId = review.copy(reviewId = newReviewId)

                batch.set(reviewRef, reviewWithId)

                val ratedUserRef = userCollection.document(userId)
                val updates = mutableMapOf<String, FieldValue>(
                    DatabaseNaming.USER_SCORES to FieldValue.arrayUnion(reviewWithId.score)
                )
                if (reviewWithId.review.isNotBlank()) {
                    updates[DatabaseNaming.USER_REVIEWS] = FieldValue.arrayUnion(newReviewId)
                }
                batch.update(ratedUserRef, updates as Map<String, Any>)
            }

            batch.commit().await()
        }
    }
}