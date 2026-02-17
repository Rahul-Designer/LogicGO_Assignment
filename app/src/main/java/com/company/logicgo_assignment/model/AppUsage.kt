package com.company.logicgo_assignment.model

import android.graphics.drawable.Drawable

data class AppUsage(
    val packageName: String,
    val appName: String,
    val icon: Drawable,
    val totalTime: Long,
    val category: AppCategory?
)