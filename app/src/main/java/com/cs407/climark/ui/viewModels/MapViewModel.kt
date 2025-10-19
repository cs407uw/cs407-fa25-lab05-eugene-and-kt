package com.cs407.climark.ui.viewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.annotation.SuppressLint
import com.cs407.climark.data.DailyData
import kotlinx.coroutines.tasks.await
import com.cs407.climark.ui.components.DailyWeather
import com.cs407.climark.data.RetrofitInstance
import com.cs407.climark.ui.components.toDailyWeatherList
import kotlinx.coroutines.launch



data class MapState(
// A list of markers currently displayed on the map
    val markers: List<LatLng> = emptyList(),
// Stores the user's most recent location (if available)
    val currentLocation: LatLng? = null,
// Tracks whether location permissions are granted
    val locationPermissionGranted: Boolean = false,
// Indicates when location or map data is being loaded
    val isLoading: Boolean = false,
// Stores any error message encountered
    val error: String? = null,

    // check adding and deleting markers
    val isAddbutton:Boolean = false,
    val isDeletebutton:Boolean = false,


    // weather card
    val weatherDays: List<DailyWeather> = emptyList(),   // list the card will render
    val weatherLoading: Boolean = false,               // show spinner while fetching
    val weatherError: String? = null,
    val showWeatherCard: Boolean = false,              // whether the card is visible
    val selectedMarker: com.google.android.gms.maps.model.LatLng? = null
)


class MapViewModel : ViewModel() {
    // Backing property (private) for state: MutableStateFlow allows us
// to update data internally
    private val _uiState = MutableStateFlow(MapState())
    // Publicly exposed immutable StateFlow for the UI layer to observe changes safely
    val uiState = _uiState.asStateFlow()
    // FusedLocationProviderClient interacts with Android's location services
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    // Initializes the location client when a valid Context becomes available
    fun initializeLocationClient(context: Context) {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    }
    // Coroutine function to fetch the user's current location
    fun getCurrentLocation() {
        viewModelScope.launch {
// TODO: 1 - Set isLoading to true and clear previous errors
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

// TODO: 2 - Retrieve the last known location using fusedLocationClient
            try {
                if (!_uiState.value.locationPermissionGranted) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Location permission not granted"
                    )
                    return@launch
                }
                @SuppressLint("MissingPermission")
                val lastLocationTask = fusedLocationClient.lastLocation.await()

// TODO: 3 - Handle cases where location is null (set an appropriate error message)
                if (lastLocationTask == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Location not available"
                    )
                    return@launch
                }
// TODO: 4 - If successful, update currentLocation with latitude and longitude
                val latlng = LatLng(lastLocationTask.latitude, lastLocationTask.longitude)
                _uiState.value = _uiState.value.copy(
                    currentLocation = latlng,
                    isLoading = false,
                    error = null
                )

// TODO: 5 - Always set isLoading back to false when done
// TODO: 6 - Wrap logic inside try-catch to handle possible exceptions
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    // Updates permission flag when the user grants or denies location access
    fun updateLocationPermission(granted: Boolean) {
        _uiState.value = _uiState.value.copy(locationPermissionGranted = granted)
    }
    fun enterAddMode () {
        _uiState.value = _uiState.value.copy(isAddbutton = true)

    }
    fun exitModes(){
        _uiState.value = _uiState.value.copy(isAddbutton = false, isDeletebutton = false)
    }
    fun placeMarker(latLng: LatLng){
        val newList = _uiState.value.markers + latLng
        _uiState.value = _uiState.value.copy(markers = newList)
    }
    fun enterDeleteMode(){
        _uiState.value = _uiState.value.copy(isDeletebutton = true)
    }
    fun deleteMarker (latLng: LatLng){
        val newList = _uiState.value.markers - latLng
        _uiState.value = _uiState.value.copy(markers = newList)
    }

    fun fetchWeatherFor(marker: LatLng) {
        _uiState.value = _uiState.value.copy(
            selectedMarker = marker,
            showWeatherCard = true,   // show immediately per 3.4
            weatherLoading = true,
            weatherError = null
        )
        viewModelScope.launch {
            try {
                val resp = RetrofitInstance.weatherApi.getWeatherData(
                    latitude = marker.latitude,
                    longitude = marker.longitude
                )
                val days = resp.daily.toDailyWeatherList(locationName = "")
                _uiState.value = _uiState.value.copy(
                    weatherDays = days,
                    weatherLoading = false,
                    weatherError = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    weatherDays = emptyList(),
                    weatherLoading = false,
                    weatherError = e.message ?: "Failed to load weather."
                )
            }
        }
    }

    fun dismissWeatherCard() {
        _uiState.value = _uiState.value.copy(
            showWeatherCard = false,
            selectedMarker = null,
            weatherError = null
        )
    }
}
