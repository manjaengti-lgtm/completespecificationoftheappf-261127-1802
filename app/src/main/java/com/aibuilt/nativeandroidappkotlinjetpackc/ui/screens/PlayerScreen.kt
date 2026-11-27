package com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video

private val allowedHosts = listOf("pornhub", "phncdn", "xvideos", "xnxx")

private class PlayerHolder {
    var webView: WebView? = null
    var container: FrameLayout? = null
    var customView: View? = null
    var callback: WebChromeClient.CustomViewCallback? = null

    fun exitFullscreen(): Boolean {
        val view = customView ?: return false
        container?.removeView(view)
        customView = null
        val cb = callback
        callback = null
        runCatching { cb?.onCustomViewHidden() }
        webView?.visibility = View.VISIBLE
        return true
    }
}

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(
    video: Video,
    useSitePage: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var pageMode by remember { mutableStateOf(useSitePage || video.embedUrl.isBlank()) }
    val url = if (pageMode) video.url else video.embedUrl
    var progress by remember { mutableIntStateOf(0) }
    var loadError by remember { mutableStateOf(false) }
    val holder = remember { PlayerHolder() }

    DisposableEffect(Unit) {
        val window = context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    BackHandler {
        if (!holder.exitFullscreen()) onBack()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                val container = FrameLayout(ctx).apply { setBackgroundColor(AndroidColor.BLACK) }
                val webView = WebView(ctx)
                webView.setBackgroundColor(AndroidColor.BLACK)
                webView.settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    javaScriptCanOpenWindowsAutomatically = false
                    setSupportMultipleWindows(false)
                    builtInZoomControls = false
                    displayZoomControls = false
                }
                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(webView, true)
                    listOf("https://www.pornhub.com", "https://www.pornhub.org").forEach { host ->
                        setCookie(host, "accessAgeDisclaimerPH=1")
                        setCookie(host, "accessAgeDisclaimerUK=1")
                        setCookie(host, "age_verified=1")
                    }
                }
                webView.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val scheme = request.url.scheme.orEmpty()
                        val host = request.url.host.orEmpty().lowercase()
                        val allowed = (scheme == "http" || scheme == "https") &&
                            allowedHosts.any { host.contains(it) }
                        return !allowed
                    }

                    override fun onReceivedError(
                        view: WebView,
                        request: WebResourceRequest,
                        error: WebResourceError
                    ) {
                        if (request.isForMainFrame) loadError = true
                    }
                }
                webView.webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView, newProgress: Int) {
                        progress = newProgress
                    }

                    override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                        if (holder.customView != null) {
                            callback.onCustomViewHidden()
                            return
                        }
                        holder.customView = view
                        holder.callback = callback
                        container.addView(
                            view,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                        webView.visibility = View.INVISIBLE
                    }

                    override fun onHideCustomView() {
                        holder.customView?.let { container.removeView(it) }
                        holder.customView = null
                        holder.callback = null
                        webView.visibility = View.VISIBLE
                    }
                }
                container.addView(
                    webView,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
                holder.webView = webView
                holder.container = container
                webView.loadUrl(url)
                webView.tag = url
                container
            },
            update = {
                val webView = holder.webView
                if (webView != null && webView.tag != url) {
                    webView.tag = url
                    loadError = false
                    webView.loadUrl(url)
                }
            },
            onRelease = {
                holder.exitFullscreen()
                holder.webView?.let { wv ->
                    wv.stopLoading()
                    wv.loadUrl("about:blank")
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    wv.destroy()
                }
                holder.webView = null
                holder.container = null
            },
            modifier = Modifier.fillMaxSize()
        )

        if (progress in 0..99 && !loadError) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
            )
        }

        IconButton(
            onClick = { if (!holder.exitFullscreen()) onBack() },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to list",
                tint = Color.White
            )
        }

        if (loadError) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(24.dp)
            ) {
                Text(
                    "Could not load the video. Check your connection.",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Button(onClick = {
                        loadError = false
                        holder.webView?.loadUrl(url)
                    }) { Text("Retry") }
                    if (!pageMode) {
                        OutlinedButton(onClick = {
                            loadError = false
                            pageMode = true
                        }) { Text("Try site page", color = Color.White) }
                    }
                }
            }
        }
    }
}
