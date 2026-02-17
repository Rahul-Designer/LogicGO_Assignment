package com.company.logicgo_assignment.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.company.logicgo_assignment.model.AppCategory
import com.company.logicgo_assignment.viewModels.HomeViewModel
import com.company.logicgo_assignment.viewModels.LimitViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    navController: NavHostController,
    categoryName: String,
    viewModel: HomeViewModel,
    limitViewModel: LimitViewModel = hiltViewModel()
) {
    val category = AppCategory.valueOf(categoryName)

    val usageList by viewModel.usageList.collectAsStateWithLifecycle()
    val categoryUsage = usageList
        .filter { it.category == category }
        .sortedByDescending { it.totalTime }

    val limits by limitViewModel.limits.collectAsStateWithLifecycle()
    val dailyLimit = limits[category] ?: 60 // fallback default 60 min
    val totalUsed = categoryUsage.sumOf { it.totalTime } / 1000 / 60
    val limitReached = totalUsed >= dailyLimit


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${
                    category.name.lowercase()
                        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                } Usage") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Total Used: $totalUsed min / $dailyLimit min",
                style = MaterialTheme.typography.titleMedium
            )



            LinearProgressIndicator(
                progress = { (totalUsed.toFloat() / dailyLimit).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                color = ProgressIndicatorDefaults.linearColor,
                trackColor = ProgressIndicatorDefaults.linearTrackColor,
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            )

            if (limitReached) {
                Text(
                    text = "Limit Reached! Apps will be blocked.",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (categoryUsage.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
                    Text(
                        text = "No apps used in this category yet.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categoryUsage) { app ->
                        UsageItem(app)
                    }
                }
            }

        }
    }

}