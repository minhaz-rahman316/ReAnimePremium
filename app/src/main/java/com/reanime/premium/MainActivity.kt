package com.reanime.premium

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.os.Bundle
import android.view.KeyEvent
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val HOME_URL = "https://reanime.cz/home"

class MainActivity : ComponentActivity() {
    private var siteView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 11, 18)
        window.navigationBarColor = android.graphics.Color.rgb(9, 11, 18)
        setContent {
            MaterialTheme {
                ReAnimeApp(onWebViewReady = { siteView = it }, onBack = {
                    if (siteView?.canGoBack() == true) siteView?.goBack() else finish()
                })
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (siteView?.canGoBack() == true) siteView?.goBack() else super.onBackPressed()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ReAnimeApp(onWebViewReady: (WebView) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val config = LocalConfiguration.current
    val isWide = config.screenWidthDp >= 700
    val isTv = (context.resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
    var loading by remember { mutableStateOf(true) }
    var progress by remember { mutableIntStateOf(0) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = true) { if (webView?.canGoBack() == true) webView?.goBack() else onBack() }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF090B12)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF101522)).padding(horizontal = 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("RE:ANIME", color = Color(0xFFC7B5FF), fontSize = 21.sp, letterSpacing = 2.sp)
                Spacer(Modifier.width(10.dp))
                Text("PREMIUM", color = Color(0xFFE9E7F2), fontSize = 11.sp, letterSpacing = 2.sp)
                Spacer(Modifier.weight(1f))
                if (loading) Text("Loading  $progress%", color = Color(0xFFAAA6BA), fontSize = 12.sp)
                Text(if (isTv) "TV" else if (isWide) "TABLET" else "MOBILE", color = Color(0xFFAAA6BA), fontSize = 10.sp)
            }
            if (isWide || isTv) {
                Row(Modifier.fillMaxSize()) {
                    NavigationRail(isTv = isTv, onNavigate = { label -> navigateSite(webView, label) })
                    Box(Modifier.weight(1f).fillMaxSize()) {
                        SiteBrowser(
                            onReady = { webView = it; onWebViewReady(it) },
                            onLoading = { loading = it },
                            onProgress = { progress = it }
                        )
                        if (loading && progress == 0) LoadingOverlay()
                    }
                }
            } else {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    SiteBrowser(
                        onReady = { webView = it; onWebViewReady(it) },
                        onLoading = { loading = it },
                        onProgress = { progress = it }
                    )
                    if (loading && progress == 0) LoadingOverlay()
                }
                BottomNavigation(onNavigate = { label -> navigateSite(webView, label) })
            }
        }
    }
}

@Composable
private fun NavigationRail(isTv: Boolean, onNavigate: (String) -> Unit) {
    Column(
        Modifier.width(if (isTv) 190.dp else 150.dp).fillMaxSize().background(Color(0xFF0E1320)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NavItem("Home", Icons.Default.Home, true) { onNavigate("Home") }
        NavItem("Search", Icons.Default.Search) { onNavigate("Search") }
        NavItem("Schedule", Icons.Default.CalendarMonth) { onNavigate("Schedule") }
        NavItem("Settings", Icons.Default.Settings) { onNavigate("Settings") }
        Spacer(Modifier.weight(1f))
        Text("Re:ANIME Premium", color = Color(0xFF777F91), fontSize = 10.sp, modifier = Modifier.padding(8.dp))
    }
}

@Composable
private fun BottomNavigation(onNavigate: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF101522)).padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        NavItem("Home", Icons.Default.Home, true) { onNavigate("Home") }
        NavItem("Search", Icons.Default.Search) { onNavigate("Search") }
        NavItem("Schedule", Icons.Default.CalendarMonth) { onNavigate("Schedule") }
        NavItem("Settings", Icons.Default.Settings) { onNavigate("Settings") }
    }
}

@Composable
private fun NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean = false, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    Surface(
        onClick = onClick,
        modifier = Modifier.onFocusChanged { focused = it.isFocused }
            .then(if (focused) Modifier.border(2.dp, Color(0xFFB49AFF), RoundedCornerShape(12.dp)) else Modifier),
        color = when { focused -> Color(0xFF342956); selected -> Color(0xFF211B34); else -> Color.Transparent },
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = if (selected || focused) Color(0xFFD2C4FF) else Color(0xFF9AA3B5))
            Text(label, color = if (selected || focused) Color.White else Color(0xFF9AA3B5), fontSize = 11.sp)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SiteBrowser(onReady: (WebView) -> Unit, onLoading: (Boolean) -> Unit, onProgress: (Int) -> Unit) {
    val context = LocalContext.current
    val view = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(true)
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    onProgress(newProgress)
                    onLoading(newProgress < 100)
                }
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
                override fun onPageFinished(view: WebView?, url: String?) { onLoading(false) }
            }
            loadUrl(HOME_URL)
        }
    }
    DisposableEffect(view) {
        onReady(view)
        onDispose { /* Activity owns this WebView for the current session. */ }
    }
    AndroidView(factory = { view }, modifier = Modifier.fillMaxSize(), update = { if (!it.hasFocus()) it.requestFocus() })
}

private fun navigateSite(webView: WebView?, label: String) {
    val safe = label.replace("'", "")
    webView?.evaluateJavascript(
        "(function(){var links=[...document.querySelectorAll('a,button,[role=button]')];var el=links.find(x=>(x.innerText||x.getAttribute('aria-label')||'').trim().toLowerCase()==='$safe'.toLowerCase());if(el){el.click();return true;}return false;})()",
        null
    )
}

@Composable
private fun LoadingOverlay() {
    Box(Modifier.fillMaxSize().background(Color(0xCC090B12)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color(0xFFB49AFF))
            Spacer(Modifier.height(12.dp))
            Text("Opening Re:ANIME", color = Color.White)
        }
    }
}
