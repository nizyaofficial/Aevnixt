package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.LoggedInState
import com.example.ui.theme.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun LoginScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    var isSigningUp by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showErrorMessage by remember { mutableStateOf<String?>(null) }

    val accentGradient = Brush.linearGradient(
        colors = PremiumGradients[viewModel.selectedAccentGradientIndex]
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxePitchBlack),
        contentAlignment = Alignment.Center
    ) {
        // Decorative rich cyber ambient background blurs
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopStart)
                .offset(x = (-80).dp, y = (-80).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AevnixtPurple.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 80.dp, y = 80.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AevnixtTeal.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
        )

        AnimatedContent(
            targetState = viewModel.loginState,
            transitionSpec = {
                fadeIn(animationSpec = spring()) + slideInHorizontally() with
                        fadeOut(animationSpec = spring()) + slideOutHorizontally()
            }
        ) { state ->
            when (state) {
                LoggedInState.SPLASH -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .border(1.dp, GlassOutline, RoundedCornerShape(24.dp)),
                            color = FrostedGlassWhite
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.background(accentGradient)
                            ) {
                                Text(
                                    text = "Æ",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 44.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "A E V N I X T",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 6.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Premium Communication Hub",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                LoggedInState.LOGIN, LoggedInState.SIGN_UP -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp)
                            .testTag("auth_container")
                    ) {
                        // Header
                        Surface(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, GlassOutline, RoundedCornerShape(18.dp)),
                            color = FrostedGlassWhite
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.background(accentGradient)
                            ) {
                                Text(
                                    text = "Æ",
                                    style = TextStyles.H1,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = if (isSigningUp) "Create Account" else "Welcome to Aevnixt",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = if (isSigningUp) "Start your luxury transmission secure space" else "The luxury standard for global message streams",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
                        )

                        // Error Banner if exists
                        showErrorMessage?.let { message ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                            ) {
                                Text(
                                    text = message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Username Field
                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                showErrorMessage = null
                            },
                            label = { Text("Username") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.LightGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AevnixtTeal,
                                unfocusedBorderColor = GlassOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = FrostedGlassDark,
                                unfocusedContainerColor = FrostedGlassDark
                            ),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("username_input")
                        )

                        // Password Field
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                showErrorMessage = null
                            },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.LightGray) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color.LightGray
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AevnixtTeal,
                                unfocusedBorderColor = GlassOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = FrostedGlassDark,
                                unfocusedContainerColor = FrostedGlassDark
                            ),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("password_input")
                        )

                        // Confirm Password (Sign-Up only)
                        AnimatedVisibility(visible = isSigningUp) {
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = {
                                    confirmPassword = it
                                    showErrorMessage = null
                                },
                                label = { Text("Confirm Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.LightGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AevnixtTeal,
                                    unfocusedBorderColor = GlassOutline,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = FrostedGlassDark,
                                    unfocusedContainerColor = FrostedGlassDark
                                ),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .testTag("confirm_password_input")
                            )
                        }

                        // Submit Button
                        Button(
                            onClick = {
                                if (username.isBlank() || password.isBlank()) {
                                    showErrorMessage = "Credentials cannot be blank"
                                    return@Button
                                }
                                if (isSigningUp) {
                                    if (password != confirmPassword) {
                                        showErrorMessage = "Passwords do not match"
                                    } else {
                                        viewModel.handleSignUpInitial(username, password) {
                                            showErrorMessage = "Username already exists"
                                        }
                                    }
                                } else {
                                    viewModel.handleSignIn(username, password) {
                                        showErrorMessage = "Invalid username or password"
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(accentGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isSigningUp) "Continue" else "Sign In",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Toggle Login/Signup Screen
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isSigningUp) "Already have an account? " else "Don't have an account? ",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = if (isSigningUp) "Sign In" else "Create Account",
                                color = AevnixtTeal,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .clickable {
                                        isSigningUp = !isSigningUp
                                        showErrorMessage = null
                                    }
                                    .testTag("toggle_auth_mode")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!isSigningUp) {
                            Text(
                                text = "Forgot Password?",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.clickable {
                                    showErrorMessage = "Contact your enterprise admin or input password used during local registration."
                                }
                            )
                        }
                    }
                }

                LoggedInState.PROFILE_CUSTOMIZATION -> {
                    var displayName by remember { mutableStateOf("") }
                    var bio by remember { mutableStateOf("") }
                    var selectedAvatarIndex by remember { mutableStateOf(0) }

                    val avatarOptions = listOf("👽", "🦁", "💎", "🛸", "👑", "🦊")

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp)
                            .testTag("customization_container")
                    ) {
                        Text(
                            text = "Customize Profile",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Set up your public transmit signature",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                        )

                        // Avatar Picker row
                        Text(
                            text = "Select Avatar Signature",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 24.dp)
                        ) {
                            avatarOptions.forEachIndexed { index, emoji ->
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selectedAvatarIndex == index) accentGradient else Brush.linearGradient(listOf(FrostedGlassWhite, FrostedGlassWhite))
                                        )
                                        .border(
                                            1.dp,
                                            if (selectedAvatarIndex == index) Color.White else GlassOutline,
                                            CircleShape
                                        )
                                        .clickable { selectedAvatarIndex = index },
                                    contentAlignment = Alignment.Center
                               ) {
                                    Text(text = emoji, fontSize = 24.sp)
                                }
                            }
                        }

                        // Display Name Input
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Display Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.LightGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AevnixtTeal,
                                unfocusedBorderColor = GlassOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = FrostedGlassDark,
                                unfocusedContainerColor = FrostedGlassDark
                            ),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("display_name_input")
                        )

                        // Bio Input
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Short Biography") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.LightGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AevnixtTeal,
                                unfocusedBorderColor = GlassOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = FrostedGlassDark,
                                unfocusedContainerColor = FrostedGlassDark
                            ),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp)
                                .testTag("bio_input")
                        )

                        // Complete Profile Setup
                        Button(
                            onClick = {
                                viewModel.handleSignUpComplete(
                                    displayName = displayName,
                                    bio = bio.ifBlank { "Aevnixt premium member. ${avatarOptions[selectedAvatarIndex]}" }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("setup_complete_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(accentGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "Enter Aevnixt",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        Icons.Default.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

object TextStyles {
    val H1 = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    )
}
