package com.nuancetextcam.app

import android.content.Context

class PrefsManager(context: Context) {
    private val prefs = context.getSharedPreferences("nuance_textcam_prefs", Context.MODE_PRIVATE)

    var source: CamSource
        get() = CamSource.fromJs(prefs.getString(KEY_SOURCE, CamSource.TEXT.jsValue))
        set(value) = prefs.edit().putString(KEY_SOURCE, value.jsValue).apply()

    var audioSource: AudioSource
        get() = AudioSource.fromJs(prefs.getString(KEY_AUDIO_SOURCE, AudioSource.TTS.jsValue))
        set(value) = prefs.edit().putString(KEY_AUDIO_SOURCE, value.jsValue).apply()

    var theme: CardTheme
        get() = CardTheme.fromJs(prefs.getString(KEY_THEME, CardTheme.DARK.jsValue))
        set(value) = prefs.edit().putString(KEY_THEME, value.jsValue).apply()

    var fontScale: FontScale
        get() = FontScale.fromJs(prefs.getString(KEY_FONT_SCALE, FontScale.AUTO.jsValue))
        set(value) = prefs.edit().putString(KEY_FONT_SCALE, value.jsValue).apply()

    var mirror: Boolean
        get() = prefs.getBoolean(KEY_MIRROR, false)
        set(value) = prefs.edit().putBoolean(KEY_MIRROR, value).apply()

    var liveTypeMode: Boolean
        get() = prefs.getBoolean(KEY_LIVE_TYPE, false)
        set(value) = prefs.edit().putBoolean(KEY_LIVE_TYPE, value).apply()

    var videoAudioEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIDEO_AUDIO, true)
        set(value) = prefs.edit().putBoolean(KEY_VIDEO_AUDIO, value).apply()

    var autoWaitEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_WAIT, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_WAIT, value).apply()

    var appDarkMode: Boolean
        get() = prefs.getBoolean(KEY_APP_DARK_MODE, true)
        set(value) = prefs.edit().putBoolean(KEY_APP_DARK_MODE, value).apply()

    var onboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()

    var ttsGender: TtsVoiceGender
        get() = TtsVoiceGender.fromPref(prefs.getString(KEY_TTS_GENDER, TtsVoiceGender.FEMALE.prefValue))
        set(value) = prefs.edit().putString(KEY_TTS_GENDER, value.prefValue).apply()

    companion object {
        private const val KEY_SOURCE = "cam_source"
        private const val KEY_AUDIO_SOURCE = "audio_source"
        private const val KEY_THEME = "card_theme"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_MIRROR = "mirror"
        private const val KEY_LIVE_TYPE = "live_type_mode"
        private const val KEY_VIDEO_AUDIO = "video_audio_enabled"
        private const val KEY_AUTO_WAIT = "auto_wait_enabled"
        private const val KEY_APP_DARK_MODE = "app_dark_mode"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_TTS_GENDER = "tts_voice_gender"
    }
}
