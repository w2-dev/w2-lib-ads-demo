package com.example.test_lib_

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.lifecycleScope
import com.w2.ads.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Gather consent and initialize MobileAds
        UMPManager.gatherConsent(this) { canLoadAds ->
            if (canLoadAds) {
                lifecycleScope.launch {
                    AdsManager.initialize(applicationContext)
                    // Preload some ads for testing
                    AdsManager.loadInterstitial(applicationContext, "ca-app-pub-3940256099942544/1033173712")
                    AdsManager.loadAppOpen(applicationContext, "ca-app-pub-3940256099942544/9257395921")
                    AdsManager.loadRewarded(applicationContext, "ca-app-pub-3940256099942544/5224354917")
                    NativeAfterInterController.prepare(applicationContext)
                }
            } else {
                Toast.makeText(this, "Ads not allowed by UMP consent", Toast.LENGTH_SHORT).show()
            }
        }

        setContent {
            AdsDashboardScreen()
        }
    }
}

@Composable
fun AdsDashboardScreen() {
    val context = LocalContext.current
    val activity = context as Activity

    // Theme definition (Space Indigo)
    val bgGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B))
    )
    val cardColor = Color(0xFF1E293B)
    val accentColor = Color(0xFF6366F1)
    val successColor = Color(0xFF10B981)
    val warningColor = Color(0xFFF59E0B)

    var currentTab by remember { mutableIntStateOf(0) }
    val isConsentFinished by UMPManager.isConsentFinished.collectAsState()
    var appOpenLoaded by remember { mutableStateOf(false) }
    var interLoaded by remember { mutableStateOf(false) }
    var rewardLoaded by remember { mutableStateOf(false) }

    // Periodically update ad load statuses
    LaunchedEffect(Unit) {
        while (true) {
            appOpenLoaded = AdsManager.isAppOpenLoaded("ca-app-pub-3940256099942544/9257395921")
            interLoaded = AdsManager.isInterstitialLoaded("ca-app-pub-3940256099942544/1033173712")
            rewardLoaded = AdsManager.isRewardedLoaded("ca-app-pub-3940256099942544/5224354917")
            delay(1000)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0F172A)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgGradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
            ) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "W2 Ads SDK",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "All-in-One Ad Setup Demo",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    // Consent Indicator
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isConsentFinished) successColor.copy(alpha = 0.2f) else warningColor.copy(alpha = 0.2f))
                            .border(1.dp, if (isConsentFinished) successColor else warningColor, RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isConsentFinished) "Consent OK" else "Consent Pending",
                            color = if (isConsentFinished) successColor else warningColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Custom Tab Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(cardColor)
                        .padding(4.dp)
                ) {
                    val tabs = listOf("Fullscreen", "Native Layouts", "Banner Ads")
                    tabs.forEachIndexed { index, title ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (currentTab == index) accentColor else Color.Transparent)
                                .clickable { currentTab = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (currentTab == index) Color.White else Color.White.copy(alpha = 0.6f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Content
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentTab) {
                        0 -> FullscreenTabContent(
                            activity = activity,
                            interLoaded = interLoaded,
                            appOpenLoaded = appOpenLoaded,
                            rewardLoaded = rewardLoaded
                        )
                        1 -> NativeTabContent()
                        2 -> BannerTabContent()
                    }
                }
            }

            // Global Ad Loading Overlay Dialog
            if (AdLoadingController.show) {
                Dialog(
                    onDismissRequest = {},
                    properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xE61E293B))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = accentColor,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Loading ad...",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Fullscreen Native Overlay shown after interstitial dismisses
            if (NativeAfterInterController.show) {
                NativeFullScreenOverlay(
                    onDismiss = { NativeAfterInterController.completeDismiss(context) }
                )
            }
        }
    }
}

