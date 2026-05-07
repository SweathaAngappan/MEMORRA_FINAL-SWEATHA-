package com.memorra.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "capsules",
    foreignKeys = [ForeignKey(
        entity = Memory::class,
        parentColumns = ["id"],
        childColumns = ["memoryId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Capsule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memoryId: Long,
    val unlockAt: Long,
    val isUnlocked: Boolean = false
)
