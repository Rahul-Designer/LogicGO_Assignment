package com.company.logicgo_assignment.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.company.logicgo_assignment.model.AppCategory
import com.company.logicgo_assignment.viewModels.HomeViewModel
import com.company.logicgo_assignment.viewModels.LimitViewModel

@Composable
fun LimitReachedScreen(
    navController: NavHostController,
    categoryName: String,
    viewModel: HomeViewModel,
    limitViewModel: LimitViewModel
) {
    val category = AppCategory.valueOf(categoryName)
    val usageList by viewModel.usageList.collectAsStateWithLifecycle()
    val limits by limitViewModel.limits.collectAsStateWithLifecycle()
    val dailyLimit = limits[category] ?: 60
    val totalUsed = usageList.filter { it.category == category }.sumOf { it.totalTime } / 1000 / 60

    val remainingTime = (dailyLimit - totalUsed).coerceAtLeast(0)

    BackHandler(enabled = true) {

    }

    LaunchedEffect(categoryName) {
        if (totalUsed >= dailyLimit) {
            viewModel.showLimitNotification(category)
        }
    }
    Scaffold(modifier = Modifier) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.padding(24.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Daily limit reached for ${category.name.lowercase()} apps",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Time remaining until reset: $remainingTime min",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { navController.popBackStack("home", inclusive = false) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Go Home")
                    }
                }
            }
        }
    }
}