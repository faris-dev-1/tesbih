package com.tasbihpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.*
import com.google.android.ump.*
import com.tasbihpro.app.core.billing.BillingManager
import com.tasbihpro.app.ui.screens.counter.CounterScreen
import com.tasbihpro.app.ui.screens.library.LibraryScreen
import com.tasbihpro.app.ui.screens.analytics.AnalyticsScreen
import com.tasbihpro.app.ui.screens.settings.*
import com.tasbihpro.app.ui.theme.TasbihTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint class MainActivity : ComponentActivity() {
    @Inject lateinit var billing: BillingManager
    private var adsAllowed by mutableStateOf(false)
    private var privacyRequired by mutableStateOf(false)
    private fun consentState() {
        val info = UserMessagingPlatform.getConsentInformation(this)
        adsAllowed = info.canRequestAds()
        privacyRequired = info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (adsAllowed) MobileAds.initialize(this)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        UserMessagingPlatform.getConsentInformation(this).requestConsentInfoUpdate(this,
            ConsentRequestParameters.Builder().build(), {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) { consentState() }
            }, { consentState() })
        setContent {
            val vm: SettingsViewModel = hiltViewModel()
            val prefs by vm.state.collectAsStateWithLifecycle()
            prefs?.let { p -> TasbihTheme(p) {
                val lightSurface = MaterialTheme.colorScheme.surface.luminance() > .5f
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = lightSurface
                        isAppearanceLightNavigationBars = lightSurface
                    }
                }
                var tab by rememberSaveable { mutableIntStateOf(0) }
                var focus by rememberSaveable { mutableStateOf(false) }
                BackHandler(tab != 0) { tab = 0 }
                Scaffold(bottomBar = {
                    AnimatedVisibility(!focus) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (tab != 0 && !p.adFree && adsAllowed) Banner()
                            NavigationBar {
                                val icons = listOf(Icons.Default.Home, Icons.AutoMirrored.Filled.List, Icons.Default.DateRange, Icons.Default.Settings)
                                listOf("Counter", "Library", "Activity", "Settings").forEachIndexed { i, label ->
                                    NavigationBarItem(tab == i, { tab = i }, { Icon(icons[i], null) }, label = { Text(label) })
                                }
                            }
                        }
                    }
                }) { padding -> Box(Modifier.fillMaxSize().padding(padding)) {
                    when (tab) {
                        0 -> CounterScreen(focus, { focus = it }, { tab = 1 })
                        1 -> LibraryScreen({ tab = 0 })
                        2 -> AnalyticsScreen()
                        3 -> SettingsScreen(vm, if (privacyRequired) ({ UserMessagingPlatform.showPrivacyOptionsForm(this@MainActivity) { consentState() } }) else null)
                    }
                } }
            } }
        }
    }
    override fun onResume() { super.onResume(); billing.connect() }
}

@Composable private fun Banner() {
    val context = LocalContext.current
    val ad = remember(context) { AdView(context).apply {
        setAdSize(AdSize.BANNER)
        adUnitId = context.getString(R.string.banner_id)
        loadAd(AdRequest.Builder().build())
    } }
    DisposableEffect(ad) { onDispose { ad.destroy() } }
    AndroidView({ ad })
}
