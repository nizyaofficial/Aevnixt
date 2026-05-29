package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CallOverlay(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val callState = viewModel.activeCallState
    if (!callState.isActive) return

    val infiniteTransition = rememberInfiniteTransition()
    // Cyber pulse animation for ringing halo
    val scalePulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val accentGradientForHalo = Brush.radialGradient(
        colors = listOf(AevnixtTeal.copy(alpha = 0.25f), Color.Transparent)
    )

    // Layout
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.94f)) // Luxury frosted dark background
            .clickable(enabled = false) {} // Intercept gestures
            .testTag("global_call_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Upper Section: Call parameters
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(FrostedGlassWhite)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SECURE COORDINATE TRANSMISSION",
                        color = Color.LightGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = callState.participantName,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                val durationText = remember(callState.durationSeconds) {
                    val mins = callState.durationSeconds / 60
                    val secs = callState.durationSeconds % 60
                    "%02d:%02d".format(mins, secs)
                }
                Text(
                    text = if (callState.status == "CONNECTED") "Connected • $durationText" else "Ringing line secure...",
                    color = if (callState.status == "CONNECTED") AevnixtTeal else Color.LightGray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Middle Section: Dynamic Ring/Halo or simulated Video stream visualizer
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                // If video call is enabled and connected, we show an incredibly beautiful stylized futuristic landscape card!
                if (callState.callType == "VIDEO" && callState.status == "CONNECTED" && callState.isVideoEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF13151D), Color(0xFF222630), Color(0xFF0F1115))
                                )
                            )
                            .border(1.dp, GlassOutline, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.FilterVintage,
                                contentDescription = null,
                                tint = AevnixtTeal.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "High-Fi Video Stream",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // Pulsating ring halo
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .scale(scalePulse)
                            .clip(CircleShape)
                            .background(accentGradientForHalo)
                    )

                    // Avatar Circle
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = PremiumGradients[viewModel.selectedAccentGradientIndex]
                                )
                            )
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = callState.participantName.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Lower Section: Calling Deck and decline buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                // Interactive controls row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 40.dp)
                ) {
                    // Mute Button
                    CallControlActionButton(
                        icon = if (callState.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        label = if (callState.isMuted) "Muted" else "Mute",
                        isActive = callState.isMuted,
                        onClick = { viewModel.toggleMute() }
                    )

                    // Speaker Button (Simulated / Video toggler)
                    CallControlActionButton(
                        icon = if (callState.isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                        label = if (callState.isVideoEnabled) "Cam Active" else "Cam Off",
                        isActive = callState.isVideoEnabled,
                        onClick = { viewModel.toggleVideo() }
                    )
                }

                // Call Accept / Reject actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (callState.isIncoming && callState.status == "RINGING") {
                        // Accept Call Trigger
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color.Green)
                                .clickable { viewModel.acceptIncomingCall() }
                                .testTag("accept_call_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Answer Call", tint = Color.White, modifier = Modifier.size(28.dp))
                        }

                        Spacer(modifier = Modifier.width(48.dp))
                    }

                    // Decline / End Call Trigger
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                            .clickable { viewModel.declineOrEndCall() }
                            .testTag("decline_call_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "Decline Call", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CallControlActionButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (isActive) Color.White else FrostedGlassWhite)
                .border(1.dp, if (isActive) Color.White else GlassOutline, CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) LuxePitchBlack else Color.White
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, color = Color.LightGray, fontSize = 11.sp)
    }
}
