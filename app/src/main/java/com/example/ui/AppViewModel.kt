package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.database.AppDatabase
import com.example.data.models.LocalCall
import com.example.data.models.LocalChat
import com.example.data.models.LocalMessage
import com.example.data.models.LocalUser
import com.example.data.repository.MessengerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class LoggedInState {
    SPLASH,
    LOGIN,
    SIGN_UP,
    PROFILE_CUSTOMIZATION,
    MAIN
}

enum class NavigationTab {
    CHATS,
    CALLS,
    PROFILE,
    SETTINGS
}

data class CallState(
    val isActive: Boolean = false,
    val participantName: String = "",
    val callType: String = "VOICE", // "VOICE", "VIDEO"
    val isIncoming: Boolean = false,
    val status: String = "RINGING", // "RINGING", "CONNECTED", "DISCONNECTED"
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isVideoEnabled: Boolean = true
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    // Database and repository instantiation
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "aevnixt_messenger_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val repository: MessengerRepository by lazy {
        MessengerRepository(
            database.userDao(),
            database.chatDao(),
            database.messageDao(),
            database.callDao()
        )
    }

    // Auth & Navigation States
    var loginState by mutableStateOf(LoggedInState.SPLASH)
        private set

    var currentTab by mutableStateOf(NavigationTab.CHATS)
        private set

    var activeChat by mutableStateOf<LocalChat?>(null)
        private set

    // Temporary registration values for customize phase
    var signUpUsername by mutableStateOf("")
    var signUpPassword by mutableStateOf("")

    // Settings States
    var isDarkMode by mutableStateOf(true)
    var selectedAccentGradientIndex by mutableStateOf(0)
    var textScaleFactor by mutableStateOf(1.0f) // 1.0f - Regular, 1.2f - Large, 0.8f - Small
    var isBiometricsEnabled by mutableStateOf(false)
    var isTwoFactorEnabled by mutableStateOf(false)
    var notifyPreviews by mutableStateOf(true)
    var notifySoundEnabled by mutableStateOf(true)
    var dataSaverEnabled by mutableStateOf(false)
    var cacheSizeMb by mutableStateOf(1240.5) // simulated 1.24 GB
    var selectedLanguage by mutableStateOf("English (US)")
    var readReceiptsEnabled by mutableStateOf(true)
    var lastSeenPrivacy by mutableStateOf("Everyone")

    // UI Interactive States
    var chatSearchQuery by mutableStateOf("")
    var newChatRecipient by mutableStateOf("")
    var isNewChatDialogVisible by mutableStateOf(false)
    var isScheduleCallDialogVisible by mutableStateOf(false)
    var scheduleCallTargetName by mutableStateOf("")
    var isAiTyping by mutableStateOf(false)

    // Call Overlay State
    var activeCallState by mutableStateOf(CallState())
        private set

    // Saved Messages Category selected (e.g. Media, Notes, Quotes)
    var currentBioInput by mutableStateOf("")
    var currentDisplayNameInput by mutableStateOf("")

    // Flow states backing Room Database
    val currentUser: StateFlow<LocalUser?> = repository.getLoggedInUserFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val chatsList: StateFlow<List<LocalChat>> = repository.getChats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callsList: StateFlow<List<LocalCall>> = repository.getCalls()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Message stream for active chat
    private val _activeChatMessages = MutableStateFlow<List<LocalMessage>>(emptyList())
    val activeChatMessages: StateFlow<List<LocalMessage>> = _activeChatMessages.asStateFlow()

    // Smart Suggestion Replies
    val smartReplies = listOf(
        "Sounds perfect, let's do it!",
        "Could you send me the premium asset link?",
        "That works for me. Chat soon.",
        "Let's schedule an Aevnixt update call."
    )

    init {
        viewModelScope.launch {
            delay(1500) // Splash delay
            val loggedIn = repository.getLoggedInUser()
            if (loggedIn != null) {
                currentBioInput = loggedIn.bio
                currentDisplayNameInput = loggedIn.displayName
                loginState = LoggedInState.MAIN
            } else {
                loginState = LoggedInState.LOGIN
            }
        }
    }

    // --- Action Methods ---

    fun handleSignIn(username: String, pwhash: String, onError: () -> Unit) {
        viewModelScope.launch {
            val success = repository.signIn(username, pwhash)
            if (success) {
                loginState = LoggedInState.MAIN
                val logged = repository.getLoggedInUser()
                if (logged != null) {
                    currentBioInput = logged.bio
                    currentDisplayNameInput = logged.displayName
                }
            } else {
                onError()
            }
        }
    }

    fun handleSignUpInitial(username: String, pass: String, onUserExists: () -> Unit) {
        viewModelScope.launch {
            if (username.isBlank() || pass.isBlank()) return@launch
            val existing = database.userDao().getUserByUsername(username)
            if (existing != null) {
                onUserExists()
            } else {
                signUpUsername = username
                signUpPassword = pass
                loginState = LoggedInState.PROFILE_CUSTOMIZATION
            }
        }
    }

    fun handleSignUpComplete(displayName: String, bio: String) {
        viewModelScope.launch {
            val userDisplay = if (displayName.isBlank()) signUpUsername else displayName
            val success = repository.signUp(signUpUsername, userDisplay, signUpPassword)
            if (success) {
                repository.updateProfile(userDisplay, bio, "Online")
                val logged = repository.getLoggedInUser()
                if (logged != null) {
                    currentBioInput = logged.bio
                    currentDisplayNameInput = logged.displayName
                    repository.initializeDefaultData()
                }
                loginState = LoggedInState.MAIN
            }
        }
    }

    fun handleLogout() {
        viewModelScope.launch {
            repository.logout()
            activeChat = null
            loginState = LoggedInState.LOGIN
        }
    }

    fun selectTab(tab: NavigationTab) {
        currentTab = tab
    }

    fun openChat(chat: LocalChat) {
        activeChat = chat
        viewModelScope.launch {
            repository.clearUnread(chat.chatId)
            repository.getMessages(chat.chatId).collect {
                _activeChatMessages.value = it
            }
        }
    }

    fun closeChat() {
        activeChat = null
        _activeChatMessages.value = emptyList()
    }

    fun startNewChat(recipient: String) {
        if (recipient.isBlank()) return
        viewModelScope.launch {
            val chatId = recipient.lowercase().replace(" ", "_") + "_direct"
            val chat = LocalChat(
                chatId = chatId,
                title = recipient,
                lastMessage = "Conversation started",
                timestamp = System.currentTimeMillis(),
                unreadCount = 0,
                type = "DIRECT"
            )
            repository.insertChat(chat)
            isNewChatDialogVisible = false
            newChatRecipient = ""
            openChat(chat)
        }
    }

    fun handleSendMessage(content: String) {
        val chat = activeChat ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(
                chatId = chat.chatId,
                senderId = "me",
                senderName = currentUser.value?.displayName ?: "Me",
                content = content
            )
            
            // Auto reply condition
            if (chat.chatId == "ai_assistant") {
                triggerAiReply(content)
            } else if (chat.type == "DIRECT") {
                triggerContactReply(chat.chatId, chat.title, content)
            }
        }
    }

    // Real-time Chat AI Assistant responding (Luxury vibe)
    private fun triggerAiReply(userPrompt: String) {
        viewModelScope.launch {
            isAiTyping = true
            delay(1200) // Realistic delay
            val replyText = generatePremiumAiResponse(userPrompt)
            repository.sendMessage(
                chatId = "ai_assistant",
                senderId = "ai_assistant",
                senderName = "Aevnixt AI",
                content = replyText
            )
            isAiTyping = false
        }
    }

    private fun triggerContactReply(chatId: String, senderName: String, userPrompt: String) {
        viewModelScope.launch {
            delay(2000)
            val reply = "Hey! Loved that message: \"${userPrompt.take(20)}${if (userPrompt.length > 20) "..." else ""}\". Looking forward to our call!"
            repository.sendMessage(
                chatId = chatId,
                senderId = chatId,
                senderName = senderName,
                content = reply
            )
        }
    }

    private fun generatePremiumAiResponse(prompt: String): String {
        val lowercase = prompt.lowercase()
        return when {
            lowercase.contains("hello") || lowercase.contains("hi") || lowercase.contains("hey") -> {
                "Hello! Welcome to Aevnixt Messenger. I am your integrated high-fidelity AI companion designed to provide seamless assistant functions, summarize threads, and offer smart replies. Can I help you with any premium workspace configurations today?"
            }
            lowercase.contains("premium") || lowercase.contains("membership") || lowercase.contains("luxe") -> {
                "Aevnixt Premium membership unlocks Apple-quality glassmorphic custom layouts, instant translation, unlimited cloud storage, biometric multi-device sync, and custom ambient voice call modes. You have been granted fully simulated Platinum access!"
            }
            lowercase.contains("security") || lowercase.contains("privacy") || lowercase.contains("encrypt") -> {
                "Your connection is strictly private. Aevnixt operates with on-device SQLite database schemas, client-side message requests validation, biometric logins, and secure active sessions management. Rest assured your communication metadata is fully locked."
            }
            lowercase.contains("feature") || lowercase.contains("navigation") || lowercase.contains("what can you do") -> {
                "Aevnixt operates with an elegant 4-tab model:\n1. Chats: Manage communities, direct, and channels.\n2. Calls: Start interactive voice or video streams.\n3. Profile: View biography, device stats, or shared media.\n4. Settings: Customize theme variables, translations, and notification limits."
            }
            else -> {
                "Outstanding request. Aevnixt's on-device natural processor has recognized your prompt. For an elite messaging experience, you can customize your theme's neon accent colors in the Settings tab, schedule secure voice calls, or configure active biometrics."
            }
        }
    }

    // --- Calling system methods ---

    fun handleInitiateCall(participantName: String, callType: String) {
        activeCallState = CallState(
            isActive = true,
            participantName = participantName,
            callType = callType,
            isIncoming = false,
            status = "RINGING",
            durationSeconds = 0
        )
        // Simulate call answered status
        viewModelScope.launch {
            delay(3000)
            if (activeCallState.isActive && activeCallState.status == "RINGING") {
                activeCallState = activeCallState.copy(status = "CONNECTED")
                startCallTimer()
            }
        }
    }

    fun handleReceiveCallSimulated(participantName: String, callType: String) {
        activeCallState = CallState(
            isActive = true,
            participantName = participantName,
            callType = callType,
            isIncoming = true,
            status = "RINGING"
        )
    }

    fun acceptIncomingCall() {
        if (activeCallState.isIncoming) {
            activeCallState = activeCallState.copy(status = "CONNECTED", isIncoming = false)
            startCallTimer()
        }
    }

    fun declineOrEndCall() {
        val duration = activeCallState.durationSeconds
        val name = activeCallState.participantName
        val type = activeCallState.callType
        val statusLabel = if (duration > 0) "CONNECTED" else if (activeCallState.isIncoming) "MISSED" else "OUTGOING"
        
        activeCallState = CallState(isActive = false)
        
        // Log to database call history
        viewModelScope.launch {
            repository.addCallLog(
                participantName = name,
                callType = type,
                direction = if (statusLabel == "MISSED") "MISSED" else if (statusLabel == "OUTGOING") "OUTGOING" else "INCOMING",
                durationSecs = duration
            )
        }
    }

    private fun startCallTimer() {
        viewModelScope.launch {
            while (activeCallState.isActive && activeCallState.status == "CONNECTED") {
                delay(1000)
                activeCallState = activeCallState.copy(durationSeconds = activeCallState.durationSeconds + 1)
            }
        }
    }

    fun toggleMute() {
        activeCallState = activeCallState.copy(isMuted = !activeCallState.isMuted)
    }

    fun toggleVideo() {
        activeCallState = activeCallState.copy(isVideoEnabled = !activeCallState.isVideoEnabled)
    }

    // --- Schedule calls ---

    fun submitScheduledCall() {
        val name = scheduleCallTargetName
        if (name.isBlank()) return
        viewModelScope.launch {
            val futureTime = System.currentTimeMillis() + 4 * 3600 * 1000 // 4 hours from now
            repository.scheduleCall(name, futureTime, "VOICE")
            isScheduleCallDialogVisible = false
            scheduleCallTargetName = ""
        }
    }

    // --- Actions ---

    fun clearCache() {
        cacheSizeMb = 0.0
    }

    fun triggerSaveProfile(displayName: String, bio: String, status: String) {
        viewModelScope.launch {
            repository.updateProfile(displayName, bio, status)
            currentDisplayNameInput = displayName
            currentBioInput = bio
        }
    }
}
