package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.*
import com.example.ui.screens.*
import com.example.ui.theme.LuxePitchBlack
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = viewModel.isDarkMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (viewModel.isDarkMode) LuxePitchBlack else Color.White)
                ) {
                    if (viewModel.loginState != LoggedInState.MAIN) {
                        LoginScreen(viewModel = viewModel)
                    } else {
                        MainLayout(viewModel = viewModel)
                    }

                    // Global call overlay
                    CallOverlay(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainLayout(viewModel: AppViewModel) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Animated bottom navigation bar hides when actively inside a private chat window
            AnimatedVisibility(
                visible = viewModel.activeChat == null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                NavigationBar(
                    modifier = Modifier.testTag("app_navigation_bar"),
                    containerColor = if (viewModel.isDarkMode) Color(0xFF0A0A0A) else Color(0xFFF2F4F8),
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = viewModel.currentTab == NavigationTab.CHATS,
                        onClick = { viewModel.selectTab(NavigationTab.CHATS) },
                        icon = {
                            Icon(
                                imageVector = if (viewModel.currentTab == NavigationTab.CHATS) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Chats"
                            )
                        },
                        label = { Text("Chats", style = MaterialTheme.typography.labelSmall, fontWeight = if (viewModel.currentTab == NavigationTab.CHATS) FontWeight.Bold else FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF3B82F6),
                            selectedTextColor = Color(0xFF3B82F6),
                            indicatorColor = Color(0x262563EB),
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            unselectedTextColor = Color.White.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("nav_tab_chats")
                    )
                    NavigationBarItem(
                        selected = viewModel.currentTab == NavigationTab.CALLS,
                        onClick = { viewModel.selectTab(NavigationTab.CALLS) },
                        icon = {
                            Icon(
                                imageVector = if (viewModel.currentTab == NavigationTab.CALLS) Icons.Filled.Call else Icons.Outlined.Call,
                                contentDescription = "Calls"
                            )
                        },
                        label = { Text("Calls", style = MaterialTheme.typography.labelSmall, fontWeight = if (viewModel.currentTab == NavigationTab.CALLS) FontWeight.Bold else FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF3B82F6),
                            selectedTextColor = Color(0xFF3B82F6),
                            indicatorColor = Color(0x262563EB),
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            unselectedTextColor = Color.White.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("nav_tab_calls")
                    )
                    NavigationBarItem(
                        selected = viewModel.currentTab == NavigationTab.PROFILE,
                        onClick = { viewModel.selectTab(NavigationTab.PROFILE) },
                        icon = {
                            Icon(
                                imageVector = if (viewModel.currentTab == NavigationTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                contentDescription = "Profile"
                            )
                        },
                        label = { Text("Profile", style = MaterialTheme.typography.labelSmall, fontWeight = if (viewModel.currentTab == NavigationTab.PROFILE) FontWeight.Bold else FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF3B82F6),
                            selectedTextColor = Color(0xFF3B82F6),
                            indicatorColor = Color(0x262563EB),
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            unselectedTextColor = Color.White.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("nav_tab_profile")
                    )
                    NavigationBarItem(
                        selected = viewModel.currentTab == NavigationTab.SETTINGS,
                        onClick = { viewModel.selectTab(NavigationTab.SETTINGS) },
                        icon = {
                            Icon(
                                imageVector = if (viewModel.currentTab == NavigationTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = "Settings"
                            )
                        },
                        label = { Text("Settings", style = MaterialTheme.typography.labelSmall, fontWeight = if (viewModel.currentTab == NavigationTab.SETTINGS) FontWeight.Bold else FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF3B82F6),
                            selectedTextColor = Color(0xFF3B82F6),
                            indicatorColor = Color(0x262563EB),
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            unselectedTextColor = Color.White.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("nav_tab_settings")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (viewModel.currentTab) {
                NavigationTab.CHATS -> {
                    if (viewModel.activeChat != null) {
                        ConversationScreen(viewModel = viewModel)
                    } else {
                        ChatsScreen(viewModel = viewModel)
                    }
                }
                NavigationTab.CALLS -> {
                    CallsScreen(viewModel = viewModel)
                }
                NavigationTab.PROFILE -> {
                    ProfileScreen(viewModel = viewModel)
                }
                NavigationTab.SETTINGS -> {
                    SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}
