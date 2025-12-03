package com.smapp.brinme.utils

import com.smapp.brinme.data.RideSegment

fun calculateSpaces(segments: List<RideSegment>): Int {
    val freePackages = segments.minOf { it.maxPackages - it.packages.size }.coerceAtLeast(0)
    return freePackages
}

fun calculatePrices(segments: List<RideSegment>): String {
    val packagePricesByCurrency = segments
        .groupBy { it.currency }
        .mapValues { (_, segs) -> segs.sumOf { it.packagePrice } }

    val packagePrice = packagePricesByCurrency.entries.joinToString(" + ") { (currency, sum) ->
        "$sum $currency"
    }
    return packagePrice
}