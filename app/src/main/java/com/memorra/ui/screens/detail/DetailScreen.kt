package com.memorra.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.memorra.ui.Coral
import com.memorra.ui.Teal
import com.memorra.ui.TextSecondary
import com.memorra.util.PhotoImage
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    vm: DetailViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val memory by vm.memory.collectAsState()
    val isPlaying by vm.isPlaying.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(memory?.title ?: "Memory") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, null, tint = Coral)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        memory?.let { mem ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
            ) {
                val sdf = SimpleDateFormat("MMMM dd, yyyy · HH:mm", Locale.getDefault())

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Teal),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { if (isPlaying) vm.pauseAudio() else vm.playAudio() },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (isPlaying) "Playing..." else "Tap to play",
                            color = Teal,
                            fontSize = 13.sp
                        )
                        Text(
                            formatDuration(mem.duration),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                InfoRow(Icons.Default.CalendarToday, "Recorded", sdf.format(Date(mem.createdAt)))

                if (mem.latitude != null && mem.longitude != null) {
                    Spacer(Modifier.height(8.dp))
                    InfoRow(
                        Icons.Default.LocationOn, "Location",
                        "${String.format("%.5f", mem.latitude)}, ${String.format("%.5f", mem.longitude)}"
                    )
                }

                if (mem.isProtected) {
                    Spacer(Modifier.height(8.dp))
                    InfoRow(Icons.Default.Lock, "Security", "PIN protected")
                }

                // Display photos if available
                val photoList = if (mem.photoPaths.isBlank()) {
                    emptyList()
                } else {
                    mem.photoPaths.split(",").filter { it.isNotBlank() }
                }

                if (photoList.isNotEmpty()) {
                    Spacer(Modifier.height(20.dp))
                    Text("Photos", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(photoList) { photoPath ->
                            PhotoImage(
                                filePath = photoPath.trim(),
                                modifier = Modifier
                                    .height(200.dp)
                                    .width(200.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                if (mem.notes.isNotBlank()) {
                    Spacer(Modifier.height(20.dp))
                    Text("Notes", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(mem.notes, modifier = Modifier.padding(16.dp))
                    }
                }
            }
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Teal)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Memory?") },
            text = { Text("This will permanently delete this memory and its recording.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteMemory { onBack() } }) {
                    Text("Delete", color = Coral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Teal, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, fontSize = 11.sp, color = TextSecondary)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun formatDuration(ms: Long): String {
    val s = ms / 1000
    return "%02d:%02d".format(s / 60, s % 60)
}
