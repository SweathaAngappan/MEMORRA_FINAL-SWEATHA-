package com.memorra.ui.screens.record

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.memorra.ui.Coral
import com.memorra.ui.Teal
import com.memorra.ui.TextSecondary
import com.memorra.util.ImageStorageHelper
import com.memorra.util.PhotoImage
import com.memorra.util.PinHelper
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
    var showPinDialog by remember { mutableStateOf(false) }
    var selectedMood by remember { mutableStateOf("Neutral") }

    val moods = listOf("Neutral", "Happy", "Sad", "Excited", "Peaceful")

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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item { Spacer(Modifier.height(24.dp)) }

            item {
                Text(
                    formatDuration(duration),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isRecording) Teal else MaterialTheme.colorScheme.onBackground
                )
            }

            item { Spacer(Modifier.height(32.dp)) }

            item {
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
            }

            item {
                Text(
                    if (isRecording) "Tap to stop" else "Tap to record",
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (location != null) {
                item {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, null, tint = Teal, modifier = Modifier.size(16.dp))
                        Text("Location captured", color = Teal, fontSize = 12.sp)
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }

            item {
                // Mood selector
                Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
                    Text("How are you feeling?", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(moods) { mood ->
                            FilterChip(
                                selected = selectedMood == mood,
                                onClick = { selectedMood = mood },
                                label = { Text(mood) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Teal,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }

            item {
                // Photo selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    PhotoSelector(
                        selectedPhotoPaths = selectedPhotoPaths,
                        onAddPhotos = { photoPickerLauncher.launch("image/*") },
                        onRemovePhoto = { vm.removePhoto(it) }
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }

            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            item { Spacer(Modifier.height(12.dp)) }

            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            item { Spacer(Modifier.height(12.dp)) }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("PIN protect this memory", modifier = Modifier.weight(1f))
                    Switch(
                        checked = isProtected, 
                        onCheckedChange = { 
                            if (it) {
                                // Show PIN dialog when enabling protection
                                showPinDialog = true
                            } else {
                                // Clear PIN when disabling protection
                                // Note: In a real app, you might want to ask for the current PIN before disabling
                                isProtected = false
                            }
                        }
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }

            item {
                Button(
                    onClick = { vm.saveMemory(title, notes, isProtected, selectedMood) },
                    enabled = !isRecording && vm.recordingDuration.collectAsState().value > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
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

    if (showPinDialog) {
        PinInputDialog(
            onDismiss = { 
                showPinDialog = false
                isProtected = false
            },
            onPinSet = { pin ->
                vm.setPin(pin)
                isProtected = true
                showPinDialog = false
            }
        )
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

@Composable
fun PinInputDialog(
    onDismiss: () -> Unit,
    onPinSet: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (showConfirm) "Confirm PIN" else "Set Memory PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (showConfirm) "Re-enter your PIN to confirm" else "Enter a PIN to protect this memory",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = if (showConfirm) confirmPin else pin,
                    onValueChange = { 
                        if (showConfirm) {
                            confirmPin = it
                            errorMessage = ""
                        } else {
                            pin = it
                            errorMessage = ""
                        }
                    },
                    label = { Text("PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (showConfirm) {
                    if (confirmPin == pin) {
                        onPinSet(pin)
                    } else {
                        errorMessage = "PINs do not match"
                    }
                } else {
                    if (pin.length < 4) {
                        errorMessage = "PIN must be at least 4 digits"
                    } else {
                        showConfirm = true
                    }
                }
            }) {
                Text(if (showConfirm) "Confirm" else "Next", color = Teal)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
