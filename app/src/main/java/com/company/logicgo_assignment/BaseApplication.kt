package com.company.logicgo_assignment

import android.app.Application
import com.company.logicgo_assignment.utils.Utils.createNotificationChannel
import com.google.android.gms.ads.MobileAds
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dagger.hilt.android.HiltAndroidApp


@HiltAndroidApp
class BaseApplication  : Application(){
    override fun onCreate() {
        super.onCreate()

        MobileAds.initialize(this)

        val remoteConfig = FirebaseRemoteConfig.getInstance()
        remoteConfig.fetchAndActivate()

        createNotificationChannel(this)
    }
}

