package com.memorra.ui.screens.map

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.memorra.data.local.entity.Memory
import com.memorra.ui.Teal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    vm: MapViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onMemoryClick: (Long) -> Unit
) {
    val memories by vm.memories.collectAsState()
    val blindSpots by vm.blindSpots.collectAsState()

    val defaultPosition = LatLng(20.5937, 78.9629) // India center
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            memories.firstOrNull()?.let {
                if (it.latitude != null && it.longitude != null) LatLng(it.latitude, it.longitude)
                else defaultPosition
            } ?: defaultPosition,
            if (memories.isNotEmpty()) 12f else 5f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memory Map") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        GoogleMap(
            modifier = Modifier.fillMaxSize().padding(padding),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = false),
            uiSettings = MapUiSettings(zoomControlsEnabled = true)
        ) {
            memories.forEach { memory ->
                if (memory.latitude != null && memory.longitude != null) {
                    Marker(
                        state = MarkerState(position = LatLng(memory.latitude, memory.longitude)),
                        title = memory.title,
                        snippet = memory.notes.take(50),
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN),
                        onClick = {
                            onMemoryClick(memory.id)
                            false
                        }
                    )
                }
            }
            blindSpots.forEach { (lat, lng) ->
                Circle(
                    center = LatLng(lat, lng),
                    radius = 200.0,
                    strokeColor = Color(0xFFFF9800),
                    fillColor = Color(0x33FF9800),
                    strokeWidth = 2f
                )
            }
        }
    }
}
