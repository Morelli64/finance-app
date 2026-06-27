package com.financeapp.feature.auth

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel

private val Teal = Color(0xFF008080)
private val White = Color.White
private val DarkText = Color(0xFF2D2D2D)
private val FacebookBlue = Color(0xFF1877F2)
private val LinkedinBlue = Color(0xFF0A66C2)

@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.onIntent(AuthIntent.Initialize)
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AuthEffect.NavigateToDashboard -> onAuthenticated()
                is AuthEffect.LaunchBiometricPrompt -> {
                    launchBiometricPrompt(
                        context = context,
                        title = effect.title,
                        subtitle = effect.subtitle,
                        onResult = { success -> viewModel.onBiometricResult(success) }
                    )
                }
                else -> {}
            }
        }
    }

    when (val s = state) {
        is AuthState.Loading -> LoadingView()
        is AuthState.BiometricAvailable -> BiometricPromptView(
            onUseBiometric = { viewModel.onIntent(AuthIntent.AuthenticateWithBiometric) },
            onUsePin = { viewModel.onIntent(AuthIntent.UsePinFallback) },
            onUseEmail = { viewModel.onIntent(AuthIntent.UseEmailLogin) }
        )
        is AuthState.PinEntry -> PinEntryView(
            attemptsRemaining = s.attemptsRemaining,
            onPinEntered = { viewModel.onIntent(AuthIntent.EnterPin(it)) }
        )
        is AuthState.PinSetup -> PinSetupView(
            step = s.step,
            onPinEntered = { pin ->
                if (s.step == PinSetupStep.CREATE) {
                    viewModel.onIntent(AuthIntent.SetupPin(pin))
                } else {
                    viewModel.onIntent(AuthIntent.ConfirmPin(pin))
                }
            }
        )
        is AuthState.EmailLogin -> EmailLoginView(
            isRegistration = s.isRegistration,
            email = s.email,
            password = s.password,
            confirmPassword = s.confirmPassword,
            error = s.error,
            onEmailChange = { viewModel.onIntent(AuthIntent.SetEmail(it)) },
            onPasswordChange = { viewModel.onIntent(AuthIntent.SetPassword(it)) },
            onConfirmPasswordChange = { viewModel.onIntent(AuthIntent.SetConfirmPassword(it)) },
            onSubmit = { viewModel.onIntent(AuthIntent.SubmitEmailLogin) },
            onSkip = { viewModel.onIntent(AuthIntent.SkipEmail) }
        )
        is AuthState.Authenticated -> {}
        is AuthState.Locked -> LockedView(
            onUnlock = { viewModel.onIntent(AuthIntent.Unlock) }
        )
        is AuthState.Error -> ErrorView(
            message = s.message,
            onRetry = { viewModel.onIntent(AuthIntent.Retry) }
        )
        is AuthState.PinRequired -> PinEntryView(
            attemptsRemaining = 5,
            onPinEntered = { viewModel.onIntent(AuthIntent.EnterPin(it)) }
        )
    }
}

private fun launchBiometricPrompt(
    context: Context,
    title: String,
    subtitle: String,
    onResult: (Boolean) -> Unit
) {
    val activity = context as? FragmentActivity ?: run {
        onResult(false)
        return
    }

    val biometricManager = BiometricManager.from(context)
    val canAuthenticate = biometricManager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
    )

    if (canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
        onResult(false)
        return
    }

    val executor = ContextCompat.getMainExecutor(context)
    val callback = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            super.onAuthenticationSucceeded(result)
            onResult(true)
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            super.onAuthenticationError(errorCode, errString)
            onResult(false)
        }

        override fun onAuthenticationFailed() {
            super.onAuthenticationFailed()
        }
    }

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText("Usar PIN")
        .setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        .build()

    val biometricPrompt = BiometricPrompt(activity, executor, callback)
    biometricPrompt.authenticate(promptInfo)
}

@Composable
private fun BiometricPromptView(
    onUseBiometric: () -> Unit,
    onUsePin: () -> Unit,
    onUseEmail: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Teal).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Fingerprint,
            contentDescription = "Biometria",
            modifier = Modifier.size(96.dp),
            tint = White
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Acesse com sua impressão digital",
            style = MaterialTheme.typography.headlineSmall,
            color = White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        CapsuleButton(text = "Usar Biometria", onClick = onUseBiometric)
        Spacer(modifier = Modifier.height(12.dp))
        CapsuleButton(text = "Usar PIN", onClick = onUsePin)
        Spacer(modifier = Modifier.height(12.dp))
        CapsuleButton(text = "Login por Email", onClick = onUseEmail)
    }
}

