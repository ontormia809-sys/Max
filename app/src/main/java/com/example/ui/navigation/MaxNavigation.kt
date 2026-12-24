package com.example.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.ApiConfigScreen
import com.example.ui.screens.BackgroundControlScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CompanionModeScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.EmotionalSettingsScreen
import com.example.ui.screens.FeatureDashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MemoryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PermissionCenterScreen
import com.example.ui.screens.PersonalitiesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VoiceAssistantScreen
import com.example.ui.theme.MaxDeepNavy
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MaxAiViewModel

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
    const val CHAT = "chat"
    const val VOICE = "voice"
    const val COMPANION = "companion"
    const val FEATURES = "features"
    const val HISTORY = "history"
    const val MEMORY = "memory"
    const val BACKGROUND = "background"
    const val API_CONFIG = "api_config"
    const val PERMISSIONS = "permissions"
    const val EMOTIONAL = "emotional"
    const val PERSONALITIES = "personalities"
    const val SETTINGS = "settings"
    const val DIAGNOSTICS = "diagnostics"
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private val PrimaryTabs = listOf(
    NavTab(Routes.DASHBOARD, "Home", Icons.Filled.Home),
    NavTab(Routes.CHAT, "Chat", Icons.AutoMirrored.Filled.Chat),
    NavTab(Routes.VOICE, "Voice", Icons.Filled.Mic),
    NavTab(Routes.COMPANION, "Companion", Icons.Filled.Favorite),
    NavTab(Routes.FEATURES, "Modules", Icons.Filled.Apps)
)

