package com.smapp.brinme.utils

fun handleException(exception: Throwable): String {
    return exception.message ?: "Unknown error occurred"
}