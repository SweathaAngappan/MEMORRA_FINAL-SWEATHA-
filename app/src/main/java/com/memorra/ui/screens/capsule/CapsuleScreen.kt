package com.memorra.ui.screens.capsule

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory
import com.memorra.ui.Teal
import com.memorra.ui.TextSecondary
import com.memorra.util.ImageStorageHelper
import com.memorra.util.PhotoImage
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapsuleScreen(
    vm: CapsuleViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val capsules by vm.capsules.collectAsState()
    val memories by vm.memories.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memory Capsules") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Default.Add, null, tint = Teal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (capsules.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Lock, null,
                                modifier = Modifier.size(48.dp),
                                tint = TextSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("No capsules yet", color = TextSecondary)
                            Text(
                                "Tap + to lock a memory in time",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(
                    items = capsules,
                    key = { capsule -> capsule.id }
                ) { capsule ->
                    val relatedMemory: Memory? = memories.find { it.id == capsule.memoryId }
                    CapsuleItemCard(
                        capsule = capsule,
                        memory = relatedMemory,
                        onUnlock = {
                            if (capsule.unlockAt <= System.currentTimeMillis()) {
                                vm.unlockCapsule(capsule.id)
                            }
                        }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateCapsuleDialog(
            memories = memories,
            onDismiss = { showCreateDialog = false },
            onCreateExisting = { memoryId, unlockAt ->
                vm.createCapsule(memoryId, unlockAt)
                showCreateDialog = false
            },
            onCreateNew = { memory, unlockAt ->
                vm.createCapsuleWithMemory(memory, unlockAt)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun CapsuleItemCard(
    capsule: Capsule,
    memory: Memory?,
    onUnlock: () -> Unit
) {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    val isDue = capsule.unlockAt <= System.currentTimeMillis()
    val photoList = if (memory?.photoPaths.isNullOrBlank()) {
        emptyList()
    } else {
        memory!!.photoPaths.split(",").filter { it.isNotBlank() }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                capsule.isUnlocked -> Color(0xFFE8F5E9)
                isDue -> Color(0xFFFFF3E0)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when {
                        capsule.isUnlocked -> Icons.Default.LockOpen
                        isDue -> Icons.Default.Notifications
                        else -> Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = when {
                        capsule.isUnlocked -> Color(0xFF388E3C)
                        isDue -> Color(0xFFE65100)
                        else -> Teal
                    },
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = memory?.title ?: "Memory #${capsule.memoryId}",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = when {
                            capsule.isUnlocked -> "Unlocked!"
                            isDue -> "Ready to unlock"
                            else -> "Unlocks ${sdf.format(Date(capsule.unlockAt))}"
                        },
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                if (isDue && !capsule.isUnlocked) {
                    TextButton(onClick = onUnlock) {
                        Text("Open", color = Teal, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Display photo previews if available
            if (photoList.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(photoList.take(3)) { photoPath ->
                        PhotoImage(
                            filePath = photoPath.trim(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    if (photoList.size > 3) {
                        item {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Gray.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "+${photoList.size - 3}",
                                    fontSize = 12.sp,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCapsuleDialog(
    memories: List<Memory>,
    onDismiss: () -> Unit,
    onCreateExisting: (Long, Long) -> Unit,
    onCreateNew: (Memory, Long) -> Unit
) {
    var creationMode by remember { mutableStateOf(CreationMode.EXISTING) } // EXISTING or NEW
    var selectedMemoryId by remember {
        mutableStateOf(memories.firstOrNull()?.id ?: 0L)
    }
    var unlockDate by remember { mutableStateOf(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000) }
    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val selectedMemory = memories.find { it.id == selectedMemoryId }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = unlockDate)

    // For new memory creation
    var newMemoryTitle by remember { mutableStateOf("") }
    var newMemoryNotes by remember { mutableStateOf("") }
    var newMemoryPhotoPaths by remember { mutableStateOf<List<String>>(emptyList()) }

    val context = LocalContext.current
    val imageStorage = ImageStorageHelper(context)
    val scope = rememberCoroutineScope()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        scope.launch {
            uris.forEach { uri ->
                val filePath = imageStorage.saveImageFromUri(uri)
                if (filePath != null && newMemoryPhotoPaths.size < 5) {
                    newMemoryPhotoPaths = newMemoryPhotoPaths + filePath
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Memory Capsule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Mode selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = creationMode == CreationMode.EXISTING,
                        onClick = { creationMode = CreationMode.EXISTING },
                        label = { Text("Existing", fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = creationMode == CreationMode.NEW,
                        onClick = { creationMode = CreationMode.NEW },
                        label = { Text("New Memory", fontSize = 12.sp) }
                    )
                }

                when (creationMode) {
                    CreationMode.EXISTING -> {
                        Text("Select a memory to lock:", fontSize = 13.sp, color = TextSecondary)
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedMemory?.title ?: "Select memory",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                memories.forEach { memory ->
                                    DropdownMenuItem(
                                        text = { Text(memory.title) },
                                        onClick = {
                                            selectedMemoryId = memory.id
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    CreationMode.NEW -> {
                        OutlinedTextField(
                            value = newMemoryTitle,
                            onValueChange = { newMemoryTitle = it },
                            label = { Text("Memory Title") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newMemoryNotes,
                            onValueChange = { newMemoryNotes = it },
                            label = { Text("Notes (optional)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                        //Photo selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Photos (${newMemoryPhotoPaths.size}/5)",
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { photoPickerLauncher.launch("image/*") },
                                enabled = newMemoryPhotoPaths.size < 5,
                                modifier = Modifier.height(28.dp),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, null, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Add", fontSize = 10.sp)
                            }
                        }
                        if (newMemoryPhotoPaths.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(newMemoryPhotoPaths) { photoPath ->
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                    ) {
                                        PhotoImage(
                                            filePath = photoPath,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Unlock date picker
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Unlock Date", fontSize = 13.sp, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors()
                    ) {
                        Icon(Icons.Default.DateRange, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(unlockDate)))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val unlockAt = unlockDate

                when (creationMode) {
                    CreationMode.EXISTING -> {
                        if (selectedMemoryId != 0L) onCreateExisting(selectedMemoryId, unlockAt)
                    }
                    CreationMode.NEW -> {
                        if (newMemoryTitle.isNotBlank()) {
                            // Create memory with photos and capsule together
                            val photoPathsString = imageStorage.toPhotoPathString(newMemoryPhotoPaths)
                            val memory = Memory(
                                title = newMemoryTitle,
                                notes = newMemoryNotes,
                                audioPath = "", // New memories created this way don't have audio
                                photoPaths = photoPathsString,
                                isProtected = false
                            )
                            onCreateNew(memory, unlockAt)
                        }
                    }
                }
            }) {
                Text("Lock It!", color = Teal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    // Date picker dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        // Set to end of day (23:59:59)
                        val calendar = Calendar.getInstance()
                        calendar.timeInMillis = it
                        calendar.set(Calendar.HOUR_OF_DAY, 23)
                        calendar.set(Calendar.MINUTE, 59)
                        calendar.set(Calendar.SECOND, 59)
                        unlockDate = calendar.timeInMillis
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

enum class CreationMode {
    EXISTING, NEW
}