@Composable
private fun PinEntryView(
    attemptsRemaining: Int,
    onPinEntered: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().background(Teal).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "PIN",
            modifier = Modifier.size(64.dp),
            tint = White
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Digite seu PIN", style = MaterialTheme.typography.headlineSmall, color = White)
        if (attemptsRemaining < 5) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tentativas restantes: $attemptsRemaining",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFFFB4AB)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        CapsuleTextField(
            value = pin,
            onValueChange = { if (it.length <= 6) pin = it },
            placeholder = "PIN de 6 dígitos",
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done,
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(16.dp))
        CapsuleButton(text = "Entrar", onClick = { onPinEntered(pin) }, enabled = pin.length == 6)
    }
}

@Composable
private fun PinSetupView(step: PinSetupStep, onPinEntered: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().background(Teal).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (step == PinSetupStep.CREATE) "Configure seu PIN" else "Confirme seu PIN",
            style = MaterialTheme.typography.headlineSmall,
            color = White
        )
        Spacer(modifier = Modifier.height(24.dp))
        CapsuleTextField(
            value = pin,
            onValueChange = { if (it.length <= 6) pin = it },
            placeholder = "PIN de 6 dígitos",
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done,
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(16.dp))
        CapsuleButton(text = "Confirmar", onClick = { onPinEntered(pin) }, enabled = pin.length == 6)
    }
}

@Composable
private fun EmailLoginView(
    isRegistration: Boolean,
    email: String,
    password: String,
    confirmPassword: String,
    error: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Teal).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ProfileIcon()
        Spacer(modifier = Modifier.height(40.dp))
        CapsuleTextField(value = email, onValueChange = onEmailChange, placeholder = "Email",
            keyboardType = KeyboardType.Email, imeAction = ImeAction.Next, isError = error != null)
        Spacer(modifier = Modifier.height(16.dp))
        CapsuleTextField(value = password, onValueChange = onPasswordChange, placeholder = "Senha",
            keyboardType = KeyboardType.Password,
            imeAction = if (isRegistration) ImeAction.Next else ImeAction.Done,
            isError = error != null, visualTransformation = PasswordVisualTransformation())
        if (isRegistration) {
            Spacer(modifier = Modifier.height(16.dp))
            CapsuleTextField(value = confirmPassword, onValueChange = onConfirmPasswordChange,
                placeholder = "Confirmar senha", keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done, isError = error != null,
                visualTransformation = PasswordVisualTransformation())
        }
        if (error != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = error, style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFFB4AB), textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
        }
        Spacer(modifier = Modifier.height(24.dp))
        CapsuleButton(text = if (isRegistration) "Criar Conta" else "Login", onClick = onSubmit)
        Spacer(modifier = Modifier.height(24.dp))
        SocialLoginRow()
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(onClick = onSkip) {
            Text(if (isRegistration) "Pular" else "Usar PIN", color = White.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun LockedView(onUnlock: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Teal).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "App Bloqueado", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFFFB4AB))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Muitas tentativas incorretas. Aguarde ou reinicie o app.",
            style = MaterialTheme.typography.bodyLarge, color = White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(24.dp))
        CapsuleButton(text = "Desbloquear", onClick = onUnlock)
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Teal).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFFFB4AB), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        CapsuleButton(text = "Tentar novamente", onClick = onRetry)
    }
}

@Composable
private fun LoadingView() {
    Box(
        modifier = Modifier.fillMaxSize().background(Teal),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Carregando...", style = MaterialTheme.typography.bodyLarge, color = White)
    }
}

@Composable
private fun ProfileIcon() {
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(White.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Profile",
            tint = White,
            modifier = Modifier.size(56.dp)
        )
    }
}

@Composable
private fun CapsuleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    isError: Boolean = false,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = White.copy(alpha = 0.7f)) },
        singleLine = true,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(50),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = White,
            unfocusedTextColor = White,
            focusedBorderColor = White,
            unfocusedBorderColor = White.copy(alpha = 0.7f),
            cursorColor = White,
            errorBorderColor = Color(0xFFFFB4AB),
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        ),
        isError = isError,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = White,
            contentColor = DarkText,
            disabledContainerColor = White.copy(alpha = 0.5f)
        ),
        modifier = modifier.fillMaxWidth().height(52.dp)
    ) {
        Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SocialIconButton(
    background: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SocialIconButton(
    background: Brush,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SocialLoginRow() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Social Login",
            color = White.copy(alpha = 0.8f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SocialIconButton(background = FacebookBlue) {
                Text(text = "f", color = White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            SocialIconButton(
                background = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF58529), Color(0xFFDD2A7B),
                        Color(0xFF8134AF), Color(0xFF515BD4)
                    )
                ),
                content = { Text(text = "\uD83D\uDCF7", fontSize = 20.sp) }
            )
            SocialIconButton(background = LinkedinBlue) {
                Text(text = "in", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
