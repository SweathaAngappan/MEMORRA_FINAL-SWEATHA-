package com.memorra.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.memorra.data.local.entity.Memory
import com.memorra.ui.Teal
import com.memorra.ui.TealLight
import com.memorra.ui.TextSecondary
import com.memorra.ui.screens.record.PinInputDialog
import com.memorra.util.PhotoImage
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: HomeViewModel = hiltViewModel(),
    onNavigateToRecord: () -> Unit,
    onNavigateToTimeline: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToCapsule: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToInsights: () -> Unit,
    onMemoryClick: (Long) -> Unit
) {
    val recentMemories by vm.recentMemories.collectAsState()
    val capsules by vm.capsules.collectAsState()
    val memories by vm.memories.collectAsState()
    val isAppLockEnabled by vm.isAppLockEnabled.collectAsState()
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showPinSetupDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memorra", color = Color.White, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = Color.White)
                    }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Teal)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToRecord,
                containerColor = Teal,
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Record", tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Teal, TealLight)))
                        .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                ) {
                    Column {
                        Text("Your memory journal", color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard("Timeline", Icons.Default.Timeline, Modifier.weight(1f), onNavigateToTimeline)
                    QuickActionCard("Map", Icons.Default.Map, Modifier.weight(1f), onNavigateToMap)
                    QuickActionCard("Capsules", Icons.Default.Lock, Modifier.weight(1f), onNavigateToCapsule)
                    QuickActionCard("Insights", Icons.Default.AutoAwesome, Modifier.weight(1f), onNavigateToInsights)
                }
            }

            if (capsules.isNotEmpty()) {
                item {
                    Text(
                        "📦 Memory Capsules",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(capsules.take(5)) { capsule ->
                            val memory = memories.find { it.id == capsule.memoryId }
                            CapsuleCard(
                                title = memory?.title ?: "Locked Memory",
                                unlockAt = capsule.unlockAt, 
                                isUnlocked = capsule.isUnlocked,
                                onClick = onNavigateToCapsule
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Recent Memories",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (recentMemories.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.MicNone, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextSecondary)
                            Spacer(Modifier.height(8.dp))
                            Text("No memories yet", color = TextSecondary)
                            Text("Tap the mic button to start", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                items(recentMemories) { memory ->
                    MemoryListItem(memory = memory, onClick = { onMemoryClick(memory.id) })
                }
            }
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Settings") },
            text = {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Teal)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("App Lock")
                            Text("Require PIN to open app", fontSize = 12.sp, color = TextSecondary)
                        }
                        Switch(
                            checked = isAppLockEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !vm.hasPin()) {
                                    showPinSetupDialog = true
                                } else {
                                    vm.setAppLockEnabled(enabled)
                                }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Close", color = Teal)
                }
            }
        )
    }

    if (showPinSetupDialog) {
        PinInputDialog(
            onDismiss = { showPinSetupDialog = false },
            onPinSet = { pin ->
                vm.setPin(pin)
                showPinSetupDialog = false
            }
        )
    }
}

@Composable
fun QuickActionCard(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = Teal, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, fontSize = 10.sp, color = TextSecondary)
        }
    }
}

@Composable
fun CapsuleCard(title: String, unlockAt: Long, isUnlocked: Boolean, onClick: () -> Unit) {
    val remainingDays = if (isUnlocked) 0 else {
        val diff = unlockAt - System.currentTimeMillis()
        if (diff <= 0) 0 else TimeUnit.MILLISECONDS.toDays(diff) + 1
    }
    
    val displayText = when {
        isUnlocked -> "Unlocked"
        remainingDays <= 0L -> "Ready"
        remainingDays == 1L -> "1 day left"
        else -> "$remainingDays days left"
    }

    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) Color(0xFFE8F5E9) else Color(0xFFE0F2F1)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    if (isUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (isUnlocked) Color(0xFF388E3C) else Teal
                )
                Text(
                    displayText,
                    fontSize = 10.sp,
                    color = if (isUnlocked) Color(0xFF388E3C) else Teal,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun MemoryListItem(memory: Memory, onClick: () -> Unit) {
    val sdf = SimpleDateFormat("MMM dd, yyyy · HH:mm", Locale.getDefault())
    val photoList = if (memory.photoPaths.isBlank()) {
        emptyList()
    } else {
        memory.photoPaths.split(",").filter { it.isNotBlank() }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE0F2F1)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = Teal, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(memory.title, fontWeight = FontWeight.Medium, maxLines = 1)
                    Text(sdf.format(Date(memory.createdAt)), fontSize = 12.sp, color = TextSecondary)
                    if (memory.latitude != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = TextSecondary)
                            Text("${String.format("%.4f", memory.latitude)}, ${String.format("%.4f", memory.longitude)}", fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                }
                if (memory.isProtected) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                }
            }

            // Display photo previews if available
            if (photoList.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                ) {
                    items(photoList.take(3)) { photoPath ->
                        PhotoImage(
                            filePath = photoPath.trim(),
                            modifier = Modifier
                                .height(120.dp)
                                .width(120.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    if (photoList.size > 3) {
                        item {
                            Box(
                                modifier = Modifier
                                    .height(120.dp)
                                    .width(120.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Gray.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "+${photoList.size - 3}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
