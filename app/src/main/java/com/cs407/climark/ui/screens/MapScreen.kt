package com.cs407.climark.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.modifier.modifierLocalMapOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cs407.climark.ui.viewModels.MapViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.maps.android.compose.MarkerComposable
import kotlinx.coroutines.launch
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import com.cs407.climark.ui.components.WeatherInfoCard

@Composable
fun MapScreen(
    viewModel: MapViewModel = viewModel()
) {
    // Observe the current UI state from the ViewModel.
    // This automatically updates the UI whenever data changes.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.initializeLocationClient(context)
    }


    // TODO: Ask for location permission if not already granted.
    // [HINT] You can use a helper composable like LocationPermissionHelper
    // and call viewModel.updateLocationPermission(granted) when permission is approved.
    LocationPermissionHelper { granted ->
        viewModel.updateLocationPermission(granted)
        if (granted) viewModel.getCurrentLocation()
    }

    // Define a default (fallback) location, for example the UW-Madison campus.
    // This ensures that the map loads to a valid position even before
    // the user's actual location is obtained.
    val defaultLocation = LatLng(43.0731, -89.4012) // Madison, WI

    // Create a camera state to control and remember the map's current viewpoint.
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 12f)
    }

    // Automatically move (animate) the camera when the location changes.
    // LaunchedEffect runs a coroutine whenever uiState.currentLocation updates.
    LaunchedEffect(uiState.currentLocation) {
        uiState.currentLocation?.let { location ->
            cameraPositionState.position = CameraPosition.fromLatLngZoom(
                location, 15f // 15f = street-level zoom
            )
        }
    }

    // Display the Google Map on screen
    val scope = rememberCoroutineScope()

    Box (modifier = Modifier.fillMaxSize()){
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = uiState.locationPermissionGranted
            ),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = false
            ),
            onMapClick = { latlng ->
                if (uiState.isAddbutton) {
                    viewModel.placeMarker(latlng)
                    viewModel.exitModes()
                    return@GoogleMap
                } else if (uiState.isDeletebutton) {
                    viewModel.exitModes()
                    return@GoogleMap
                }
                viewModel.dismissWeatherCard()
            }
        ) {
            for (m in uiState.markers) {
                Marker(
                    state = MarkerState(position = m),
                    title = "Marker at ${m.latitude}, ${m.longitude}",
                    onClick = {
                        if (uiState.isDeletebutton) {
                            viewModel.deleteMarker(m)
                            viewModel.exitModes()
                            true
                        } else {
                            viewModel.fetchWeatherFor(m)
                            scope.launch {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newLatLngZoom(m, 15f)
                                )
                            }
                            false
                        }
                    }
                )
            }
        }
        if (uiState.showWeatherCard) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(
                            start = 12.dp,
                            bottom = 96.dp,
                            end = 24.dp
                        )
                        .fillMaxWidth(0.82f)
                        .widthIn(max = 360.dp)
                        .navigationBarsPadding()
                        .padding( bottom = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    if (uiState.weatherLoading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Spacer(Modifier.size(12.dp))
                            Text("Loading weather…")
                        }
                    } else {
                        WeatherInfoCard(
                            days = uiState.weatherDays,
                            coords = uiState.selectedMarker,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 180.dp)
                .size(60.dp),
            onClick = {
                viewModel.dismissWeatherCard()
                viewModel.enterDeleteMode()
                Toast.makeText(
                    context,
                    "Delete mode: tap a marker to remove, or tap map to cancel",
                    Toast.LENGTH_SHORT
                ).show()
            },
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Delete Marker",
                modifier = Modifier.size(36.dp)
            )
        }
        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 260.dp)
                .size(60.dp),
            onClick = {
                viewModel.dismissWeatherCard()
                viewModel.enterAddMode()
                Toast.makeText(
                    context,
                    "Tap Anywhere on The Map to Add a Marker",
                    Toast.LENGTH_SHORT).show()
            },
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add Marker",
                modifier = Modifier.size(36.dp)
            )
        }

        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 100.dp)
                .size(60.dp),
            onClick = {
                viewModel.dismissWeatherCard()
                uiState.currentLocation?.let { location ->
                    scope.launch {
                        cameraPositionState.animate(
                            update = CameraUpdateFactory.newLatLngZoom(location, 15f)
                        )
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Your Location",
                modifier = Modifier.size(50.dp)
            )
        }
    }
}

@Composable
private fun LocationPermissionHelper(
    onResult: (granted: Boolean) -> Unit
) {
    val context = LocalContext.current

    // requests Access find location
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onResult(granted)
    }

    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted) {
            onResult(true)
        } else {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
}

