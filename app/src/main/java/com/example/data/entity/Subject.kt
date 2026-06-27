package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val semesterId: Long,
    val name: String,
    val credits: Double,
    val grade: String, // e.g. "A", "A-", "B+", "B", "Non-GPA Pass", "Ongoing"
    val isGpa: Boolean, // True if the subject contributes to GPA, False for NON GPA subjects
    val gradePoints: Double // Numeric points for grade e.g., 4.0, 3.7, etc., -1.0 if not completed / pass
)
