package com.company.logicgo_assignment.viewModels

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.logicgo_assignment.R
import com.company.logicgo_assignment.model.AppUsage
import com.company.logicgo_assignment.model.AppCategory
import com.company.logicgo_assignment.utils.UsageStatsHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel()
{

    private val _usageList = MutableStateFlow<List<AppUsage>>(emptyList())
    val usageList: StateFlow<List<AppUsage>> = _usageList

    val usageByCategory: StateFlow<Map<AppCategory, Int>> =
        _usageList
            .map { list ->
                list.filter { it.category != null }
                    .groupBy { it.category!! }
                    .mapValues { entry ->
                        (entry.value.sumOf { it.totalTime } / 1000 / 60).toInt()
                    }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.Lazily,
                emptyMap()
            )


    fun loadUsage() {
        viewModelScope.launch {
            _usageList.value =
                UsageStatsHelper.getTodayUsage(context)
        }
    }

    fun showLimitNotification(category: AppCategory) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, "screen_time_limit")
            .setSmallIcon(R.drawable.outline_warning_24) // replace with your icon
            .setContentTitle("Screen Time Limit Reached")
            .setContentText("You’ve used all allowed time for ${category.name.lowercase()} apps")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(category.name.hashCode(), notification)
    }
}
