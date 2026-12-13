package com.nuancetextcam.app

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Base64
import android.util.Log
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * Synthesizes text silently to a temporary WAV file using Android's offline TextToSpeech engine
 * (with selectable Male or Female voice) and returns the Base64-encoded WAV audio so WebView can
 * inject it directly into WebRTC without playing any sound through the device speaker.
 */
class TtsSynthesizer(
    private val context: Context,
    initialGender: TtsVoiceGender = TtsVoiceGender.FEMALE,
    private val onAudioReady: (utteranceId: String, wavBase64: String) -> Unit,
    private val onError: (String) -> Unit
) {
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val pendingFiles = ConcurrentHashMap<String, File>()

    @Volatile
    private var isReady = false

    @Volatile
    private var currentGender: TtsVoiceGender = initialGender

    @Volatile
    private var pendingText: String? = null

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val langResult = engine.setLanguage(Locale.US)
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.getDefault())
                }
                engine.setSpeechRate(1.0f)
                engine.setPitch(1.0f)

                logAvailableEnglishVoices(engine)
                applyVoiceGender(engine, currentGender)

                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == null) return
                        val outFile = pendingFiles.remove(utteranceId) ?: return
                        ioExecutor.execute {
                            try {
                                if (outFile.exists() && outFile.length() > 44) {
                                    val bytes = outFile.readBytes()
                                    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                    Log.i(TAG, "TTS synthesized utterance=$utteranceId gender=$currentGender bytes=${bytes.size}")
                                    mainHandler.post { onAudioReady(utteranceId, b64) }
                                } else {
                                    mainHandler.post { onError("TTS produced empty audio") }
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Failed reading TTS wav", e)
                                mainHandler.post { onError("TTS read error: ${e.message}") }
                            } finally {
                                runCatching { outFile.delete() }
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        handleTtsError(utteranceId, "TTS synthesis failed")
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        handleTtsError(utteranceId, "TTS synthesis error ($errorCode)")
                    }
                })
                isReady = true
                Log.i(TAG, "Android TextToSpeech initialized successfully (gender=$currentGender)")
                pendingText?.let { queued ->
                    pendingText = null
                    synthesize(queued)
                }
            } else {
                Log.e(TAG, "TextToSpeech init failed with status=$status")
                mainHandler.post { onError("System TTS engine unavailable (status=$status)") }
            }
        }
    }

    fun setVoiceGender(gender: TtsVoiceGender) {
        currentGender = gender
        val engine = tts
        if (isReady && engine != null) {
            applyVoiceGender(engine, gender)
        }
    }

    private fun logAvailableEnglishVoices(engine: TextToSpeech) {
        try {
            val enVoices = engine.voices
                ?.filter { it.locale?.language.equals("en", ignoreCase = true) }
                ?.filter { v ->
                    v.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
                }
                ?.sortedBy { it.name }
                ?: emptyList()
            val summary = enVoices.take(24).joinToString(", ") { v ->
                val locTag = if (v.isNetworkConnectionRequired) "net" else "loc"
                "${v.name}($locTag)"
            }
            Log.i(TAG, "Installed English TTS voices (${enVoices.size}): $summary")
        } catch (e: Exception) {
            Log.w(TAG, "Failed listing TTS voices: ${e.message}")
        }
    }

    private fun applyVoiceGender(engine: TextToSpeech, gender: TtsVoiceGender) {
        try {
            val allVoices = engine.voices ?: emptySet()
            val installedEn = allVoices.filter { v ->
                v.locale?.language.equals("en", ignoreCase = true) &&
                    v.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
            }

            val bestVoice = pickBestVoice(installedEn, gender)
            if (bestVoice != null) {
                val res = engine.setVoice(bestVoice)
                engine.setPitch(1.0f)
                Log.i(
                    TAG,
                    "Selected TTS voice for $gender: ${bestVoice.name} (locale=${bestVoice.locale}, net=${bestVoice.isNetworkConnectionRequired}, res=$res)"
                )
            } else {
                // Fallback if only a single neutral/opposite voice exists on this device
                engine.setLanguage(Locale.US)
                val fallbackPitch = if (gender == TtsVoiceGender.MALE) 0.78f else 1.15f
                engine.setPitch(fallbackPitch)
                Log.w(TAG, "No distinct $gender voice found in ${installedEn.size} EN voices; using pitch fallback=$fallbackPitch")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Voice selection error for $gender: ${e.message}")
            engine.setPitch(if (gender == TtsVoiceGender.MALE) 0.80f else 1.12f)
        }
    }

    private fun pickBestVoice(voices: List<Voice>, gender: TtsVoiceGender): Voice? {
        if (voices.isEmpty()) return null

        val preferredCodes = if (gender == TtsVoiceGender.MALE) {
            MALE_PREFERRED_CODES
        } else {
            FEMALE_PREFERRED_CODES
        }

        var best: Voice? = null
        var bestScore = Int.MIN_VALUE

        for (v in voices) {
            val lower = v.name.lowercase(Locale.ROOT)
            val matchedRank = matchGenderRank(lower, v.features, gender, preferredCodes)
            if (matchedRank < 0) continue

            var score = 0
            // Strongly prefer offline local voices so synthesis is instant and works without network
            if (!v.isNetworkConnectionRequired && !lower.contains("network")) {
                score += 1000
            }
            // Prefer en-US first, then en-GB / en-AU / other English
            val country = v.locale?.country?.uppercase(Locale.ROOT) ?: ""
            when (country) {
                "US" -> score += 300
                "GB" -> score += 180
                "AU" -> score += 140
                "IN" -> score += 100
                else -> score += 60
            }
            // Prefer higher quality voices
            score += (v.quality / 20)
            // Preferred code rank bonus (lower index = higher priority)
            score += (100 - matchedRank * 5).coerceAtLeast(0)

            if (score > bestScore) {
                bestScore = score
                best = v
            }
        }
        return best
    }

    private fun matchGenderRank(
        lowerName: String,
        features: Set<String>?,
        gender: TtsVoiceGender,
        preferredCodes: List<String>
    ): Int {
        // 1. Check explicit preferred Google TTS voice codes (e.g. "-iom-", "-tpd-", "-tpf-", "-iog-")
        preferredCodes.forEachIndexed { index, token ->
            if (lowerName.contains(token)) return index
        }

        // 2. Check explicit engine gender metadata in voice name or features
        val allTokens = buildString {
            append(lowerName)
            if (!features.isNullOrEmpty()) {
                append(' ')
                append(features.joinToString(" ").lowercase(Locale.ROOT))
            }
        }
        val hasFemaleWord = allTokens.contains("female")
        val hasMaleWord = allTokens.contains("male") && !hasFemaleWord

        return when (gender) {
            TtsVoiceGender.MALE -> if (hasMaleWord) preferredCodes.size else -1
            TtsVoiceGender.FEMALE -> if (hasFemaleWord) preferredCodes.size else -1
        }
    }

    private fun handleTtsError(utteranceId: String?, msg: String) {
        if (utteranceId != null) {
            pendingFiles.remove(utteranceId)?.let { runCatching { it.delete() } }
        }
        Log.e(TAG, msg)
        mainHandler.post { onError(msg) }
    }

    fun synthesize(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return

        if (!isReady) {
            pendingText = cleaned
            return
        }

        val engine = tts ?: return
        val utteranceId = "ntc_" + UUID.randomUUID().toString().take(8)
        val outFile = File(context.cacheDir, "$utteranceId.wav")
        pendingFiles[utteranceId] = outFile

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }

        val res = engine.synthesizeToFile(cleaned, params, outFile, utteranceId)
        if (res != TextToSpeech.SUCCESS) {
            pendingFiles.remove(utteranceId)
            runCatching { outFile.delete() }
            mainHandler.post { onError("TTS synthesizeToFile failed (code=$res)") }
        }
    }

    fun shutdown() {
        isReady = false
        pendingFiles.values.forEach { runCatching { it.delete() } }
        pendingFiles.clear()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ioExecutor.shutdownNow()
    }

    companion object {
        private const val TAG = "NuanceTextCam"

        // Verified Google Speech Services English male voice model tokens (highest quality first)
        private val MALE_PREFERRED_CODES = listOf(
            "-iom-", "-tpd-", "-iol-", "-sfb-", "-bom-",
            "-rjs-", "-gbb-", "-gbd-",
            "-aub-", "-aud-",
            "-end-", "-ene-", "-cxc-", "-cxx-"
        )

        // Verified Google Speech Services English female voice model tokens (highest quality first)
        private val FEMALE_PREFERRED_CODES = listOf(
            "-tpf-", "-iog-", "-sfg-", "-tpc-", "-iob-", "-sfh-",
            "-gba-", "-gbc-", "-gbg-",
            "-aua-", "-auc-",
            "-ena-", "-enc-", "-ahp-"
        )
    }
}
