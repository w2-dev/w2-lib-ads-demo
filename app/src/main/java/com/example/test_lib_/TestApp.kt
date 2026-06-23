package com.example.test_lib_

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import com.google.android.gms.ads.AdValue
import com.w2.ads.AdTrackingDelegate
import com.w2.ads.AdsConfig
import com.w2.ads.AdsConfigProvider
import com.w2.ads.AdsManager

class TestApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Automatically detect if running a debug build
        val isDebugBuild = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

        // 1. Configure the library
        AdsConfig.apply {
            isDebug = isDebugBuild

            configProvider = AppAdsConfig

            trackingDelegate = object : AdTrackingDelegate {
                override fun trackAdRevenue(
                    context: Context,
                    adValue: AdValue,
                    adUnitId: String,
                    adFormat: String,
                    placement: String,
                    adSource: String
                ) {
                    val revenue = adValue.valueMicros / 1_000_000.0
                    Log.d("TestApp", "💰 Ad Revenue: format=$adFormat, value=$revenue USD, placement=$placement, source=$adSource")
                }

                override fun trackAdEvent(context: Context, eventName: String, params: Map<String, Any>?) {
                    Log.d("TestApp", "📊 Ad Event: name=$eventName, params=$params")
                }
            }

            // Using official Google AdMob test ad units
            nativeFullscreenAdUnitId = "ca-app-pub-3940256099942544/2247696110"
            poolNativeAdUnitIds = setOf(
                "ca-app-pub-3940256099942544/2247696110",
                "ca-app-pub-3940256099942544/1044960115"
            )
            fullscreenNativeAdUnitIds = setOf(
                "ca-app-pub-3940256099942544/2247696110",
                "ca-app-pub-3940256099942544/1044960115"
            )
        }

        // 2. Register human-readable names for your ad units
        AdsManager.registerAdNames(mapOf(
            "ca-app-pub-3940256099942544/2247696110" to "NATIVE_TEST",
            "ca-app-pub-3940256099942544/1044960115" to "NATIVE_TEST_ALT",
            "ca-app-pub-3940256099942544/1033173712" to "INTERSTITIAL_TEST",
            "ca-app-pub-3940256099942544/6300978111" to "BANNER_TEST",
            "ca-app-pub-3940256099942544/5224354917" to "REWARDED_TEST",
            "ca-app-pub-3940256099942544/9257395921" to "APP_OPEN_TEST",
        ))

        Log.d("TestApp", "🚀 w2-ads-library successfully configured on Application start.")
    }
}
