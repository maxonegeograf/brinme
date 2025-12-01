package com.smapp.brinme.data

import kotlin.time.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime

data class StopState @OptIn(ExperimentalTime::class) constructor(
    var query: String = "",
    var location: Location? = null,
    var dateTime: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
)

data class SegmentState(
    var passengers: Int = 0,
    var packages: Int = 0,
    var passengerPrice: Int = 0,
    var packagePrice: Int = 0,
    var currency: String = "PLN",
)