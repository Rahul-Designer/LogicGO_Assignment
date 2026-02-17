package com.company.logicgo_assignment.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.company.logicgo_assignment.viewModels.LimitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageLimitScreen(
    navController: NavHostController,
    viewModel: LimitViewModel
) {
    val limits by viewModel.limits.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.loadLimits()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Screen Time") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            limits.forEach { (category, minutes) ->

                var limit by remember(category, minutes) { mutableIntStateOf(minutes) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(category.name, modifier = Modifier.weight(1f))

                        IconButton(onClick = { limit = (limit - 5).coerceAtLeast(5) }) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease")
                        }

                        Text("$limit min")

                        IconButton(onClick = { limit = (limit + 5).coerceAtMost(24 * 60) }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase")
                        }

                        Button(onClick = { viewModel.updateLimit(category, limit) }) {
                            Text("Save")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.resetLimits()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset to Default")
            }
        }
    }
}