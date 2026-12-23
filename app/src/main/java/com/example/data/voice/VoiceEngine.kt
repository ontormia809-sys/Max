package com.example.data.voice

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.BuildConfig
import com.example.domain.model.AppLanguage
import com.example.domain.model.VoiceEmotionStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "VoiceEngine"

enum class PlaybackState { IDLE, SYNTHESIZING, PLAYING, PAUSED }

class VoiceEngine(private val context: Context) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var mediaPlayer: MediaPlayer? = null
    private var speechRecognizer: SpeechRecognizer? = null

    private val _playbackState = MutableStateFlow(PlaybackState.IDLE)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _activeProvider = MutableStateFlow("Android TTS (Fallback)")
    val activeProvider: StateFlow<String> = _activeProvider.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _playbackState.value = PlaybackState.PLAYING
                    }
                    override fun onDone(utteranceId: String?) {
                        _playbackState.value = PlaybackState.IDLE
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _playbackState.value = PlaybackState.IDLE
                    }
                })
            }
        }
    }

    fun hasBengaliTtsVoice(): Boolean {
        val engine = tts ?: return false
        return try {
            val result = engine.isLanguageAvailable(Locale.forLanguageTag("bn-BD"))
            result >= TextToSpeech.LANG_AVAILABLE
        } catch (_: Exception) {
            false
        }
    }

    fun hasDirectElevenLabsKey(): Boolean =
        BuildConfig.ELEVENLABS_API_KEY.isNotBlank() && !BuildConfig.ELEVENLABS_API_KEY.startsWith("YOUR_")

    suspend fun speak(
        text: String,
        language: AppLanguage,
        emotionStyle: VoiceEmotionStyle,
        speed: Float,
        voiceId: String,
        backendBaseUrl: String
    ) {
        stopSpeaking()
        _lastError.value = null
        val cleaned = text.trim().take(2500)
        if (cleaned.isEmpty()) return

        val resolvedVoiceId = voiceId.ifBlank {
            BuildConfig.ELEVENLABS_VOICE_ID.takeUnless { it.startsWith("YOUR_") }.orEmpty()
        }
        val normalizedBackend = backendBaseUrl.trim().trimEnd('/')

        // 1. Prefer secure backend proxy if configured
        if (normalizedBackend.startsWith("https://") && resolvedVoiceId.isNotBlank()) {
            val audioFile = synthesizeViaBackend(normalizedBackend, cleaned, resolvedVoiceId, emotionStyle, speed)
            if (audioFile != null) {
                _activeProvider.value = "ElevenLabs (Secure Proxy)"
                playAudioFile(audioFile)
                return
            }
        }

        // 2. Prototype direct call only if configured via AI Studio Secrets (BuildConfig) — never logs key
        if (hasDirectElevenLabsKey() && resolvedVoiceId.isNotBlank()) {
            val audioFile = synthesizeDirectElevenLabs(cleaned, resolvedVoiceId, emotionStyle, speed)
            if (audioFile != null) {
                _activeProvider.value = "ElevenLabs Direct"
                playAudioFile(audioFile)
                return
            }
        }

        // 3. Always-available offline fallback: Android TextToSpeech
        _activeProvider.value = "Android TTS (${language.displayName})"
        speakWithAndroidTts(cleaned, language, speed)
    }

    private suspend fun synthesizeViaBackend(
        baseUrl: String,
        text: String,
        voiceId: String,
        emotion: VoiceEmotionStyle,
        speed: Float
    ): File? = withContext(Dispatchers.IO) {
        _playbackState.value = PlaybackState.SYNTHESIZING
        try {
            val payload = JSONObject().apply {
                put("text", text)
                put("voiceId", voiceId)
                put("emotion", emotion.apiKey)
                put("speed", speed.toDouble())
            }.toString()
            val backendToken = BuildConfig.MAX_BACKEND_TOKEN
                .takeUnless { it.isBlank() || it.startsWith("YOUR_") }
            val reqBuilder = Request.Builder()
                .url("$baseUrl/api/v1/voice/speak")
                .post(payload.toRequestBody("application/json".toMediaType()))
            if (backendToken != null) {
                reqBuilder.addHeader("Authorization", "Bearer $backendToken")
            }
            val req = reqBuilder.build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    _lastError.value = "Voice proxy returned HTTP ${resp.code}; using device TTS."
                    return@withContext null
                }
                val bytes = resp.body?.bytes() ?: return@withContext null
                val out = File(context.cacheDir, "max_voice_${System.currentTimeMillis()}.mp3")
                out.writeBytes(bytes)
                out
            }
        } catch (e: Exception) {
            Log.w(TAG, "Voice proxy synthesis failed; falling back to device TTS")
            _lastError.value = "Voice proxy unreachable; using device TTS."
            null
        }
    }

    private suspend fun synthesizeDirectElevenLabs(
        text: String,
        voiceId: String,
        emotion: VoiceEmotionStyle,
        speed: Float
    ): File? = withContext(Dispatchers.IO) {
        _playbackState.value = PlaybackState.SYNTHESIZING
        try {
            val voiceSettings = JSONObject().apply {
                val (stability, style) = when (emotion) {
                    VoiceEmotionStyle.HAPPY -> 0.35 to 0.65
                    VoiceEmotionStyle.EXCITED -> 0.28 to 0.75
                    VoiceEmotionStyle.CALM -> 0.72 to 0.20
                    VoiceEmotionStyle.GENTLE -> 0.68 to 0.35
                    VoiceEmotionStyle.CARING -> 0.60 to 0.45
                    VoiceEmotionStyle.SERIOUS -> 0.78 to 0.15
                    VoiceEmotionStyle.MOTIVATIONAL -> 0.40 to 0.70
                }
                put("stability", stability)
                put("similarity_boost", 0.78)
                put("style", style)
                put("use_speaker_boost", true)
                put("speed", speed.coerceIn(0.7f, 1.2f).toDouble())
            }
            val payload = JSONObject().apply {
                put("text", text)
                put("model_id", "eleven_multilingual_v2")
                put("voice_settings", voiceSettings)
            }.toString()

            val req = Request.Builder()
                .url("https://api.elevenlabs.io/v1/text-to-speech/$voiceId")
                .addHeader("xi-api-key", BuildConfig.ELEVENLABS_API_KEY)
                .addHeader("Accept", "audio/mpeg")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    _lastError.value = "ElevenLabs HTTP ${resp.code}; using device TTS."
                    return@withContext null
                }
                val bytes = resp.body?.bytes() ?: return@withContext null
                val out = File(context.cacheDir, "max_voice_${System.currentTimeMillis()}.mp3")
                out.writeBytes(bytes)
                out
            }
        } catch (_: Exception) {
            Log.w(TAG, "ElevenLabs direct request failed; falling back to device TTS")
            _lastError.value = "ElevenLabs unreachable; using device TTS."
            null
        }
    }

    private fun playAudioFile(file: File) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    _playbackState.value = PlaybackState.IDLE
                    file.delete()
                }
                setOnErrorListener { _, _, _ ->
                    _playbackState.value = PlaybackState.IDLE
                    file.delete()
                    true
                }
                prepare()
                start()
            }
            _playbackState.value = PlaybackState.PLAYING
        } catch (_: Exception) {
            _playbackState.value = PlaybackState.IDLE
            _lastError.value = "Unable to play synthesized audio."
        }
    }

    private fun speakWithAndroidTts(text: String, language: AppLanguage, speed: Float) {
        val engine = tts
        if (!ttsReady || engine == null) {
            _playbackState.value = PlaybackState.IDLE
            _lastError.value = "Device TTS is initializing. Please try again."
            return
        }
        val targetLocale = Locale.forLanguageTag(language.localeTag)
        val avail = engine.isLanguageAvailable(targetLocale)
        if (avail >= TextToSpeech.LANG_AVAILABLE) {
            engine.language = targetLocale
        } else {
            engine.language = Locale.US
        }
        engine.setSpeechRate(speed.coerceIn(0.6f, 1.5f))
        _playbackState.value = PlaybackState.PLAYING
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "max_tts_${System.currentTimeMillis()}")
    }

    fun pauseOrResume() {
        val mp = mediaPlayer
        if (mp != null) {
            if (mp.isPlaying) {
                mp.pause()
                _playbackState.value = PlaybackState.PAUSED
            } else {
                mp.start()
                _playbackState.value = PlaybackState.PLAYING
            }
        } else {
            stopSpeaking()
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
        _playbackState.value = PlaybackState.IDLE
    }

    fun startListening(
        language: AppLanguage,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition service is not available on this device.")
            return
        }
        stopListening()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                    _audioLevel.value = 0.2f
                }
                override fun onBeginningOfSpeech() {
                    _audioLevel.value = 0.6f
                }
                override fun onRmsChanged(rmsdB: Float) {
                    _audioLevel.value = ((rmsdB + 2f) / 12f).coerceIn(0.05f, 1f)
                }
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    _isListening.value = false
                    _audioLevel.value = 0f
                }
                override fun onError(error: Int) {
                    _isListening.value = false
                    _audioLevel.value = 0f
                    onError(
                        when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                            SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Please try again."
                            SpeechRecognizer.ERROR_NETWORK -> "Network error during recognition."
                            else -> "Voice input ended (code $error)."
                        }
                    )
                }
                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    _audioLevel.value = 0f
                    val match = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!match.isNullOrBlank()) {
                        onResult(match)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.localeTag)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        speechRecognizer?.destroy()
        speechRecognizer = null
        _isListening.value = false
        _audioLevel.value = 0f
    }

    fun release() {
        stopListening()
        stopSpeaking()
        tts?.shutdown()
        tts = null
    }
}
