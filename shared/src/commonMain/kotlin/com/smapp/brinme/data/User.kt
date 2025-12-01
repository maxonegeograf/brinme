package com.smapp.brinme.data

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val verification: Int? = null,
    val scores: List<Int> = emptyList(),
    val reviews: List<String> = emptyList(),
    val rides: List<String> = emptyList(),
    val requests: List<String> = emptyList(),
    val statistics: List<Int> = listOf(0, 0, 0),
    val profile: Profile = Profile()
)

@Serializable
data class Profile(
    val photo: String = "",
    val about: String = "",
    val media: String = "",
    val phoneNumber: String = "",
    val country: String = "",
    val birthday: String = ""
)