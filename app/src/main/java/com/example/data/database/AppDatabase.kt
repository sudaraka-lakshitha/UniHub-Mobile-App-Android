package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.AcademicDao
import com.example.data.entity.AcademicReminder
import com.example.data.entity.Semester
import com.example.data.entity.Subject
import com.example.data.entity.UserProfile
import com.example.data.entity.StudyTask

@Database(
    entities = [
        UserProfile::class,
        Semester::class,
        Subject::class,
        AcademicReminder::class,
        StudyTask::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val academicDao: AcademicDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "unihub_academic_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
