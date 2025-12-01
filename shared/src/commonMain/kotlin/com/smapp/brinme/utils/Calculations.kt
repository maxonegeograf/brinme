package com.smapp.brinme.utils

import com.smapp.brinme.data.RideSegment

fun calculateSpaces(segments: List<RideSegment>): Pair<Int, Int> {
    val freeSeats = segments.minOf { it.maxPassengers - it.passengers.size }.coerceAtLeast(0)
    val freePackages = segments.minOf { it.maxPackages - it.packages.size }.coerceAtLeast(0)
    return freeSeats to freePackages
}

fun calculatePrices(segments: List<RideSegment>): Pair<String, String> {
    val passengerPricesByCurrency = segments
        .groupBy { it.currency }
        .mapValues { (_, segs) -> segs.sumOf { it.passengerPrice } }
    val packagePricesByCurrency = segments
        .groupBy { it.currency }
        .mapValues { (_, segs) -> segs.sumOf { it.packagePrice } }

    val passengerPrice = passengerPricesByCurrency.entries.joinToString(" + ") { (currency, sum) ->
        "$sum $currency"
    }
    val packagePrice = packagePricesByCurrency.entries.joinToString(" + ") { (currency, sum) ->
        "$sum $currency"
    }
    return passengerPrice to packagePrice
}