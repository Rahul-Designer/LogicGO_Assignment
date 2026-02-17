package com.company.logicgo_assignment.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.company.logicgo_assignment.room.CategoryLimitEntity

@Dao
interface CategoryLimitDao {

    @Query("SELECT * FROM category_limits")
    suspend fun getAllLimits(): List<CategoryLimitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLimit(limit: CategoryLimitEntity)

    @Query("DELETE FROM category_limits")
    suspend fun resetAll()
}