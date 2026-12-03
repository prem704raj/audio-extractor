package com.example.util

import com.example.BuildConfig
import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdManager {
    private const val TAG = "AdManager"
    
    // Test IDs are often better for development, but user provided real IDs.
    // Ensure you use test IDs during development to avoid policy violations.
    private val BANNER_ID = if (BuildConfig.DEBUG) "ca-app-pub-3940256099942544/6300978111" else "ca-app-pub-8204679574020840/6655290297"
    private val INTERSTITIAL_ID = if (BuildConfig.DEBUG) "ca-app-pub-3940256099942544/1033173712" else "ca-app-pub-8204679574020840/8810680345"

    private var mInterstitialAd: InterstitialAd? = null
    private var lastAdShowTime: Long = 0
    private const val AD_MIN_INTERVAL_MS = 60000 // 1 minute interval

    fun initialize(context: Context) {
        MobileAds.initialize(context) { status ->
            Log.d(TAG, "Mobile Ads SDK initialized: $status")
            loadInterstitial(context)
        }
    }

    private fun loadInterstitial(context: Context) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            INTERSTITIAL_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, "Interstitial failed to load: ${adError.message}")
                    mInterstitialAd = null
                }

                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded.")
                    mInterstitialAd = interstitialAd
                }
            }
        )
    }

    fun showInterstitial(activity: Activity) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastAdShowTime < AD_MIN_INTERVAL_MS) {
            Log.d(TAG, "Interstitial skipped: Rate limited")
            return
        }

        mInterstitialAd?.let { ad ->
            ad.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Ad was dismissed.")
                    mInterstitialAd = null
                    lastAdShowTime = System.currentTimeMillis()
                    loadInterstitial(activity) // Load next
                }

                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                    Log.d(TAG, "Ad failed to show.")
                    mInterstitialAd = null
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Ad showed fullscreen content.")
                }
            }
            ad.show(activity)
        } ?: run {
            Log.d(TAG, "The interstitial ad wasn't ready yet.")
            loadInterstitial(activity)
        }
    }

    @Composable
    fun BannerAdView(modifier: Modifier = Modifier) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = BANNER_ID
                    loadAd(AdRequest.Builder().build())
                    adListener = object : AdListener() {
                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.e(TAG, "Banner failed to load: ${error.message}")
                        }
                    }
                }
            }
        )
    }
}
