package com.nuancetextcam.app

enum class CamSource(val jsValue: String, val badgeLabel: String, val buttonLabel: String) {
    TEXT("text", "TEXT", "Text"),
    MEDIA("media", "MEDIA", "Media"),
    FRONT("front", "FRONT", "Front"),
    BACK("back", "BACK", "Back");

    companion object {
        fun fromJs(value: String?): CamSource = when (value) {
            "media" -> MEDIA
            "front" -> FRONT
            "back" -> BACK
            else -> TEXT
        }
    }
}

enum class MediaKind(val jsValue: String) {
    NONE("none"),
    IMAGE("image"),
    VIDEO("video")
}

enum class AudioSource(val jsValue: String, val badgeLabel: String, val buttonLabel: String) {
    TTS("tts", "TTS", "Silent TTS"),
    BOTH("both", "BOTH", "Mic + TTS"),
    MIC("mic", "MIC", "Real Mic");

    fun speaksOnSend(): Boolean = this == TTS || this == BOTH

    companion object {
        fun fromJs(value: String?): AudioSource = when (value) {
            "both" -> BOTH
            "mic" -> MIC
            else -> TTS
        }
    }
}

enum class CardTheme(val jsValue: String, val label: String) {
    DARK("dark", "Dark"),
    LIGHT("light", "Light"),
    HIGH_CONTRAST("high_contrast", "Hi-Con");

    fun next(): CardTheme = when (this) {
        DARK -> LIGHT
        LIGHT -> HIGH_CONTRAST
        HIGH_CONTRAST -> DARK
    }

    companion object {
        fun fromJs(value: String?): CardTheme = when (value) {
            "light" -> LIGHT
            "high_contrast" -> HIGH_CONTRAST
            else -> DARK
        }
    }
}

enum class FontScale(val jsValue: String, val label: String) {
    AUTO("auto", "Auto"),
    SMALL("s", "S"),
    MEDIUM("m", "M"),
    LARGE("l", "L");

    fun next(): FontScale = when (this) {
        AUTO -> SMALL
        SMALL -> MEDIUM
        MEDIUM -> LARGE
        LARGE -> AUTO
    }

    companion object {
        fun fromJs(value: String?): FontScale = when (value) {
            "s" -> SMALL
            "m" -> MEDIUM
            "l" -> LARGE
            else -> AUTO
        }
    }
}

enum class TtsVoiceGender(val prefValue: String, val label: String) {
    MALE("male", "Male"),
    FEMALE("female", "Female");

    companion object {
        fun fromPref(value: String?): TtsVoiceGender = when (value) {
            "male" -> MALE
            else -> FEMALE
        }
    }
}

data class TextCamUiState(
    val source: CamSource = CamSource.TEXT,
    val audioSource: AudioSource = AudioSource.TTS,
    val ttsGender: TtsVoiceGender = TtsVoiceGender.FEMALE,
    val liveText: String = "",
    val draftText: String = "",
    val liveTypeMode: Boolean = false,
    val theme: CardTheme = CardTheme.DARK,
    val fontScale: FontScale = FontScale.AUTO,
    val mirror: Boolean = false,
    val mediaKind: MediaKind = MediaKind.NONE,
    val mediaLabel: String = "",
    val isVideoPlaying: Boolean = true,
    val videoAudioEnabled: Boolean = true,
    val videoLoopEnabled: Boolean = false,
    val isVideoAudioPlaying: Boolean = false,
    val mediaFillMode: Boolean = false,
    val isPanelExpanded: Boolean = false,
    val isStreamLive: Boolean = false,
    val isTtsSpeaking: Boolean = false,
    val isTypingDraft: Boolean = false,
    val autoWaitEnabled: Boolean = true,
    val appDarkMode: Boolean = true,
    val showOnboarding: Boolean = false,
    val txInfo: String = "",
    val hasPermissions: Boolean = true,
    val statusBanner: String? = null
)

val DEFAULT_QUICK_REPLIES = listOf(
    "Hi, I can't talk right now so I'm typing to you",
    "Look at what I'm showing you on my camera",
    "Yes",
    "No",
    "One second please",
    "Can you repeat that?",
    "Thanks!"
)
