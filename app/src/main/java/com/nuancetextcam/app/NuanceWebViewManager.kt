package com.nuancetextcam.app

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.UserAgentMetadata
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.RandomAccessFile
import java.util.UUID
import java.util.concurrent.Executors

class NuanceWebViewManager(
    private val context: Context,
    private val stateProvider: () -> TextCamUiState,
    private val onPermissionRequested: (PermissionRequest) -> Unit,
    private val onStreamStateChanged: (live: Boolean, source: CamSource, audioSource: AudioSource, txInfo: String) -> Unit,
    private val onTtsSpeakingChanged: (Boolean) -> Unit,
    private val onVideoAudioStateChanged: (active: Boolean, playing: Boolean) -> Unit,
    private val onModeChangedFromWeb: (CamSource) -> Unit,
    private val onWebError: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private var primaryWebView: WebView? = null
    private var popupDialog: Dialog? = null
    private var popupWebView: WebView? = null

    @Volatile
    private var activeMediaFile: File? = null

    @Volatile
    private var activeMediaMime: String = "application/octet-stream"

    @Volatile
    private var activeMediaKind: MediaKind = MediaKind.NONE

    @Volatile
    private var activeMediaUrl: String = ""

    @Volatile
    private var activeMediaSize: Long = 0L

    private val hookScript: String by lazy {
        context.assets.open("virtual_cam_hook.js").bufferedReader().use { it.readText() }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun createConfiguredWebView(): WebView {
        val webView = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0D1117"))
        }

        configureCommonSettings(webView)

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(
                webView,
                BRIDGE_NAME,
                ALLOWED_HOOK_ORIGINS
            ) { _, message, _, _, _ ->
                handleWebMessage(message.data)
            }
            Log.i(TAG, "Registered origin-scoped WebMessageListener for $ALLOWED_HOOK_ORIGINS")
        }

        val bootScript = "window.__NTC_INIT__ = ${buildInitialStateJson()};\n$hookScript"
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            WebViewCompat.addDocumentStartJavaScript(webView, bootScript, ALLOWED_HOOK_ORIGINS)
            Log.i(TAG, "Registered virtual_cam_hook.js via DOCUMENT_START_SCRIPT for $ALLOWED_HOOK_ORIGINS")
        } else {
            Log.w(TAG, "DOCUMENT_START_SCRIPT not supported; will fall back to onPageStarted injection")
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                val uri = request.url ?: return null
                if (uri.host == "app.nuancelabs.ai" && uri.path?.startsWith(MEDIA_PATH_PREFIX) == true) {
                    return serveLocalMediaFile(request)
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url ?: return false
                val scheme = uri.scheme?.lowercase() ?: ""
                if (scheme == "http" || scheme == "https") {
                    return false
                }
                return try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                } catch (_: Exception) {
                    true
                }
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT) && isNuanceOrigin(url)) {
                    view.evaluateJavascript(bootScript, null)
                }
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                CookieManager.getInstance().flush()
                if (isNuanceOrigin(url)) {
                    syncAllStateToJs()
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                Log.i(TAG, "WebView onPermissionRequest: ${request.resources.joinToString()}")
                mainHandler.post { onPermissionRequested(request) }
            }

            override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                Log.d(
                    TAG,
                    "JS [${consoleMessage.messageLevel()}] ${consoleMessage.message()} (${consoleMessage.sourceId()}:${consoleMessage.lineNumber()})"
                )
                return super.onConsoleMessage(consoleMessage)
            }

            override fun onCreateWindow(
                view: WebView,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                openOAuthPopup(transport, resultMsg)
                return true
            }
        }

        primaryWebView = webView
        webView.loadUrl(TARGET_URL)
        return webView
    }

    /**
     * Serves the staged local cache file with exact Content-Length, CORS headers, and capped
     * RandomAccessFile HTTP 206 Partial Content chunks so both fetch()->Blob and direct Range
     * video playback succeed instantly without Photo Picker FUSE FD timeouts.
     */
    private fun serveLocalMediaFile(request: WebResourceRequest): WebResourceResponse {
        val file = activeMediaFile
        val mime = activeMediaMime
        if (file == null || !file.exists()) {
            return WebResourceResponse("text/plain", "utf-8", 404, "Not Found", emptyMap(), "".byteInputStream())
        }

        return try {
            val totalLen = file.length()
            val rangeHeader = request.requestHeaders?.entries
                ?.firstOrNull { it.key.equals("Range", ignoreCase = true) }
                ?.value

            val headers = mutableMapOf(
                "Accept-Ranges" to "bytes",
                "Cache-Control" to "no-store",
                "Access-Control-Allow-Origin" to "https://app.nuancelabs.ai",
                "Access-Control-Expose-Headers" to "Content-Range, Accept-Ranges, Content-Length"
            )

            if (rangeHeader != null && rangeHeader.startsWith("bytes=") && totalLen > 0) {
                val spec = rangeHeader.removePrefix("bytes=").split(",")[0].trim()
                val parts = spec.split("-")
                val start = parts.getOrNull(0)?.toLongOrNull()?.coerceIn(0, totalLen - 1) ?: 0L
                val requestedEnd = parts.getOrNull(1)?.toLongOrNull()
                val defaultEnd = minOf(start + MAX_RANGE_CHUNK - 1, totalLen - 1)
                val end = (requestedEnd ?: defaultEnd).coerceIn(start, totalLen - 1)
                val chunkLen = end - start + 1

                val raf = RandomAccessFile(file, "r")
                raf.seek(start)
                headers["Content-Range"] = "bytes $start-$end/$totalLen"
                headers["Content-Length"] = chunkLen.toString()

                Log.i(TAG, "Media 206: $start-$end/$totalLen ($mime)")
                WebResourceResponse(mime, null, 206, "Partial Content", headers, RafChunkInputStream(raf, chunkLen))
            } else {
                val raf = RandomAccessFile(file, "r")
                headers["Content-Length"] = totalLen.toString()
                Log.i(TAG, "Media 200: len=$totalLen ($mime)")
                WebResourceResponse(mime, null, 200, "OK", headers, RafChunkInputStream(raf, totalLen))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed serving staged media file", e)
            WebResourceResponse("text/plain", "utf-8", 500, "Error", emptyMap(), (e.message ?: "error").byteInputStream())
        }
    }

    /**
     * Stages the picked Photo Picker URI into a local cache file on a background thread so
     * WebView gets exact file length and instant random-access reads with zero FUSE/pipe hangs.
     */
    fun setLocalMedia(uri: Uri, mimeType: String, kind: MediaKind) {
        ioExecutor.execute {
            try {
                val token = UUID.randomUUID().toString().replace("-", "")
                val ext = when {
                    mimeType.contains("png") -> "png"
                    mimeType.contains("webp") -> "webp"
                    mimeType.contains("webm") -> "webm"
                    mimeType.contains("mkv") || mimeType.contains("matroska") -> "mkv"
                    kind == MediaKind.VIDEO -> "mp4"
                    else -> "jpg"
                }
                val stagedFile = File(context.cacheDir, "ntc_media_$token.$ext")

                context.contentResolver.openInputStream(uri)?.use { input ->
                    stagedFile.outputStream().use { output ->
                        input.copyTo(output, bufferSize = 65536)
                    }
                } ?: throw IllegalStateException("Unable to open selected file")

                val size = stagedFile.length()
                if (size <= 0L) {
                    runCatching { stagedFile.delete() }
                    throw IllegalStateException("Selected file is empty")
                }

                // Log video track codec/dimensions for diagnostics
                if (kind == MediaKind.VIDEO) {
                    logVideoDiagnostics(stagedFile)
                }

                // Clean up previous staged file
                val previous = activeMediaFile
                activeMediaFile = stagedFile
                activeMediaMime = mimeType
                activeMediaKind = kind
                activeMediaSize = size
                val url = "https://app.nuancelabs.ai$MEDIA_PATH_PREFIX$token.$ext"
                activeMediaUrl = url

                if (previous != null && previous != stagedFile) {
                    runCatching { previous.delete() }
                }

                Log.i(TAG, "Staged local media kind=${kind.jsValue} mime=$mimeType size=$size url=$url")
                val js = "window.__NTC__ && window.__NTC__.setMedia(${JSONObject.quote(url)}, ${JSONObject.quote(kind.jsValue)}, $size);"
                evalJs(js)
            } catch (e: Exception) {
                Log.e(TAG, "Failed staging picked media", e)
                mainHandler.post { onWebError("Media load error: ${e.message}") }
            }
        }
    }

    private fun logVideoDiagnostics(file: File) {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(file.absolutePath)
            val tracks = mutableListOf<String>()
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val m = fmt.getString(MediaFormat.KEY_MIME) ?: "?"
                val info = if (m.startsWith("video/")) {
                    val w = if (fmt.containsKey(MediaFormat.KEY_WIDTH)) fmt.getInteger(MediaFormat.KEY_WIDTH) else 0
                    val h = if (fmt.containsKey(MediaFormat.KEY_HEIGHT)) fmt.getInteger(MediaFormat.KEY_HEIGHT) else 0
                    "$m(${w}x${h})"
                } else {
                    m
                }
                tracks.add(info)
            }
            Log.i(TAG, "Video tracks: ${tracks.joinToString(", ")}")
        } catch (e: Exception) {
            Log.w(TAG, "MediaExtractor inspect failed: ${e.message}")
        } finally {
            runCatching { extractor.release() }
        }
    }

    fun syncMediaOptions(playing: Boolean, videoAudio: Boolean, fill: Boolean, loop: Boolean) {
        val obj = JSONObject().apply {
            put("playing", playing)
            put("videoAudio", videoAudio)
            put("fill", fill)
            put("loop", loop)
        }
        evalJs("window.__NTC__ && window.__NTC__.setMediaOptions($obj);")
    }

    fun replayVideo() {
        evalJs("window.__NTC__ && window.__NTC__.replayVideo();")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureCommonSettings(webView: WebView) {
        val settings = webView.settings
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            allowFileAccess = false
            allowContentAccess = true
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
            userAgentString = sanitizeUserAgent(userAgentString)
        }

        Log.i(TAG, "Sanitized UA: ${settings.userAgentString}")

        if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
            WebSettingsCompat.setRequestedWithHeaderOriginAllowList(settings, emptySet())
        }

        if (WebViewFeature.isFeatureSupported(WebViewFeature.USER_AGENT_METADATA)) {
            try {
                val currentMeta = WebSettingsCompat.getUserAgentMetadata(settings)
                val fixedBrands = currentMeta.brandVersionList.map { bv ->
                    if (bv.brand.contains("WebView", ignoreCase = true)) {
                        UserAgentMetadata.BrandVersion.Builder(bv)
                            .setBrand("Google Chrome")
                            .build()
                    } else {
                        bv
                    }
                }
                val newMeta = UserAgentMetadata.Builder(currentMeta)
                    .setBrandVersionList(fixedBrands)
                    .build()
                WebSettingsCompat.setUserAgentMetadata(settings, newMeta)
                Log.i(
                    TAG,
                    "Updated Sec-CH-UA brands: ${fixedBrands.joinToString { "${it.brand}/${it.majorVersion}" }}"
                )
            } catch (e: Exception) {
                Log.w(TAG, "Failed to update UserAgentMetadata: ${e.message}")
            }
        }

        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_AUTHENTICATION)) {
            try {
                WebSettingsCompat.setWebAuthenticationSupport(
                    settings,
                    WebSettingsCompat.WEB_AUTHENTICATION_SUPPORT_FOR_APP
                )
            } catch (e: Exception) {
                Log.w(TAG, "Failed to enable WebAuthenticationSupport: ${e.message}")
            }
        }

        applyDarkModeToWebView(webView, stateProvider().appDarkMode)
    }

    fun applyDarkMode(isDark: Boolean) {
        mainHandler.post {
            primaryWebView?.let { applyDarkModeToWebView(it, isDark) }
            popupWebView?.let { applyDarkModeToWebView(it, isDark) }
        }
    }

    private fun applyDarkModeToWebView(webView: WebView, isDark: Boolean) {
        webView.setBackgroundColor(Color.parseColor(if (isDark) "#0D1117" else "#F4F6FA"))
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            try {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(webView.settings, isDark)
            } catch (e: Exception) {
                Log.w(TAG, "Algorithmic darkening update warning: ${e.message}")
            }
        }
    }

    private fun openOAuthPopup(transport: WebView.WebViewTransport, resultMsg: Message) {
        closeOAuthPopup()

        val dialog = Dialog(context, android.R.style.Theme_DeviceDefault_NoActionBar_Fullscreen)
        val childWebView = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0D1117"))
        }

        configureCommonSettings(childWebView)
        CookieManager.getInstance().setAcceptThirdPartyCookies(childWebView, true)

        childWebView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url ?: return false
                val scheme = uri.scheme?.lowercase() ?: ""
                return !(scheme == "http" || scheme == "https")
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                CookieManager.getInstance().flush()
            }
        }

        childWebView.webChromeClient = object : WebChromeClient() {
            override fun onCloseWindow(window: WebView?) {
                closeOAuthPopup()
            }
        }

        dialog.setContentView(childWebView)
        dialog.setOnDismissListener {
            CookieManager.getInstance().flush()
            popupWebView?.destroy()
            popupWebView = null
            popupDialog = null
        }
        dialog.show()

        popupDialog = dialog
        popupWebView = childWebView

        transport.webView = childWebView
        resultMsg.sendToTarget()
    }

    private fun closeOAuthPopup() {
        mainHandler.post {
            try {
                popupDialog?.dismiss()
            } catch (_: Exception) {
            }
            popupWebView?.destroy()
            popupWebView = null
            popupDialog = null
        }
    }

    private fun buildInitialStateJson(): String {
        val s = stateProvider()
        return JSONObject().apply {
            put("mode", s.source.jsValue)
            put("audioMode", s.audioSource.jsValue)
            put("text", s.liveText)
            put("theme", s.theme.jsValue)
            put("fontSize", s.fontScale.jsValue)
            put("mirror", s.mirror)
            put("mediaKind", activeMediaKind.jsValue)
            put("mediaUrl", activeMediaUrl)
            put("mediaSize", activeMediaSize)
            put("mediaFill", s.mediaFillMode)
            put("videoAudio", s.videoAudioEnabled)
            put("videoLoop", s.videoLoopEnabled)
        }.toString()
    }

    private fun handleWebMessage(data: String?) {
        if (data.isNullOrBlank()) return
        try {
            val json = JSONObject(data)
            when (json.optString("type")) {
                "streamState" -> {
                    val live = json.optBoolean("live", false)
                    val source = CamSource.fromJs(json.optString("mode"))
                    val audioSource = AudioSource.fromJs(json.optString("audioMode"))
                    val txInfo = json.optString("txInfo", "")
                    mainHandler.post { onStreamStateChanged(live, source, audioSource, txInfo) }
                }
                "ttsState" -> {
                    val speaking = json.optBoolean("speaking", false)
                    mainHandler.post { onTtsSpeakingChanged(speaking) }
                }
                "videoAudioState" -> {
                    val active = json.optBoolean("active", false)
                    val playing = json.optBoolean("playing", true)
                    mainHandler.post { onVideoAudioStateChanged(active, playing) }
                }
                "modeChangedFromWeb" -> {
                    val source = CamSource.fromJs(json.optString("mode"))
                    mainHandler.post { onModeChangedFromWeb(source) }
                }
                "error" -> {
                    val msg = json.optString("message", "Media error")
                    Log.e(TAG, "Bridge error: $msg")
                    mainHandler.post { onWebError(msg) }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Malformed web message: ${e.message}")
        }
    }

    fun syncMode(source: CamSource) {
        val js = "window.__NTC__ && window.__NTC__.setMode(${JSONObject.quote(source.jsValue)});"
        evalJs(js)
    }

    fun syncAudioMode(audioSource: AudioSource) {
        val js = "window.__NTC__ && window.__NTC__.setAudioMode(${JSONObject.quote(audioSource.jsValue)});"
        evalJs(js)
    }

    fun syncText(text: String) {
        val js = "window.__NTC__ && window.__NTC__.setText(${JSONObject.quote(text)});"
        evalJs(js)
    }

    fun syncWriting(isWriting: Boolean) {
        evalJs("window.__NTC__ && window.__NTC__.setWriting($isWriting);")
    }

    fun syncStyle(theme: CardTheme, fontScale: FontScale, mirror: Boolean) {
        val obj = JSONObject().apply {
            put("theme", theme.jsValue)
            put("fontSize", fontScale.jsValue)
            put("mirror", mirror)
        }
        val js = "window.__NTC__ && window.__NTC__.setStyle($obj);"
        evalJs(js)
    }

    fun injectTtsAudio(utteranceId: String, wavBase64: String) {
        val js = "window.__NTC__ && window.__NTC__.playTtsBase64(${JSONObject.quote(wavBase64)}, ${JSONObject.quote(utteranceId)});"
        evalJs(js)
    }

    fun stopTtsAudio() {
        evalJs("window.__NTC__ && window.__NTC__.stopTts();")
    }

    fun syncAllStateToJs() {
        val s = stateProvider()
        syncStyle(s.theme, s.fontScale, s.mirror)
        syncText(s.liveText)
        syncWriting(s.isTypingDraft)
        if (activeMediaUrl.isNotEmpty() && activeMediaKind != MediaKind.NONE) {
            val js = "window.__NTC__ && window.__NTC__.setMedia(${JSONObject.quote(activeMediaUrl)}, ${JSONObject.quote(activeMediaKind.jsValue)}, $activeMediaSize);"
            evalJs(js)
            syncMediaOptions(s.isVideoPlaying, s.videoAudioEnabled, s.mediaFillMode, s.videoLoopEnabled)
        }
        syncMode(s.source)
        syncAudioMode(s.audioSource)
    }

    fun reload() {
        primaryWebView?.reload()
    }

    fun goHome() {
        primaryWebView?.loadUrl(TARGET_URL)
    }

    fun clearCacheAndReload() {
        primaryWebView?.apply {
            clearCache(true)
            loadUrl(TARGET_URL)
        }
    }

    fun canGoBack(): Boolean = primaryWebView?.canGoBack() == true

    fun goBack() {
        primaryWebView?.goBack()
    }

    fun destroy() {
        closeOAuthPopup()
        activeMediaFile?.let { runCatching { it.delete() } }
        activeMediaFile = null
        ioExecutor.shutdownNow()
        primaryWebView?.apply {
            stopLoading()
            destroy()
        }
        primaryWebView = null
    }

    private fun evalJs(script: String) {
        mainHandler.post {
            primaryWebView?.evaluateJavascript(script, null)
        }
    }

    private fun isNuanceOrigin(url: String?): Boolean {
        return url != null && url.startsWith("https://app.nuancelabs.ai")
    }

    private class RafChunkInputStream(
        private val raf: RandomAccessFile,
        private var remaining: Long
    ) : InputStream() {
        override fun read(): Int {
            if (remaining <= 0) return -1
            val b = raf.read()
            if (b >= 0) remaining--
            return b
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (remaining <= 0) return -1
            val toRead = minOf(len.toLong(), remaining).toInt()
            val n = raf.read(b, off, toRead)
            if (n > 0) remaining -= n
            return n
        }

        override fun close() {
            runCatching { raf.close() }
        }
    }

    companion object {
        const val TARGET_URL = "https://app.nuancelabs.ai/"
        private const val MEDIA_PATH_PREFIX = "/__ntc_media__/"
        private const val MAX_RANGE_CHUNK = 2L * 1024 * 1024 // 2 MB per 206 Range chunk
        private val ALLOWED_HOOK_ORIGINS = setOf("https://app.nuancelabs.ai")
        private const val BRIDGE_NAME = "NuanceTextCamBridge"
        private const val TAG = "NuanceTextCam"

        fun sanitizeUserAgent(rawUa: String?): String {
            if (rawUa.isNullOrBlank()) {
                return "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            }
            return rawUa
                .replace("; wv)", ")")
                .replace("; wv;", ";")
                .replace("Version/4.0 ", "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}
