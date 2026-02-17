package com.company.logicgo_assignment.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.company.logicgo_assignment.room.CategoryLimitEntity

@Database(
    entities = [CategoryLimitEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryLimitDao(): CategoryLimitDao
}