@Composable
fun MaxAiApp(viewModel: MaxAiViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.SPLASH
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val recentConversations by viewModel.recentConversations.collectAsStateWithLifecycle()
    val allConversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val macros by viewModel.macros.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val pendingTool by viewModel.pendingTool.collectAsStateWithLifecycle()
    val attachedImage by viewModel.attachedImage.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val audioLevel by viewModel.audioLevel.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val voiceProvider by viewModel.activeVoiceProvider.collectAsStateWithLifecycle()
    val voiceError by viewModel.voiceError.collectAsStateWithLifecycle()
    val serviceRunning by viewModel.serviceRunning.collectAsStateWithLifecycle()
    val serviceModeLabel by viewModel.serviceModeLabel.collectAsStateWithLifecycle()
    val imageGenState by viewModel.imageGenState.collectAsStateWithLifecycle()
    val apiTestState by viewModel.apiTestState.collectAsStateWithLifecycle()
    val backendTestState by viewModel.backendTestState.collectAsStateWithLifecycle()
    val hasRuntimeBackendToken by viewModel.hasRuntimeBackendToken.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnostics.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    var selectedModuleId by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceListening { transcript ->
                viewModel.sendMessage(transcript)
                navController.navigate(Routes.CHAT)
            }
        }
    }

    val startMicWithPermission = {
        if (isListening) {
            viewModel.stopVoiceListening()
        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            viewModel.startVoiceListening { transcript ->
                viewModel.sendMessage(transcript)
                navController.navigate(Routes.CHAT)
            }
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(bannerMessage) {
        bannerMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBanner()
        }
    }

    val showChrome = currentRoute in PrimaryTabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaxVoid,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(containerColor = MaxDeepNavy) {
                        PrimaryTabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(Routes.DASHBOARD) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaxVoid,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyan,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (showChrome && useRail) {
                    NavigationRail(containerColor = MaxDeepNavy) {
                        PrimaryTabs.forEach { tab ->
                            NavigationRailItem(
                                selected = currentRoute == tab.route,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(navController = navController, startDestination = Routes.SPLASH) {
                        composable(Routes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    val next = if (preferences.onboardingCompleted) Routes.DASHBOARD else Routes.ONBOARDING
                                    navController.navigate(next) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Routes.ONBOARDING) {
                            OnboardingScreen(
                                currentLanguage = preferences.language,
                                currentMode = preferences.interactionMode,
                                onLanguageSelect = viewModel::setLanguage,
                                onModeSelect = viewModel::setInteractionMode,
                                onComplete = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(Routes.DASHBOARD) {
                                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Routes.DASHBOARD) {
                            DashboardScreen(
                                preferences = preferences,
                                isOnline = isOnline,
                                isListening = isListening,
                                isGenerating = isGenerating,
                                hasAttachment = attachedImage != null,
                                recentConversations = recentConversations,
                                onQuickSend = { viewModel.sendMessage(it) },
                                onAttachImage = viewModel::attachImageFromUri,
                                onMicClick = startMicWithPermission,
                                onSpeakerClick = {
                                    messages.lastOrNull { it.role == "assistant" }?.let { viewModel.speakText(it.content) }
                                        ?: navController.navigate(Routes.VOICE)
                                },
                                onOpenChat = { navController.navigate(Routes.CHAT) },
                                onOpenVoice = { navController.navigate(Routes.VOICE) },
                                onOpenCompanion = { navController.navigate(Routes.COMPANION) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                                onOpenConversation = { id ->
                                    viewModel.openConversation(id)
                                    navController.navigate(Routes.CHAT)
                                },
                                onOpenModule = { mod ->
                                    when (mod.id) {
                                        "memory" -> navController.navigate(Routes.MEMORY)
                                        "personas_voice" -> navController.navigate(Routes.PERSONALITIES)
                                        else -> {
                                            selectedModuleId = mod.id
                                            navController.navigate(Routes.FEATURES)
                                        }
                                    }
                                }
                            )
                        }
                        composable(Routes.CHAT) {
                            ChatScreen(
                                messages = messages,
                                streamingReply = streamingReply,
                                isGenerating = isGenerating,
                                isOnline = isOnline,
                                isListening = isListening,
                                chatError = chatError,
                                attachedImage = attachedImage,
                                pendingTool = pendingTool,
                                isCompanion = preferences.emotionalProfile.companionModeEnabled,
                                onSend = { viewModel.sendMessage(it) },
                                onNewChat = { viewModel.startNewConversation(false) },
                                onAttachImage = viewModel::attachImageFromUri,
                                onClearImage = viewModel::clearAttachedImage,
                                onMicClick = startMicWithPermission,
                                onSpeakText = { viewModel.speakText(it) },
                                onConfirmTool = viewModel::confirmPendingTool,
                                onDismissTool = viewModel::dismissPendingTool,
                                onCorrectEmotion = viewModel::correctEmotion,
                                onDismissError = viewModel::clearChatError,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.VOICE) {
                            VoiceAssistantScreen(
                                preferences = preferences,
                                isListening = isListening,
                                audioLevel = audioLevel,
                                playbackState = playbackState,
                                voiceProvider = voiceProvider,
                                voiceError = voiceError,
                                onSetMode = viewModel::setInteractionMode,
                                onSetSpeed = viewModel::setVoiceSpeed,
                                onSetVoiceStyle = { style ->
                                    viewModel.updateEmotionalProfile(preferences.emotionalProfile.copy(voiceStyle = style))
                                },
                                onStartListening = startMicWithPermission,
                                onStopListening = viewModel::stopVoiceListening,
                                onTestSpeak = { viewModel.speakText(it) },
                                onPauseResume = viewModel::pauseOrResumeVoice,
                                onStopSpeak = viewModel::stopVoice,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.COMPANION) {
                            CompanionModeScreen(
                                profile = preferences.emotionalProfile,
                                onUpdateProfile = viewModel::updateEmotionalProfile,
                                onStartCompanionChat = { starter ->
                                    viewModel.toggleCompanionMode(true)
                                    viewModel.startNewConversation(true)
                                    viewModel.sendMessage(starter, isCompanion = true)
                                    navController.navigate(Routes.CHAT)
                                },
                                onOpenEmotionalSettings = { navController.navigate(Routes.EMOTIONAL) },
                                onOpenPersonalities = { navController.navigate(Routes.PERSONALITIES) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.FEATURES) {
                            FeatureDashboardScreen(
                                selectedModuleId = selectedModuleId,
                                notes = notes,
                                reminders = reminders,
                                macros = macros,
                                notifications = notifications,
                                imageGenState = imageGenState,
                                onRunTool = viewModel::runDirectTool,
                                onAddNote = { t, b -> viewModel.addNote(t, b) },
                                onDeleteNote = viewModel::deleteNote,
                                onAddReminder = { t, m, mins -> viewModel.addReminder(t, m, mins, false) },
                                onDeleteReminder = viewModel::deleteReminder,
                                onAddMacro = { n, tr, s -> viewModel.addMacro(n, tr, s, "custom") },
                                onRunMacro = viewModel::runMacro,
                                onDeleteMacro = viewModel::deleteMacro,
                                onExportPdf = viewModel::exportPdf,
                                onExportWord = viewModel::exportWordDoc,
                                onExportExcel = viewModel::exportExcelCsv,
                                onExportSlides = viewModel::exportSlidesHtml,
                                onExportHtml = { name, html -> viewModel.exportText(name, html, "text/html") },
                                onReadNotificationsAloud = viewModel::readNotificationsAloud,
                                onReadScreenToChat = {
                                    viewModel.readScreenToChat()
                                    navController.navigate(Routes.CHAT)
                                },
                                onSleepMaxAi = viewModel::sleepMaxAi,
                                onAttachCameraBitmap = viewModel::attachBitmap,
                                onAttachPhotoUri = viewModel::attachImageFromUri,
                                onOpenPersonalities = { navController.navigate(Routes.PERSONALITIES) },
                                onGenerateImage = viewModel::generateAiImage,
                                onSendPromptToChat = { prompt ->
                                    viewModel.sendMessage(prompt)
                                    navController.navigate(Routes.CHAT)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.HISTORY) {
                            HistoryScreen(
                                conversations = allConversations,
                                onOpenConversation = { id ->
                                    viewModel.openConversation(id)
                                    navController.navigate(Routes.CHAT)
                                },
                                onNewChat = {
                                    viewModel.startNewConversation(false)
                                    navController.navigate(Routes.CHAT)
                                },
                                onDeleteConversation = viewModel::deleteConversation,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.MEMORY) {
                            MemoryScreen(
                                memories = memories,
                                onAddMemory = viewModel::addMemory,
                                onDeleteMemory = viewModel::deleteMemory,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.BACKGROUND) {
                            BackgroundControlScreen(
                                preferences = preferences,
                                serviceRunning = serviceRunning,
                                serviceModeLabel = serviceModeLabel,
                                onUpdateBackground = viewModel::updateBackgroundConfig,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.API_CONFIG) {
                            ApiConfigScreen(
                                preferences = preferences,
                                hasRuntimeBackendToken = hasRuntimeBackendToken,
                                apiTestState = apiTestState,
                                backendTestState = backendTestState,
                                onSelectModel = viewModel::setModel,
                                onSaveConfig = viewModel::saveApiConfig,
                                onClearBackendToken = viewModel::clearBackendToken,
                                onTestGemini = viewModel::testGeminiConnection,
                                onTestBackend = { url -> viewModel.testBackendConnection(url) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.PERMISSIONS) {
                            PermissionCenterScreen(onBack = { navController.popBackStack() })
                        }
                        composable(Routes.EMOTIONAL) {
                            EmotionalSettingsScreen(
                                profile = preferences.emotionalProfile,
                                onUpdateProfile = viewModel::updateEmotionalProfile,
                                onOpenPersonalities = { navController.navigate(Routes.PERSONALITIES) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.PERSONALITIES) {
                            PersonalitiesScreen(
                                profile = preferences.emotionalProfile,
                                onSelectPreset = viewModel::selectPersonality,
                                onSaveCustom = { name, inst ->
                                    viewModel.updateEmotionalProfile(
                                        preferences.emotionalProfile.copy(
                                            activePersonality = com.example.domain.model.PersonalityPreset.CUSTOM,
                                            customName = name,
                                            customInstructions = inst
                                        )
                                    )
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                preferences = preferences,
                                onSetLanguage = viewModel::setLanguage,
                                onSetMode = viewModel::setInteractionMode,
                                onOpenRoute = { route -> navController.navigate(route) },
                                onClearAllData = viewModel::clearAllData,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.DIAGNOSTICS) {
                            DiagnosticsScreen(
                                items = diagnostics,
                                onRefresh = viewModel::refreshDiagnostics,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
