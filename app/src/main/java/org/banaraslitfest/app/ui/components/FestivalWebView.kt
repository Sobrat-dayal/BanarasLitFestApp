package org.banaraslitfest.app.ui.components

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Environment
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.banaraslitfest.app.AppConfig

class AndroidBridge(
    private val onTitleReceived: (String) -> Unit,
    private val onCustomEvent: (String, String) -> Unit = { _, _ -> }
) {
    @JavascriptInterface
    fun onPageTitle(title: String) {
        if (title.isNotBlank()) {
            onTitleReceived(title.trim())
        }
    }

    @JavascriptInterface
    fun sendEvent(eventName: String, payload: String) {
        onCustomEvent(eventName, payload)
    }
}

fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FestivalWebView(
    initialUrl: String,
    modifier: Modifier = Modifier,
    onWebViewReady: (WebView) -> Unit,
    onTitleChanged: (String) -> Unit,
    onUrlChanged: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onCanGoBackChanged: (Boolean) -> Unit,
    onFileChooserRequested: (ValueCallback<Array<Uri>>, Intent) -> Unit
) {
    var hasError by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val hideCss = remember {
        val selectors = AppConfig.HIDE_WEB_SELECTORS.joinToString(", ")
        val hideRule = if (selectors.isNotBlank()) "$selectors { display: none !important; }" else ""
        """
        html, body {
            overflow-x: hidden !important;
            max-width: 100vw !important;
            -webkit-tap-highlight-color: transparent !important;
        }
        body {
            padding-bottom: ${AppConfig.WEB_BOTTOM_PADDING_PX}px !important;
        }
        * {
            -webkit-tap-highlight-color: transparent !important;
        }
        $hideRule
        """.trimIndent()
    }

    Box(modifier = modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                webViewRef?.let { wv ->
                    if (isNetworkAvailable(wv.context)) {
                        hasError = false
                        isRefreshing = true
                        wv.clearCache(true)
                        wv.reload()
                    } else {
                        hasError = true
                        isRefreshing = false
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            allowFileAccess = true
                            allowContentAccess = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            builtInZoomControls = false
                            displayZoomControls = false
                            setSupportZoom(false)
                            // Always load fresh content from banaraslitfest.org so live updates appear immediately
                            cacheMode = WebSettings.LOAD_NO_CACHE
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            mediaPlaybackRequiresUserGesture = false
                            userAgentString = "$userAgentString BanarasLitFestAndroidApp/2.0"
                        }

                        // Clear stale HTTP cache on startup while keeping login cookies intact
                        clearCache(true)

                        val cookieManager = CookieManager.getInstance()
                        cookieManager.setAcceptCookie(true)
                        cookieManager.setAcceptThirdPartyCookies(this, true)

                        addJavascriptInterface(
                            AndroidBridge(
                                onTitleReceived = { title ->
                                    post { onTitleChanged(title) }
                                }
                            ),
                            "AndroidBridge"
                        )

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return false
                                val scheme = uri.scheme?.lowercase() ?: ""
                                val host = uri.host?.lowercase() ?: ""

                                if (scheme == "http" || scheme == "https") {
                                    if (host == AppConfig.ALLOWED_HOST || host.endsWith(".${AppConfig.ALLOWED_HOST}")) {
                                        return false
                                    }
                                }

                                return try {
                                    val intent = Intent(Intent.ACTION_VIEW, uri)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                    true
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "No app found to open this link",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    true
                                }
                            }

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                if (url != null) onUrlChanged(url)
                                hasError = false
                                onCanGoBackChanged(view?.canGoBack() == true)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isRefreshing = false
                                if (url != null) onUrlChanged(url)
                                onCanGoBackChanged(view?.canGoBack() == true)
                                CookieManager.getInstance().flush()

                                val escapedCss = hideCss
                                    .replace("\\", "\\\\")
                                    .replace("`", "\\`")
                                    .replace("$", "\\$")

                                val jsInjection = """
                                    (function() {
                                        try {
                                            var existing = document.getElementById('blf-native-style');
                                            if (!existing) {
                                                var style = document.createElement('style');
                                                style.id = 'blf-native-style';
                                                style.type = 'text/css';
                                                style.appendChild(document.createTextNode(`$escapedCss`));
                                                document.head.appendChild(style);
                                            }
                                            if (window.AndroidBridge && document.title) {
                                                window.AndroidBridge.onPageTitle(document.title);
                                            }
                                        } catch (e) {}
                                    })();
                                """.trimIndent()

                                view?.evaluateJavascript(jsInjection, null)
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                if (request?.isForMainFrame == true) {
                                    hasError = true
                                    isRefreshing = false
                                }
                            }

                            override fun onReceivedHttpError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                errorResponse: WebResourceResponse?
                            ) {
                                super.onReceivedHttpError(view, request, errorResponse)
                                if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 500) {
                                    hasError = true
                                    isRefreshing = false
                                }
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                super.onProgressChanged(view, newProgress)
                                onProgressChanged(newProgress)
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                super.onReceivedTitle(view, title)
                                if (!title.isNullOrBlank()) {
                                    onTitleChanged(title)
                                }
                            }

                            override fun onShowFileChooser(
                                webView: WebView?,
                                filePathCallback: ValueCallback<Array<Uri>>?,
                                fileChooserParams: FileChooserParams?
                            ): Boolean {
                                if (filePathCallback == null || fileChooserParams == null) return false
                                return try {
                                    val intent = fileChooserParams.createIntent()
                                    onFileChooserRequested(filePathCallback, intent)
                                    true
                                } catch (e: Exception) {
                                    filePathCallback.onReceiveValue(null)
                                    false
                                }
                            }
                        }

                        setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                            try {
                                val request = DownloadManager.Request(Uri.parse(url)).apply {
                                    setMimeType(mimeType)
                                    val cookies = CookieManager.getInstance().getCookie(url)
                                    if (!cookies.isNullOrEmpty()) {
                                        addRequestHeader("cookie", cookies)
                                    }
                                    addRequestHeader("User-Agent", userAgent)
                                    val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
                                    setTitle(fileName)
                                    setDescription("Downloading from ${AppConfig.APP_NAME}")
                                    setNotificationVisibility(
                                        DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                                    )
                                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                                }
                                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                dm.enqueue(request)
                                Toast.makeText(context, "Downloading file...", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Unable to start download", Toast.LENGTH_SHORT).show()
                            }
                        }

                        webViewRef = this
                        onWebViewReady(this)

                        if (isNetworkAvailable(context)) {
                            loadUrl(initialUrl)
                        } else {
                            hasError = true
                        }
                    }
                }
            )
        }

        if (hasError) {
            val isOfflineNow = webViewRef?.let { !isNetworkAvailable(it.context) } ?: false
            OfflineErrorView(
                isOffline = isOfflineNow,
                errorMessage = if (isOfflineNow) null else "Connection interrupted while loading banaraslitfest.org",
                onRetry = {
                    webViewRef?.let { wv ->
                        if (isNetworkAvailable(wv.context)) {
                            hasError = false
                            wv.clearCache(true)
                            if (wv.url.isNullOrBlank()) {
                                wv.loadUrl(initialUrl)
                            } else {
                                wv.reload()
                            }
                        } else {
                            Toast.makeText(wv.context, "Still offline", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }
}
