package com.company.logicgo_assignment.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "category_limits")
data class CategoryLimitEntity(
    @PrimaryKey val categoryName: String,
    val limitMinutes: Int
)