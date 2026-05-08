package com.memorra.ui.screens.map

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.memorra.data.local.entity.Memory
import com.memorra.ui.Teal
import com.memorra.ui.TextSecondary
import com.memorra.util.PhotoImage
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    vm: MapViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onMemoryClick: (Long) -> Unit
) {
    val memories by vm.memories.collectAsState()
    val blindSpots by vm.blindSpots.collectAsState()
    var selectedMemory by remember { mutableStateOf<Memory?>(null) }

    val defaultPosition = LatLng(20.5937, 78.9629)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultPosition, 5f)
    }

    // Effect to center map when memories load
    LaunchedEffect(memories) {
        if (memories.isNotEmpty()) {
            val first = memories.first()
            if (first.latitude != null && first.longitude != null) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(
                    LatLng(first.latitude!!, first.longitude!!), 12f
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memory Map", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = false),
                uiSettings = MapUiSettings(zoomControlsEnabled = false)
            ) {
                memories.forEach { memory ->
                    if (memory.latitude != null && memory.longitude != null) {
                        Marker(
                            state = MarkerState(position = LatLng(memory.latitude!!, memory.longitude!!)),
                            onClick = {
                                selectedMemory = memory
                                true
                            }
                        )
                    }
                }
                blindSpots.forEach { (lat, lng) ->
                    Circle(
                        center = LatLng(lat, lng),
                        radius = 300.0,
                        strokeColor = Color(0xFFFF9800),
                        fillColor = Color(0x33FF9800),
                        strokeWidth = 2f
                    )
                }
            }

            // Custom "You were here before" card
            AnimatedVisibility(
                visible = selectedMemory != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            ) {
                selectedMemory?.let { memory ->
                    MemoryOverlayCard(
                        memory = memory,
                        onClose = { selectedMemory = null },
                        onPlay = { onMemoryClick(memory.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun MemoryOverlayCard(memory: Memory, onClose: () -> Unit, onPlay: () -> Unit) {
    val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
    val photoPath = memory.photoPaths.split(",").firstOrNull { it.isNotBlank() }

    Card(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("You were here before", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF37474F))
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = TextSecondary)
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (photoPath != null) {
                    PhotoImage(
                        filePath = photoPath,
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFF0FAF9)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = Teal)
                    }
                }
                
                Spacer(Modifier.width(16.dp))
                
                Column {
                    Text(memory.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Visited", color = TextSecondary, fontSize = 12.sp)
                    Text(sdf.format(Date(memory.createdAt)), color = TextSecondary, fontSize = 14.sp)
                }
            }
            
            Spacer(Modifier.height(20.dp))
            
            Button(
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Play Memory", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
