package com.charkadam.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.charkadam.data.local.dao.StudyDao
import com.charkadam.data.local.entity.DomainEntity
import com.charkadam.data.local.entity.TaskEntity

@Database(
    entities = [DomainEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = true
)
abstract class CharKadamDatabase : RoomDatabase() {

    abstract fun studyDao(): StudyDao

    companion object {
        const val DATABASE_NAME = "char_kadam.db"

        @Volatile
        private var instance: CharKadamDatabase? = null

        fun getInstance(context: Context): CharKadamDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CharKadamDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
        }
    }
}
