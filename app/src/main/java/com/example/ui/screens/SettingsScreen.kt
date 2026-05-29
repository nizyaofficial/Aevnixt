package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun SettingsScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    val loggedInUser by viewModel.currentUser.collectAsState()

    // Manage expanded accordion key: "" means none, otherwise represents unique title
    var expandedAccordionKey by remember { mutableStateOf("") }

    val accentGradient = Brush.linearGradient(
        colors = PremiumGradients[viewModel.selectedAccentGradientIndex]
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxePitchBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            // Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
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
                        text = "AEVNIXT CONSOLE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF60A5FA), // Sleek Blue 400
                        letterSpacing = 2.5.sp,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                // Quick Logout button
                IconButton(
                    onClick = { viewModel.handleLogout() },
                    modifier = Modifier.testTag("console_logout_button")
                ) {
                    Icon(
                        Icons.Default.Logout,
                        contentDescription = "Sign Out",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                "Secondary options & system preferences curated gracefully",
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // --- ALL 10 SECTIONS IN ORDER ---

            // 1. Account
            SettingsAccordionRow(
                title = "Account",
                icon = Icons.Default.Person,
                isSelected = expandedAccordionKey == "ACCOUNT",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "ACCOUNT") "" else "ACCOUNT" },
                testTag = "settings_account"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Text("Sovereign Username: ${loggedInUser?.username ?: "Client"}", color = Color.White, fontSize = 13.sp)
                    Text("Registered Contact: local_sqlite_session_encrypted", color = Color.Gray, fontSize = 11.sp)
                    Button(
                        onClick = { expandedAccordionKey = "" },
                        colors = ButtonDefaults.buttonColors(containerColor = FrostedGlassDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Personal Information Recovery", color = Color.White, fontSize = 12.sp)
                    }
                    Text(
                        "Delete Local Session Identity",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.handleLogout() }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Privacy
            SettingsAccordionRow(
                title = "Privacy Controls",
                icon = Icons.Default.Lock,
                isSelected = expandedAccordionKey == "PRIVACY",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "PRIVACY") "" else "PRIVACY" },
                testTag = "settings_privacy"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Last Seen Controls", color = Color.White, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Everyone", "Nobody").forEach { label ->
                                val isSel = viewModel.lastSeenPrivacy == label
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) Color.White else FrostedGlassDark)
                                        .clickable { viewModel.lastSeenPrivacy = label }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(label, color = if (isSel) LuxePitchBlack else Color.LightGray, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Online status controls", color = Color.White, fontSize = 13.sp)
                        Text("Synced with Presence", color = AevnixtTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Read Receipts status", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = viewModel.readReceiptsEnabled,
                            onCheckedChange = { viewModel.readReceiptsEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = AevnixtTeal)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Security
            SettingsAccordionRow(
                title = "Security & Encryption",
                icon = Icons.Default.Shield,
                isSelected = expandedAccordionKey == "SECURITY",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "SECURITY") "" else "SECURITY" },
                testTag = "settings_security"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Biometric Authentication", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = viewModel.isBiometricsEnabled,
                            onCheckedChange = { viewModel.isBiometricsEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = AevnixtTeal)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Two-Factor Cryptography (2FA)", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = viewModel.isTwoFactorEnabled,
                            onCheckedChange = { viewModel.isTwoFactorEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = AevnixtTeal)
                        )
                    }

                    Text("Active Login Sessions: Paris, France • Apple MacBook Pro 16\"", color = Color.Gray, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. Notifications
            SettingsAccordionRow(
                title = "Notification Limits",
                icon = Icons.Default.Notifications,
                isSelected = expandedAccordionKey == "NOTIFICATIONS",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "NOTIFICATIONS") "" else "NOTIFICATIONS" },
                testTag = "settings_notifications"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Message Previews", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = viewModel.notifyPreviews,
                            onCheckedChange = { viewModel.notifyPreviews = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = AevnixtTeal)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("In-App Sounds & Vibration", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = viewModel.notifySoundEnabled,
                            onCheckedChange = { viewModel.notifySoundEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = AevnixtTeal)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 5. Appearance
            SettingsAccordionRow(
                title = "Appearance Settings",
                icon = Icons.Default.Palette,
                isSelected = expandedAccordionKey == "APPEARANCE",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "APPEARANCE") "" else "APPEARANCE" },
                testTag = "settings_appearance"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    // Dark mode toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Theme Mode", color = Color.White, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(true to "Dark Space", false to "Apple Light").forEach { (v, lbl) ->
                                val isSel = viewModel.isDarkMode == v
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) Color.White else FrostedGlassDark)
                                        .clickable { viewModel.isDarkMode = v }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(lbl, color = if (isSel) LuxePitchBlack else Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Grid Accent colors selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Neon Accent Gradients", color = Color.Gray, fontSize = 11.sp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PremiumGradients.forEachIndexed { idx, cols ->
                                val isSel = viewModel.selectedAccentGradientIndex == idx
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(cols))
                                        .border(
                                            if (isSel) 2.dp else 1.dp,
                                            if (isSel) Color.White else Color.Transparent,
                                            CircleShape
                                        )
                                        .clickable { viewModel.selectedAccentGradientIndex = idx }
                                )
                            }
                        }
                    }

                    // Font Size controls
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Font scale modifier", color = Color.White, fontSize = 13.sp)
                            Text(
                                if (viewModel.textScaleFactor > 1.1f) "Expanded Large"
                                else if (viewModel.textScaleFactor < 0.9f) "Compact Mini"
                                else "Standard Balanced",
                                color = AevnixtTeal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = viewModel.textScaleFactor,
                            onValueChange = { viewModel.textScaleFactor = it },
                            valueRange = 0.8f..1.2f,
                            steps = 2,
                            colors = SliderDefaults.colors(
                                activeTrackColor = AevnixtTeal,
                                thumbColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 6. Storage & Data
            SettingsAccordionRow(
                title = "Storage Management",
                icon = Icons.Default.Storage,
                isSelected = expandedAccordionKey == "STORAGE",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "STORAGE") "" else "STORAGE" },
                testTag = "settings_storage"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cached Space Used", color = Color.White, fontSize = 13.sp)
                            Text(
                                text = if (viewModel.cacheSizeMb > 0) "%.1f MB of temporary audio-visual assets cached".format(viewModel.cacheSizeMb) else "0.0 MB Clean",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                        if (viewModel.cacheSizeMb > 0) {
                            Text(
                                "DRAIN CACHE",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .clickable { viewModel.clearCache() }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Data Saver Mode", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = viewModel.dataSaverEnabled,
                            onCheckedChange = { viewModel.dataSaverEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = AevnixtTeal)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 7. AI Features
            SettingsAccordionRow(
                title = "AI Features",
                icon = Icons.Default.Hub,
                isSelected = expandedAccordionKey == "AI_FEATURES",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "AI_FEATURES") "" else "AI_FEATURES" },
                testTag = "settings_ai_features"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Text("Auto Generative Assistant: Installed", color = Color.White, fontSize = 13.sp)
                    Text("Smart Replies suggestions shelf: True", color = Color.LightGray, fontSize = 12.sp)
                    Text("Voice-to-Text dynamic transcription engine: Enabled", color = Color.Gray, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 8. Language & Region
            SettingsAccordionRow(
                title = "Language & Region",
                icon = Icons.Default.Language,
                isSelected = expandedAccordionKey == "LANGUAGE",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "LANGUAGE") "" else "LANGUAGE" },
                testTag = "settings_language"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Text("Current Preferred Language: ${viewModel.selectedLanguage}", color = Color.White, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("English (US)", "Français", "Español").forEach { lang ->
                            val isSel = viewModel.selectedLanguage == lang
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) Color.White else FrostedGlassDark)
                                    .clickable { viewModel.selectedLanguage = lang }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(lang, color = if (isSel) LuxePitchBlack else Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 9. Help & Support
            SettingsAccordionRow(
                title = "Help & Support Center",
                icon = Icons.Default.HelpOutline,
                isSelected = expandedAccordionKey == "HELP",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "HELP") "" else "HELP" },
                testTag = "settings_help"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Text("Sovereign Helpdesk: online", color = AevnixtTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Contact Support: support@aevnixt.net", color = Color.White, fontSize = 13.sp)
                    Text("Privacy & Terms specification matches standard secure frameworks.", color = Color.Gray, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 10. About
            SettingsAccordionRow(
                title = "About Console",
                icon = Icons.Default.Info,
                isSelected = expandedAccordionKey == "ABOUT",
                onClick = { expandedAccordionKey = if (expandedAccordionKey == "ABOUT") "" else "ABOUT" },
                testTag = "settings_about"
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Text("App Version: Aevnixt Pro v2.0 Premium", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Build Signature: SQLite Room, Jetpack Compose UI Edge-To-Edge", color = Color.LightGray, fontSize = 11.sp)
                    Text("Aevnixt Technologies Net Corporation. All licenses synced.", color = Color.Gray, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(120.dp)) // padding for navigation tab bar
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SettingsAccordionRow(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LuxeDarkGrey),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, if (isSelected) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f), RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(FrostedGlassWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    imageVector = if (isSelected) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.LightGray
                )
            }

            AnimatedVisibility(
                visible = isSelected,
                enter = expandVertically(animationSpec = spring()) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring()) + fadeOut()
            ) {
                content()
            }
        }
    }
}
