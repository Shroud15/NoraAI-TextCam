package com.nuancetextcam.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    isDarkMode: Boolean,
    ttsGender: TtsVoiceGender,
    hasPermissions: Boolean,
    onSetDarkMode: (Boolean) -> Unit,
    onSelectTtsGender: (TtsVoiceGender) -> Unit,
    onRequestPermissions: () -> Unit,
    onComplete: () -> Unit
) {
    val palette = appPalette(isDarkMode)
    val bgColor by animateColorAsState(targetValue = palette.screenBg, label = "onboardBg")
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top bar: Step pill + Quick Theme switch + Skip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = palette.card,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / 4",
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    color = palette.card,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.clickable { onSetDarkMode(!isDarkMode) }
                ) {
                    Text(
                        text = if (isDarkMode) "Dark Mode" else "Light Mode",
                        color = palette.accentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }

                if (pagerState.currentPage < 3) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Skip",
                        color = palette.textMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onComplete() }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            // Main swipeable pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    when (page) {
                        0 -> WelcomePage(palette)
                        1 -> CameraAndMediaPage(palette)
                        2 -> SilentVoiceAndCapsulePage(palette)
                        else -> SetupPage(
                            palette = palette,
                            isDarkMode = isDarkMode,
                            ttsGender = ttsGender,
                            hasPermissions = hasPermissions,
                            onSetDarkMode = onSetDarkMode,
                            onSelectTtsGender = onSelectTtsGender,
                            onRequestPermissions = onRequestPermissions
                        )
                    }
                }
            }

            // Bottom page indicator dots + navigation buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(7.dp)
                                .width(if (active) 24.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (active) palette.accentCyan else palette.border)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (pagerState.currentPage > 0) {
                        Surface(
                            color = palette.card,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .weight(0.36f)
                                .clickable {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 14.dp)
                            ) {
                                Text(
                                    text = "Back",
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    val isLast = pagerState.currentPage == 3
                    Button(
                        onClick = {
                            if (isLast) {
                                onComplete()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = Color(0xFF07131D)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isLast) "Start Using NoraAI TextCam" else "Continue",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomePage(palette: AppPalette) {
    // Original dual-wave emblem matching the app launcher icon
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(132.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentCyan.copy(alpha = if (palette.isDark) 0.22f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.5f
                )
            )

            drawCircle(
                color = if (palette.isDark) Color(0xFF131924) else Color(0xFFFFFFFF),
                radius = w * 0.39f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = palette.border,
                radius = w * 0.39f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Viewfinder corners
            val cornerColor = palette.textMuted.copy(alpha = 0.7f)
            val cornerStroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val pad = w * 0.27f
            val arm = w * 0.085f
            listOf(
                Path().apply { moveTo(pad, pad + arm); lineTo(pad, pad); lineTo(pad + arm, pad) },
                Path().apply { moveTo(w - pad - arm, pad); lineTo(w - pad, pad); lineTo(w - pad, pad + arm) },
                Path().apply { moveTo(pad, h - pad - arm); lineTo(pad, h - pad); lineTo(pad + arm, h - pad) },
                Path().apply { moveTo(w - pad - arm, h - pad); lineTo(w - pad, h - pad); lineTo(w - pad, h - pad - arm) }
            ).forEach { drawPath(it, color = cornerColor, style = cornerStroke) }

            // Ice-cyan counter-wave
            val wave1 = Path().apply {
                moveTo(w * 0.23f, cy)
                cubicTo(w * 0.31f, cy, w * 0.35f, h * 0.64f, w * 0.43f, h * 0.64f)
                cubicTo(w * 0.51f, h * 0.64f, w * 0.53f, h * 0.38f, w * 0.60f, h * 0.38f)
                cubicTo(w * 0.67f, h * 0.38f, w * 0.70f, cy, w * 0.77f, cy)
            }
            drawPath(
                path = wave1,
                color = palette.accentCyan,
                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Primary wave
            val wave2 = Path().apply {
                moveTo(w * 0.23f, cy)
                cubicTo(w * 0.32f, cy, w * 0.36f, h * 0.35f, w * 0.44f, h * 0.35f)
                cubicTo(w * 0.52f, h * 0.35f, w * 0.55f, h * 0.61f, w * 0.62f, h * 0.61f)
                cubicTo(w * 0.69f, h * 0.61f, w * 0.71f, cy, w * 0.77f, cy)
            }
            drawPath(
                path = wave2,
                color = if (palette.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A),
                style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            drawCircle(
                color = palette.accentCyan,
                radius = 3.5.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }

    Spacer(Modifier.height(22.dp))

    Text(
        text = "Welcome to NoraAI TextCam",
        color = palette.textPrimary,
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(10.dp))

    Text(
        text = "Join live NoraAI video calls without showing your face or speaking out loud — switch seamlessly between Text, Photos, Videos, or your real camera anytime.",
        color = palette.textSecondary,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 8.dp)
    )

    Spacer(Modifier.height(24.dp))

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        HighlightPill("Virtual Text Cam", palette.accentGreen, palette, Modifier.weight(1f))
        HighlightPill("Silent TTS", palette.accentCyan, palette, Modifier.weight(1f))
        HighlightPill("Photo & Video", palette.accentPurple, palette, Modifier.weight(1f))
    }
}

@Composable
private fun CameraAndMediaPage(palette: AppPalette) {
    Text(
        text = "Switch Video Sources Live",
        color = palette.textPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Swap your camera feed mid-call without ever dropping the connection.",
        color = palette.textSecondary,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 8.dp)
    )

    Spacer(Modifier.height(22.dp))

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        FeatureCard(
            badge = "TEXT",
            badgeColor = palette.accentGreen,
            title = "Virtual Text Camera",
            body = "Shows crisp text directly on your camera feed with your hardware camera completely OFF. Automatically shows \"Writing... Please wait\" while you type.",
            palette = palette
        )
        FeatureCard(
            badge = "MEDIA",
            badgeColor = palette.accentPurple,
            title = "Share Photos & Videos",
            body = "Stream gallery photos or videos right through the camera feed, with video audio normalized and piped silently into Nora's audio channel.",
            palette = palette
        )
        FeatureCard(
            badge = "CAM",
            badgeColor = palette.accentBlue,
            title = "Front & Back Camera",
            body = "Need to show your real camera? Switch to Front or Back camera with a single tap and swap back to Text or Media anytime.",
            palette = palette
        )
    }
}

@Composable
private fun SilentVoiceAndCapsulePage(palette: AppPalette) {
    Text(
        text = "Silent Voice & Floating Capsule",
        color = palette.textPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Keep controls tucked neatly in the top header bar so Nora stays in full view.",
        color = palette.textSecondary,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 8.dp)
    )

    Spacer(Modifier.height(20.dp))

    // Visual preview of the header capsule dock position
    Surface(
        color = Color(0xFF141E26),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Nuance Labs",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFF475569), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("PREVIEW", color = Color(0xFF94A3B8), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                // Mini capsule preview
                Surface(
                    color = palette.capsuleBg,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, palette.accentGreen)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text("⋮⋮", color = palette.textMuted, fontSize = 9.sp)
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(palette.accentGreen)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "TEXT · TTS ▾",
                            color = palette.textPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF8C7263))
                ) {
                    Text("YOU", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = "Tap the capsule to open controls — or press & drag it anywhere on screen.",
                color = Color(0xFF94A3B8),
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )
        }
    }

    Spacer(Modifier.height(14.dp))

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        FeatureCard(
            badge = "TTS",
            badgeColor = palette.accentCyan,
            title = "Silent TTS Voice Channel",
            body = "Type a message and tap Speak — offline voice audio goes straight into the WebRTC call while your room stays completely silent.",
            palette = palette
        )
        FeatureCard(
            badge = "MIX",
            badgeColor = palette.accentAmber,
            title = "Mic + TTS or Real Mic",
            body = "Switch audio modes anytime between Silent TTS (physical mic off), Mic + TTS, or Real Mic.",
            palette = palette
        )
    }
}

