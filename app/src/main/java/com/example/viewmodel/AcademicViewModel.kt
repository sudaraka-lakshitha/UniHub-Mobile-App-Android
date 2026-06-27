package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entity.AcademicReminder
import com.example.data.entity.Semester
import com.example.data.entity.Subject
import com.example.data.entity.UserProfile
import com.example.data.entity.StudyTask
import com.example.data.repository.AcademicRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AcademicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AcademicRepository

    init {
        val database = AppDatabase.getInstance(application)
        repository = AcademicRepository(database.academicDao)
    }

    // Expose flows from Repository
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val semesters: StateFlow<List<Semester>> = repository.semesters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<AcademicReminder>> = repository.reminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<StudyTask>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Profile actions ---
    fun saveProfile(name: String) {
        viewModelScope.launch {
            val profile = UserProfile(
                googleId = "local_user",
                name = name,
                email = "user@unihub.local",
                imageUrl = "https://api.dicebear.com/7.x/bottts/svg?seed=$name",
                lastLoginTime = System.currentTimeMillis()
            )
            repository.insertProfile(profile)
        }
    }

    fun updateProfile(name: String, imageUrl: String?) {
        viewModelScope.launch {
            val profile = UserProfile(
                googleId = "local_user",
                name = name,
                email = "user@unihub.local",
                imageUrl = imageUrl ?: "https://api.dicebear.com/7.x/bottts/svg?seed=$name",
                lastLoginTime = System.currentTimeMillis()
            )
            repository.insertProfile(profile)
        }
    }

    // Keep this for compatibility if needed, but we'll use saveProfile mostly
    fun loginWithGoogle(name: String, email: String, googleId: String, imageUrl: String?) {
        viewModelScope.launch {
            val profile = UserProfile(
                googleId = googleId,
                name = name,
                email = email,
                imageUrl = imageUrl,
                lastLoginTime = System.currentTimeMillis()
            )
            repository.insertProfile(profile)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    // --- Semesters ---
    fun addSemester(name: String) {
        viewModelScope.launch {
            repository.addSemester(name)
        }
    }

    fun deleteSemester(semester: Semester) {
        viewModelScope.launch {
            repository.deleteSemester(semester)
        }
    }

    // --- Subjects ---
    fun addSubject(
        semesterId: Long,
        name: String,
        credits: Double,
        grade: String,
        isGpa: Boolean
    ) {
        viewModelScope.launch {
            val points = getGradePoints(grade)
            val subject = Subject(
                semesterId = semesterId,
                name = name,
                credits = credits,
                grade = grade,
                isGpa = isGpa,
                gradePoints = points
            )
            repository.addSubject(subject)
        }
    }

    fun updateSubject(
        id: Long,
        semesterId: Long,
        name: String,
        credits: Double,
        grade: String,
        isGpa: Boolean
    ) {
        viewModelScope.launch {
            val points = getGradePoints(grade)
            val subject = Subject(
                id = id,
                semesterId = semesterId,
                name = name,
                credits = credits,
                grade = grade,
                isGpa = isGpa,
                gradePoints = points
            )
            repository.addSubject(subject)
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }

    // --- Reminders ---
    fun addReminder(
        title: String,
        date: String,
        time: String,
        description: String,
        type: String,
        subjectName: String?
    ) {
        viewModelScope.launch {
            val reminder = AcademicReminder(
                title = title,
                date = date,
                time = time,
                description = description,
                type = type,
                subjectName = subjectName
            )
            repository.addReminder(reminder)
        }
    }

    fun deleteReminder(reminder: AcademicReminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun toggleReminderCompleted(reminder: AcademicReminder) {
        viewModelScope.launch {
            repository.updateReminderStatus(reminder.id, !reminder.isCompleted)
        }
    }

    // --- Helper grade mapping ---
    fun getGradePoints(grade: String): Double {
        return when (grade) {
            "A+", "A" -> 4.0
            "A-" -> 3.7
            "B+" -> 3.3
            "B" -> 3.0
            "B-" -> 2.7
            "C+" -> 2.3
            "C" -> 2.0
            "C-" -> 1.7
            "D+" -> 1.3
            "D" -> 1.0
            "E", "AB", "F" -> 0.0
            else -> -1.0 // for "Pass (Non-GPA)", "Fail (Non-GPA)", "Ongoing", or Empty
        }
    }

    // --- Study Tasks Actions ---
    fun addTask(text: String, tag: String) {
        viewModelScope.launch {
            val task = StudyTask(
                text = text,
                tag = tag
            )
            repository.addTask(task)
        }
    }

    fun toggleStudyTaskCompleted(task: StudyTask) {
        viewModelScope.launch {
            repository.updateTaskStatus(task.id, !task.isCompleted)
        }
    }

    fun deleteStudyTask(task: StudyTask) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun clearAllStudyTasks() {
        viewModelScope.launch {
            repository.clearAllTasks()
        }
    }
}
