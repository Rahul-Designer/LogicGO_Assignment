package com.company.logicgo_assignment.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.company.logicgo_assignment.R
import com.company.logicgo_assignment.model.AppCategory
import com.company.logicgo_assignment.model.AppUsage
import com.company.logicgo_assignment.utils.NativeAdContainer
import com.company.logicgo_assignment.utils.Utils.formatTime
import com.company.logicgo_assignment.viewModels.HomeViewModel
import com.company.logicgo_assignment.viewModels.LimitViewModel
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    limitViewModel: LimitViewModel,
    viewModel: HomeViewModel = hiltViewModel(),
    onManageLimits: (AppCategory) -> Unit
) {

    val usageList by viewModel.usageList.collectAsStateWithLifecycle()
    val usageByCategory by viewModel.usageByCategory.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadUsage()
    }
    val totalTime = usageList.sumOf { it.totalTime }
    val limits by limitViewModel.limits.collectAsStateWithLifecycle()
    val remoteConfig = FirebaseRemoteConfig.getInstance()

    val nativeEnable = remoteConfig.getBoolean("native_enable")
    val bannerEnable = remoteConfig.getBoolean("banner_enable")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today's Usage") },
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (nativeEnable) {
                    NativeAdContainer()
                }
                Text(
                    text = "Total Today: ${formatTime(totalTime)}",
                    style = MaterialTheme.typography.headlineSmall
                )

                if (usageByCategory.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "No usage data available yet. Please use apps for some time.",
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CategoryCard(
                            category = AppCategory.SOCIAL,
                            minutesUsed = usageByCategory[AppCategory.SOCIAL] ?: 0,
                            dailyLimit = limits[AppCategory.SOCIAL] ?: 60,
                            onViewDetails = {
                                if ((usageByCategory[AppCategory.SOCIAL] ?: 0) >= (limits[AppCategory.SOCIAL] ?: 60)) {
                                    navController.navigate("limit_reached/${AppCategory.SOCIAL.name}")
                                } else {
                                    navController.navigate("category/${AppCategory.SOCIAL.name}")
                                }
                            },
                            onManageLimits = { onManageLimits(AppCategory.SOCIAL) }
                        )
                        CategoryCard(
                            category = AppCategory.ENTERTAINMENT,
                            minutesUsed = usageByCategory[AppCategory.ENTERTAINMENT] ?: 0,
                            dailyLimit = limits[AppCategory.ENTERTAINMENT] ?: 60,
                            onViewDetails = {
                                if ((usageByCategory[AppCategory.ENTERTAINMENT] ?: 0) >= (limits[AppCategory.ENTERTAINMENT] ?: 60)) {
                                    navController.navigate("limit_reached/${AppCategory.ENTERTAINMENT.name}")
                                } else {
                                    navController.navigate("category/${AppCategory.ENTERTAINMENT.name}")
                                }
                            },
                            onManageLimits = { onManageLimits(AppCategory.ENTERTAINMENT) }
                        )
                        CategoryCard(
                            category = AppCategory.EDUCATION,
                            minutesUsed = usageByCategory[AppCategory.EDUCATION] ?: 0,
                            dailyLimit = limits[AppCategory.EDUCATION] ?: 60,
                            onViewDetails = {
                                if ((usageByCategory[AppCategory.EDUCATION] ?: 0) >= (limits[AppCategory.EDUCATION] ?: 60)) {
                                    navController.navigate("limit_reached/${AppCategory.EDUCATION.name}")
                                } else {
                                    navController.navigate("category/${AppCategory.EDUCATION.name}")
                                }
                            },
                            onManageLimits = { onManageLimits(AppCategory.EDUCATION) }
                        )
                    }
                }

                if (bannerEnable) {
                    AndroidView(
                        factory = { context ->
                            val adView = AdView(context)
                            adView.setAdSize(AdSize.BANNER)
                            adView.adUnitId = "ca-app-pub-3940256099942544/6300978111"
                            adView.loadAd(AdRequest.Builder().build())
                            adView
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: AppCategory,
    minutesUsed: Int,
    dailyLimit: Int,
    onViewDetails: () -> Unit,
    onManageLimits: () -> Unit
) {

    val progress = (minutesUsed.toFloat() / dailyLimit).coerceIn(0f, 1f)
    val remaining = (dailyLimit - minutesUsed).coerceAtLeast(0)
    val limitReached = minutesUsed >= dailyLimit


    val categoryIcon = when (category) {
        AppCategory.SOCIAL -> painterResource(id = R.drawable.ic_social) // replace with actual drawable
        AppCategory.ENTERTAINMENT -> painterResource(id = R.drawable.ic_entertainment)
        AppCategory.EDUCATION -> painterResource(id = R.drawable.ic_education)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = categoryIcon,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = category.name.lowercase()
                                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        if (limitReached) {
                            Text(
                                text = "Limit Reached",
                                color = Color.Red,
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            Text(
                                text = "Active",
                                color = Color.Green,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Used: $minutesUsed min  |  Remaining: $remaining min",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = ProgressIndicatorDefaults.linearColor,
                trackColor = ProgressIndicatorDefaults.linearTrackColor,
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onViewDetails) {
                    Text("View Details")
                }
                OutlinedButton(onClick = onManageLimits) {
                    Text("Manage Limits")
                }
            }
        }
    }
}


@Composable
fun UsageItem(app: AppUsage) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberDrawablePainter(app.icon),
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
            )
            Column {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Text(
                text = formatTime(app.totalTime),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
