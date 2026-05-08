package com.memorra.ui.screens.capsule

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory
import com.memorra.ui.Teal
import com.memorra.ui.TextSecondary
import com.memorra.util.ImageStorageHelper
import com.memorra.util.PhotoImage
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapsuleScreen(
    vm: CapsuleViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onNavigateToDetail: (Long) -> Unit
) {
    val capsules by vm.capsules.collectAsState()
    val memories by vm.memories.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var openingCapsule by remember { mutableStateOf<Capsule?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memory Capsules", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Default.Add, null, tint = Teal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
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
                                Icons.Default.Inventory2, null,
                                modifier = Modifier.size(64.dp),
                                tint = Teal.copy(alpha = 0.3f)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("No capsules yet", fontWeight = FontWeight.Bold)
                            Text(
                                "Lock a memory to revisit it in the future.",
                                color = TextSecondary,
                                fontSize = 14.sp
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
                                openingCapsule = capsule
                                vm.unlockCapsule(capsule.id)
                            }
                        },
                        onOpen = { onNavigateToDetail(capsule.memoryId) }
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

    // Opening Animation Effect
    openingCapsule?.let { capsule ->
        val memory = memories.find { it.id == capsule.memoryId }
        CapsuleOpeningEffect(
            memoryTitle = memory?.title ?: "Memory",
            onFinished = {
                openingCapsule = null
                onNavigateToDetail(capsule.memoryId)
            }
        )
    }
}

@Composable
fun CapsuleOpeningEffect(memoryTitle: String, onFinished: () -> Unit) {
    var startAnim by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        startAnim = true
        delay(2500) // Duration of effect
        onFinished()
    }

    Dialog(onDismissRequest = {}) {
        val scale by animateFloatAsState(
            targetValue = if (startAnim) 1.2f else 0.5f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "scale"
        )
        val alpha by animateFloatAsState(
            targetValue = if (startAnim) 1f else 0f,
            animationSpec = tween(500),
            label = "alpha"
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.scale(scale)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .background(Teal)
            ) {
                Icon(
                    Icons.Default.LockOpen, 
                    contentDescription = null, 
                    tint = Color.White, 
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Unlocking...", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 24.sp
            )
            Text(
                memoryTitle, 
                color = Color.White.copy(alpha = 0.8f), 
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun CapsuleItemCard(
    capsule: Capsule,
    memory: Memory?,
    onUnlock: () -> Unit,
    onOpen: () -> Unit
) {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    val now = System.currentTimeMillis()
    val isDue = capsule.unlockAt <= now
    
    val remainingDays = if (capsule.isUnlocked) 0 else {
        val diff = capsule.unlockAt - now
        if (diff <= 0) 0 else TimeUnit.MILLISECONDS.toDays(diff) + 1
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = capsule.isUnlocked) { onOpen() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                capsule.isUnlocked -> Color(0xFFE8F5E9)
                isDue -> Color(0xFFFFF3E0)
                else -> Color.White
            }
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (capsule.isUnlocked) Color(0xFF388E3C).copy(alpha = 0.1f) 
                            else Teal.copy(alpha = 0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (capsule.isUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (capsule.isUnlocked) Color(0xFF388E3C) else Teal,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = memory?.title ?: "Locked Memory",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = when {
                            capsule.isUnlocked -> "Ready to view"
                            isDue -> "Click to unlock"
                            remainingDays == 1L -> "Unlocks tomorrow"
                            else -> "$remainingDays days remaining"
                        },
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                if (isDue && !capsule.isUnlocked) {
                    Button(
                        onClick = onUnlock,
                        colors = ButtonDefaults.buttonColors(containerColor = Teal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Open", color = Color.White)
                    }
                } else if (capsule.isUnlocked) {
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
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
    var creationMode by remember { mutableStateOf(CreationMode.EXISTING) }
    var selectedMemoryId by remember {
        mutableStateOf(memories.firstOrNull()?.id ?: 0L)
    }
    
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, 7)
    var unlockDate by remember { mutableStateOf(calendar.timeInMillis) }
    
    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    
    val selectedMemory = memories.find { it.id == selectedMemoryId }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = unlockDate)
    
    val timePickerState = rememberTimePickerState(
        initialHour = calendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(Calendar.MINUTE)
    )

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = creationMode == CreationMode.EXISTING,
                        onClick = { creationMode = CreationMode.EXISTING },
                        label = { Text("Existing") }
                    )
                    FilterChip(
                        selected = creationMode == CreationMode.NEW,
                        onClick = { creationMode = CreationMode.NEW },
                        label = { Text("New Memory") }
                    )
                }

                when (creationMode) {
                    CreationMode.EXISTING -> {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedMemory?.title ?: "Select memory",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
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
                            label = { Text("Title") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = newMemoryNotes,
                            onValueChange = { newMemoryNotes = it },
                            label = { Text("Notes") },
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Text("Unlock When?", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors()
                    ) {
                        Text(SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(unlockDate)))
                    }
                    Button(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors()
                    ) {
                        Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(unlockDate)))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (creationMode == CreationMode.EXISTING && selectedMemoryId != 0L) {
                    onCreateExisting(selectedMemoryId, unlockDate)
                } else if (creationMode == CreationMode.NEW && newMemoryTitle.isNotBlank()) {
                    val photoPathsString = imageStorage.toPhotoPathString(newMemoryPhotoPaths)
                    val memory = Memory(
                        title = newMemoryTitle,
                        notes = newMemoryNotes,
                        audioPath = "",
                        photoPaths = photoPathsString,
                        isProtected = false
                    )
                    onCreateNew(memory, unlockDate)
                }
            }) {
                Text("Lock It!", color = Teal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val selCal = Calendar.getInstance()
                        selCal.timeInMillis = it
                        val currentCal = Calendar.getInstance()
                        currentCal.timeInMillis = unlockDate
                        currentCal.set(Calendar.YEAR, selCal.get(Calendar.YEAR))
                        currentCal.set(Calendar.MONTH, selCal.get(Calendar.MONTH))
                        currentCal.set(Calendar.DAY_OF_MONTH, selCal.get(Calendar.DAY_OF_MONTH))
                        unlockDate = currentCal.timeInMillis
                    }
                    showDatePicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val currentCal = Calendar.getInstance()
                    currentCal.timeInMillis = unlockDate
                    currentCal.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    currentCal.set(Calendar.MINUTE, timePickerState.minute)
                    unlockDate = currentCal.timeInMillis
                    showTimePicker = false
                }) { Text("OK") }
            },
            title = { Text("Select Time") },
            text = { TimePicker(state = timePickerState) }
        )
    }
}

enum class CreationMode {
    EXISTING, NEW
}
