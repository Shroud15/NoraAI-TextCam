package com.nuancetextcam.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun TextCamOverlay(
    state: TextCamUiState,
    onTogglePanel: (Boolean) -> Unit,
    onSelectSource: (CamSource) -> Unit,
    onSelectAudioSource: (AudioSource) -> Unit,
    onSelectTtsGender: (TtsVoiceGender) -> Unit,
    onPickPhoto: () -> Unit,
    onPickVideo: () -> Unit,
    onToggleVideoPlay: () -> Unit,
    onReplayVideo: () -> Unit,
    onToggleVideoLoop: () -> Unit,
    onToggleVideoAudio: () -> Unit,
    onToggleMediaFill: () -> Unit,
    onToggleAutoWait: () -> Unit,
    onToggleAppDarkMode: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSendText: (String) -> Unit,
    onClearText: () -> Unit,
    onToggleLiveType: () -> Unit,
    onCycleTheme: () -> Unit,
    onCycleFontScale: () -> Unit,
    onToggleMirror: () -> Unit,
    onReload: () -> Unit,
    onGoHome: () -> Unit,
    onClearCache: () -> Unit,
    onRequestPermissions: () -> Unit,
    onDismissBanner: () -> Unit
) {
    val palette = appPalette(state.appDarkMode)

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val density = LocalDensity.current
        val maxW = with(density) { maxWidth.toPx() }
        val maxH = with(density) { maxHeight.toPx() }
        val statusTopPx = WindowInsets.statusBars.getTop(density).toFloat()
        val navBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()

        // Default capsule dock: top header bar right beside the profile avatar (60dp right clearance, 14dp below status bar).
        // Dragging anywhere detaches smoothly; "Reset Capsule Position" snaps it right back.
        var hasCustomPillPos by rememberSaveable { mutableStateOf(false) }
        var pillX by rememberSaveable { mutableFloatStateOf(0f) }
        var pillY by rememberSaveable { mutableFloatStateOf(0f) }
        var pillSize by remember { mutableStateOf(IntSize(0, 0)) }

        val rightDockMarginPx = with(density) { 60.dp.toPx() }
        val topDockOffsetPx = with(density) { 14.dp.toPx() }
        val effectivePillW = if (pillSize.width > 0) pillSize.width.toFloat() else with(density) { 118.dp.toPx() }
        val effectivePillH = if (pillSize.height > 0) pillSize.height.toFloat() else with(density) { 32.dp.toPx() }

        val minY = statusTopPx + 4f
        val maxY = (maxH - navBottomPx - effectivePillH - 8f).coerceAtLeast(minY)
        val maxX = (maxW - effectivePillW - 4f).coerceAtLeast(4f)

        val defaultX = (maxW - effectivePillW - rightDockMarginPx).coerceIn(4f, maxX)
        val defaultY = (statusTopPx + topDockOffsetPx).coerceIn(minY, maxY)

        val clampedX = if (hasCustomPillPos) pillX.coerceIn(4f, maxX) else defaultX
        val clampedY = if (hasCustomPillPos) pillY.coerceIn(minY, maxY) else defaultY

        if (!state.hasPermissions || state.statusBanner != null) {
            val bannerText = if (!state.hasPermissions) {
                "Camera & Mic permission needed for calls"
            } else {
                state.statusBanner ?: ""
            }
            Surface(
                color = Color(0xE6991B1B),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = bannerText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    if (!state.hasPermissions) {
                        Text(
                            text = "Grant",
                            color = Color(0xFFFDE047),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onRequestPermissions() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    } else {
                        Text(
                            text = "Dismiss",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onDismissBanner() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Freely movable floating capsule (default docked cleanly beside profile avatar in header bar)
        AnimatedVisibility(
            visible = !state.isPanelExpanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val dotColor = when {
                state.isTtsSpeaking || state.isVideoAudioPlaying -> palette.accentCyan
                state.isTypingDraft -> palette.accentAmber
                state.source == CamSource.TEXT -> palette.accentGreen
                state.source == CamSource.MEDIA -> palette.accentPurple
                state.source == CamSource.FRONT -> palette.accentBlue
                else -> palette.accentAmber
            }
            Surface(
                color = palette.capsuleBg,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, dotColor.copy(alpha = 0.8f)),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                    .onGloballyPositioned { coords ->
                        pillSize = coords.size
                    }
                    .pointerInput(maxW, maxH, statusTopPx, navBottomPx) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var isDragging = false
                            var totalMove = Offset.Zero
                            val slop = viewConfiguration.touchSlop

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (!isDragging) {
                                        onTogglePanel(true)
                                    }
                                    break
                                }
                                val delta = change.positionChange()
                                if (delta != Offset.Zero) {
                                    totalMove += delta
                                    if (!isDragging && totalMove.getDistance() > slop) {
                                        isDragging = true
                                        if (!hasCustomPillPos) {
                                            val curW = if (pillSize.width > 0) pillSize.width.toFloat() else effectivePillW
                                            val curH = if (pillSize.height > 0) pillSize.height.toFloat() else effectivePillH
                                            val limX = (maxW - curW - 4f).coerceAtLeast(4f)
                                            val limY = (maxH - navBottomPx - curH - 8f).coerceAtLeast(minY)
                                            pillX = (maxW - curW - rightDockMarginPx).coerceIn(4f, limX)
                                            pillY = (statusTopPx + topDockOffsetPx).coerceIn(minY, limY)
                                            hasCustomPillPos = true
                                        }
                                    }
                                    if (isDragging) {
                                        change.consume()
                                        val curW = if (pillSize.width > 0) pillSize.width.toFloat() else effectivePillW
                                        val curH = if (pillSize.height > 0) pillSize.height.toFloat() else effectivePillH
                                        val limX = (maxW - curW - 4f).coerceAtLeast(4f)
                                        val limY = (maxH - navBottomPx - curH - 8f).coerceAtLeast(minY)
                                        pillX = (pillX + delta.x).coerceIn(4f, limX)
                                        pillY = (pillY + delta.y).coerceIn(minY, limY)
                                    }
                                }
                            }
                        }
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "⋮⋮",
                        color = palette.textMuted.copy(alpha = 0.8f),
                        fontSize = 10.sp
                    )
                    Spacer(Modifier.width(5.dp))
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${state.source.badgeLabel} · ${state.audioSource.badgeLabel}",
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                    if (state.isTtsSpeaking || state.isVideoAudioPlaying || state.isStreamLive) {
                        Spacer(Modifier.width(6.dp))
                        val audioActive = state.isTtsSpeaking || state.isVideoAudioPlaying
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (audioActive) palette.accentCyan else Color(0xFFDC2626))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = when {
                                    state.isTtsSpeaking -> "TTS"
                                    state.isVideoAudioPlaying -> "VID AUD"
                                    else -> "LIVE"
                                },
                                color = if (audioActive) palette.onAccentDark else Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "▾",
                        color = palette.textMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Compact Bottom Control Panel
        AnimatedVisibility(
            visible = state.isPanelExpanded,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            TextCamBottomPanel(
                state = state,
                palette = palette,
                onCollapse = { onTogglePanel(false) },
                onSelectSource = onSelectSource,
                onSelectAudioSource = onSelectAudioSource,
                onSelectTtsGender = onSelectTtsGender,
                onPickPhoto = onPickPhoto,
                onPickVideo = onPickVideo,
                onToggleVideoPlay = onToggleVideoPlay,
                onReplayVideo = onReplayVideo,
                onToggleVideoLoop = onToggleVideoLoop,
                onToggleVideoAudio = onToggleVideoAudio,
                onToggleMediaFill = onToggleMediaFill,
                onToggleAutoWait = onToggleAutoWait,
                onToggleAppDarkMode = onToggleAppDarkMode,
                onResetCapsulePosition = { hasCustomPillPos = false },
                onOpenOnboarding = onOpenOnboarding,
                onDraftChange = onDraftChange,
                onSendText = onSendText,
                onClearText = onClearText,
                onToggleLiveType = onToggleLiveType,
                onCycleTheme = onCycleTheme,
                onCycleFontScale = onCycleFontScale,
                onToggleMirror = onToggleMirror,
                onReload = onReload,
                onGoHome = onGoHome,
                onClearCache = onClearCache
            )
        }
    }
}

@Composable
private fun TextCamBottomPanel(
    state: TextCamUiState,
    palette: AppPalette,
    onCollapse: () -> Unit,
    onSelectSource: (CamSource) -> Unit,
    onSelectAudioSource: (AudioSource) -> Unit,
    onSelectTtsGender: (TtsVoiceGender) -> Unit,
    onPickPhoto: () -> Unit,
    onPickVideo: () -> Unit,
    onToggleVideoPlay: () -> Unit,
    onReplayVideo: () -> Unit,
    onToggleVideoLoop: () -> Unit,
    onToggleVideoAudio: () -> Unit,
    onToggleMediaFill: () -> Unit,
    onToggleAutoWait: () -> Unit,
    onToggleAppDarkMode: () -> Unit,
    onResetCapsulePosition: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSendText: (String) -> Unit,
    onClearText: () -> Unit,
    onToggleLiveType: () -> Unit,
    onCycleTheme: () -> Unit,
    onCycleFontScale: () -> Unit,
    onToggleMirror: () -> Unit,
    onReload: () -> Unit,
    onGoHome: () -> Unit,
    onClearCache: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = palette.surface,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Row 1: 4-Way Video Source Switcher (Text | Media | Front | Back) + Close
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.card)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    CamSource.values().forEach { src ->
                        val selected = state.source == src
                        val activeColor = when (src) {
                            CamSource.TEXT -> palette.accentGreen
                            CamSource.MEDIA -> palette.accentPurple
                            CamSource.FRONT -> palette.accentBlue
                            CamSource.BACK -> palette.accentAmber
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) activeColor else Color.Transparent)
                                .clickable { onSelectSource(src) }
                                .padding(vertical = 6.dp)
                        ) {
                            Text(
                                text = src.buttonLabel,
                                color = if (selected) palette.onAccentDark else palette.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.card)
                        .clickable { onCollapse() }
                ) {
                    Text(
                        text = "✕",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Row 2: Audio / Voice Source Switcher (Silent TTS | Mic + TTS | Real Mic) + Male / Female TTS Voice
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .weight(1.42f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.card)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    AudioSource.values().forEach { aud ->
                        val selected = state.audioSource == aud
                        val activeColor = when (aud) {
                            AudioSource.TTS -> palette.accentCyan
                            AudioSource.BOTH -> if (palette.isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
                            AudioSource.MIC -> if (palette.isDark) Color(0xFF64748B) else Color(0xFF475569)
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) activeColor else Color.Transparent)
                                .clickable { onSelectAudioSource(aud) }
                                .padding(vertical = 5.dp)
                        ) {
                            Text(
                                text = aud.buttonLabel,
                                color = if (selected) palette.onAccentDark else palette.textMuted,
                                fontSize = 10.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(0.68f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.card)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val ttsActive = state.audioSource.speaksOnSend()
                    TtsVoiceGender.values().forEach { gender ->
                        val selected = state.ttsGender == gender
                        val activeColor = if (gender == TtsVoiceGender.MALE) {
                            palette.accentBlue
                        } else {
                            palette.accentPurple
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) activeColor.copy(alpha = if (ttsActive) 1f else 0.45f)
                                    else Color.Transparent
                                )
                                .clickable { onSelectTtsGender(gender) }
                                .padding(vertical = 5.dp)
                        ) {
                            Text(
                                text = gender.label,
                                color = if (selected) palette.onAccentDark else palette.textMuted,
                                fontSize = 10.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Row 3: Context-Aware Bar (Media Controls OR Live Text Preview)
            if (state.source == CamSource.MEDIA) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.mediaCardBg)
                        .border(1.dp, palette.accentPurple.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        state.isTtsSpeaking || state.isVideoAudioPlaying -> palette.accentCyan
                                        state.isTypingDraft -> palette.accentAmber
                                        else -> palette.accentPurple
                                    }
                                )
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = when {
                                    state.isTtsSpeaking -> "SPEAKING"
                                    state.isVideoAudioPlaying -> "VID AUD"
                                    state.isTypingDraft -> "WRITING"
                                    state.mediaKind == MediaKind.IMAGE -> "PHOTO"
                                    state.mediaKind == MediaKind.VIDEO -> "VIDEO"
                                    else -> "MEDIA"
                                },
                                color = palette.onAccentDark,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.mediaLabel.ifEmpty { "No photo or video selected yet" },
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.isStreamLive && state.txInfo.isNotEmpty()) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = state.txInfo,
                                color = palette.accentGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        SmallOptionChip(
                            label = "Pick Photo",
                            highlighted = state.mediaKind == MediaKind.IMAGE,
                            accent = palette.accentPurple,
                            palette = palette,
                            onClick = onPickPhoto
                        )
                        SmallOptionChip(
                            label = "Pick Video",
                            highlighted = state.mediaKind == MediaKind.VIDEO,
                            accent = palette.accentPurple,
                            palette = palette,
                            onClick = onPickVideo
                        )
                        if (state.mediaKind == MediaKind.VIDEO) {
                            SmallOptionChip(
                                label = if (state.isVideoPlaying) "Pause" else "Play",
                                highlighted = state.isVideoPlaying,
                                accent = palette.accentGreen,
                                palette = palette,
                                onClick = onToggleVideoPlay
                            )
                            SmallOptionChip(
                                label = "Replay",
                                highlighted = false,
                                accent = palette.accentCyan,
                                palette = palette,
                                onClick = onReplayVideo
                            )
                            SmallOptionChip(
                                label = if (state.videoLoopEnabled) "Loop: ON" else "Loop: OFF",
                                highlighted = state.videoLoopEnabled,
                                accent = palette.accentAmber,
                                palette = palette,
                                onClick = onToggleVideoLoop
                            )
                            SmallOptionChip(
                                label = if (state.videoAudioEnabled) "Vid Audio: ON" else "Vid Audio: OFF",
                                highlighted = state.videoAudioEnabled,
                                accent = palette.accentCyan,
                                palette = palette,
                                onClick = onToggleVideoAudio
                            )
                        }
                        if (state.mediaKind != MediaKind.NONE) {
                            SmallOptionChip(
                                label = if (state.mediaFillMode) "Crop: Fill" else "Crop: Fit",
                                highlighted = state.mediaFillMode,
                                accent = palette.accentPurple,
                                palette = palette,
                                onClick = onToggleMediaFill
                            )
                        }
                    }
                }
            } else {
                val (cardBg, cardFg, cardBorder) = when (state.theme) {
                    CardTheme.DARK -> Triple(Color(0xFF0D1117), Color(0xFFF8FAFC), Color(0xFF30363D))
                    CardTheme.LIGHT -> Triple(Color(0xFFFAFAF9), Color(0xFF111827), Color(0xFFD1D5DB))
                    CardTheme.HIGH_CONTRAST -> Triple(Color(0xFF000000), Color(0xFFFFE600), Color(0xFF525252))
                }
                val previewSize = when (state.fontScale) {
                    FontScale.SMALL -> 12.sp
                    FontScale.MEDIUM -> 14.sp
                    FontScale.LARGE -> 16.sp
                    FontScale.AUTO -> 14.sp
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 42.dp, max = 56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (state.source == CamSource.TEXT) cardBg else palette.card)
                        .border(
                            1.dp,
                            when {
                                state.isTtsSpeaking -> palette.accentCyan
                                state.isTypingDraft -> palette.accentAmber
                                else -> cardBorder
                            },
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    state.isTtsSpeaking -> palette.accentCyan
                                    state.isTypingDraft -> palette.accentAmber
                                    state.isStreamLive -> palette.accentGreen
                                    else -> Color(0xFF4B5563)
                                }
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = when {
                                state.isTtsSpeaking -> "SPEAKING"
                                state.isTypingDraft -> "WRITING..."
                                state.isStreamLive && state.txInfo.isNotEmpty() -> "TX ${state.txInfo}"
                                state.isStreamLive -> "ON AIR"
                                else -> "READY"
                            },
                            color = if (state.isTtsSpeaking || state.isTypingDraft || state.isStreamLive) {
                                palette.onAccentDark
                            } else {
                                Color.White
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            state.isTypingDraft -> "Writing... Please wait"
                            state.liveText.trim().isNotEmpty() -> state.liveText.trim()
                            state.audioSource.speaksOnSend() -> "Type & tap Speak (silent in room)"
                            else -> "Listening..."
                        },
                        color = when {
                            state.isTypingDraft -> palette.accentAmber
                            state.source == CamSource.TEXT -> if (state.liveText.isBlank()) cardFg.copy(alpha = 0.55f) else cardFg
                            else -> palette.textMuted
                        },
                        fontSize = previewSize,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { scaleX = if (state.mirror && state.source == CamSource.TEXT) -1f else 1f }
                    )
                    if (state.liveText.isNotEmpty() || state.draftText.isNotEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Clear",
                            color = palette.dangerRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onClearText() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Row 4: Quick-Reply Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DEFAULT_QUICK_REPLIES.forEach { reply ->
                    Surface(
                        color = palette.card,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.clickable { onSendText(reply) }
                    ) {
                        Text(
                            text = reply,
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Row 5: Message Composer + Speak/Send Button
            val speaks = state.audioSource.speaksOnSend()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = state.draftText,
                    onValueChange = { onDraftChange(it) },
                    placeholder = {
                        Text(
                            text = when {
                                state.source == CamSource.MEDIA && speaks -> "Talk about this photo/video..."
                                speaks -> "Type message, tap Speak..."
                                else -> "Type message for video..."
                            },
                            color = palette.textMuted,
                            fontSize = 13.sp
                        )
                    },
                    maxLines = 3,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = palette.textPrimary,
                        fontSize = 14.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.inputBg,
                        unfocusedContainerColor = palette.inputBg,
                        focusedBorderColor = if (speaks) palette.accentCyan else palette.accentGreen,
                        unfocusedBorderColor = palette.border,
                        cursorColor = if (speaks) palette.accentCyan else palette.accentGreen
                    ),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = { onSendText(state.draftText) }
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = { onSendText(state.draftText) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (speaks) palette.accentCyan else palette.accentGreen,
                        contentColor = palette.onAccentDark
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = if (speaks) "Speak" else "Send",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // Row 6: Compact Style, App Theme & Utility Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    SmallOptionChip(
                        label = if (state.appDarkMode) "App: Dark" else "App: Light",
                        highlighted = state.appDarkMode,
                        accent = palette.accentCyan,
                        palette = palette,
                        onClick = onToggleAppDarkMode
                    )
                    SmallOptionChip(
                        label = "Photo",
                        highlighted = state.source == CamSource.MEDIA && state.mediaKind == MediaKind.IMAGE,
                        accent = palette.accentPurple,
                        palette = palette,
                        onClick = onPickPhoto
                    )
                    SmallOptionChip(
                        label = "Video",
                        highlighted = state.source == CamSource.MEDIA && state.mediaKind == MediaKind.VIDEO,
                        accent = palette.accentPurple,
                        palette = palette,
                        onClick = onPickVideo
                    )
                    SmallOptionChip(
                        label = if (state.autoWaitEnabled) "Wait: ON" else "Wait: OFF",
                        highlighted = state.autoWaitEnabled,
                        accent = palette.accentAmber,
                        palette = palette,
                        onClick = onToggleAutoWait
                    )
                    SmallOptionChip(
                        label = if (state.liveTypeMode) "Live: ON" else "Mode: Send",
                        highlighted = state.liveTypeMode,
                        accent = palette.accentGreen,
                        palette = palette,
                        onClick = onToggleLiveType
                    )
                    SmallOptionChip(
                        label = "Card: ${state.theme.label}",
                        highlighted = false,
                        accent = palette.accentGreen,
                        palette = palette,
                        onClick = onCycleTheme
                    )
                    SmallOptionChip(
                        label = "Size: ${state.fontScale.label}",
                        highlighted = false,
                        accent = palette.accentGreen,
                        palette = palette,
                        onClick = onCycleFontScale
                    )
                    SmallOptionChip(
                        label = if (state.mirror) "Flip: ON" else "Flip",
                        highlighted = state.mirror,
                        accent = palette.accentGreen,
                        palette = palette,
                        onClick = onToggleMirror
                    )
                }

                Box {
                    SmallOptionChip(
                        label = "⋮",
                        highlighted = false,
                        accent = palette.accentGreen,
                        palette = palette,
                        onClick = { menuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(palette.cardElevated)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (state.appDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                                    color = palette.textPrimary
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleAppDarkMode()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("App Guide (Onboarding)", color = palette.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onOpenOnboarding()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Reset Capsule Position", color = palette.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onResetCapsulePosition()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Pick Photo to Show", color = palette.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onPickPhoto()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Pick Video to Show", color = palette.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onPickVideo()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Reload Page", color = palette.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onReload()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Go to Nuance Home", color = palette.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onGoHome()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear Text Feed", color = palette.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onClearText()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear Cache & Reload", color = palette.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onClearCache()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallOptionChip(
    label: String,
    highlighted: Boolean,
    accent: Color,
    palette: AppPalette,
    onClick: () -> Unit
) {
    Surface(
        color = if (highlighted) accent.copy(alpha = if (palette.isDark) 0.20f else 0.14f) else palette.card,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (highlighted) accent else palette.border),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (highlighted) accent else palette.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}
