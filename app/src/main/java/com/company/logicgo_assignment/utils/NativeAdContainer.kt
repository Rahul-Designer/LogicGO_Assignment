package com.company.logicgo_assignment.utils

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.company.logicgo_assignment.R
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

@SuppressLint("InflateParams")
@Composable
fun NativeAdContainer() {
    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(Unit) {
        val adLoader = AdLoader.Builder(context, "ca-app-pub-3940256099942544/2247696110")
            .forNativeAd { ad ->
                nativeAd = ad
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                }
            })
            .build()

        adLoader.loadAd(AdRequest.Builder().build())

        onDispose { nativeAd?.destroy() }
    }

    nativeAd?.let { ad ->
        AndroidView(factory = { ctx ->
            val adView = LayoutInflater.from(ctx)
                .inflate(R.layout.native_ad_layout, null) as NativeAdView
            adView.headlineView = adView.findViewById(R.id.ad_headline)
            adView.iconView = adView.findViewById(R.id.ad_icon)
            adView.bodyView = adView.findViewById(R.id.ad_body)
            adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
            adView.adChoicesView = adView.findViewById(R.id.ad_choices)

            adView.findViewById<TextView>(R.id.ad_headline).text = ad.headline
            adView.findViewById<TextView>(R.id.ad_body).text = ad.body ?: ""
            adView.findViewById<TextView>(R.id.ad_attribution).text = "Ad"
            adView.findViewById<Button>(R.id.ad_call_to_action).text = ad.callToAction ?: "Action"
            ad.icon?.let { adView.findViewById<ImageView>(R.id.ad_icon).setImageDrawable(it.drawable) }

            adView.setNativeAd(ad)
            adView
        }, modifier = Modifier.fillMaxWidth())
    }
}

