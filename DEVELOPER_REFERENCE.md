# Photo Gallery Feature - Developer Reference

## Quick Start Guide for Developers

### 1. **Using PhotoImage Composable**

Display a photo from a file path:

```kotlin
import com.memorra.util.PhotoImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

// Simple display
PhotoImage(
    filePath = "/path/to/photo.jpg",
    contentDescription = "my photo"
)

// With custom styling
PhotoImage(
    filePath = "/path/to/photo.jpg",
    modifier = Modifier
        .size(200.dp)
        .clip(RoundedCornerShape(12.dp)),
    contentScale = ContentScale.Crop,
    contentDescription = "memory photo"
)
```

### 2. **Storing Photos (RecordViewModel example)**

```kotlin
// Get ImageStorageHelper
val imageStorage = ImageStorageHelper(context)

// Save image from URI
val savedPath = imageStorage.saveImageFromUri(selectedUri)
if (savedPath != null) {
    vm.addPhoto(savedPath) // Add to selected photos
}

// Convert list to storable format
val photoPathString = imageStorage.toPhotoPathString(photoList)

// Retrieve photo list from stored string
val photos = imageStorage.getPhotoList(memory.photoPaths)
```

### 3. **Cleaning Up Photos**

```kotlin
// Delete single photo
imageStorage.deletePhoto(filePath)

// Delete all photos from a memory
imageStorage.deletePhotos(memory.photoPaths)

// Cleanup orphaned photos (call on app startup)
imageStorage.cleanupOrphanedPhotos()
```

### 4. **Working with Photo Paths**

```kotlin
// Parse photo paths from Memory entity
val photoList: List<String> = if (memory.photoPaths.isBlank()) {
    emptyList()
} else {
    memory.photoPaths.split(",").filter { it.isNotBlank() }
}

// Display in LazyRow
LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    items(photoList) { photoPath ->
        PhotoImage(
            filePath = photoPath.trim(),
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(8.dp))
        )
    }
}

// Check if photo exists
val hasPhotos = memory.photoPaths.isNotBlank()
val photoCount = photoList.size
```

### 5. **Photo Picker Integration**

```kotlin
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun MyScreen() {
    val imageStorage = ImageStorageHelper(LocalContext.current)
    val scope = rememberCoroutineScope()
    
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        scope.launch {
            uris.forEach { uri ->
                val filePath = imageStorage.saveImageFromUri(uri)
                if (filePath != null) {
                    // Use the path (add to list, save to DB, etc)
                }
            }
        }
    }
    
    Button(onClick = { 
        photoPickerLauncher.launch("image/*") 
    }) {
        Text("Pick Photos")
    }
}
```

### 6. **Limiting Photo Selection**

```kotlin
// Enable button only if less than 5 photos
Button(
    onClick = { photoPickerLauncher.launch("image/*") },
    enabled = selectedPhotoPaths.size < 5
) {
    Text("Add Photos (${selectedPhotoPaths.size}/5)")
}

// When adding photos, check limit
if (selectedPhotoPaths.size < 5) {
    vm.addPhoto(filePath)
}
```

### 7. **Displaying Photo Count**

```kotlin
// Show count where memory has photos
if (memory.photoPaths.isNotBlank()) {
    val count = memory.photoPaths.split(",").size
    Text("$count photo${if (count > 1) "s" else ""}")
}

// More than 3 photos? Show abbreviated view
val photos = photoList.take(3)
if (photoList.size > 3) {
    // Show +X indicator
    Text("+${photoList.size - 3}")
}
```

### 8. **ViewModel Integration**

```kotlin
// In your ViewModel
class MyVM @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: MemoryRepository
) : ViewModel() {
    
    private val imageStorage = ImageStorageHelper(context)
    
    private val _selectedPhotoPaths = MutableStateFlow<List<String>>(emptyList())
    val selectedPhotoPaths: StateFlow<List<String>> = _selectedPhotoPaths
    
    fun addPhoto(filePath: String) {
        if (_selectedPhotoPaths.value.size < 5) {
            _selectedPhotoPaths.value = _selectedPhotoPaths.value + filePath
        }
    }
    
    fun removePhoto(filePath: String) {
        _selectedPhotoPaths.value = _selectedPhotoPaths.value - filePath
        imageStorage.deletePhoto(filePath)
    }
    
    fun saveWithPhotos(title: String) {
        val photoString = imageStorage.toPhotoPathString(_selectedPhotoPaths.value)
        val memory = Memory(
            title = title,
            photoPaths = photoString,
            // ... other fields
        )
        viewModelScope.launch {
            repo.insertMemory(memory)
        }
    }
}
```

