package com.smapp.brinme.utils

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.plus
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
object Times {

    private val utcTZ: TimeZone = TimeZone.UTC
    private val systemTZ: TimeZone = TimeZone.currentSystemDefault()

    fun nowInstant(): Instant = Clock.System.now()

    fun todayStartMillis(): Long =
        nowInstant()
            .toLocalDateTime(utcTZ)
            .date
            .atStartOfDayIn(utcTZ)
            .toEpochMilliseconds()

    fun Long.toLocalDate(): LocalDate = Instant.fromEpochMilliseconds(this).toLocalDateTime(utcTZ).date

    fun LocalDate.startOfDayMillis(): Long = this.atStartOfDayIn(utcTZ).toEpochMilliseconds()

    fun getToday(): LocalDate = nowInstant().toLocalDateTime(systemTZ).date

    fun getAllowedPostTime(): LocalDateTime = nowInstant().plus(30, DateTimeUnit.MINUTE).toLocalDateTime(
        systemTZ
    )

    fun getCurrentLocalDateTime(): LocalDateTime =
        nowInstant().toLocalDateTime(systemTZ)

    fun isTimeInFuture(timeString: String): Boolean {
        return try {
            val timeToCompare = LocalDateTime.parse(timeString)
            getCurrentLocalDateTime() < timeToCompare
        } catch (e: Exception) {
            false
        }
    }

    fun isTimeInPast(timeString: String): Boolean {
        return try {
            val timeToCompare = LocalDateTime.parse(timeString)
            getCurrentLocalDateTime() > timeToCompare
        } catch (e: Exception) {
            false
        }
    }
}
