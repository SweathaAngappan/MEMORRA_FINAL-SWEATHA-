package com.memorra.ui.screens.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.memorra.data.local.entity.Memory
import com.memorra.ui.Teal
import com.memorra.ui.TextSecondary
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    vm: TimelineViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onMemoryClick: (Long) -> Unit
) {
    val memories by vm.memories.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Timeline") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (memories.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No memories yet", color = TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp)
            ) {
                itemsIndexed(memories) { index, memory ->
                    TimelineItem(
                        memory = memory,
                        isLast = index == memories.lastIndex,
                        onClick = { onMemoryClick(memory.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun TimelineItem(memory: Memory, isLast: Boolean, onClick: () -> Unit) {
    val sdf = SimpleDateFormat("MMM dd, yyyy\nHH:mm", Locale.getDefault())
    val photoCount = if (memory.photoPaths.isBlank()) 0 else memory.photoPaths.split(",").filter { it.isNotBlank() }.size

    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(40.dp)) {
            Box(
                modifier = Modifier.size(16.dp).clip(CircleShape).background(Teal)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier.width(2.dp).height(80.dp).background(Color(0xFFB2DFDC))
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(memory.title, fontWeight = FontWeight.SemiBold)
                    Text(sdf.format(Date(memory.createdAt)), fontSize = 11.sp, color = TextSecondary)
                    if (memory.notes.isNotBlank()) {
                        Text(memory.notes, fontSize = 12.sp, color = TextSecondary, maxLines = 2)
                    }
                    if (photoCount > 0) {
                        Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Image, null, tint = Teal, modifier = Modifier.size(12.dp))
                            Text("$photoCount photo${if (photoCount > 1) "s" else ""}", fontSize = 10.sp, color = Teal, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (memory.latitude != null) {
                        Icon(Icons.Default.LocationOn, null, tint = Teal, modifier = Modifier.size(16.dp))
                    }
                    if (memory.isProtected) {
                        Icon(Icons.Default.Lock, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}
