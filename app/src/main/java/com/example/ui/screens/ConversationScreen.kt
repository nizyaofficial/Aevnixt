package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.LocalMessage
import com.example.ui.AppViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ConversationScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val activeChat = viewModel.activeChat ?: return
    val messages by viewModel.activeChatMessages.collectAsState()
    var rawInputText by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var showAttachments by remember { mutableStateOf(false) }
    var showEmojiKeyboard by remember { mutableStateOf(false) }

    val accentGradient = Brush.linearGradient(
        colors = PremiumGradients[viewModel.selectedAccentGradientIndex]
    )

    // Scroll to bottom whenever a new message arrives
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            scope.launch {
                lazyListState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxePitchBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Conversational Top Bar (Aevnixt spec: contact avatar, contact name, online status, voice call button, video call button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LuxeDarkGrey)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.closeChat() },
                    modifier = Modifier.testTag("conversation_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                // Avatar
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (activeChat.type == "AI") accentGradient else Brush.linearGradient(
                                colors = listOf(Color(0xFF222630), Color(0xFF13151D))
                            )
                        )
                        .border(1.dp, GlassOutline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (activeChat.type == "AI") {
                        Text("Æ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    } else {
                        val initial = activeChat.title.take(1).uppercase()
                        Text(
                            text = if (activeChat.type == "GROUP") "👥" else if (activeChat.type == "COMMUNITY") "🌐" else if (activeChat.type == "CHANNEL") "📢" else initial,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Detail Name Presence Column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeChat.title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (viewModel.isAiTyping && activeChat.type == "AI") "typing generative reply..."
                        else if (activeChat.type == "AI") "Secure AI assistant"
                        else if (activeChat.type == "GROUP") "${activeChat.activeMemberCount} members online"
                        else if (activeChat.type == "COMMUNITY") "Public community namespace"
                        else if (activeChat.type == "CHANNEL") "Broadcast channel"
                        else "Active secure channel",
                        color = if (viewModel.isAiTyping && activeChat.type == "AI") AevnixtTeal else Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = if (viewModel.isAiTyping && activeChat.type == "AI") FontWeight.Bold else FontWeight.Normal
                    )
                }

                // Voice / Video buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.handleInitiateCall(activeChat.title, "VOICE") },
                        modifier = Modifier.testTag("conversation_voice_call_btn")
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Voice Call", tint = Color.LightGray)
                    }
                    IconButton(
                        onClick = { viewModel.handleInitiateCall(activeChat.title, "VIDEO") },
                        modifier = Modifier.testTag("conversation_video_call_btn")
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = Color.LightGray)
                    }
                }
            }
            HorizontalDivider(color = GlassOutline, thickness = 1.dp)

            // Message Area
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.messageId }) { message ->
                    MessageBubble(
                        message = message,
                        accentGradient = accentGradient,
                        isMe = message.senderId == "me"
                    )
                }
            }

            // Typing Indicator Block
            AnimatedVisibility(
                visible = viewModel.isAiTyping && activeChat.type == "AI",
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AevnixtTeal)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Aevnixt AI is preparing luxury response elements...",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }

            // Smart Replies Shelf
            AnimatedVisibility(visible = activeChat.type == "AI" && !viewModel.isAiTyping) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(viewModel.smartReplies) { replyText ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(FrostedGlassDark)
                                .border(1.dp, GlassOutline, RoundedCornerShape(12.dp))
                                .clickable {
                                    scope.launch {
                                        viewModel.handleSendMessage(replyText)
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                replyText,
                                color = AevnixtTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = GlassOutline, thickness = 1.dp)

            // Custom Message Inputs Deck
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LuxeDarkGrey)
                    .padding(vertical = 10.dp, horizontal = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Attachment Trigger
                    IconButton(
                        onClick = {
                            showAttachments = !showAttachments
                            showEmojiKeyboard = false
                        },
                        modifier = Modifier.testTag("attachment_deck_trigger")
                    ) {
                        Icon(
                            imageVector = if (showAttachments) Icons.Default.Cancel else Icons.Default.Attachment,
                            contentDescription = "Attachment Options",
                            tint = if (showAttachments) AevnixtTeal else Color.LightGray
                        )
                    }

                    // Emoji Trigger
                    IconButton(
                        onClick = {
                            showEmojiKeyboard = !showEmojiKeyboard
                            showAttachments = false
                        }
                    ) {
                        Icon(
                            imageVector = if (showEmojiKeyboard) Icons.Default.KeyboardHide else Icons.Default.EmojiEmotions,
                            contentDescription = "Emoji Options",
                            tint = if (showEmojiKeyboard) AevnixtTeal else Color.LightGray
                        )
                    }

                    // Input Text
                    OutlinedTextField(
                        value = rawInputText,
                        onValueChange = { rawInputText = it },
                        placeholder = { Text("Message stream...", color = Color.Gray, fontSize = 14.sp) },
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GlassOutline,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = FrostedGlassDark,
                            unfocusedContainerColor = FrostedGlassDark
                        ),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("conversation_input_field"),
                        trailingIcon = {
                            if (rawInputText.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        viewModel.handleSendMessage(rawInputText)
                                        rawInputText = ""
                                    },
                                    modifier = Modifier.testTag("conversation_send_button")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send Message",
                                        tint = AevnixtTeal
                                    )
                                }
                            }
                        }
                    )
                }

                // Interactive Attachment Drawer Panel
                AnimatedVisibility(
                    visible = showAttachments,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .background(FrostedGlassDark, RoundedCornerShape(16.dp))
                            .border(1.dp, GlassOutline, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        AttachmentOptionIcon(Icons.Default.PhotoLibrary, "Photo", AevnixtTeal) {
                            showAttachments = false
                            viewModel.handleSendMessage("📎 Sent a photo asset")
                        }
                        AttachmentOptionIcon(Icons.Default.Videocam, "Video", AevnixtPurple) {
                            showAttachments = false
                            viewModel.handleSendMessage("📎 Sent a premium motion render")
                        }
                        AttachmentOptionIcon(Icons.Default.Folder, "File", AevnixtPink) {
                            showAttachments = false
                            viewModel.handleSendMessage("📎 Sent archive file.zip")
                        }
                        AttachmentOptionIcon(Icons.Default.LocationOn, "Location", AevnixtGold) {
                            showAttachments = false
                            viewModel.handleSendMessage("📍 Cupertino Headquarters")
                        }
                    }
                }

                // Interactive Emoji Tray Panel
                AnimatedVisibility(
                    visible = showEmojiKeyboard,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    val emojis = listOf("😎", "🔥", "🚀", "👑", "💡", "🎮", "🦄", "❤️", "🙌", "✨", "✨", "🎵")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .background(FrostedGlassDark, RoundedCornerShape(16.dp))
                            .border(1.dp, GlassOutline, RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            "Expressive Lux Signatures",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            emojis.forEach { emoji ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { rawInputText += emoji },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentOptionIcon(icon: ImageVector, label: String, tintColor: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(tintColor.copy(alpha = 0.12f))
                .border(1.dp, tintColor.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tintColor)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = Color.LightGray, fontSize = 11.sp)
    }
}

@Composable
fun MessageBubble(
    message: LocalMessage,
    accentGradient: Brush,
    isMe: Boolean
) {
    val date = Date(message.timestamp)
    val formatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val timeFormatted = formatter.format(date)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        if (!isMe) {
            // Received sender initials or avatar badge indicator
            Box(
                modifier = Modifier
                    .padding(end = 8.dp, top = 2.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF222630))
                    .border(1.dp, GlassOutline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    message.senderName.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isMe) 18.dp else 4.dp,
                            bottomEnd = if (isMe) 4.dp else 18.dp
                        )
                    )
                    .background(
                        if (isMe) accentGradient else Brush.linearGradient(
                            colors = listOf(Color(0xFF1E212A), Color(0xFF15181E))
                        )
                    )
                    .border(
                        1.dp,
                        if (isMe) Color.White.copy(alpha = 0.15f) else GlassOutline,
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isMe) 18.dp else 4.dp,
                            bottomEnd = if (isMe) 4.dp else 18.dp
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.content,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 14.sp
               )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = timeFormatted,
                    color = Color.Gray,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                if (isMe) {
                    Icon(
                        imageVector = if (message.status == "READ") Icons.Default.DoneAll else Icons.Default.Done,
                        contentDescription = message.status,
                        tint = if (message.status == "READ") AevnixtTeal else Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
