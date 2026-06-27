package com.example.data.repository

import com.example.data.dao.AcademicDao
import com.example.data.entity.AcademicReminder
import com.example.data.entity.Semester
import com.example.data.entity.Subject
import com.example.data.entity.UserProfile
import com.example.data.entity.StudyTask
import kotlinx.coroutines.flow.Flow

class AcademicRepository(private val dao: AcademicDao) {
    val userProfile: Flow<UserProfile?> = dao.getUserProfileFlow()
    val semesters: Flow<List<Semester>> = dao.getAllSemesters()
    val reminders: Flow<List<AcademicReminder>> = dao.getAllReminders()
    val allSubjects: Flow<List<Subject>> = dao.getAllSubjects()
    val tasks: Flow<List<StudyTask>> = dao.getAllTasks()

    suspend fun insertProfile(profile: UserProfile) = dao.insertUserProfile(profile)
    suspend fun logout() = dao.clearUserProfile()
    suspend fun getProfileDirect(): UserProfile? = dao.getUserProfile()

    fun getSubjectsForSemester(semesterId: Long): Flow<List<Subject>> = dao.getSubjectsForSemester(semesterId)

    suspend fun addSemester(name: String): Long = dao.insertSemester(Semester(name = name))
    
    suspend fun deleteSemester(semester: Semester) {
        dao.deleteSubjectsForSemester(semester.id)
        dao.deleteSemester(semester)
    }

    suspend fun addSubject(subject: Subject): Long = dao.insertSubject(subject)
    suspend fun deleteSubject(subject: Subject) = dao.deleteSubject(subject)

    suspend fun addReminder(reminder: AcademicReminder): Long = dao.insertReminder(reminder)
    suspend fun deleteReminder(reminder: AcademicReminder) = dao.deleteReminder(reminder)
    suspend fun updateReminderStatus(id: Long, completed: Boolean) = dao.updateReminderStatus(id, completed)

    // --- Study Tasks ---
    suspend fun addTask(task: StudyTask): Long = dao.insertTask(task)
    suspend fun deleteTask(task: StudyTask) = dao.deleteTask(task)
    suspend fun updateTaskStatus(id: Long, completed: Boolean) = dao.updateTaskStatus(id, completed)
    suspend fun clearAllTasks() = dao.clearAllTasks()
}