@Composable
fun FullscreenTabContent(
    activity: Activity,
    interLoaded: Boolean,
    appOpenLoaded: Boolean,
    rewardLoaded: Boolean
) {
    val context = LocalContext.current
    val accentColor = Color(0xFF6366F1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Interstitial Ad Card
        AdFormatControlCard(
            title = "Interstitial Ad",
            description = "Loads a full-screen interstitial ad with built-in throttling and automatic retry logic.",
            isLoaded = interLoaded,
            onLoad = {
                Toast.makeText(context, "Loading Interstitial...", Toast.LENGTH_SHORT).show()
                AdsManager.loadInterstitial(context, "ca-app-pub-3940256099942544/1033173712")
            },
            onShow = {
                AdsManager.showInterstitial(
                    activity = activity,
                    adUnitId = "ca-app-pub-3940256099942544/1033173712"
                ) {
                    Toast.makeText(context, "Interstitial Closed!", Toast.LENGTH_SHORT).show()
                    if (AdsConfig.configProvider.isShowNativeAfterInter()) {
                        NativeAfterInterController.show(activity) {
                            Toast.makeText(context, "Native Overlay Closed!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )

        // Native Fullscreen Ad Card
        var nativeFsLoaded by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            while (true) {
                nativeFsLoaded = AdsManager.getNative(AdsConfig.nativeFullscreenAdUnitId) != null
                delay(500)
            }
        }
        AdFormatControlCard(
            title = "Native Fullscreen Ad",
            description = "Loads a fullscreen Native ad that is displayed as an overlay right after an Interstitial closes.",
            isLoaded = nativeFsLoaded,
            onLoad = {
                Toast.makeText(context, "Loading Native Fullscreen...", Toast.LENGTH_SHORT).show()
                NativeAfterInterController.prepare(context)
            },
            onShow = {
                NativeAfterInterController.show(activity) {
                    Toast.makeText(context, "Native Fullscreen Overlay Closed", Toast.LENGTH_SHORT).show()
                }
            }
        )

        // App Open Ad Card
        AdFormatControlCard(
            title = "App Open Ad",
            description = "Displays during app cold start or when resuming from background.",
            isLoaded = appOpenLoaded,
            onLoad = {
                Toast.makeText(context, "Loading App Open...", Toast.LENGTH_SHORT).show()
                AdsManager.loadAppOpen(context, "ca-app-pub-3940256099942544/9257395921")
            },
            onShow = {
                AdsManager.showAppOpen(activity, "ca-app-pub-3940256099942544/9257395921") {
                    Toast.makeText(context, "App Open Closed!", Toast.LENGTH_SHORT).show()
                }
            }
        )

        // Rewarded Ad Card
        AdFormatControlCard(
            title = "Rewarded Ad",
            description = "Rewards the user for watching a full-screen video ad.",
            isLoaded = rewardLoaded,
            onLoad = {
                Toast.makeText(context, "Loading Rewarded Ad...", Toast.LENGTH_SHORT).show()
                AdsManager.loadRewarded(context, "ca-app-pub-3940256099942544/5224354917")
            },
            onShow = {
                AdsManager.showRewarded(
                    activity = activity,
                    adUnitId = "ca-app-pub-3940256099942544/5224354917",
                    onUserEarnedReward = {
                        Toast.makeText(context, "🎉 Reward Earned!", Toast.LENGTH_LONG).show()
                    },
                    onClosed = {
                        Toast.makeText(context, "Rewarded Ad Closed", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        )

        // Consent Form Utilities
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "UMP Consent Utilities",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Manually check consent requirements or reset preferences.",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        UMPManager.gatherConsent(activity) { canLoad ->
                            Toast.makeText(context, "Consent gathered: canLoad=$canLoad", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Re-gather UMP Consent Form", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun NativeLayoutContainerWithHeader(
    title: String,
    adUnitId: String,
    onReload: () -> Unit,
    content: @Composable () -> Unit
) {
    var isLoaded by remember(adUnitId) { mutableStateOf(false) }
    var isLoading by remember(adUnitId) { mutableStateOf(false) }

    LaunchedEffect(adUnitId) {
        while (true) {
            isLoaded = AdsManager.getNative(adUnitId) != null
            isLoading = AdsManager.isNativeLoading(adUnitId)
            delay(500)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E293B))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = if (isLoading) "Loading..." else if (isLoaded) "Ready" else "Idle",
                    fontSize = 11.sp,
                    color = if (isLoading) Color(0xFFF59E0B) else if (isLoaded) Color(0xFF10B981) else Color.White.copy(alpha = 0.4f)
                )
            }

            IconButton(
                onClick = onReload,
                modifier = Modifier.size(32.dp)
            ) {
                Text(
                    text = "🔄",
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0F172A))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun NativeTabContent() {
    val context = LocalContext.current
    val adUnitId = "ca-app-pub-3940256099942544/2247696110"
    
    var smallDefaultKey by remember { mutableIntStateOf(0) }
    var smallListKey by remember { mutableIntStateOf(0) }
    var smallPopupKey by remember { mutableIntStateOf(0) }
    var mediumKey by remember { mutableIntStateOf(0) }
    var bannerDefaultKey by remember { mutableIntStateOf(0) }
    var bannerCollabKey by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Native Small Variations",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Small Default
        NativeLayoutContainerWithHeader(
            title = "NativeSmallDefaultAd",
            adUnitId = adUnitId,
            onReload = {
                smallDefaultKey++
                AdsManager.clearNative(adUnitId)
                AdsManager.loadNative(context, adUnitId)
            }
        ) {
            NativeSmallDefaultAd(
                adUnitId = adUnitId,
                placementKey = "small_default_$smallDefaultKey"
            )
        }

        // Small List Card
        NativeLayoutContainerWithHeader(
            title = "NativeSmallListCardAd",
            adUnitId = adUnitId,
            onReload = {
                smallListKey++
                AdsManager.clearNative(adUnitId)
                AdsManager.loadNative(context, adUnitId)
            }
        ) {
            NativeSmallListCardAd(
                adUnitId = adUnitId,
                placementKey = "small_list_$smallListKey"
            )
        }

        // Small Popup
        NativeLayoutContainerWithHeader(
            title = "NativeSmallPopupAd",
            adUnitId = adUnitId,
            onReload = {
                smallPopupKey++
                AdsManager.clearNative(adUnitId)
                AdsManager.loadNative(context, adUnitId)
            }
        ) {
            NativeSmallPopupAd(
                adUnitId = adUnitId,
                placementKey = "small_popup_$smallPopupKey",
                height = 120.dp
            )
        }

        Text(
            text = "Native Medium Style",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Native Medium
        NativeLayoutContainerWithHeader(
            title = "NativeMediumAd",
            adUnitId = adUnitId,
            onReload = {
                mediumKey++
                AdsManager.clearNative(adUnitId)
                AdsManager.loadNative(context, adUnitId)
            }
        ) {
            NativeMediumAd(
                adUnitId = adUnitId,
                placementKey = "medium_$mediumKey",
                height = 240.dp
            )
        }

        Text(
            text = "Native Banner Variations",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Native Banner Default
        NativeLayoutContainerWithHeader(
            title = "NativeBannerDefaultAd (Collapsible)",
            adUnitId = adUnitId,
            onReload = {
                bannerDefaultKey++
                AdsManager.clearNative(adUnitId)
                AdsManager.loadNative(context, adUnitId)
            }
        ) {
            NativeBannerDefaultAd(
                adUnitId = adUnitId,
                placementKey = "banner_default_$bannerDefaultKey",
                isCollapsibleFeature = true
            )
        }

        // Native Banner Collapsible
        NativeLayoutContainerWithHeader(
            title = "NativeBannerCollapsibleAd",
            adUnitId = adUnitId,
            onReload = {
                bannerCollabKey++
                AdsManager.clearNative(adUnitId)
                AdsManager.loadNative(context, adUnitId)
            }
        ) {
            NativeBannerCollapsibleAd(
                adUnitId = adUnitId,
                placementKey = "banner_collab_$bannerCollabKey"
            )
        }
    }
}

@Composable
fun BannerLayoutContainerWithHeader(
    title: String,
    status: String,
    onReload: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E293B))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = status,
                    fontSize = 11.sp,
                    color = if (status == "Ready") Color(0xFF10B981) else if (status.startsWith("Loading")) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.4f)
                )
            }

            IconButton(
                onClick = onReload,
                modifier = Modifier.size(32.dp)
            ) {
                Text(
                    text = "🔄",
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0F172A))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun BannerTabContent() {
    var adaptiveRefresh by remember { mutableIntStateOf(0) }
    var collapsibleRefresh by remember { mutableIntStateOf(0) }
    var adaptiveStatus by remember { mutableStateOf("Idle") }
    var collapsibleStatus by remember { mutableStateOf("Idle") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Adaptive Banner Ads",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Standard Adaptive Banner
        BannerLayoutContainerWithHeader(
            title = "Adaptive Banner (Non-collapsible)",
            status = adaptiveStatus,
            onReload = {
                adaptiveStatus = "Loading..."
                adaptiveRefresh++
            }
        ) {
            BannerAd(
                adUnitId = "ca-app-pub-3940256099942544/6300978111",
                collapsiblePosition = null,
                placementKey = "adaptive_banner_$adaptiveRefresh",
                onLoaded = { adaptiveStatus = "Ready" },
                onFailed = { adaptiveStatus = "Failed to load" }
            )
        }

        // Collapsible Banner (Bottom)
        BannerLayoutContainerWithHeader(
            title = "Collapsible Banner (Bottom)",
            status = collapsibleStatus,
            onReload = {
                collapsibleStatus = "Loading..."
                collapsibleRefresh++
            }
        ) {
            BannerAd(
                adUnitId = "ca-app-pub-3940256099942544/6300978111",
                collapsiblePosition = "bottom",
                placementKey = "collapsible_banner_$collapsibleRefresh",
                onLoaded = { collapsibleStatus = "Ready" },
                onFailed = { collapsibleStatus = "Failed to load" }
            )
        }
    }
}

@Composable
fun AdFormatControlCard(
    title: String,
    description: String,
    isLoaded: Boolean,
    onLoad: () -> Unit,
    onShow: () -> Unit
) {
    val cardColor = Color(0xFF1E293B)
    val accentColor = Color(0xFF6366F1)
    val statusColor = if (isLoaded) Color(0xFF10B981) else Color(0xFF64748B)

    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // Loaded indicator badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isLoaded) "Ready" else "Idle",
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLoad,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Load Ad", color = Color.White)
                }

                Button(
                    onClick = onShow,
                    enabled = isLoaded,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Show Ad", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun NativeLayoutContainer(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E293B))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0F172A))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}