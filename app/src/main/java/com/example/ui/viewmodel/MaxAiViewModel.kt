package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.MaxAiApplication
import com.example.data.ai.CommandRouter
import com.example.data.ai.EmotionEngine
import com.example.data.ai.GeminiBrain
import com.example.data.local.CapturedNotificationEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.MacroEntity
import com.example.data.local.MemoryEntity
import com.example.data.local.MessageEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.SecureTokenStore
import com.example.data.voice.PlaybackState
import com.example.data.voice.VoiceEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.AssistantPreferences
import com.example.domain.model.BackgroundMode
import com.example.domain.model.DiagnosticItem
import com.example.domain.model.DiagnosticStatus
import com.example.domain.model.EmotionSignal
import com.example.domain.model.EmotionalProfile
import com.example.domain.model.GeminiModelOption
import com.example.domain.model.InteractionMode
import com.example.domain.model.PendingToolAction
import com.example.domain.model.PersonalityPreset
import com.example.domain.model.ToolExecutionResult
import com.example.services.AndroidToolExecutor
import com.example.services.CompatibilityHelper
import com.example.services.MaxAccessibilityService
import com.example.services.MaxAssistantForegroundService
import com.example.services.MaxNotificationListenerService
import com.example.services.NetworkMonitor
import com.example.services.ReminderWorker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "MaxAiViewModel"

sealed interface ImageGenState {
    data object Idle : ImageGenState
    data object Loading : ImageGenState
    data class Success(val bitmap: Bitmap, val prompt: String) : ImageGenState
    data class Error(val message: String) : ImageGenState
}

sealed interface ApiTestState {
    data object Idle : ApiTestState
    data object Testing : ApiTestState
    data class Success(val message: String) : ApiTestState
    data class Error(val message: String) : ApiTestState
}

class MaxAiViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MaxAiApplication
    private val repository = app.repository
    private val prefsRepo = app.preferences
    private val geminiBrain = GeminiBrain()
    private val voiceEngine = VoiceEngine(application)
    private val secureTokenStore = SecureTokenStore(application)
    private val toolExecutor = AndroidToolExecutor(application)
    private val networkMonitor = NetworkMonitor(application)

    // Simple client-side rate limiter (max 20 requests / 60s)
    private val requestTimestamps = ArrayDeque<Long>()

    val preferences: StateFlow<AssistantPreferences> = prefsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, AssistantPreferences())

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.Eagerly, networkMonitor.isCurrentlyOnline())

    val recentConversations: StateFlow<List<ConversationEntity>> =
        repository.observeRecentConversations(5)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allConversations: StateFlow<List<ConversationEntity>> =
        repository.observeConversations()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<MemoryEntity>> =
        repository.observeMemories()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> =
        repository.observeNotes()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> =
        repository.observeReminders()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val macros: StateFlow<List<MacroEntity>> =
        repository.observeMacros()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<CapturedNotificationEntity>> =
        repository.observeCapturedNotifications()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val serviceRunning: StateFlow<Boolean> = MaxAssistantForegroundService.isRunning
    val serviceModeLabel: StateFlow<String> = MaxAssistantForegroundService.activeModeLabel

    val playbackState: StateFlow<PlaybackState> = voiceEngine.playbackState
    val activeVoiceProvider: StateFlow<String> = voiceEngine.activeProvider
    val isListening: StateFlow<Boolean> = voiceEngine.isListening
    val audioLevel: StateFlow<Float> = voiceEngine.audioLevel
    val voiceError: StateFlow<String?> = voiceEngine.lastError

    private val _activeConversationId = MutableStateFlow<Long?>(null)
    val activeConversationId: StateFlow<Long?> = _activeConversationId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<MessageEntity>> = _activeConversationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _streamingReply = MutableStateFlow("")
    val streamingReply: StateFlow<String> = _streamingReply.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _pendingTool = MutableStateFlow<PendingToolAction?>(null)
    val pendingTool: StateFlow<PendingToolAction?> = _pendingTool.asStateFlow()

    private val _lastToolResult = MutableStateFlow<ToolExecutionResult?>(null)
    val lastToolResult: StateFlow<ToolExecutionResult?> = _lastToolResult.asStateFlow()

    private val _attachedImage = MutableStateFlow<Bitmap?>(null)
    val attachedImage: StateFlow<Bitmap?> = _attachedImage.asStateFlow()

    private val _lastDetectedEmotion = MutableStateFlow(EmotionSignal.NEUTRAL)
    val lastDetectedEmotion: StateFlow<EmotionSignal> = _lastDetectedEmotion.asStateFlow()

    private val _imageGenState = MutableStateFlow<ImageGenState>(ImageGenState.Idle)
    val imageGenState: StateFlow<ImageGenState> = _imageGenState.asStateFlow()

    private val _apiTestState = MutableStateFlow<ApiTestState>(ApiTestState.Idle)
    val apiTestState: StateFlow<ApiTestState> = _apiTestState.asStateFlow()

    private val _backendTestState = MutableStateFlow<ApiTestState>(ApiTestState.Idle)
    val backendTestState: StateFlow<ApiTestState> = _backendTestState.asStateFlow()

    private val _hasRuntimeBackendToken = MutableStateFlow(secureTokenStore.hasBackendToken())
    val hasRuntimeBackendToken: StateFlow<Boolean> = _hasRuntimeBackendToken.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _diagnostics = MutableStateFlow<List<DiagnosticItem>>(emptyList())
    val diagnostics: StateFlow<List<DiagnosticItem>> = _diagnostics.asStateFlow()

    init {
        refreshDiagnostics()
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun clearChatError() {
        _chatError.value = null
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(true)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setInteractionMode(mode: InteractionMode) {
        viewModelScope.launch {
            prefsRepo.setInteractionMode(mode)
            if (mode == InteractionMode.TEXT_ONLY) {
                voiceEngine.stopListening()
                voiceEngine.stopSpeaking()
            }
        }
    }

    fun setModel(model: GeminiModelOption) {
        viewModelScope.launch { prefsRepo.setModel(model) }
    }

    fun saveApiConfig(
        voiceId: String,
        backendUrl: String,
        homeAssistantUrl: String,
        backendToken: String = ""
    ) {
        viewModelScope.launch {
            if (backendToken.isNotBlank()) {
                secureTokenStore.saveBackendToken(backendToken)
                _hasRuntimeBackendToken.value = secureTokenStore.hasBackendToken()
            }
            prefsRepo.setApiConfig(voiceId, backendUrl, homeAssistantUrl)
            _bannerMessage.value = if (backendToken.isNotBlank()) {
                "API configuration saved. Backend token encrypted in Android Keystore."
            } else {
                "API configuration saved."
            }
            refreshDiagnostics()
        }
    }

    fun clearBackendToken() {
        secureTokenStore.clearBackendToken()
        _hasRuntimeBackendToken.value = false
        _bannerMessage.value = "Stored backend token cleared."
        refreshDiagnostics()
    }

    fun setVoiceSpeed(speed: Float) {
        viewModelScope.launch { prefsRepo.setVoiceSpeed(speed) }
    }

    fun selectPersonality(preset: PersonalityPreset) {
        viewModelScope.launch {
            prefsRepo.setPersonality(preset)
            _bannerMessage.value = "Switched personality to ${preset.title}."
        }
    }

    fun updateEmotionalProfile(profile: EmotionalProfile) {
        viewModelScope.launch {
            prefsRepo.updateEmotionalProfile(profile)
            ReminderWorker.setDailyCheckInEnabled(app, profile.dailyCheckInEnabled)
        }
    }

    fun toggleCompanionMode(enabled: Boolean) {
        val current = preferences.value.emotionalProfile
        updateEmotionalProfile(current.copy(companionModeEnabled = enabled))
    }

    fun updateBackgroundConfig(
        enabled: Boolean,
        voiceBg: Boolean,
        startAfterBoot: Boolean,
        mode: BackgroundMode
    ) {
        viewModelScope.launch {
            prefsRepo.setBackgroundConfig(enabled, voiceBg, startAfterBoot, mode)
            if (enabled) {
                MaxAssistantForegroundService.start(app, voiceMode = voiceBg)
            } else {
                MaxAssistantForegroundService.stop(app)
            }
            _bannerMessage.value = if (enabled) "Background Assistant enabled." else "Background Assistant stopped."
            refreshDiagnostics()
        }
    }

    fun startNewConversation(isCompanion: Boolean = false) {
        viewModelScope.launch {
            val title = if (isCompanion) "Companion Session" else "New Chat"
            val id = repository.createConversation(title, preferences.value.language.code, isCompanion)
            _activeConversationId.value = id
            _chatError.value = null
            _pendingTool.value = null
        }
    }

    fun openConversation(id: Long) {
        _activeConversationId.value = id
        _chatError.value = null
        _pendingTool.value = null
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_activeConversationId.value == id) {
                _activeConversationId.value = null
            }
        }
    }

    fun attachImageFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                app.contentResolver.openInputStream(uri)?.use { stream ->
                    val raw = BitmapFactory.decodeStream(stream)
                    if (raw != null) {
                        // Scale down to keep inline multimodal payloads fast and well under 20MB
                        val maxDim = 1024
                        val scale = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height, 1f)
                        val scaled = if (scale < 1f) {
                            Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
                        } else raw
                        _attachedImage.value = scaled
                    }
                }
            }.onFailure {
                _bannerMessage.value = "Could not load selected image."
            }
        }
    }

    fun attachBitmap(bitmap: Bitmap) {
        val maxDim = 1024
        val scale = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
        _attachedImage.value = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        } else bitmap
        _bannerMessage.value = "Captured image attached for Gemini Vision."
    }

    fun clearAttachedImage() {
        _attachedImage.value = null
    }

    private fun checkRateLimit(): Boolean {
        val now = System.currentTimeMillis()
        while (requestTimestamps.isNotEmpty() && now - requestTimestamps.first() > 60_000L) {
            requestTimestamps.removeFirst()
        }
        if (requestTimestamps.size >= 20) return false
        requestTimestamps.addLast(now)
        return true
    }

    fun sendMessage(rawText: String, isCompanion: Boolean = false) {
        val prompt = rawText.trim()
        val image = _attachedImage.value
        if (prompt.isEmpty() && image == null) return
        if (_isGenerating.value) return

        val effectivePrompt = prompt.ifEmpty { "Analyze this attached image and explain what you see." }
        _attachedImage.value = null
        _chatError.value = null

        viewModelScope.launch {
            val prefs = preferences.value
            val convId = _activeConversationId.value ?: repository.createConversation(
                title = effectivePrompt.take(40),
                languageCode = prefs.language.code,
                isCompanion = isCompanion || prefs.emotionalProfile.companionModeEnabled
            ).also { _activeConversationId.value = it }

            val detectedLang = EmotionEngine.detectLanguage(effectivePrompt, prefs.language)
            val detectedEmotion = EmotionEngine.detectEmotionSignal(effectivePrompt)
            _lastDetectedEmotion.value = detectedEmotion

            val existingMessages = repository.getMessagesOnce(convId)
            if (existingMessages.isEmpty()) {
                repository.updateConversationTitle(convId, effectivePrompt.take(42))
            }

            repository.addMessage(
                conversationId = convId,
                role = "user",
                content = if (image != null) "[Image attached] $effectivePrompt" else effectivePrompt,
                emotionTag = detectedEmotion.label,
                isOffline = !isOnline.value
            )

            // 1. Check validated local/offline command routing first
            val localAction = CommandRouter.routeOfflineCommand(effectivePrompt)
            if (localAction != null) {
                when (localAction.toolId) {
                    "read_notifications" -> {
                        val items = notifications.value.take(5)
                        val summary = if (items.isEmpty()) {
                            "No captured notifications yet. Enable Notification Access in Permission Center to let MAX AI summarize alerts."
                        } else {
                            "Recent notifications:\n" + items.joinToString("\n") { "• ${it.appLabel}: ${it.title} — ${it.text}" }
                        }
                        repository.addMessage(convId, "assistant", summary, toolSummary = "Notifications Module", isOffline = true)
                        if (prefs.interactionMode != InteractionMode.TEXT_ONLY && items.isNotEmpty()) {
                            speakText(summary, EmotionSignal.NEUTRAL)
                        }
                        return@launch
                    }
                    "sleep_mode" -> {
                        sleepMaxAi()
                        repository.addMessage(
                            convId,
                            "assistant",
                            "Going to sleep now. Voice playback and listening stopped. Tap the mic anytime to wake me.",
                            toolSummary = "Sleep Mode",
                            isOffline = true
                        )
                        return@launch
                    }
                    "remember_fact" -> {
                        val fact = localAction.parameter.trim()
                        repository.addMemory("preference", fact.take(36), fact)
                        repository.addMessage(
                            convId,
                            "assistant",
                            "Saved to your local long-term memory: \"$fact\"",
                            toolSummary = "Memory Saved",
                            isOffline = true
                        )
                        return@launch
                    }
                    "read_screen" -> {
                        val screenText = MaxAccessibilityService.readVisibleScreenText()
                        if (screenText.isBlank()) {
                            val enabled = MaxAccessibilityService.isEnabledInSettings(app)
                            val msg = if (enabled) {
                                "No readable text found on the active screen right now."
                            } else {
                                "Enable MAX AI Phone Control in Accessibility Settings to read what's on your screen."
                            }
                            repository.addMessage(convId, "assistant", msg, toolSummary = "Screen Reader", isOffline = true)
                            return@launch
                        }
                        if (!isOnline.value) {
                            repository.addMessage(convId, "assistant", "Visible screen text:\n$screenText", toolSummary = "Screen Reader", isOffline = true)
                            return@launch
                        }
                        // Fall through to Gemini with screen context attached
                        _isGenerating.value = true
                        _streamingReply.value = ""
                        try {
                            val systemPrompt = EmotionEngine.buildSystemInstruction(
                                profile = prefs.emotionalProfile,
                                language = detectedLang,
                                emotionHint = detectedEmotion,
                                memories = emptyList(),
                                isCompanionMode = false
                            )
                            val fullReply = geminiBrain.streamChat(
                                modelOption = prefs.selectedModel,
                                systemInstruction = systemPrompt,
                                history = existingMessages,
                                userMessage = "Summarize and answer the user's request based on this active screen text:\n$screenText\n\nUser request: $effectivePrompt",
                                attachedImage = image,
                                onPartial = { partial -> _streamingReply.value = partial }
                            )
                            if (fullReply.isNotBlank()) {
                                repository.addMessage(convId, "assistant", fullReply.trim(), toolSummary = "Screen + AI Vision")
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            _chatError.value = e.localizedMessage ?: "Failed to analyze screen text."
                        } finally {
                            _isGenerating.value = false
                            _streamingReply.value = ""
                        }
                        return@launch
                    }
                }

                if (localAction.requiresConfirmation) {
                    _pendingTool.value = localAction
                    repository.addMessage(
                        convId,
                        "assistant",
                        "I prepared **${localAction.title}** (${localAction.description}). Tap Confirm below to execute.",
                        toolSummary = localAction.title,
                        isOffline = !isOnline.value
                    )
                    return@launch
                } else {
                    val result = toolExecutor.execute(localAction, prefs.homeAssistantUrl)
                    _lastToolResult.value = result
                    repository.addMessage(
                        convId,
                        "assistant",
                        result.message,
                        toolSummary = localAction.title,
                        isOffline = result.offlineExecuted
                    )
                    return@launch
                }
            }

            // 2. If offline, be transparent — do not pretend cloud AI works offline
            if (!isOnline.value) {
                repository.addMessage(
                    convId,
                    "assistant",
                    "You are currently offline. Cloud Gemini reasoning requires internet, but local tools work right now: try 'Turn on flashlight', 'Set alarm for 7 AM', 'Open settings', or save notes and reminders.",
                    isOffline = true
                )
                return@launch
            }

            if (!checkRateLimit()) {
                _chatError.value = "Rate limit reached (20 requests/min). Please pause briefly before sending again."
                return@launch
            }

            // 3. Call Gemini via Firebase AI Logic with streaming + split-timeout failover
            _isGenerating.value = true
            _streamingReply.value = ""
            try {
                val topMemories = if (prefs.emotionalProfile.emotionalMemoryEnabled) {
                    repository.getTopMemories(8)
                } else emptyList()

                val systemPrompt = EmotionEngine.buildSystemInstruction(
                    profile = prefs.emotionalProfile,
                    language = detectedLang,
                    emotionHint = detectedEmotion,
                    memories = topMemories,
                    isCompanionMode = isCompanion
                )

                val fullReply = geminiBrain.streamChat(
                    modelOption = prefs.selectedModel,
                    systemInstruction = systemPrompt,
                    history = existingMessages,
                    userMessage = effectivePrompt,
                    attachedImage = image,
                    onPartial = { partial ->
                        _streamingReply.value = partial
                    }
                )

                val finalReply = fullReply.trim()
                if (finalReply.isNotEmpty()) {
                    repository.addMessage(
                        conversationId = convId,
                        role = "assistant",
                        content = finalReply,
                        emotionTag = EmotionEngine.recommendedVoiceStyle(detectedEmotion, prefs.emotionalProfile.voiceStyle).label
                    )
                    if (prefs.interactionMode == InteractionMode.VOICE_FIRST) {
                        speakText(finalReply, detectedEmotion)
                    }
                } else {
                    _chatError.value = "Gemini returned an empty response. Please retry."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out", e)
                _chatError.value = "AI response timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat failed", e)
                _chatError.value = e.localizedMessage ?: "Unable to reach Gemini via Firebase AI Logic."
            } finally {
                _isGenerating.value = false
                _streamingReply.value = ""
            }
        }
    }

    fun confirmPendingTool() {
        val action = _pendingTool.value ?: return
        _pendingTool.value = null
        val result = toolExecutor.execute(action, preferences.value.homeAssistantUrl)
        _lastToolResult.value = result
        viewModelScope.launch {
            _activeConversationId.value?.let { convId ->
                repository.addMessage(convId, "assistant", result.message, toolSummary = action.title, isOffline = result.offlineExecuted)
            }
        }
    }

    fun dismissPendingTool() {
        _pendingTool.value = null
        _bannerMessage.value = "Action cancelled."
    }

    fun correctEmotion(messageId: Long, corrected: EmotionSignal) {
        viewModelScope.launch {
            repository.correctMessageEmotion(messageId, corrected.label)
            _lastDetectedEmotion.value = corrected
            _bannerMessage.value = "Emotion updated to ${corrected.label}. Thanks for guiding me!"
        }
    }

    fun speakText(text: String, emotionHint: EmotionSignal = _lastDetectedEmotion.value) {
        viewModelScope.launch {
            val prefs = preferences.value
            val style = EmotionEngine.recommendedVoiceStyle(emotionHint, prefs.emotionalProfile.voiceStyle)
            val lang = EmotionEngine.detectLanguage(text, prefs.language)
            voiceEngine.speak(
                text = text,
                language = lang,
                emotionStyle = style,
                speed = prefs.voiceSpeed,
                voiceId = prefs.elevenLabsVoiceId,
                backendBaseUrl = prefs.backendBaseUrl,
                backendToken = secureTokenStore.getBackendToken()
            )
        }
    }

    fun pauseOrResumeVoice() = voiceEngine.pauseOrResume()
    fun stopVoice() = voiceEngine.stopSpeaking()

    fun startVoiceListening(onTranscript: (String) -> Unit) {
        voiceEngine.startListening(
            language = preferences.value.language,
            onResult = onTranscript,
            onError = { err -> _bannerMessage.value = err }
        )
    }

    fun stopVoiceListening() = voiceEngine.stopListening()

    fun runDirectTool(action: PendingToolAction) {
        val res = toolExecutor.execute(action, preferences.value.homeAssistantUrl)
        _lastToolResult.value = res
        _bannerMessage.value = res.message
    }

    fun sleepMaxAi() {
        voiceEngine.stopListening()
        voiceEngine.stopSpeaking()
        if (serviceRunning.value) {
            MaxAssistantForegroundService.stop(app)
        }
        _bannerMessage.value = "MAX AI is sleeping. Voice & listening stopped."
    }

    fun readNotificationsAloud() {
        val items = notifications.value.take(5)
        if (items.isEmpty()) {
            _bannerMessage.value = "No captured notifications yet. Enable Notification Access first."
            return
        }
        val speech = items.joinToString(". ") { "${it.appLabel}: ${it.title}. ${it.text}" }
        speakText("You have ${items.size} recent notifications. $speech", EmotionSignal.NEUTRAL)
        _bannerMessage.value = "Reading ${items.size} notifications aloud."
    }

    fun runMacro(macro: MacroEntity) {
        val battery = CompatibilityHelper.getBatteryPercent(app)
        val batteryMsg = if (battery >= 0) "Battery $battery%" else "Battery checked"
        val stepsText = macro.stepsSummary.ifBlank { "Routine triggered" }
        _bannerMessage.value = "Running \"${macro.name}\": $batteryMsg • $stepsText"
        val pendingCount = reminders.value.count { !it.isCompleted }
        val briefing = "Running ${macro.name}. $batteryMsg. You have $pendingCount active reminders."
        if (preferences.value.interactionMode != InteractionMode.TEXT_ONLY) {
            speakText(briefing, EmotionSignal.MOTIVATED)
        }
    }

    fun readScreenToChat() {
        sendMessage("What's on my screen?")
    }

    fun exportPdf(title: String, body: String) {
        val res = toolExecutor.exportAndSharePdf(title, body)
        _bannerMessage.value = res.message
    }

    fun exportWordDoc(title: String, body: String) {
        val res = toolExecutor.exportAndShareWordDoc(title, body)
        _bannerMessage.value = res.message
    }

    fun exportExcelCsv(title: String, body: String) {
        val res = toolExecutor.exportAndShareExcelCsv(title, body)
        _bannerMessage.value = res.message
    }

    fun exportSlidesHtml(title: String, body: String) {
        val res = toolExecutor.exportAndShareSlidesHtml(title, body)
        _bannerMessage.value = res.message
    }

    fun exportText(fileName: String, content: String, mimeType: String = "text/plain") {
        val res = toolExecutor.exportAndShareTextFile(fileName, content, mimeType)
        _bannerMessage.value = res.message
    }

    fun addMemory(category: String, title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.addMemory(category, title.trim(), content.trim())
            _bannerMessage.value = "Memory saved locally."
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch { repository.deleteMemory(id) }
    }

    fun addNote(title: String, body: String, category: String = "general") {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addNote(title.trim(), body.trim(), category)
            _bannerMessage.value = "Note saved offline."
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { repository.deleteNote(id) }
    }

    fun addReminder(title: String, message: String, delayMinutes: Int, speakAloud: Boolean) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val delayMs = delayMinutes.coerceAtLeast(1) * 60_000L
            val triggerAt = System.currentTimeMillis() + delayMs
            val id = repository.addReminder(title.trim(), message.trim(), triggerAt, speakAloud)
            ReminderWorker.scheduleReminder(app, id, title.trim(), message.trim(), delayMs)
            _bannerMessage.value = "Reminder scheduled in $delayMinutes min."
        }
    }

    fun toggleReminderDone(id: Long, done: Boolean) {
        viewModelScope.launch { repository.setReminderCompleted(id, done) }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch { repository.deleteReminder(id) }
    }

    fun addMacro(name: String, triggerPhrase: String, stepsSummary: String, actionType: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addMacro(name.trim(), triggerPhrase.trim(), stepsSummary.trim(), actionType)
            _bannerMessage.value = "Macro \"$name\" created."
        }
    }

    fun deleteMacro(id: Long) {
        viewModelScope.launch { repository.deleteMacro(id) }
    }

    fun generateAiImage(prompt: String) {
        if (prompt.isBlank()) return
        if (!isOnline.value) {
            _imageGenState.value = ImageGenState.Error("Internet connection required for AI image generation.")
            return
        }
        viewModelScope.launch {
            _imageGenState.value = ImageGenState.Loading
            try {
                val bmp = geminiBrain.generateImage(prompt.trim())
                if (bmp != null) {
                    _imageGenState.value = ImageGenState.Success(bmp, prompt.trim())
                } else {
                    _imageGenState.value = ImageGenState.Error("No image was returned by the model.")
                }
            } catch (e: TimeoutCancellationException) {
                _imageGenState.value = ImageGenState.Error("Image generation timed out after 60 seconds.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageGenState.value = ImageGenState.Error(
                    e.localizedMessage ?: "Image generation failed (note: requires Firebase Blaze plan)."
                )
            }
        }
    }

    fun testGeminiConnection() {
        if (!isOnline.value) {
            _apiTestState.value = ApiTestState.Error("Device is offline.")
            return
        }
        viewModelScope.launch {
            _apiTestState.value = ApiTestState.Testing
            try {
                val reply = geminiBrain.testConnection(preferences.value.selectedModel)
                _apiTestState.value = ApiTestState.Success("${preferences.value.selectedModel.modelId}: $reply")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _apiTestState.value = ApiTestState.Error(e.localizedMessage ?: "Connection test failed.")
            }
        }
    }

    fun testBackendConnection(urlOverride: String? = null) {
        if (!isOnline.value) {
            _backendTestState.value = ApiTestState.Error("Device is offline.")
            return
        }
        val target = (urlOverride ?: preferences.value.backendBaseUrl).trim()
        if (target.isBlank()) {
            _backendTestState.value = ApiTestState.Error("MAX_BACKEND_URL is not configured yet.")
            return
        }
        viewModelScope.launch {
            _backendTestState.value = ApiTestState.Testing
            val result = voiceEngine.checkBackendHealth(target, secureTokenStore.hasBackendToken())
            result.onSuccess { summary ->
                _backendTestState.value = ApiTestState.Success(summary)
            }.onFailure { err ->
                _backendTestState.value = ApiTestState.Error(err.message ?: "Backend verification failed.")
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.deleteAllUserData()
            prefsRepo.clearAll()
            secureTokenStore.clearBackendToken()
            _hasRuntimeBackendToken.value = false
            _activeConversationId.value = null
            _bannerMessage.value = "All local data, tokens, and preferences cleared."
            refreshDiagnostics()
        }
    }

    fun refreshDiagnostics() {
        viewModelScope.launch(Dispatchers.Default) {
            val (availMb, totalMb) = CompatibilityHelper.getMemorySummaryMb(app)
            val battery = CompatibilityHelper.getBatteryPercent(app)
            val oem = CompatibilityHelper.getOemGuidance()
            val batteryUnrestricted = CompatibilityHelper.isBatteryOptimizationIgnored(app)
            val notifListener = MaxNotificationListenerService.isEnabled(app)
            val accessibility = MaxAccessibilityService.isEnabledInSettings(app)
            val hasBnTts = voiceEngine.hasBengaliTtsVoice()
            val backendConfigured = preferences.value.backendBaseUrl.trim().startsWith("https://")
            val tokenConfigured = secureTokenStore.hasBackendToken()

            val items = listOf(
                DiagnosticItem("Android Version", "API ${Build.VERSION.SDK_INT} (${Build.VERSION.RELEASE})", DiagnosticStatus.OK, "Min supported: API 24 (Android 7.0+)"),
                DiagnosticItem("Device & OEM", "${oem.brand} • ${Build.MODEL}", DiagnosticStatus.INFO, oem.skin),
                DiagnosticItem("CPU ABIs", CompatibilityHelper.getSupportedAbis(), DiagnosticStatus.OK, "Supports ARM64 & ARM32 where libraries permit"),
                DiagnosticItem("Memory (RAM)", "$availMb MB free / $totalMb MB total", if (availMb > 512) DiagnosticStatus.OK else DiagnosticStatus.WARN),
                DiagnosticItem("Battery Level", if (battery >= 0) "$battery%" else "Unknown", if (battery > 20) DiagnosticStatus.OK else DiagnosticStatus.WARN),
                DiagnosticItem("Battery Optimization", if (batteryUnrestricted) "Unrestricted" else "Restricted", if (batteryUnrestricted) DiagnosticStatus.OK else DiagnosticStatus.WARN, oem.instructions),
                DiagnosticItem("Connectivity", if (isOnline.value) "Online" else "Offline Mode", if (isOnline.value) DiagnosticStatus.OK else DiagnosticStatus.WARN),
                DiagnosticItem("Gemini AI Brain", "Firebase AI Logic (Keyless)", DiagnosticStatus.OK, "Active model: ${preferences.value.selectedModel.modelId}"),
                DiagnosticItem("ElevenLabs Voice", when {
                    backendConfigured && tokenConfigured -> "Proxy Ready (Key Server-Side)"
                    backendConfigured -> "Proxy URL Set (Token Missing)"
                    else -> "Android TTS Fallback"
                }, if (backendConfigured && tokenConfigured) DiagnosticStatus.OK else DiagnosticStatus.INFO, "API key lives strictly on Render backend; never in APK"),
                DiagnosticItem("Bengali TTS Voice", if (hasBnTts) "Available" else "Install in System TTS", if (hasBnTts) DiagnosticStatus.OK else DiagnosticStatus.WARN),
                DiagnosticItem("Background Service", if (serviceRunning.value) "Running" else "Stopped", if (serviceRunning.value) DiagnosticStatus.OK else DiagnosticStatus.INFO, serviceModeLabel.value),
                DiagnosticItem("Notification Listener", if (notifListener) "Enabled" else "Not Enabled", if (notifListener) DiagnosticStatus.OK else DiagnosticStatus.INFO),
                DiagnosticItem("Accessibility Control", if (accessibility) "Enabled" else "Not Enabled", if (accessibility) DiagnosticStatus.OK else DiagnosticStatus.INFO),
                DiagnosticItem("App Version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", DiagnosticStatus.OK, BuildConfig.APPLICATION_ID)
            )
            withContext(Dispatchers.Main) {
                _diagnostics.value = items
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
    }
}
