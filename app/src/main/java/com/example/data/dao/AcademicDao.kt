package com.example.data.dao

import androidx.room.*
import com.example.data.entity.AcademicReminder
import com.example.data.entity.Semester
import com.example.data.entity.Subject
import com.example.data.entity.UserProfile
import com.example.data.entity.StudyTask
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicDao {
    // --- User Profile ---
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile LIMIT 1")
    suspend fun getUserProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()

    // --- Semesters ---
    @Query("SELECT * FROM semesters ORDER BY timestamp ASC")
    fun getAllSemesters(): Flow<List<Semester>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemester(semester: Semester): Long

    @Delete
    suspend fun deleteSemester(semester: Semester)

    @Query("DELETE FROM semesters")
    suspend fun clearSemesters()

    // --- Subjects ---
    @Query("SELECT * FROM subjects WHERE semesterId = :semesterId")
    fun getSubjectsForSemester(semesterId: Long): Flow<List<Subject>>

    @Query("SELECT * FROM subjects")
    fun getAllSubjects(): Flow<List<Subject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query("DELETE FROM subjects WHERE semesterId = :semesterId")
    suspend fun deleteSubjectsForSemester(semesterId: Long)

    // --- Reminders ---
    @Query("SELECT * FROM reminders ORDER BY date ASC, time ASC")
    fun getAllReminders(): Flow<List<AcademicReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: AcademicReminder): Long

    @Delete
    suspend fun deleteReminder(reminder: AcademicReminder)

    @Query("UPDATE reminders SET isCompleted = :completed WHERE id = :id")
    suspend fun updateReminderStatus(id: Long, completed: Boolean)

    // --- Tasks ---
    @Query("SELECT * FROM tasks ORDER BY createdTimestamp DESC")
    fun getAllTasks(): Flow<List<StudyTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTask): Long

    @Delete
    suspend fun deleteTask(task: StudyTask)

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun updateTaskStatus(id: Long, completed: Boolean)

    @Query("DELETE FROM tasks")
    suspend fun clearAllTasks()
}
