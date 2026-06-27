package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class AcademicReminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val date: String, // "YYYY-MM-DD" style
    val time: String, // "HH:MM" style
    val description: String,
    val type: String, // "Exam" or "Deadline" or "Other"
    val isCompleted: Boolean = false,
    val subjectName: String? = null
)
