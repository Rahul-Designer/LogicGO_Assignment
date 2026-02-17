package com.company.logicgo_assignment.utils

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdsManager {
    private var interstitialAd: InterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null

    fun loadInterstitial(context: Context, adUnitId: String) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(context, adUnitId, adRequest, object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) {
                interstitialAd = ad
            }
            override fun onAdFailedToLoad(adError: LoadAdError) {
                interstitialAd = null
            }
        })
    }

    fun loadAppOpen(context: Context, adUnitId: String) {
        val request = AdRequest.Builder().build()
        AppOpenAd.load(context, adUnitId, request,
            AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                }
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    appOpenAd = null
                }
            })
    }

    fun isInterstitialLoaded(): Boolean = interstitialAd != null
    fun isAppOpenLoaded(): Boolean = appOpenAd != null

    fun showInterstitial(context: Context, onDismiss: () -> Unit) {
        interstitialAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    onDismiss()
                    interstitialAd = null
                }
            }
            ad.show(context as Activity)
        } ?: onDismiss()
    }

    fun showAppOpen(context: Context, onDismiss: () -> Unit) {
        appOpenAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    onDismiss()
                    appOpenAd = null
                }
            }
            ad.show(context as Activity)
        } ?: onDismiss()
    }
}
