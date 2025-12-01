package com.smapp.brinme.model

import com.smapp.brinme.data.Profile

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class UserModel {
    actual suspend fun createProfile(): Result<Profile> {
        TODO("Not yet implemented")
    }

    actual suspend fun updateProfile(): Result<Profile> {
        TODO("Not yet implemented")
    }

    actual suspend fun getProfile(): Result<Profile> {
        TODO("Not yet implemented")
    }
}