package com.company.logicgo_assignment.viewModels

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.logicgo_assignment.model.SplashState
import com.company.logicgo_assignment.utils.PermissionUtils
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(SplashState())
    val state: StateFlow<SplashState> = _state

    private val _adEvent = MutableSharedFlow<AdEvent>()
    val adEvent = _adEvent.asSharedFlow()


    fun start(){
        viewModelScope.launch {
            try {
                remoteConfig.fetchAndActivate().await()
            }catch (e : Exception){
                Log.e("RC_ERROR", "Remote config fetch failed: ${e.message}")
            }
            val adsEnabled = remoteConfig.getBoolean("ads_global_enable")
            val splashType = remoteConfig.getString("splash_ad_type")

            Log.d("RC_DEBUG", "adsEnabled=$adsEnabled splashType=$splashType")
            if (adsEnabled) {
                _adEvent.emit(AdEvent.ShowAd(splashType))
            } else {
                decideNextScreen()
            }
        }
    }
    fun onAdFinished() {
        viewModelScope.launch {
            checkPermissionAndNavigate()
        }
    }

    private fun checkPermissionAndNavigate() {
        val hasPermission = PermissionUtils.hasUsageStatsPermission(context)
        _state.value = _state.value.copy(
            navigateNext = if (hasPermission) "home" else "permission"
        )
    }

    private fun decideNextScreen() {

        val hasPermission = PermissionUtils.hasUsageStatsPermission(context)

        if (hasPermission) {
            _state.value = _state.value.copy(navigateNext = "home")
        } else {
            _state.value = _state.value.copy(navigateNext = "permission")
        }
    }
}

sealed class AdEvent {
    data class ShowAd(val type: String) : AdEvent()
}