package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class LocalUser(
    @PrimaryKey val username: String,
    val displayName: String,
    val bio: String = "",
    val status: String = "Online",
    val avatarUrl: String = "",
    val isPremium: Boolean = false,
    val isLoggedIn: Boolean = false,
    val passwordHash: String = ""
)

@Entity(tableName = "chats")
data class LocalChat(
    @PrimaryKey val chatId: String,
    val title: String,
    val lastMessage: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val avatarUrl: String = "",
    val type: String = "DIRECT", // "DIRECT", "GROUP", "COMMUNITY", "CHANNEL", "AI"
    val isPinned: Boolean = false,
    val activeMemberCount: Int = 2
)

@Entity(tableName = "messages")
data class LocalMessage(
    @PrimaryKey val messageId: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SENT", // "SENT", "DELIVERED", "READ"
    val attachmentUrl: String? = null,
    val attachmentType: String? = null // "IMAGE", "VIDEO", "FILE", "AUDIO"
)

@Entity(tableName = "calls")
data class LocalCall(
    @PrimaryKey val callId: String,
    val participantName: String,
    val participantAvatar: String = "",
    val callType: String = "VOICE", // "VOICE", "VIDEO"
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val status: String = "MISSED", // "INCOMING", "OUTGOING", "MISSED", "SCHEDULED"
    val isScheduled: Boolean = false,
    val scheduledTime: Long = 0L
)
