package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.LocalCall
import com.example.ui.AppViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CallsScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val calls by viewModel.callsList.collectAsState()
    var selectedCallFilter by remember { mutableStateOf("ALL") } // "ALL", "MISSED", "SCHEDULED"

    val accentGradient = Brush.linearGradient(
        colors = PremiumGradients[viewModel.selectedAccentGradientIndex]
    )

    // Filter calls
    val filteredCalls = calls.filter { call ->
        when (selectedCallFilter) {
            "ALL" -> true
            "MISSED" -> call.status == "MISSED"
            "SCHEDULED" -> call.isScheduled
            else -> true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxePitchBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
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
                        text = "CALLS NETWORK",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF60A5FA), // Sleek Blue 400
                        letterSpacing = 2.5.sp,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Schedule call action icon
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), CircleShape)
                            .clickable { viewModel.isScheduleCallDialogVisible = true }
                            .testTag("schedule_call_dial_icon"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = "Schedule Call",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Clear Call history action icon
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), CircleShape)
                            .clickable { viewModel.clearCache() }
                            .testTag("clear_calls_history_icon"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Clear Logs",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Tabs / Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "All Transmissions", "MISSED" to "Missed Logs", "SCHEDULED" to "Scheduled Slots").forEach { (key, label) ->
                    val isSelected = selectedCallFilter == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) Color.White else FrostedGlassDark)
                            .border(1.dp, if (isSelected) Color.White else GlassOutline, RoundedCornerShape(14.dp))
                            .clickable { selectedCallFilter = key }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("calls_filter_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) LuxePitchBlack else Color.LightGray,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Calls List
            if (filteredCalls.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text("📞", fontSize = 48.sp, modifier = Modifier.padding(bottom = 12.dp))
                        Text(
                            text = "No Connection Logs",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Dial a custom secure line or schedule a luxury coordinate meeting directly.",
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
                    items(filteredCalls, key = { it.callId }) { call ->
                        CallItemCard(
                            call = call,
                            onDial = { viewModel.handleInitiateCall(call.participantName, call.callType) },
                            accentGradient = accentGradient
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }

        // Schedule Call Dialog
        if (viewModel.isScheduleCallDialogVisible) {
            AlertDialog(
                onDismissRequest = { viewModel.isScheduleCallDialogVisible = false },
                containerColor = LuxeDarkGrey,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        "Schedule Secure Call",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Identify the client signature or display handle to reserve a high-fidelity voice log appointment.",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        OutlinedTextField(
                            value = viewModel.scheduleCallTargetName,
                            onValueChange = { viewModel.scheduleCallTargetName = it },
                            placeholder = { Text("Contact or team handle...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AevnixtTeal,
                                unfocusedBorderColor = GlassOutline,
                                focusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_call_name_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.submitScheduledCall() },
                        colors = ButtonDefaults.buttonColors(containerColor = AevnixtTeal)
                    ) {
                        Text("Reserve", color = LuxePitchBlack, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.isScheduleCallDialogVisible = false }) {
                        Text("Cancel", color = Color.LightGray)
                    }
                },
                modifier = Modifier.testTag("schedule_call_dialog")
            )
        }
    }
}

@Composable
fun CallItemCard(
    call: LocalCall,
    onDial: () -> Unit,
    accentGradient: Brush,
    modifier: Modifier = Modifier
) {
    val date = Date(call.timestamp)
    val formatter = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()) }
    val formattedTime = formatter.format(date)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(24.dp))
            .clickable { onDial() }
            .testTag("call_card_${call.callId}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LuxeDarkGrey)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Initial Icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(FrostedGlassWhite)
                    .border(1.dp, GlassOutline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (call.isScheduled) "📅" else if (call.callType == "VIDEO") "📹" else "📞",
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = call.participantName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Direction Indicator Icon
                    val statusColor = when (call.status) {
                        "MISSED" -> Color.Red
                        "SCHEDULED" -> AevnixtTeal
                        "INCOMING" -> AevnixtTeal
                        "OUTGOING" -> Color.LightGray
                        else -> Color.Gray
                    }
                    val statusText = when (call.status) {
                        "MISSED" -> "Missed"
                        "SCHEDULED" -> "Scheduled reservation"
                        "INCOMING" -> "Incoming • ${call.durationSeconds}s"
                        "OUTGOING" -> "Outgoing • ${call.durationSeconds}s"
                        else -> "Connected"
                    }
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = "$statusText • $formattedTime",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }

            IconButton(onClick = onDial) {
                Icon(
                    imageVector = if (call.callType == "VIDEO") Icons.Default.Videocam else Icons.Default.Call,
                    tint = AevnixtTeal,
                    contentDescription = "Trigger Call"
                )
            }
        }
    }
}
