package com.example.test_lib_

import com.w2.ads.AdsConfigProvider

object AppAdsConfig : AdsConfigProvider {
    var isAdsEnabledVal: Boolean = true
    var adsIntervalVal: Int = 10
    var resumeAdsIntervalVal: Int = 10
    var isShowOpenAdsVal: Boolean = true
    var isShowOpenAdsFirstOpenVal: Boolean = true
    var isShowResumeVal: Boolean = true
    var showAppOpenTypeVal: String = "resume"
    var isShowNativeAfterInterVal: Boolean = true
    var timeReloadCollabAdVal: Int = 10

    override fun isAdsEnabled() = isAdsEnabledVal
    override fun adsInterval() = adsIntervalVal
    override fun resumeAdsInterval() = resumeAdsIntervalVal
    override fun isShowOpenAds() = isShowOpenAdsVal
    override fun isShowOpenAdsFirstOpen() = isShowOpenAdsFirstOpenVal
    override fun isShowResume() = isShowResumeVal
    override fun showAppOpenType() = showAppOpenTypeVal
    override fun isShowNativeAfterInter() = isShowNativeAfterInterVal
    override fun timeReloadCollabAd() = timeReloadCollabAdVal
}
