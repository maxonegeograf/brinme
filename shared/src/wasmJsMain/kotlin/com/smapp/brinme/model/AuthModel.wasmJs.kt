package com.smapp.brinme.model

import com.smapp.brinme.data.User

actual class AuthModel {
    actual suspend fun login(
        email: String,
        password: String
    ): Result<User> {
        TODO("Not yet implemented")
    }

    actual suspend fun register(
        email: String,
        password: String
    ): Result<User> {
        TODO("Not yet implemented")
    }

    actual fun logout() {
    }
}