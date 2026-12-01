package com.rent2ride.app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.util.Resource
import com.rent2ride.app.util.Validators

@Composable
fun RegisterScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var licenseNumber by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    val registerState by viewModel.registerState.collectAsStateWithLifecycle()
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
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
                    "Google sign-up is not configured for this app (error 10). Add package com.rent2ride.app and SHA-1 27:A3:2C:22:E9:31:69:BC:CF:C8:DE:DF:A0:41:E5:C3:E6:99:08:3C in Google Cloud Console."
                } else {
                    "Google sign-up failed: ${e.localizedMessage ?: "unknown error"}"
                }
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    LaunchedEffect(loginState) {
        when (loginState) {
            is Resource.Success -> { navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } }; viewModel.resetStates() }
            is Resource.Error -> snackbarHostState.showSnackbar(loginState?.message ?: "Google sign-up failed")
            else -> {}
        }
    }

    LaunchedEffect(registerState) {
        when (registerState) {
            is Resource.Success -> { navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } }; viewModel.resetStates() }
            is Resource.Error -> snackbarHostState.showSnackbar(registerState?.message ?: "Registration failed")
            else -> {}
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(32.dp))
            Text("Create Account", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Join 12,000+ verified riders", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(value = fullName, onValueChange = { fullName = it; nameError = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Outlined.Person, null) }, isError = nameError != null, supportingText = nameError?.let { { Text(it) } }, singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it; emailError = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Email") },
                leadingIcon = { Icon(Icons.Outlined.Email, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                isError = emailError != null, supportingText = emailError?.let { { Text(it) } }, singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = phone, onValueChange = { phone = it; phoneError = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Mobile Number") },
                leadingIcon = { Icon(Icons.Outlined.Phone, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                isError = phoneError != null, supportingText = phoneError?.let { { Text(it) } }, singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it; passwordError = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Password") },
                leadingIcon = { Icon(Icons.Outlined.Lock, null) },
                trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, null) } },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                isError = passwordError != null, supportingText = passwordError?.let { { Text(it) } }, singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it; confirmError = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Confirm Password") },
                leadingIcon = { Icon(Icons.Outlined.Lock, null) }, visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                isError = confirmError != null, supportingText = confirmError?.let { { Text(it) } }, singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = licenseNumber, onValueChange = { licenseNumber = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Driving License (optional)") },
                leadingIcon = { Icon(Icons.Outlined.Badge, null) }, singleLine = true, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done))
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = termsAccepted, onCheckedChange = { termsAccepted = it })
                Text("I agree to Terms & Conditions", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    nameError = Validators.validateName(fullName); emailError = Validators.validateEmail(email)
                    phoneError = Validators.validatePhone(phone); passwordError = Validators.validatePassword(password)
                    confirmError = Validators.validateConfirmPassword(password, confirmPassword)
                    if (listOf(nameError, emailError, phoneError, passwordError, confirmError).all { it == null } && termsAccepted) {
                        viewModel.register(fullName, email, password, phone, licenseNumber.ifBlank { null })
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp), enabled = registerState !is Resource.Loading && termsAccepted
            ) {
                if (registerState is Resource.Loading) CircularProgressIndicator(Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                else Text("Register", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { googleLauncher.launch(googleSignInClient.signInIntent) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = registerState !is Resource.Loading,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Continue with Google", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.Center) {
                Text("Already have an account? ", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { navController.popBackStack() }) { Text("Login", fontWeight = FontWeight.Bold) }
            }
        }
    }
}
