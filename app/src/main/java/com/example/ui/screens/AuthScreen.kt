package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.createAccountWithEmailPassword
import com.example.data.remote.onGoogleSignInClicked
import com.example.data.remote.sendPasswordReset
import com.example.data.remote.signInWithEmailPassword
import com.example.ui.components.ArenaX24Crest
import com.example.ui.theme.ArenaAmber
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaCardElevated
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedContainer
import com.example.ui.theme.ArenaRedGlow
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaWhite
import com.example.util.AuthValidation

private enum class AuthPanelMode {
    NONE,
    EMAIL_LOGIN,
    CREATE_ACCOUNT
}

@Composable
fun AuthScreen(
    skipAutoSignIn: Boolean = false,
    onBeforeSignUpMutation: () -> Unit = {},
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var authInfo by remember { mutableStateOf<String?>(null) }
    var activeMode by remember { mutableStateOf(AuthPanelMode.NONE) }

    // Email form states
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    // Attempt silent authorized-account sign-in once on startup unless returning from Guest Mode
    LaunchedEffect(skipAutoSignIn) {
        if (!skipAutoSignIn) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = { /* Stay on interactive AuthScreen */ },
                scope = scope
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
    ) {
        // Atmospheric hero artwork
        Image(
            painter = painterResource(id = R.drawable.img_hero_arena),
            contentDescription = "ArenaX24 Championship Stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ArenaBlack.copy(alpha = 0.25f),
                            ArenaBlack.copy(alpha = 0.88f),
                            ArenaBlack
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // Brand crest + trophy glow
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = ArenaCard.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, ArenaRed.copy(alpha = 0.65f))
            ) {
                Box(
                    modifier = Modifier.padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ArenaX24Crest(size = 64.dp)
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ARENA",
                    style = MaterialTheme.typography.displayLarge,
                    color = ArenaWhite
                )
                Text(
                    text = "X24",
                    style = MaterialTheme.typography.displayLarge,
                    color = ArenaRed
                )
            }

            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.labelLarge,
                color = ArenaRedGlow
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.auth_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = ArenaTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 420.dp)
            )

            Spacer(Modifier.height(18.dp))

            // Existing feature highlights preserved
            Column(
                modifier = Modifier.widthIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuthFeatureTile(
                    icon = Icons.Filled.EmojiEvents,
                    tint = ArenaRed,
                    title = "7 Competitive Categories",
                    subtitle = "Full Map Solo, Lone Wolf 1v1/2v2, Clash Squad, Free & Night Ops"
                )
                AuthFeatureTile(
                    icon = Icons.Filled.Lock,
                    tint = ArenaGreen,
                    title = "Protected Room Credentials",
                    subtitle = "Room ID & Password unlock strictly for verified registered players"
                )
                AuthFeatureTile(
                    icon = Icons.Filled.MonetizationOn,
                    tint = ArenaGold,
                    title = "Non-Monetary Virtual Coins",
                    subtitle = "100% Free entry — earn daily login streaks, points & achievements"
                )
            }

            Spacer(Modifier.height(20.dp))

            if (authError != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaRedContainer),
                    border = BorderStroke(1.dp, ArenaRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = authError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaWhite,
                        modifier = Modifier
                            .padding(12.dp)
                            .testTag("auth_error_banner")
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (authInfo != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaGreen.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = authInfo!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            // 1. CONTINUE WITH GOOGLE
            Button(
                onClick = {
                    authError = null
                    authInfo = null
                    isSigningIn = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isSigningIn = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isSigningIn = false
                            authError = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isSigningIn = false
                            authError = "Google Sign-In was cancelled. Select an account or use Email Login."
                        }
                    )
                },
                enabled = !isSigningIn,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaRed,
                    contentColor = ArenaWhite
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .heightIn(min = 54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isSigningIn && activeMode == AuthPanelMode.NONE) {
                    CircularProgressIndicator(
                        color = ArenaWhite,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("AUTHENTICATING...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.sign_in_with_google).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 2. LOGIN WITH EMAIL  &  3. CREATE NEW ACCOUNT selectors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        authError = null
                        authInfo = null
                        activeMode = if (activeMode == AuthPanelMode.EMAIL_LOGIN) AuthPanelMode.NONE else AuthPanelMode.EMAIL_LOGIN
                    },
                    enabled = !isSigningIn,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (activeMode == AuthPanelMode.EMAIL_LOGIN) ArenaRedContainer else ArenaCard,
                        contentColor = ArenaWhite
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (activeMode == AuthPanelMode.EMAIL_LOGIN) ArenaRed else ArenaBorder
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("open_email_login_button")
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(17.dp), tint = ArenaRedGlow)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "LOGIN WITH EMAIL",
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedButton(
                    onClick = {
                        authError = null
                        authInfo = null
                        activeMode = if (activeMode == AuthPanelMode.CREATE_ACCOUNT) AuthPanelMode.NONE else AuthPanelMode.CREATE_ACCOUNT
                    },
                    enabled = !isSigningIn,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (activeMode == AuthPanelMode.CREATE_ACCOUNT) ArenaRedContainer else ArenaCard,
                        contentColor = ArenaWhite
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (activeMode == AuthPanelMode.CREATE_ACCOUNT) ArenaRed else ArenaBorder
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("open_create_account_button")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(17.dp), tint = ArenaRedGlow)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "CREATE ACCOUNT",
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Expandable Email Login / Registration Form
            AnimatedVisibility(visible = activeMode != AuthPanelMode.NONE) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (activeMode == AuthPanelMode.CREATE_ACCOUNT) {
                                "CREATE ARENAX24 ACCOUNT"
                            } else {
                                "LOGIN WITH EMAIL"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = ArenaWhite
                        )

                        if (activeMode == AuthPanelMode.CREATE_ACCOUNT) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it; authError = null },
                                label = { Text("Full Name") },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = ArenaRedGlow) },
                                singleLine = true,
                                colors = authFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_fullname_input")
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; authError = null },
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = ArenaRedGlow) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = authFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("email_auth_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; authError = null },
                            label = { Text("Password (min 6 chars)") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = ArenaRedGlow) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                        tint = ArenaTextSecondary
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            colors = authFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_auth_input")
                        )

                        if (activeMode == AuthPanelMode.CREATE_ACCOUNT) {
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; authError = null },
                                label = { Text("Confirm Password") },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = ArenaRedGlow) },
                                trailingIcon = {
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (confirmPasswordVisible) "Hide confirm password" else "Show confirm password",
                                            tint = ArenaTextSecondary
                                        )
                                    }
                                }
                                ,
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                colors = authFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("confirm_password_auth_input")
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        authError = null
                                        authInfo = null
                                        isSigningIn = true
                                        sendPasswordReset(
                                            email = email,
                                            onResetSent = { msg ->
                                                isSigningIn = false
                                                authInfo = msg
                                            },
                                            onResetError = { msg ->
                                                isSigningIn = false
                                                authError = msg
                                            },
                                            scope = scope
                                        )
                                    },
                                    enabled = !isSigningIn,
                                    modifier = Modifier.testTag("forgot_password_button")
                                ) {
                                    Text("Forgot Password?", color = ArenaRedGlow)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                authError = null
                                authInfo = null
                                if (activeMode == AuthPanelMode.CREATE_ACCOUNT) {
                                    val err = AuthValidation.validateEmailRegistration(
                                        fullName = fullName,
                                        email = email,
                                        password = password,
                                        confirmPassword = confirmPassword
                                    )
                                    if (err != null) {
                                        authError = err
                                    } else {
                                        isSigningIn = true
                                        createAccountWithEmailPassword(
                                            fullName = fullName,
                                            email = email,
                                            password = password,
                                            confirmPassword = confirmPassword,
                                            onBeforeFirebaseAuth = onBeforeSignUpMutation,
                                            onAuthSuccess = {
                                                isSigningIn = false
                                                onAuthSuccess()
                                            },
                                            onAuthError = { msg ->
                                                isSigningIn = false
                                                authError = msg
                                            },
                                            scope = scope
                                        )
                                    }
                                } else {
                                    val err = AuthValidation.validateEmailLogin(email, password)
                                    if (err != null) {
                                        authError = err
                                    } else {
                                        isSigningIn = true
                                        signInWithEmailPassword(
                                            email = email,
                                            password = password,
                                            onAuthSuccess = {
                                                isSigningIn = false
                                                onAuthSuccess()
                                            },
                                            onAuthError = { msg ->
                                                isSigningIn = false
                                                authError = msg
                                            },
                                            scope = scope
                                        )
                                    }
                                }
                            },
                            enabled = !isSigningIn,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArenaRed,
                                contentColor = ArenaWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag(
                                    if (activeMode == AuthPanelMode.CREATE_ACCOUNT) {
                                        "submit_create_account_button"
                                    } else {
                                        "submit_email_login_button"
                                    }
                                )
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    color = ArenaWhite,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = if (activeMode == AuthPanelMode.CREATE_ACCOUNT) {
                                        "CREATE NEW ACCOUNT"
                                    } else {
                                        "LOGIN WITH EMAIL"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = ArenaBorder)
                Text(
                    text = "  OR EXPLORE DEMO  ",
                    style = MaterialTheme.typography.labelSmall,
                    color = ArenaTextMuted
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = ArenaBorder)
            }

            Spacer(Modifier.height(12.dp))

            // 4. CONTINUE AS GUEST (Read-Only Demo Mode)
            OutlinedButton(
                onClick = {
                    authError = null
                    authInfo = null
                    onContinueAsGuest()
                },
                enabled = !isSigningIn,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ArenaCardElevated,
                    contentColor = ArenaWhite
                ),
                border = BorderStroke(1.dp, ArenaAmber.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .heightIn(min = 52.dp)
                    .testTag("continue_as_guest_button")
            ) {
                Text(
                    text = stringResource(R.string.continue_as_guest).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = ArenaWhite
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = ArenaAmber.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ArenaAmber.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = stringResource(R.string.demo_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = ArenaAmber,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.non_monetary_notice),
                style = MaterialTheme.typography.bodySmall,
                color = ArenaTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 420.dp)
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ArenaBlack,
    unfocusedContainerColor = ArenaBlack,
    focusedBorderColor = ArenaRed,
    unfocusedBorderColor = ArenaBorder,
    focusedTextColor = ArenaWhite,
    unfocusedTextColor = ArenaWhite,
    focusedLabelColor = ArenaRedGlow,
    unfocusedLabelColor = ArenaTextMuted
)

@Composable
private fun AuthFeatureTile(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        border = BorderStroke(1.dp, ArenaBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ArenaWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ArenaTextSecondary
                )
            }
        }
    }
}
