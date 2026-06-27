package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val text: String,
    val tag: String, // math, sci, eng, gen, or custom tag name
    val isCompleted: Boolean = false,
    val createdTimestamp: Long = System.currentTimeMillis()
)
