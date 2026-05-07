package com.memorra.ui.screens.record

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.memorra.ui.Coral
import com.memorra.ui.Teal
import com.memorra.ui.TextSecondary
import com.memorra.util.ImageStorageHelper
import com.memorra.util.PhotoImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordScreen(
    vm: RecordViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val isRecording by vm.isRecording.collectAsState()
    val duration by vm.recordingDuration.collectAsState()
    val location by vm.location.collectAsState()
    val saved by vm.saved.collectAsState()
    val selectedPhotoPaths by vm.selectedPhotoPaths.collectAsState()

    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isProtected by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val imageStorage = ImageStorageHelper(androidx.compose.ui.platform.LocalContext.current)

    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        scope.launch {
            uris.forEach { uri ->
                val filePath = imageStorage.saveImageFromUri(uri)
                if (filePath != null) {
                    vm.addPhoto(filePath)
                }
            }
        }
    }

    LaunchedEffect(saved) { if (saved) onBack() }

    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 1f, targetValue = if (isRecording) 1.15f else 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "scale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Memory") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                formatDuration(duration),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = if (isRecording) Teal else MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(if (isRecording) Coral else Teal),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { if (isRecording) vm.stopRecording() else vm.startRecording() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isRecording) "Stop" else "Record",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Text(
                if (isRecording) "Tap to stop" else "Tap to record",
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (location != null) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, null, tint = Teal, modifier = Modifier.size(16.dp))
                    Text("Location captured", color = Teal, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(24.dp))

            // Photo selector
            PhotoSelector(
                selectedPhotoPaths = selectedPhotoPaths,
                onAddPhotos = { photoPickerLauncher.launch("image/*") },
                onRemovePhoto = { vm.removePhoto(it) }
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Lock, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("PIN protect this memory", modifier = Modifier.weight(1f))
                Switch(checked = isProtected, onCheckedChange = { isProtected = it })
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { vm.saveMemory(title, notes, isProtected) },
                enabled = !isRecording && vm.recordingDuration.collectAsState().value > 0,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal)
            ) {
                Icon(Icons.Default.Save, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Save Memory", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun PhotoSelector(
    selectedPhotoPaths: List<String>,
    onAddPhotos: () -> Unit,
    onRemovePhoto: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Photos (${selectedPhotoPaths.size}/5)",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Button(
                onClick = onAddPhotos,
                enabled = selectedPhotoPaths.size < 5,
                modifier = Modifier.height(32.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedPhotoPaths.size < 5) Teal else TextSecondary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.AddPhotoAlternate, null, modifier = Modifier.size(16.dp), tint = Color.White)
                Spacer(Modifier.width(4.dp))
                Text("Add", fontSize = 12.sp, color = Color.White)
            }
        }

        if (selectedPhotoPaths.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(selectedPhotoPaths) { photoPath ->
                    PhotoThumbnailWithDelete(
                        photoPath = photoPath,
                        onDelete = { onRemovePhoto(photoPath) }
                    )
                }
            }
        }
    }
}

@Composable
fun PhotoThumbnailWithDelete(
    photoPath: String,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        PhotoImage(
            filePath = photoPath,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .size(20.dp)
                .align(Alignment.TopEnd)
                .offset(x = 2.dp, y = 2.dp)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Remove photo",
                modifier = Modifier.size(16.dp),
                tint = Color.White
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val s = ms / 1000
    return "%02d:%02d".format(s / 60, s % 60)
}
