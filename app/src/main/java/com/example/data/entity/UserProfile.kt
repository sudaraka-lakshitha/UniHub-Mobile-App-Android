package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val googleId: String,
    val name: String,
    val email: String,
    val imageUrl: String?,
    val lastLoginTime: Long = System.currentTimeMillis()
)
