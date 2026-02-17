package com.company.logicgo_assignment.utils

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import com.company.logicgo_assignment.model.AppUsage
import com.company.logicgo_assignment.model.AppCategory
import java.util.*

object UsageStatsHelper {

    val socialApps = listOf(
        "com.instagram.android",
        "com.facebook.katana",
        "com.facebook.lite",
        "com.snapchat.android",
        "com.whatsapp",
        "com.twitter.android"
    )

    val entertainmentApps = listOf(
        "com.google.android.youtube",
        "com.netflix.mediaclient",
        "in.startv.hotstar",
        "com.amazon.avod.thirdpartyclient",
        "com.spotify.music"
    )

    val educationApps = listOf(
        "com.google.android.apps.classroom",
        "org.khanacademy.android",
        "com.duolingo",
        "com.byjus.thelearningapp"
    )

    fun getTodayUsage(context: Context): List<AppUsage> {

        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startTime = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val endTime = calendar.timeInMillis

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        ) ?: return emptyList()

        val pm = context.packageManager
        return stats
            .filter { it.totalTimeInForeground > 0 }
            .groupBy { it.packageName }
            .mapNotNull { (packageName, statsList) ->
                try {
                    val totalTime = statsList.sumOf { it.totalTimeInForeground }
                    val appInfo = pm.getApplicationInfo(packageName, 0)
                    val appName = pm.getApplicationLabel(appInfo).toString()
                    val icon = pm.getApplicationIcon(appInfo)

                    val category: AppCategory? = when (packageName) {
                        in socialApps -> AppCategory.SOCIAL
                        in entertainmentApps -> AppCategory.ENTERTAINMENT
                        in educationApps -> AppCategory.EDUCATION
                        else -> null
                    }

                    AppUsage(
                        packageName = packageName,
                        appName = appName,
                        icon = icon,
                        totalTime = totalTime,
                        category = category
                    )

                } catch (e: PackageManager.NameNotFoundException) {
                    null
                }
            }
            .sortedByDescending { it.totalTime }
    }
}