@Composable
private fun SetupPage(
    palette: AppPalette,
    isDarkMode: Boolean,
    ttsGender: TtsVoiceGender,
    hasPermissions: Boolean,
    onSetDarkMode: (Boolean) -> Unit,
    onSelectTtsGender: (TtsVoiceGender) -> Unit,
    onRequestPermissions: () -> Unit
) {
    Text(
        text = "Quick Setup",
        color = palette.textPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Choose your app theme, Silent TTS voice, and verify Camera & Mic permissions.",
        color = palette.textSecondary,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 8.dp)
    )

    Spacer(Modifier.height(16.dp))

    Text(
        text = "APP APPEARANCE",
        color = palette.textMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(7.dp))

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        ThemeChoiceCard(
            title = "Dark Mode",
            subtitle = "Obsidian UI matching NoraAI",
            previewBg = Color(0xFF0D1117),
            previewCard = Color(0xFF1F2937),
            previewAccent = Color(0xFF38BDF8),
            selected = isDarkMode,
            palette = palette,
            onClick = { onSetDarkMode(true) },
            modifier = Modifier.weight(1f)
        )
        ThemeChoiceCard(
            title = "Light Mode",
            subtitle = "Clean bright frosted controls",
            previewBg = Color(0xFFF4F6FA),
            previewCard = Color(0xFFFFFFFF),
            previewAccent = Color(0xFF0284C7),
            selected = !isDarkMode,
            palette = palette,
            onClick = { onSetDarkMode(false) },
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(16.dp))

    Text(
        text = "SILENT TTS VOICE",
        color = palette.textMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(7.dp))

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        TtsVoiceGender.values().forEach { gender ->
            val selected = ttsGender == gender
            val accent = if (gender == TtsVoiceGender.MALE) palette.accentBlue else palette.accentPurple
            Surface(
                color = if (selected) accent.copy(alpha = if (palette.isDark) 0.20f else 0.14f) else palette.cardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) accent else palette.border
                ),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelectTtsGender(gender) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (selected) accent else palette.border)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${gender.label} Voice",
                        color = if (selected) accent else palette.textPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))

    Text(
        text = "CALL PERMISSIONS",
        color = palette.textMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))

    Surface(
        color = palette.cardElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (hasPermissions) palette.accentGreen.copy(alpha = 0.7f) else palette.border
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasPermissions) palette.accentGreen.copy(alpha = 0.18f)
                        else palette.accentAmber.copy(alpha = 0.18f)
                    )
            ) {
                Text(
                    text = if (hasPermissions) "✓" else "!",
                    color = if (hasPermissions) palette.accentGreen else palette.accentAmber,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (hasPermissions) "Camera & Microphone Ready" else "Camera & Mic Required",
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hasPermissions) {
                        "Your virtual camera & silent mic hook can join calls immediately."
                    } else {
                        "Needed so NoraAI can open live video & audio channels."
                    },
                    color = palette.textMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
            if (!hasPermissions) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = palette.accentCyan,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { onRequestPermissions() }
                ) {
                    Text(
                        text = "Grant",
                        color = Color(0xFF07131D),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HighlightPill(
    label: String,
    accent: Color,
    palette: AppPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = if (palette.isDark) 0.14f else 0.12f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun FeatureCard(
    badge: String,
    badgeColor: Color,
    title: String,
    body: String,
    palette: AppPalette
) {
    Surface(
        color = palette.cardElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(13.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeColor.copy(alpha = if (palette.isDark) 0.18f else 0.14f))
                    .border(1.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Text(
                    text = badge,
                    color = badgeColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = body,
                    color = palette.textSecondary,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun ThemeChoiceCard(
    title: String,
    subtitle: String,
    previewBg: Color,
    previewCard: Color,
    previewAccent: Color,
    selected: Boolean,
    palette: AppPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = palette.cardElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) palette.accentCyan else palette.border
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mini UI preview swatch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(previewBg)
                    .border(1.dp, palette.border.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(previewAccent)
                    )
                    Box(
                        modifier = Modifier
                            .height(10.dp)
                            .width(46.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(previewCard)
                    )
                }
                if (selected) {
                    Text(
                        text = "✓",
                        color = previewAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.align(Alignment.TopEnd)
                    )
                }
            }
            Text(
                text = title,
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = palette.textMuted,
                fontSize = 11.5.sp,
                lineHeight = 15.sp
            )
        }
    }
}
