package com.smapp.brinme.model

import android.content.Context
import com.smapp.brinme.data.Location
import com.tomtom.sdk.location.Address
import com.tomtom.sdk.search.Search
import com.tomtom.sdk.search.SearchCallback
import com.tomtom.sdk.search.SearchOptions
import com.tomtom.sdk.search.SearchResponse
import com.tomtom.sdk.search.common.error.SearchFailure
import com.tomtom.sdk.search.online.OnlineSearch
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class SearchLocationModel(context: Context, apiKey: String) {
    private val search: Search = OnlineSearch.create(context, apiKey)
    private val countries = setOf("BLR", "POL", "UKR", "LTU", "LVA", "CZE", "SVK", "EST", "HUN", "MDA", "ROU")

    actual suspend fun searchLocation(query: String): Result<List<Location>> {
        return runCatching {
            val searchOptions = SearchOptions(
                query = query,
                limit = 3,
                countryCodes = countries
            )

            suspendCoroutine { continuation ->
                search.search(
                    searchOptions,
                    object : SearchCallback {
                        override fun onSuccess(result: SearchResponse) {
                            val locationList = result.results.mapNotNull { result ->
                                if (result.place.address?.municipality.isNullOrEmpty()) null
                                else {
                                    Location(
                                        name = resolveName(result.place.address!!),
                                        address = result.place.address!!.streetName,
                                        country = result.place.address!!.countryCode,
                                        latitude = result.place.coordinate.latitude,
                                        longitude = result.place.coordinate.longitude
                                    )
                                }
                            }.distinctBy { it.name }
                            continuation.resume(locationList)
                        }

                        override fun onFailure(failure: SearchFailure) {
                            continuation.resumeWithException(Exception(failure.message))
                        }
                    }
                )
            }
        }
    }
}

fun resolveName(address: Address): String {
    val place = address.municipalitySubdivision.takeIf { it.isNotEmpty() } ?: address.municipality
    val region = address.countrySecondarySubdivision.takeIf { it.isNotEmpty() }

    return when {
        region != null && place.isNotEmpty() && region != place -> "$region, $place"
        region != null -> region
        place.isNotEmpty() -> place
        else -> address.freeformAddress
    }
}