### 9. **Error Handling**

```kotlin
// Graceful fallback if photo can't be saved
val filePath = imageStorage.saveImageFromUri(uri)
if (filePath != null) {
    // Use the path
} else {
    // Show error message
    showError("Failed to save photo")
}

// Check for corrupted photos before displaying
try {
    PhotoImage(filePath = photoPath)
} catch (e: Exception) {
    // Fallback placeholder
    PhotoPlaceholder()
}
```

### 10. **Database Migrations (If Needed)**

If updating existing database with photo support:

```kotlin
// Room Migration
val MIGRATION_X_Y = object : Migration(X, Y) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            ALTER TABLE memories 
            ADD COLUMN photoPaths TEXT NOT NULL DEFAULT ''
        """.trimIndent())
    }
}

// In Database.kt
@Database(
    entities = [Memory::class, Capsule::class],
    version = Y
)
abstract class AppDatabase {
    companion object {
        val MIGRATION = listOf(MIGRATION_X_Y)
    }
}
```

---

## Common Patterns

### Pattern 1: Thumbnail Grid with Delete
```kotlin
LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    items(photoList) { path ->
        Box {
            PhotoImage(filePath = path, modifier = Modifier.size(80.dp))
            IconButton(
                onClick = { vm.removePhoto(path) },
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(Icons.Default.Close, null)
            }
        }
    }
}
```

### Pattern 2: Photo Preview Strip
```kotlin
if (photoList.isNotEmpty()) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        photoList.take(3).forEach { path ->
            PhotoImage(
                filePath = path,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
        if (photoList.size > 3) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("+${photoList.size - 3}")
            }
        }
    }
}
```

### Pattern 3: Full Photo Carousel
```kotlin
LazyRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp)
) {
    items(photoList) { path ->
        PhotoImage(
            filePath = path,
            modifier = Modifier
                .height(300.dp)
                .width(300.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
    }
}
```

### Pattern 4: Conditional Photo Display
```kotlin
memory?.let { mem ->
    if (mem.photoPaths.isNotBlank()) {
        Text("Photos")
        // Display photos
    } else {
        Text("No photos attached")
    }
}
```

---

## Storage Information

- **Cache Directory**: `context.cacheDir/photos/`
- **Filename Pattern**: `photo_<timestamp>.jpg`
- **Max Size**: 1200px longest dimension
- **Quality**: 85% JPEG
- **Cleanup**: Automatic on memory deletion
- **Orphaned**: Auto-cleanup at app startup (24h+)

---

## API Reference

### ImageStorageHelper

```kotlin
// Save from URI and compress
suspend fun saveImageFromUri(uri: Uri): String?

// Delete single file
fun deletePhoto(filePath: String): Boolean

// Delete all photos from list
fun deletePhotos(photoPaths: String)

// Parse comma-separated paths
fun getPhotoList(photoPaths: String): List<String>

// Convert list to storable format
fun toPhotoPathString(photos: List<String>): String

// Cleanup old orphaned files
fun cleanupOrphanedPhotos()

// Get URI for file
fun getFileUri(filePath: String): Uri?
```

### PhotoImage Composable

```kotlin
@Composable
fun PhotoImage(
    filePath: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String = "Photo"
)
```

---

## Best Practices

✅ **DO:**
- Limit to 5 photos per memory
- Compress images before storage
- Clean up photos when deleting memory
- Use FileProvider for file access
- Check photo existence before display
- Handle null/empty photo paths

❌ **DON'T:**
- Store full-resolution images
- Keep photos indefinitely
- Use file:// URIs directly
- Display photos without error handling
- Forget image cleanup on deletion
- Store paths without validation

---

## Troubleshooting

**Problem: Photos not displaying**
- Check file paths are valid
- Verify files exist in cache
- Ensure permissions granted
- Check Coil caching

**Problem: Low memory**
- Reduce image dimensions
- Lower JPEG quality
- Limit photo count
- Clear orphaned files

**Problem: Photos lost on deletion**
- Verify cleanup method called
- Check cache directory
- Trace file deletion
- Check database transaction

---

For more details, see:
- `PHOTO_FEATURE_IMPLEMENTATION.md` - Full implementation details
- `IMPLEMENTATION_COMPLETE.md` - Completion status & testing
- Source files in `/util/` directory

