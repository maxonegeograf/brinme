package com.smapp.brinme.data

import kotlin.math.sqrt
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class Location (
    val name: String = "",
    val address: String = "",
    val country: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

fun getDistanceKm(point1: Location, point2: Location): Double {
    val earthRadiusKm = 6371.0

    val latDistance = Math.toRadians(point2.latitude - point1.latitude)
    val lonDistance = Math.toRadians(point2.longitude - point1.longitude)

    val a = sin(latDistance / 2) * sin(latDistance / 2) +
            cos(Math.toRadians(point1.latitude)) * cos(Math.toRadians(point2.latitude)) *
            sin(lonDistance / 2) * sin(lonDistance / 2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))

    return earthRadiusKm * c
}