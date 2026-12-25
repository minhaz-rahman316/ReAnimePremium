
package com.reanime.premium

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.ByteArrayInputStream

private const val HOME_URL = "https://reanime.cz/home"

/**
 * Conservative domain-based advertising filter.
 * Unknown domains and video-host domains are allowed.
 */
private object ReAnimeAdBlocker {

    private val blockedDomains = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adnxs.com",
        "adsrvr.org",
        "criteo.com",
        "taboola.com",
        "outbrain.com",
        "pubmatic.com",
        "openx.net",
        "rubiconproject.com",
        "amazon-adsystem.com",
        "popads.net",
        "popcash.net",
        "exoclick.com",
        "juicyads.com",
        "trafficjunky.net"
    )

    fun shouldBlock(host: String?): Boolean {
        if (host.isNullOrBlank()) return false

        val normalized = host.lowercase().trimEnd('.')

        return blockedDomains.any { domain ->
            normalized == domain ||
                normalized.endsWith(".$domain")
        }
    }
}

class MainActivity : ComponentActivity() {

    private var siteView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor =
            android.graphics.Color.BLACK

        window.navigationBarColor =
            android.graphics.Color.BLACK

        setContent {
            MaterialTheme {
                ReAnimeApp(
                    onWebViewReady = {
                        siteView = it
                    },
                    onBack = {
                        finish()
                    }
                )
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (siteView?.canGoBack() == true) {
            siteView?.goBack()
        } else {
            super.onBackPressed()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ReAnimeApp(
    onWebViewReady: (WebView) -> Unit,
    onBack: () -> Unit
) {
    var loading by remember {
        mutableStateOf(true)
    }

    var progress by remember {
        mutableIntStateOf(0)
    }

    var webView by remember {
        mutableStateOf<WebView?>(null)
    }

    BackHandler {
        if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            onBack()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            SiteBrowser(
                onReady = {
                    webView = it
                    onWebViewReady(it)
                },
                onLoading = {
                    loading = it
                },
                onProgress = {
                    progress = it
                }
            )

            if (loading && progress == 0) {
                LoadingOverlay()
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SiteBrowser(
    onReady: (WebView) -> Unit,
    onLoading: (Boolean) -> Unit,
    onProgress: (Int) -> Unit
) {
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

            webChromeClient = object : WebChromeClient() {

                override fun onProgressChanged(
                    view: WebView?,
                    newProgress: Int
                ) {
                    onProgress(newProgress)
                    onLoading(newProgress < 100)
                }
            }

            webViewClient = object : WebViewClient() {

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    return false
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {

                    if (request == null || request.isForMainFrame) {
                        return null
                    }

                    val host = request.url.host

                    if (ReAnimeAdBlocker.shouldBlock(host)) {
                        return WebResourceResponse(
                            "text/plain",
                            "utf-8",
                            ByteArrayInputStream(ByteArray(0))
                        )
                    }

                    return super.shouldInterceptRequest(
                        view,
                        request
                    )
                }

                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    onLoading(false)
                }
            }

            loadUrl(HOME_URL)
        }
    }

    DisposableEffect(view) {
        onReady(view)

        onDispose {
            // WebView remains owned by the Activity.
        }
    }

    AndroidView(
        factory = { view },
        modifier = Modifier.fillMaxSize(),
        update = {
            if (!it.hasFocus()) {
                it.requestFocus()
            }
        }
    )
}

@Composable
private fun LoadingOverlay() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC090B12)),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            CircularProgressIndicator(
                color = Color(0xFFB49AFF)
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "Opening Re:ANIME",
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}
