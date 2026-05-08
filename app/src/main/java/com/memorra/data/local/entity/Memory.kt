package com.memorra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class Memory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val audioPath: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val duration: Long = 0L,
    val isProtected: Boolean = false,
    val photoPaths: String = "", // Comma-separated list of photo file paths
    val mood: String = "Neutral",
    val insights: String = "" // AI-generated or simulated insights/blindspots
)
