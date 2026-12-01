package com.rent2ride.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.rent2ride.app.util.Constants
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rent2ride.app.ui.components.TrustPill
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.*
import com.rent2ride.app.util.Resource
import androidx.compose.runtime.rememberCoroutineScope
import com.rent2ride.app.util.Validators

enum class LoginMode { RIDER, OWNER }

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    var mode by remember { mutableStateOf(LoginMode.RIDER) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val otpSentState by viewModel.otpSentState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(Constants.GOOGLE_WEB_CLIENT_ID)
            .build()
        GoogleSignIn.getClient(context, gso)
    }
    val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        scope.launch {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val accessToken = withContext(Dispatchers.IO) {
                    com.google.android.gms.auth.GoogleAuthUtil.getToken(
                        context,
                        account.account!!,
                        "oauth2:openid email profile"
                    )
                }
                viewModel.socialLogin(
                    "google",
                    accessToken,
                    account.id,
                    account.email,
                    account.displayName,
                    account.photoUrl?.toString()
                )
            } catch (e: Exception) {
                val message = if (e is ApiException && e.statusCode == 10) {
                    "Google sign-in is not configured for this app (error 10). Add package com.rent2ride.app and SHA-1 27:A3:2C:22:E9:31:69:BC:CF:C8:DE:DF:A0:41:E5:C3:E6:99:08:3C in Google Cloud Console."
                } else {
                    "Google sign-in failed: ${e.localizedMessage ?: "unknown error"}"
                }
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    LaunchedEffect(loginState) {
        when (loginState) {
            is Resource.Success -> {
                val user = (loginState as Resource.Success).data
                val dest = if (user?.roles?.contains("ROLE_OWNER") == true) {
                    Screen.OwnerDashboard.route
                } else {
                    Screen.Home.route
                }
                navController.navigate(dest) { popUpTo(0) { inclusive = true } }
                viewModel.resetStates()
            }
            is Resource.Error -> snackbarHostState.showSnackbar(loginState?.message ?: "Login failed")
            else -> {}
        }
    }

    LaunchedEffect(otpSentState) {
        when (otpSentState) {
            is Resource.Success -> {
                otpSent = true
                snackbarHostState.showSnackbar("OTP sent to $phone")
            }
            is Resource.Error -> snackbarHostState.showSnackbar(otpSentState?.message ?: "Could not send OTP")
            else -> {}
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Obsidian Brand Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(ObsidianNavy, Color(0xFF172554))))
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(12.dp), color = RoyalBlue, modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.DirectionsCar, null, tint = Color.White)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Rent2Ride", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Cars & Bikes · One Journey", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = when (mode) {
                            LoginMode.RIDER -> "Sign In to Rent2Ride"
                            LoginMode.OWNER -> "Fleet Owner Portal"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = when (mode) {
                            LoginMode.RIDER -> "Sign in for paperless digital KYC & instant UPI booking"
                            LoginMode.OWNER -> "Enter your registered owner email — no password required"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }

            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                // Mode Switcher
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = mode == LoginMode.RIDER,
                        onClick = { mode = LoginMode.RIDER; emailError = null; passwordError = null },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("Rider") }
                    SegmentedButton(
                        selected = mode == LoginMode.OWNER,
                        onClick = { mode = LoginMode.OWNER; emailError = null },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("Owner") }
                }

                Spacer(Modifier.height(24.dp))

                when (mode) {
                    LoginMode.RIDER -> {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; emailError = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Registered Email Address") },
                            leadingIcon = { Icon(Icons.Outlined.Email, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            isError = emailError != null,
                            supportingText = emailError?.let { { Text(it) } },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; passwordError = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, null)
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            isError = passwordError != null,
                            supportingText = passwordError?.let { { Text(it) } },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            TextButton(onClick = { showForgotDialog = true }) {
                                Text("Forgot Password?")
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                emailError = Validators.validateEmail(email)
                                passwordError = Validators.validatePassword(password)
                                if (emailError == null && passwordError == null) viewModel.login(email, password)
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = loginState !is Resource.Loading,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (loginState is Resource.Loading) {
                                CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Sign In", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { googleLauncher.launch(googleSignInClient.signInIntent) },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = loginState !is Resource.Loading,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Continue with Google", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    LoginMode.OWNER -> {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; emailError = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Registered Owner Email") },
                            leadingIcon = { Icon(Icons.Outlined.Badge, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                            isError = emailError != null,
                            supportingText = emailError?.let { { Text(it) } },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = {
                                emailError = Validators.validateEmail(email)
                                if (emailError == null) viewModel.ownerLogin(email)
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = loginState !is Resource.Loading,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (loginState is Resource.Loading) {
                                CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Continue as Owner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("New to Rent2Ride?", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { navController.navigate(Screen.Register.route) }) {
                        Text("Register Now", fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = {
                    navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } }
                }) {
                    Text("Browse Fleet as Guest", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrustPill("Zero Deposit", Icons.Outlined.VerifiedUser, SuccessGreen)
                    TrustPill("2-Min KYC", Icons.Outlined.Speed, RoyalBlue)
                    TrustPill("Insured", Icons.Outlined.Security, WarningAmber)
                }
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Reset Password") },
            text = {
                Text("Please contact Rent2Ride support at +91 9161008700 or support@rente-ridee.in from your registered email to reset your password.")
            },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Close")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) { Text("Close") }
            }
        )
    }
}
