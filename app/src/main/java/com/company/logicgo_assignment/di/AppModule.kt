package com.company.logicgo_assignment.di

import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideRemoteConfig(): FirebaseRemoteConfig {

        val remoteConfig = Firebase.remoteConfig

        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 0   // DEV MODE
        }

        remoteConfig.setConfigSettingsAsync(configSettings)

        remoteConfig.setDefaultsAsync(
            mapOf(
                "ads_global_enable" to true,
                "splash_ad_type" to "interstitial",
                "home_interstitial_enable" to true,
                "home_interstitial_counter" to 3,
                "banner_enable" to true,
                "native_enable" to true,
                "rewarded_enable" to false,
                "ad_priority" to "admob_first"
            )
        )

        return remoteConfig
    }
}