package com.smapp.brinme.model

import com.smapp.brinme.data.Profile
import com.smapp.brinme.data.Review
import com.smapp.brinme.data.User

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class UserModel {
    fun getUserId(): String
    fun getUser(): User?
    fun saveUser(user: User)
    fun clearUser()

    suspend fun getUserById(userId: String): Result<User>
    suspend fun getUsersByIds(userIds: List<String>): Result<List<User>>
    suspend fun getReviewsByIds(reviewIds: List<String>): Result<List<Review>>

    suspend fun uploadProfileImage(data: ByteArray): Result<String>
    suspend fun uploadDocumentImage(data: ByteArray, documentName: String): Result<String>
    suspend fun uploadMediaLink(link: String): Result<Unit>

    suspend fun updateRides(rides: List<String>): Result<Unit>
    suspend fun updateRequests(requests: List<String>): Result<Unit>
    suspend fun updateProfile(profile: Profile): Result<Unit>

    suspend fun submitReviews(reviewsWithUsers: List<Pair<Review, String>>): Result<Unit>
}