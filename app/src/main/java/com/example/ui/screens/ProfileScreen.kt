package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.NavigationTab
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val currentUser by viewModel.currentUser.collectAsState()
    var isEditingProfile by remember { mutableStateOf(false) }

    val accentGradient = Brush.linearGradient(
        colors = PremiumGradients[viewModel.selectedAccentGradientIndex]
    )

    val goldGradient = Brush.linearGradient(
        colors = listOf(AevnixtGold, Color(0xFF9E7E1D), AevnixtGold)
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
        ) {
            // Header with Settings redirect shortcut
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
                        text = "LUXE SPACES",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF60A5FA), // Sleek Blue 400
                        letterSpacing = 2.5.sp,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.selectTab(NavigationTab.SETTINGS) },
                    modifier = Modifier.testTag("profile_settings_shortcut")
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Settings Shortcut",
                        tint = Color.LightGray
                    )
                }
            }

            // Edit profile dialog
            if (isEditingProfile) {
                var nameInput by remember { mutableStateOf(viewModel.currentDisplayNameInput) }
                var bioInput by remember { mutableStateOf(viewModel.currentBioInput) }
                var statusInput by remember { mutableStateOf(currentUser?.status ?: "Online") }

                AlertDialog(
                    onDismissRequest = { isEditingProfile = false },
                    containerColor = LuxeDarkGrey,
                    shape = RoundedCornerShape(24.dp),
                    title = {
                        Text("Edit Signature", color = Color.White, fontWeight = FontWeight.Bold)
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Display Name") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AevnixtTeal,
                                    unfocusedBorderColor = GlassOutline,
                                    focusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = bioInput,
                                onValueChange = { bioInput = it },
                                label = { Text("Short biography") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AevnixtTeal,
                                    unfocusedBorderColor = GlassOutline,
                                    focusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            // Elegant status picker
                            Text("Current Transmit Status", color = Color.Gray, fontSize = 12.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Online", "Away", "Do Not Disturb").forEach { stat ->
                                    val isSel = statusInput == stat
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSel) Color.White else FrostedGlassDark)
                                            .border(1.dp, if (isSel) Color.White else GlassOutline, RoundedCornerShape(10.dp))
                                            .clickable { statusInput = stat }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(stat, color = if (isSel) LuxePitchBlack else Color.LightGray, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.triggerSaveProfile(nameInput, bioInput, statusInput)
                                isEditingProfile = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AevnixtTeal)
                        ) {
                            Text("Save", color = LuxePitchBlack, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { isEditingProfile = false }) {
                            Text("Cancel", color = Color.Gray)
                        }
                    }
                )
            }

            // Core Profile Display Info Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(LuxeDarkGrey)
                    .border(1.dp, GlassOutline, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile avatar with presence ring
                val statusColor = when (currentUser?.status) {
                    "Online" -> Color.Green
                    "Away" -> Color.Yellow
                    "Do Not Disturb" -> Color.Red
                    else -> Color.Green
                }
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(accentGradient)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (currentUser?.displayName ?: "A").take(1).uppercase(),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                            .border(2.dp, LuxePitchBlack, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentUser?.displayName ?: "Aevnixt Client",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "@${currentUser?.username ?: "client"}",
                        color = AevnixtTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentUser?.bio ?: "Connecting design coordinates globally.",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        maxLines = 2
                    )
                }

                IconButton(
                    onClick = { isEditingProfile = true },
                    modifier = Modifier.testTag("edit_profile_dialog_btn")
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Premium Membership Badge Card (Apple quality glowing design)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, AevnixtGold.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    .testTag("premium_membership_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = LuxeDarkGrey)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1D1B13), Color(0xFF0C0A04))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(goldGradient)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "PLATINUM ACCESS",
                                    color = LuxePitchBlack,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Aevnixt Sovereign Space",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                "Active • Automatic on-device renews enabled",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }

                        Text("💎", fontSize = 34.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable Category shortcuts & grids
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Shared Media Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Shared Transmit Media",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text("See All", color = AevnixtTeal, fontSize = 11.sp)
                }

                // Grid of gorgeous simulated shared media photos (representing luxury assets)
                val mediaEmojis = listOf("🚀 Studio Render", "🎨 Brand Design", "📊 Analytics Q2", "🧱 UX Wireframes")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mediaEmojis.forEach { title ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(FrostedGlassDark)
                                .border(1.dp, GlassOutline, RoundedCornerShape(12.dp))
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = Color.LightGray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Short list of Linked devices
                Text(
                    "Linked Secured Devices",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = LuxeDarkGrey),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassOutline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeviceSignatureRow("Apple MacBook Pro 16\"", "Active now • Cupertino, CA")
                        DeviceSignatureRow("iPad Pro Space Gray", "Synced 5 minutes ago • Paris, FR")
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceSignatureRow(deviceName: String, location: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.LaptopMac,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(deviceName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(location, color = Color.Gray, fontSize = 11.sp)
        }
        Text("Active", color = AevnixtTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
