package com.smapp.brinme.utils

import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.yearsUntil
import kotlin.math.round
import kotlin.time.Duration
import kotlin.time.ExperimentalTime

fun getAboutFromText(text: String): String {
    return if (text.isNotEmpty()) {
        "\"$text\""
    } else {
        ""
    }
}

fun getCountryFromText(text: String): String {
    return if (text.isNotEmpty()) {
        "$text. "
    } else {
        ""
    }
}

fun parseDate(dateString: String): LocalDate? {
    val parts = dateString.trim().split('/')
    if (parts.size != 3) return null
    val day = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val year = parts[2].toIntOrNull() ?: return null
    return runCatching { LocalDate(year, month, day) }.getOrNull()
}

@OptIn(ExperimentalTime::class)
fun getAgeFromBirthday(birthdayString: String): String {
    val birthDate = parseDate(birthdayString) ?: return ""
    val today = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    val age = birthDate.yearsUntil(today)
    return "$age years."
}

fun getReadableDate(dateTimeString: String, monthsNames: List<String>): String {
    return try {
        val dateTime = LocalDate.parse(dateTimeString.substring(0, 10))

        val day = dateTime.day
        val month = dateTime.month.number
        val monthName = monthsNames[month - 1]
        val year = dateTime.year

        "$day $monthName $year"
    } catch (e: Exception) {
        ""
    }
}

fun getReadableTime(dateTimeString: String): String {
    return try {
        dateTimeString.substring(11, 16)
    } catch (e: Exception) {
        ""
    }
}

@OptIn(ExperimentalTime::class)
fun getTravelTime(originDateTime: String, destinationDateTime: String, hour: String, minute: String): String {
    return try {
        val origin = LocalDateTime.parse(originDateTime)
        val destination = LocalDateTime.parse(destinationDateTime)

        val originInstant = origin.toInstant(TimeZone.currentSystemDefault())
        val destinationInstant = destination.toInstant(TimeZone.currentSystemDefault())
        val duration: Duration = destinationInstant - originInstant

        val totalMinutes = duration.inWholeMinutes
        val hours = totalMinutes / 60
        val remainingMinutes = totalMinutes % 60

        if (hours > 0) {
            if (remainingMinutes == 0L) "$hours${hour}"
            else "$hours:" + remainingMinutes.toString().padStart(2, '0')
        } else "$remainingMinutes${minute}"
    } catch (e: Exception) {
        "Invalid date format"
    }
}

fun getItemFromStatistics(statistics: List<Int>, index: Int): String {
    return if (statistics.isNotEmpty()) {
        statistics[index].toString()
    } else {
        "-"
    }
}

fun getScoreFromList(scores: List<Int>): String {
    return if (scores.isNotEmpty()) {
        val avg = scores.average()
        val rounded = round(avg * 10) / 10.0
        rounded.toString()
    } else {
        "-"
    }
}