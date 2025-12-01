package com.smapp.brinme.model

import com.smapp.brinme.data.User

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class AuthModel {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String, user: User): Result<Unit>
    suspend fun resetPassword(email: String): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getUserId(): String
    fun logout()
}