package com.smapp.brinme.viewmodel

import com.smapp.brinme.utils.hardcodedCities
import com.smapp.brinme.data.Location
import com.smapp.brinme.model.SearchLocationModel
import com.smapp.brinme.utils.handleException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

class SearchLocationViewModel(
    private val searchLocationModel: SearchLocationModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _autocompleteSuggestions = MutableStateFlow<SearchLocationState>(SearchLocationState.Idle)
    val autocompleteSuggestions: StateFlow<SearchLocationState> = _autocompleteSuggestions

    private var searchJob: Job? = null

    fun searchLocation(query: String) {
        searchJob?.cancel()
        searchJob = coroutineScope.launch {
            _autocompleteSuggestions.value = SearchLocationState.Loading
            val result = searchLocationModel.searchLocation(query)
            _autocompleteSuggestions.value = result.fold(
                onSuccess = { SearchLocationState.Success(it) },
                onFailure = { SearchLocationState.Error(handleException(it)) }
            )
        }
    }

    fun searchSavedLocation(query: String) {
        searchJob?.cancel()
        searchJob = coroutineScope.launch {
            _autocompleteSuggestions.value = SearchLocationState.Loading

            val results = hardcodedCities
                .filter { it.name.startsWith(query, ignoreCase = true) }
                .take(3)

            _autocompleteSuggestions.value = if (results.isNotEmpty()) {
                SearchLocationState.Success(results)
            } else {
                SearchLocationState.Idle
            }
        }
    }
}

sealed class SearchLocationState {
    object Idle : SearchLocationState()
    object Loading : SearchLocationState()
    data class Success(val locationList: List<Location>) : SearchLocationState()
    data class Error(val message: String) : SearchLocationState()
}