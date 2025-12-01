package com.smapp.brinme.model

import com.smapp.brinme.data.Location

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class SearchLocationModel {
    suspend fun searchLocation(query: String): Result<List<Location>>
}