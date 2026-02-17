package com.company.logicgo_assignment.screens

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.company.logicgo_assignment.utils.AdsManager
import com.company.logicgo_assignment.viewModels.AdEvent
import com.company.logicgo_assignment.viewModels.SplashViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: SplashViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.start()
    }
    LaunchedEffect(state.navigateNext) {
        state.navigateNext?.let { screen ->
            onNavigate(screen)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.adEvent.collect { event ->
            when (event) {
                is AdEvent.ShowAd -> {
                    val activity = context as? Activity
                    if (activity == null || activity.isFinishing) {
                        viewModel.onAdFinished()
                        return@collect
                    }

                    if (event.type == "interstitial") {
                        if (AdsManager.isInterstitialLoaded()) {
                            AdsManager.showInterstitial(activity) {
                                viewModel.onAdFinished()
                            }
                        } else {
                            AdsManager.loadInterstitial(activity, "ca-app-pub-3940256099942544/1033173712")
                            delay(2000)
                            if (AdsManager.isInterstitialLoaded()) {
                                AdsManager.showInterstitial(activity) {
                                    viewModel.onAdFinished()
                                }
                            } else {
                                viewModel.onAdFinished()
                            }
                        }
                    } else {
                        if (AdsManager.isAppOpenLoaded()) {
                            AdsManager.showAppOpen(activity) {
                                viewModel.onAdFinished()
                            }
                        } else {
                            AdsManager.loadAppOpen(activity, "ca-app-pub-3940256099942544/3419835294")
                            delay(2000)
                            if (AdsManager.isAppOpenLoaded()) {
                                AdsManager.showAppOpen(activity) {
                                    viewModel.onAdFinished()
                                }
                            } else {
                                viewModel.onAdFinished()
                            }
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(8.dp))
            Text("Loading...")
        }
    }
}

