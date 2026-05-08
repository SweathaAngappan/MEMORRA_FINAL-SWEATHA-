package com.memorra.ui.screens.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.memorra.data.local.entity.Memory
import com.memorra.ui.Teal
import com.memorra.ui.TextSecondary
import com.memorra.ui.screens.map.MapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    vm: MapViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onNavigateToRecord: () -> Unit,
    onMemoryClick: (Long) -> Unit
) {
    val blindSpots by vm.blindSpots.collectAsState()
    val memories by vm.memories.collectAsState()
    
    val memoriesWithInsights = memories.filter { it.insights.isNotBlank() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF37474F)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFFE1F5FE), Color.White)))
                .padding(padding)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Your Memory Insights",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF37474F)
                    )
                    
                    Spacer(Modifier.height(32.dp))
                    
                    // Illustration Card
                    Card(
                        modifier = Modifier.size(120.dp),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.AutoAwesome, 
                                    contentDescription = null, 
                                    tint = Teal, 
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Teal, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(40.dp))
                }
            }

            if (memoriesWithInsights.isNotEmpty()) {
                item {
                    Text(
                        "Latest AI Insights",
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 0.dp, bottom = 16.dp),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF37474F)
                    )
                }
                items(memoriesWithInsights.take(3)) { memory ->
                    InsightCard(memory, onMemoryClick)
                }
            }

            item {
                Text(
                    "Your Memory Blind Spots",
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF37474F)
                )
            }

            if (blindSpots.isEmpty()) {
                item { BlindSpotItem("College", "No memories recorded here recently.", onNavigateToRecord) }
                item { BlindSpotItem("City Center", "A high-activity area with zero captures.", onNavigateToRecord) }
            } else {
                items(blindSpots) { (lat, lng) ->
                    BlindSpotItem(
                        name = "Quiet Location",
                        subText = "Last recorded near ${String.format("%.2f", lat)}, ${String.format("%.2f", lng)}",
                        onClick = onNavigateToRecord
                    )
                }
            }

            item {
                // Bottom CTA Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Next time you visit these places, don't forget to record a new memory.",
                            color = Color(0xFF455A64),
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Tap to create one now!",
                            color = Teal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.clickable { onNavigateToRecord() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InsightCard(memory: Memory, onClick: (Long) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .clickable { onClick(memory.id) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Teal.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.TipsAndUpdates, contentDescription = null, tint = Teal, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(memory.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF37474F))
                Text(
                    memory.insights,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun BlindSpotItem(name: String, subText: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Teal, CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF37474F))
                    Text(subText, color = TextSecondary, fontSize = 14.sp)
                }
            }
            Icon(
                Icons.Default.AddCircleOutline, 
                contentDescription = null, 
                tint = Teal,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
