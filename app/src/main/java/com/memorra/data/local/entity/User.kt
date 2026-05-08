package com.memorra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int = 0, // Single user app, so ID 0
    val name: String = "User",
    val bio: String = "",
    val profilePicturePath: String? = null,
    val totalMemories: Int = 0
)
