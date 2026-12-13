package com.nuancetextcam.app

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.view.WindowManager
import android.webkit.PermissionRequest
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import android.graphics.Color as AndroidColor

class MainActivity : ComponentActivity() {

    private lateinit var prefs: PrefsManager
    private lateinit var ttsSynthesizer: TtsSynthesizer
    private lateinit var webViewManager: NuanceWebViewManager
    private var webViewInstance: WebView? = null

    private var uiState by mutableStateOf(TextCamUiState())
    private var pendingWebPermissionRequest: PermissionRequest? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    private var waitCueSpokenForDraft = false
    private val autoWaitRunnable = Runnable {
        val s = uiState
        if (
            s.autoWaitEnabled &&
            s.isTypingDraft &&
            s.draftText.trim().length >= 3 &&
            s.isStreamLive &&
            s.audioSource.speaksOnSend() &&
            !waitCueSpokenForDraft
        ) {
            waitCueSpokenForDraft = true
            ttsSynthesizer.synthesize("Writing, please wait.")
        }
    }

    private val requiredPermissions = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO
    )

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = hasCameraAndMicPermissions() || results.values.all { it }
        uiState = uiState.copy(hasPermissions = allGranted)

        pendingWebPermissionRequest?.let { req ->
            pendingWebPermissionRequest = null
            grantWebPermissionsIfAllowed(req)
        }
    }

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handlePickedMedia(uri, expectedKind = MediaKind.IMAGE)
        }
    }

    private val videoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handlePickedMedia(uri, expectedKind = MediaKind.VIDEO)
        }
    }

    private val anyMediaPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handlePickedMedia(uri, expectedKind = null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        prefs = PrefsManager(this)
        val initialSource = if (prefs.source == CamSource.MEDIA) CamSource.TEXT else prefs.source
        val initialDark = prefs.appDarkMode
        val initialGender = prefs.ttsGender
        val showGuideOnLaunch = !prefs.onboardingCompleted
        uiState = TextCamUiState(
            source = initialSource,
            audioSource = prefs.audioSource,
            ttsGender = initialGender,
            theme = prefs.theme,
            fontScale = prefs.fontScale,
            mirror = prefs.mirror,
            liveTypeMode = prefs.liveTypeMode,
            videoAudioEnabled = prefs.videoAudioEnabled,
            autoWaitEnabled = prefs.autoWaitEnabled,
            appDarkMode = initialDark,
            showOnboarding = showGuideOnLaunch,
            hasPermissions = hasCameraAndMicPermissions()
        )
        applySystemTheme(initialDark)

        ttsSynthesizer = TtsSynthesizer(
            context = this,
            initialGender = initialGender,
            onAudioReady = { utteranceId, wavBase64 ->
                webViewManager.injectTtsAudio(utteranceId, wavBase64)
            },
            onError = { errMsg ->
                uiState = uiState.copy(statusBanner = errMsg)
            }
        )

        webViewManager = NuanceWebViewManager(
            context = this,
            stateProvider = { uiState },
            onPermissionRequested = { request -> handleWebPermissionRequest(request) },
            onStreamStateChanged = { live, source, audioSource, txInfo ->
                uiState = uiState.copy(
                    isStreamLive = live,
                    source = source,
                    audioSource = audioSource,
                    txInfo = if (!live) "" else txInfo.ifEmpty { uiState.txInfo }
                )
            },
            onTtsSpeakingChanged = { speaking ->
                uiState = uiState.copy(isTtsSpeaking = speaking)
            },
            onVideoAudioStateChanged = { active, playing ->
                uiState = uiState.copy(
                    isVideoAudioPlaying = active,
                    isVideoPlaying = playing
                )
            },
            onModeChangedFromWeb = { source ->
                if (source != CamSource.MEDIA) prefs.source = source
                uiState = uiState.copy(source = source)
            },
            onWebError = { msg ->
                uiState = uiState.copy(statusBanner = msg)
            }
        )

        if (!showGuideOnLaunch && !hasCameraAndMicPermissions()) {
            permissionLauncher.launch(requiredPermissions)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    uiState.showOnboarding && prefs.onboardingCompleted -> {
                        uiState = uiState.copy(showOnboarding = false)
                    }
                    uiState.isPanelExpanded -> uiState = uiState.copy(isPanelExpanded = false)
                    webViewManager.canGoBack() -> webViewManager.goBack()
                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })

        setContent {
            val palette = appPalette(uiState.appDarkMode)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.screenBg)
            ) {
                AndroidView(
                    factory = {
                        webViewInstance ?: webViewManager.createConfiguredWebView().also {
                            webViewInstance = it
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (!uiState.showOnboarding) {
                    TextCamOverlay(
                        state = uiState,
                        onTogglePanel = { expanded ->
                            uiState = uiState.copy(isPanelExpanded = expanded)
                        },
                    onSelectSource = { source ->
                        if (source == CamSource.MEDIA && uiState.mediaKind == MediaKind.NONE) {
                            anyMediaPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        } else {
                            if (source != CamSource.MEDIA) prefs.source = source
                            uiState = uiState.copy(source = source, statusBanner = null)
                            webViewManager.syncMode(source)
                        }
                    },
                    onSelectAudioSource = { audioSource ->
                        prefs.audioSource = audioSource
                        uiState = uiState.copy(audioSource = audioSource, statusBanner = null)
                        webViewManager.syncAudioMode(audioSource)
                    },
                    onSelectTtsGender = { gender ->
                        setTtsGender(gender)
                    },
                    onPickPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onPickVideo = {
                        videoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    onToggleVideoPlay = {
                        val nextPlay = !uiState.isVideoPlaying
                        uiState = uiState.copy(isVideoPlaying = nextPlay)
                        webViewManager.syncMediaOptions(
                            nextPlay,
                            uiState.videoAudioEnabled,
                            uiState.mediaFillMode,
                            uiState.videoLoopEnabled
                        )
                    },
                    onReplayVideo = {
                        uiState = uiState.copy(isVideoPlaying = true)
                        webViewManager.replayVideo()
                    },
                    onToggleVideoLoop = {
                        val nextLoop = !uiState.videoLoopEnabled
                        uiState = uiState.copy(videoLoopEnabled = nextLoop)
                        webViewManager.syncMediaOptions(
                            uiState.isVideoPlaying,
                            uiState.videoAudioEnabled,
                            uiState.mediaFillMode,
                            nextLoop
                        )
                    },
                    onToggleVideoAudio = {
                        val nextAudio = !uiState.videoAudioEnabled
                        prefs.videoAudioEnabled = nextAudio
                        uiState = uiState.copy(videoAudioEnabled = nextAudio)
                        webViewManager.syncMediaOptions(
                            uiState.isVideoPlaying,
                            nextAudio,
                            uiState.mediaFillMode,
                            uiState.videoLoopEnabled
                        )
                    },
                    onToggleMediaFill = {
                        val nextFill = !uiState.mediaFillMode
                        uiState = uiState.copy(mediaFillMode = nextFill)
                        webViewManager.syncMediaOptions(
                            uiState.isVideoPlaying,
                            uiState.videoAudioEnabled,
                            nextFill,
                            uiState.videoLoopEnabled
                        )
                    },
                    onToggleAutoWait = {
                        val nextWait = !uiState.autoWaitEnabled
                        prefs.autoWaitEnabled = nextWait
                        if (!nextWait) {
                            mainHandler.removeCallbacks(autoWaitRunnable)
                            uiState = uiState.copy(autoWaitEnabled = false, isTypingDraft = false)
                            webViewManager.syncWriting(false)
                        } else {
                            val showWriting = uiState.draftText.isNotBlank() && !uiState.liveTypeMode
                            uiState = uiState.copy(autoWaitEnabled = true, isTypingDraft = showWriting)
                            webViewManager.syncWriting(showWriting)
                        }
                    },
                    onToggleAppDarkMode = {
                        setAppDarkMode(!uiState.appDarkMode)
                    },
                    onOpenOnboarding = {
                        uiState = uiState.copy(isPanelExpanded = false, showOnboarding = true)
                    },
                    onDraftChange = { newDraft ->
                        val hasContent = newDraft.isNotBlank()
                        if (uiState.liveTypeMode) {
                            uiState = uiState.copy(
                                draftText = newDraft,
                                liveText = newDraft,
                                isTypingDraft = false
                            )
                            webViewManager.syncWriting(false)
                            webViewManager.syncText(newDraft)
                        } else {
                            val showWriting = hasContent && uiState.autoWaitEnabled
                            uiState = uiState.copy(
                                draftText = newDraft,
                                isTypingDraft = showWriting
                            )
                            webViewManager.syncWriting(showWriting)
                            if (!hasContent) {
                                mainHandler.removeCallbacks(autoWaitRunnable)
                                waitCueSpokenForDraft = false
                            } else if (uiState.autoWaitEnabled && !waitCueSpokenForDraft) {
                                mainHandler.removeCallbacks(autoWaitRunnable)
                                mainHandler.postDelayed(autoWaitRunnable, 650L)
                            }
                        }
                    },
                    onSendText = { rawText ->
                        mainHandler.removeCallbacks(autoWaitRunnable)
                        waitCueSpokenForDraft = false
                        val textToSend = rawText.trim()
                        if (textToSend.isNotEmpty()) {
                            uiState = uiState.copy(
                                liveText = textToSend,
                                draftText = "",
                                isTypingDraft = false,
                                statusBanner = null
                            )
                            webViewManager.syncWriting(false)
                            webViewManager.syncText(textToSend)
                            if (uiState.audioSource.speaksOnSend()) {
                                ttsSynthesizer.synthesize(textToSend)
                            }
                        } else {
                            uiState = uiState.copy(isTypingDraft = false)
                            webViewManager.syncWriting(false)
                        }
                    },
                    onClearText = {
                        mainHandler.removeCallbacks(autoWaitRunnable)
                        waitCueSpokenForDraft = false
                        uiState = uiState.copy(liveText = "", draftText = "", isTypingDraft = false)
                        webViewManager.syncWriting(false)
                        webViewManager.syncText("")
                        webViewManager.stopTtsAudio()
                    },
                    onToggleLiveType = {
                        val nextLive = !uiState.liveTypeMode
                        prefs.liveTypeMode = nextLive
                        if (nextLive) {
                            mainHandler.removeCallbacks(autoWaitRunnable)
                            waitCueSpokenForDraft = false
                            val synced = uiState.draftText.ifEmpty { uiState.liveText }
                            uiState = uiState.copy(
                                liveTypeMode = true,
                                draftText = synced,
                                liveText = synced,
                                isTypingDraft = false
                            )
                            webViewManager.syncWriting(false)
                            webViewManager.syncText(synced)
                        } else {
                            uiState = uiState.copy(liveTypeMode = false)
                        }
                    },
                    onCycleTheme = {
                        val nextTheme = uiState.theme.next()
                        prefs.theme = nextTheme
                        uiState = uiState.copy(theme = nextTheme)
                        webViewManager.syncStyle(nextTheme, uiState.fontScale, uiState.mirror)
                    },
                    onCycleFontScale = {
                        val nextScale = uiState.fontScale.next()
                        prefs.fontScale = nextScale
                        uiState = uiState.copy(fontScale = nextScale)
                        webViewManager.syncStyle(uiState.theme, nextScale, uiState.mirror)
                    },
                    onToggleMirror = {
                        val nextMirror = !uiState.mirror
                        prefs.mirror = nextMirror
                        uiState = uiState.copy(mirror = nextMirror)
                        webViewManager.syncStyle(uiState.theme, uiState.fontScale, nextMirror)
                    },
                    onReload = { webViewManager.reload() },
                    onGoHome = { webViewManager.goHome() },
                    onClearCache = { webViewManager.clearCacheAndReload() },
                    onRequestPermissions = { permissionLauncher.launch(requiredPermissions) },
                    onDismissBanner = { uiState = uiState.copy(statusBanner = null) }
                    )
                }

                AnimatedVisibility(
                    visible = uiState.showOnboarding,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    OnboardingScreen(
                        isDarkMode = uiState.appDarkMode,
                        ttsGender = uiState.ttsGender,
                        hasPermissions = uiState.hasPermissions,
                        onSetDarkMode = { isDark -> setAppDarkMode(isDark) },
                        onSelectTtsGender = { gender -> setTtsGender(gender) },
                        onRequestPermissions = { permissionLauncher.launch(requiredPermissions) },
                        onComplete = {
                            prefs.onboardingCompleted = true
                            uiState = uiState.copy(showOnboarding = false)
                            if (!hasCameraAndMicPermissions()) {
                                permissionLauncher.launch(requiredPermissions)
                            }
                        }
                    )
                }
            }
        }
    }

    private fun setTtsGender(gender: TtsVoiceGender) {
        prefs.ttsGender = gender
        uiState = uiState.copy(ttsGender = gender, statusBanner = null)
        if (::ttsSynthesizer.isInitialized) {
            ttsSynthesizer.setVoiceGender(gender)
        }
    }

    private fun setAppDarkMode(isDark: Boolean) {
        prefs.appDarkMode = isDark
        uiState = uiState.copy(appDarkMode = isDark)
        applySystemTheme(isDark)
        if (::webViewManager.isInitialized) {
            webViewManager.applyDarkMode(isDark)
        }
    }

    @Suppress("DEPRECATION")
    private fun applySystemTheme(isDark: Boolean) {
        val barColor = AndroidColor.parseColor(if (isDark) "#0D1117" else "#F4F6FA")
        window.statusBarColor = barColor
        window.navigationBarColor = barColor
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = !isDark
        insetsController.isAppearanceLightNavigationBars = !isDark
    }

    private fun handlePickedMedia(uri: Uri, expectedKind: MediaKind?) {
        val rawMime = contentResolver.getType(uri)
        val kind = expectedKind ?: when {
            rawMime?.startsWith("video/") == true -> MediaKind.VIDEO
            else -> MediaKind.IMAGE
        }
        val mime = rawMime ?: if (kind == MediaKind.VIDEO) "video/mp4" else "image/jpeg"
        val displayName = resolveDisplayName(uri) ?: if (kind == MediaKind.VIDEO) "Selected Video" else "Selected Photo"

        uiState = uiState.copy(
            source = CamSource.MEDIA,
            mediaKind = kind,
            mediaLabel = displayName,
            isVideoPlaying = true,
            statusBanner = null
        )
        webViewManager.setLocalMedia(uri, mime, kind)
        webViewManager.syncMediaOptions(
            playing = true,
            videoAudio = uiState.videoAudioEnabled,
            fill = uiState.mediaFillMode,
            loop = uiState.videoLoopEnabled
        )
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun hasCameraAndMicPermissions(): Boolean {
        return requiredPermissions.all { perm ->
            ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun handleWebPermissionRequest(request: PermissionRequest) {
        if (hasCameraAndMicPermissions()) {
            grantWebPermissionsIfAllowed(request)
        } else {
            pendingWebPermissionRequest?.deny()
            pendingWebPermissionRequest = request
            permissionLauncher.launch(requiredPermissions)
        }
    }

    private fun grantWebPermissionsIfAllowed(request: PermissionRequest) {
        val grantedResources = mutableListOf<String>()
        for (res in request.resources) {
            when (res) {
                PermissionRequest.RESOURCE_VIDEO_CAPTURE -> {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        grantedResources.add(res)
                    }
                }
                PermissionRequest.RESOURCE_AUDIO_CAPTURE -> {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        grantedResources.add(res)
                    }
                }
                PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID -> {
                    grantedResources.add(res)
                }
            }
        }
        if (grantedResources.isNotEmpty()) {
            request.grant(grantedResources.toTypedArray())
        } else {
            request.deny()
        }
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(autoWaitRunnable)
        pendingWebPermissionRequest?.deny()
        pendingWebPermissionRequest = null
        ttsSynthesizer.shutdown()
        webViewManager.destroy()
        webViewInstance = null
        super.onDestroy()
    }
}
