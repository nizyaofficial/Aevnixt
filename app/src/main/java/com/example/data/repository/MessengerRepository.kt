package com.example.data.repository

import com.example.data.database.CallDao
import com.example.data.database.ChatDao
import com.example.data.database.MessageDao
import com.example.data.database.UserDao
import com.example.data.models.LocalCall
import com.example.data.models.LocalChat
import com.example.data.models.LocalMessage
import com.example.data.models.LocalUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class MessengerRepository(
    private val userDao: UserDao,
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val callDao: CallDao
) {
    fun getLoggedInUserFlow(): Flow<LocalUser?> = userDao.getLoggedInUserFlow()
    
    suspend fun getLoggedInUser(): LocalUser? = userDao.getLoggedInUser()

    suspend fun signUp(username: String, displayName: String, passwordHash: String): Boolean {
        val existing = userDao.getUserByUsername(username)
        if (existing != null) return false
        
        val newUser = LocalUser(
            username = username,
            displayName = displayName,
            passwordHash = passwordHash,
            isLoggedIn = true,
            bio = "Design enthusiast. Minimalist thinker.",
            status = "Online",
            isPremium = true // Give premium membership to local user for premium feel
        )
        userDao.logoutAll()
        userDao.insertUser(newUser)
        initializeDefaultData()
        return true
    }

    suspend fun signIn(username: String, passwordHash: String): Boolean {
        val user = userDao.getUserByUsername(username)
        if (user != null && user.passwordHash == passwordHash) {
            userDao.logoutAll()
            userDao.insertUser(user.copy(isLoggedIn = true))
            initializeDefaultData()
            return true
        }
        return false
    }

    suspend fun updateProfile(displayName: String, bio: String, status: String) {
        val current = userDao.getLoggedInUser() ?: return
        val updated = current.copy(
            displayName = displayName,
            bio = bio,
            status = status
        )
        userDao.updateUser(updated)
    }

    suspend fun logout() {
        userDao.logoutAll()
    }

    fun getChats(): Flow<List<LocalChat>> = chatDao.getAllChatsFlow()

    fun getMessages(chatId: String): Flow<List<LocalMessage>> = messageDao.getMessagesForChatFlow(chatId)

    fun getCalls(): Flow<List<LocalCall>> = callDao.getAllCallsFlow()

    suspend fun clearUnread(chatId: String) = chatDao.clearUnreadCount(chatId)

    suspend fun insertChat(chat: LocalChat) = chatDao.insertChat(chat)

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        content: String,
        attachmentUrl: String? = null,
        attachmentType: String? = null
    ) {
        val messageId = UUID.randomUUID().toString()
        val timestamp = System.currentTimeMillis()
        val newMessage = LocalMessage(
            messageId = messageId,
            chatId = chatId,
            senderId = senderId,
            senderName = senderName,
            content = content,
            timestamp = timestamp,
            status = "READ",
            attachmentUrl = attachmentUrl,
            attachmentType = attachmentType
        )
        messageDao.insertMessage(newMessage)
        chatDao.updateLastMessage(chatId, content, timestamp)
    }

    suspend fun addCallLog(participantName: String, callType: String, direction: String, durationSecs: Int) {
        val id = UUID.randomUUID().toString()
        val call = LocalCall(
            callId = id,
            participantName = participantName,
            participantAvatar = "",
            callType = callType,
            timestamp = System.currentTimeMillis(),
            durationSeconds = durationSecs,
            status = direction,
            isScheduled = false
        )
        callDao.insertCall(call)
    }

    suspend fun scheduleCall(participantName: String, timeMs: Long, callType: String) {
        val id = UUID.randomUUID().toString()
        val call = LocalCall(
            callId = id,
            participantName = participantName,
            participantAvatar = "",
            callType = callType,
            timestamp = System.currentTimeMillis(),
            durationSeconds = 0,
            status = "SCHEDULED",
            isScheduled = true,
            scheduledTime = timeMs
        )
        callDao.insertCall(call)
    }

    suspend fun clearCallLogs() {
        callDao.clearAll()
    }

    suspend fun initializeDefaultData() {
        // Only initialize if there are no chats
        val existingChats = chatDao.getAllChatsFlow().firstOrNull() ?: emptyList()
        if (existingChats.isNotEmpty()) return

        val now = System.currentTimeMillis()
        
        // Default premium channels / contacts / groups
        val defaultChats = listOf(
            LocalChat(
                chatId = "ai_assistant",
                title = "Aevnixt AI",
                lastMessage = "Welcome to Aevnixt. How can I assist your communication today?",
                timestamp = now,
                unreadCount = 1,
                avatarUrl = "", // Special AI badge represented in UI
                type = "AI",
                isPinned = true
            ),
            LocalChat(
                chatId = "aria_sterling",
                title = "Aria Sterling",
                lastMessage = "The design specifications for the luxury portal are finalized. Check them out!",
                timestamp = now - 5 * 60 * 1000,
                unreadCount = 2,
                avatarUrl = "",
                type = "DIRECT",
                isPinned = true
            ),
            LocalChat(
                chatId = "liam_vance",
                title = "Liam Vance",
                lastMessage = "Let's catch up via a voice call in 15 minutes.",
                timestamp = now - 34 * 60 * 1000,
                unreadCount = 0,
                avatarUrl = "",
                type = "DIRECT"
            ),
            LocalChat(
                chatId = "design_syndicate",
                title = "Aevnixt UI Syndicate",
                lastMessage = "Emma added interactive transitions to the login screens.",
                timestamp = now - 2 * 3600 * 1000,
                unreadCount = 0,
                type = "GROUP",
                activeMemberCount = 12
            ),
            LocalChat(
                chatId = "global_luxe_club",
                title = "Global Luxe Club",
                lastMessage = "Welcome to the premium design hub.",
                timestamp = now - 5 * 3600 * 1000,
                unreadCount = 0,
                type = "COMMUNITY",
                activeMemberCount = 340
            ),
            LocalChat(
                chatId = "aevnixt_news",
                title = "Aevnixt News",
                lastMessage = "Version 2.0 premium redesign is now live.",
                timestamp = now - 24 * 3600 * 1000,
                unreadCount = 0,
                type = "CHANNEL",
                activeMemberCount = 15200
            )
        )
        chatDao.insertChats(defaultChats)

        // Preload default messages for Aria
        val ariaMessages = listOf(
            LocalMessage(
                messageId = "aria_1",
                chatId = "aria_sterling",
                senderId = "aria_sterling",
                senderName = "Aria Sterling",
                content = "Hey! Have you seen the updated design components for Aevnixt?",
                timestamp = now - 20 * 60 * 1000,
                status = "READ"
            ),
            LocalMessage(
                messageId = "aria_2",
                chatId = "aria_sterling",
                senderId = "me",
                senderName = "Me",
                content = "Yes, they look exceptionally glossy. Perfect apple-level minimalism.",
                timestamp = now - 18 * 60 * 1000,
                status = "READ"
            ),
            LocalMessage(
                messageId = "aria_3",
                chatId = "aria_sterling",
                senderId = "aria_sterling",
                senderName = "Aria Sterling",
                content = "The design specifications for the luxury portal are finalized. Check them out!",
                timestamp = now - 5 * 60 * 1000,
                status = "DELIVERED"
            )
        )
        ariaMessages.forEach { messageDao.insertMessage(it) }

        // Preload default messages for Liam
        val liamMessages = listOf(
            LocalMessage(
                messageId = "liam_1",
                chatId = "liam_vance",
                senderId = "liam_vance",
                senderName = "Liam Vance",
                content = "Hey, are you free for a sprint update?",
                timestamp = now - 40 * 60 * 1000,
                status = "READ"
            ),
            LocalMessage(
                messageId = "liam_2",
                chatId = "liam_vance",
                senderId = "me",
                senderName = "Me",
                content = "Absolutely, ready whenever you are.",
                timestamp = now - 38 * 60 * 1000,
                status = "READ"
            ),
            LocalMessage(
                messageId = "liam_3",
                chatId = "liam_vance",
                senderId = "liam_vance",
                senderName = "Liam Vance",
                content = "Let's catch up via a voice call in 15 minutes.",
                timestamp = now - 34 * 60 * 1000,
                status = "READ"
            )
        )
        liamMessages.forEach { messageDao.insertMessage(it) }

        // Preload default messages for AI Assistant
        val aiMessages = listOf(
            LocalMessage(
                messageId = "ai_1",
                chatId = "ai_assistant",
                senderId = "ai_assistant",
                senderName = "Aevnixt AI",
                content = "Welcome to Aevnixt. How can I assist your communication today?",
                timestamp = now,
                status = "READ"
            )
        )
        aiMessages.forEach { messageDao.insertMessage(it) }

        // Preload default Call History
        val sampleCalls = listOf(
            LocalCall(
                callId = "call_1",
                participantName = "Aria Sterling",
                participantAvatar = "",
                callType = "VIDEO",
                timestamp = now - 45 * 60 * 1000,
                durationSeconds = 642,
                status = "INCOMING"
            ),
            LocalCall(
                callId = "call_2",
                participantName = "Liam Vance",
                participantAvatar = "",
                callType = "VOICE",
                timestamp = now - 2 * 3600 * 1000,
                durationSeconds = 243,
                status = "OUTGOING"
            ),
            LocalCall(
                callId = "call_3",
                participantName = "Aria Sterling",
                participantAvatar = "",
                callType = "VOICE",
                timestamp = now - 24 * 3600 * 1000,
                durationSeconds = 0,
                status = "MISSED"
            ),
            LocalCall(
                callId = "call_4",
                participantName = "Emma Watson",
                participantAvatar = "",
                callType = "VIDEO",
                timestamp = now + 4 * 3600 * 1000, // future
                durationSeconds = 0,
                status = "SCHEDULED",
                isScheduled = true,
                scheduledTime = now + 4 * 3600 * 1000
            )
        )
        sampleCalls.forEach { callDao.insertCall(it) }
    }
}
