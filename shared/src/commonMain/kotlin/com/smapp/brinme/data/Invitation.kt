package com.smapp.brinme.data

data class Invitation(
    val toUser: String = "",
    val statistics: List<Int> = emptyList(),
    val score: Int = 5,
)
