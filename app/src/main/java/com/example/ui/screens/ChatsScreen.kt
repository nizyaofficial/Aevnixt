package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.LocalChat
import com.example.ui.AppViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ChatsScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val chats by viewModel.chatsList.collectAsState()
    var selectedCategoryFilter by remember { mutableStateOf("ALL") } // "ALL", "DIRECT", "GROUP", "COMMUNITY", "CHANNEL", "REQUEST"
    var isSearchExpanded by remember { mutableStateOf(false) }

    val accentGradient = Brush.linearGradient(
        colors = PremiumGradients[viewModel.selectedAccentGradientIndex]
    )

    // Filter logic
    val filteredChats = chats.filter { chat ->
        val matchesCategory = when (selectedCategoryFilter) {
            "ALL" -> true
            "DIRECT" -> chat.type == "DIRECT" || chat.type == "AI"
            "GROUP" -> chat.type == "GROUP"
            "COMMUNITY" -> chat.type == "COMMUNITY"
            "CHANNEL" -> chat.type == "CHANNEL"
            "REQUEST" -> chat.unreadCount > 0 && chat.isPinned.not() // Mock message request logic
            else -> true
        }
        val matchesSearch = if (viewModel.chatSearchQuery.isBlank()) {
            true
        } else {
            chat.title.contains(viewModel.chatSearchQuery, ignoreCase = true) ||
                    chat.lastMessage.contains(viewModel.chatSearchQuery, ignoreCase = true)
        }
        matchesCategory && matchesSearch
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxePitchBlack)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Premium Header Block
            AnimatedContent(
                targetState = isSearchExpanded,
                transitionSpec = { fadeIn() with fadeOut() }
            ) { searchExpanded ->
                if (searchExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = viewModel.chatSearchQuery,
                            onValueChange = { viewModel.chatSearchQuery = it },
                            placeholder = { Text("Search chats...", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = GlassOutline,
                                focusedTextColor = Color.White,
                                focusedContainerColor = FrostedGlassDark,
                                unfocusedContainerColor = FrostedGlassDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_field_input"),
                            trailingIcon = {
                                if (viewModel.chatSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.chatSearchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.LightGray)
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = {
                                isSearchExpanded = false
                                viewModel.chatSearchQuery = ""
                            }
                        ) {
                            Text("Cancel", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Aevnixt",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 24.sp,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = "MESSENGER",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF60A5FA), // Sleek Blue 400
                                letterSpacing = 2.5.sp,
                                modifier = Modifier.padding(top = 1.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Search Button
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .clickable { isSearchExpanded = true }
                                    .testTag("chats_search_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // New Chat Button
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2563EB)) // Blue 600
                                    .clickable { viewModel.isNewChatDialogVisible = true }
                                    .testTag("create_new_chat_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "New Chat",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Tabs / Filters
            CategorySelectorTabs(
                selectedFilter = selectedCategoryFilter,
                onSelectFilter = { selectedCategoryFilter = it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Main chat items list
            if (filteredChats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text(
                            text = "💬",
                            fontSize = 48.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Text(
                            text = "No Streams Found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Change filters or slide open the creation dial to register a new chat connection.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredChats, key = { it.chatId }) { chat ->
                        ChatListItemCard(
                            chat = chat,
                            onClick = { viewModel.openChat(chat) },
                            accentGradient = accentGradient
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp)) // Padding for bottom bar
                    }
                }
            }
        }

        // New Chat Creation Dialog Overlay
        if (viewModel.isNewChatDialogVisible) {
            AlertDialog(
                onDismissRequest = { viewModel.isNewChatDialogVisible = false },
                containerColor = LuxeDarkGrey,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        "Secure Dynamic Chat",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Enter the handle signature or recipient display signature to initiate a secure luxury chat stream.",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        OutlinedTextField(
                            value = viewModel.newChatRecipient,
                            onValueChange = { viewModel.newChatRecipient = it },
                            placeholder = { Text("Display or username...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AevnixtTeal,
                                unfocusedBorderColor = GlassOutline,
                                focusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("new_chat_recipient_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.startNewChat(viewModel.newChatRecipient) },
                        colors = ButtonDefaults.buttonColors(containerColor = AevnixtTeal)
                    ) {
                        Text("Connect", color = LuxePitchBlack, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.isNewChatDialogVisible = false }) {
                        Text("Cancel", color = Color.LightGray)
                    }
                },
                modifier = Modifier.testTag("new_chat_dialog")
            )
        }
    }
}

@Composable
fun CategorySelectorTabs(
    selectedFilter: String,
    onSelectFilter: (String) -> Unit
) {
    val filters = listOf(
        "ALL" to "All Streams",
        "DIRECT" to "Direct",
        "GROUP" to "Groups",
        "COMMUNITY" to "Communities",
        "CHANNEL" to "Channels",
        "REQUEST" to "Requests"
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(filters) { (key, label) ->
            val isSelected = selectedFilter == key
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) Color.White else FrostedGlassDark)
                    .border(1.dp, if (isSelected) Color.White else GlassOutline, RoundedCornerShape(14.dp))
                    .clickable { onSelectFilter(key) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("filter_tab_$key"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) LuxePitchBlack else Color.LightGray,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatListItemCard(
    chat: LocalChat,
    onClick: () -> Unit,
    accentGradient: Brush,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(24.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {}
            )
            .testTag("chat_card_${chat.chatId}"),
        colors = CardDefaults.cardColors(containerColor = LuxeDarkGrey),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile photo placeholder with Sleek gradient borders
            Box(
                modifier = Modifier.padding(end = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            if (chat.title.contains("Julian", ignoreCase = true) || chat.unreadCount > 0 || chat.type == "AI") {
                                Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF06B6D4)))
                            } else {
                                Brush.linearGradient(listOf(Color(0x33FFFFFF), Color(0x0AFFFFFF)))
                            }
                        )
                        .padding(if (chat.title.contains("Julian", ignoreCase = true) || chat.unreadCount > 0 || chat.type == "AI") 2.dp else 1.dp)
                        .clip(CircleShape)
                        .background(LuxePitchBlack),
                    contentAlignment = Alignment.Center
                ) {
                    if (chat.type == "AI") {
                        Text("Æ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    } else {
                        val initial = chat.title.take(1).uppercase()
                        Text(
                            text = if (chat.type == "GROUP") "👥" else if (chat.type == "COMMUNITY") "🌐" else if (chat.type == "CHANNEL") "📢" else initial,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (chat.type == "DIRECT") 18.sp else 22.sp
                        )
                    }
                }
                if (chat.title.contains("Julian", ignoreCase = true)) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E)) // green-500
                            .border(2.dp, Color(0xFF050505), CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = chat.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (chat.isPinned) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("📌", fontSize = 11.sp)
                        }
                    }

                    // Format Time
                    val formatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
                    val timeString = formatter.format(Date(chat.timestamp))
                    Text(
                        text = timeString,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = chat.lastMessage,
                        color = if (chat.unreadCount > 0) Color.White else Color.Gray,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (chat.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp
                    )

                    if (chat.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2563EB)), // Sleek Blue 600
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.unreadCount.toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
