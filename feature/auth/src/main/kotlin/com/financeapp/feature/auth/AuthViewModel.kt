package com.financeapp.feature.auth

import android.accounts.AccountManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financeapp.data.local.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Loading)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _effects = Channel<AuthEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var firstPin: String? = null
    private val maxPinAttempts = 5
    private val lockoutDurationMs = 5 * 60 * 1000L // 5 minutos

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.Initialize -> handleInitialize()
            is AuthIntent.AuthenticateWithBiometric -> handleBiometricAuth()
            is AuthIntent.EnterPin -> handlePinEntry(intent.pin)
            is AuthIntent.SetupPin -> handlePinSetup(intent.pin)
            is AuthIntent.ConfirmPin -> handlePinConfirm(intent.pin)
            is AuthIntent.UsePinFallback -> handlePinFallback()
            is AuthIntent.Lock -> handleLock()
            is AuthIntent.Unlock -> handleUnlock()
            is AuthIntent.Retry -> handleRetry()
            is AuthIntent.UseEmailLogin -> handleUseEmailLogin()
            is AuthIntent.SetEmail -> handleSetEmail(intent.email)
            is AuthIntent.SetPassword -> handleSetPassword(intent.password)
            is AuthIntent.SetConfirmPassword -> handleSetConfirmPassword(intent.password)
            is AuthIntent.SubmitEmailLogin -> handleSubmitEmailLogin()
            is AuthIntent.SkipEmail -> handleSkipEmail()
        }
    }

    fun onBiometricResult(success: Boolean) {
        if (success) {
            userPreferences.setAuthenticated(true)
            _state.value = AuthState.Authenticated
            viewModelScope.launch { _effects.send(AuthEffect.NavigateToDashboard) }
        } else {
            if (userPreferences.hasPin()) {
                _state.value = AuthState.PinRequired
            } else {
                _state.value = AuthState.PinEntry()
            }
        }
    }

    private fun handleInitialize() {
        viewModelScope.launch {
            delay(300)

            val alreadyAuthenticated = userPreferences.isAuthenticated.first()
            if (alreadyAuthenticated) {
                _state.value = AuthState.Authenticated
                _effects.send(AuthEffect.NavigateToDashboard)
                return@launch
            }

            val hasPin = userPreferences.hasPin()
            val bioEnabled = userPreferences.biometricEnabled.first()
            val credentials = userPreferences.emailCredentials.first()

            when {
                credentials == null -> {
                    _state.value = AuthState.EmailLogin(
                        isRegistration = true,
                        deviceEmail = getDeviceEmail(),
                        email = getDeviceEmail()
                    )
                }
                bioEnabled && hasPin -> {
                    _state.value = AuthState.BiometricAvailable
                }
                hasPin -> {
                    _state.value = AuthState.PinRequired
                }
                else -> {
                    _state.value = AuthState.EmailLogin(
                        isRegistration = false,
                        deviceEmail = getDeviceEmail(),
                        email = credentials.email
                    )
                }
            }
        }
    }

    private fun handleBiometricAuth() {
        viewModelScope.launch {
            _effects.send(
                AuthEffect.LaunchBiometricPrompt(
                    title = "Autenticação Biométrica",
                    subtitle = "Use sua impressão digital para acessar"
                )
            )
        }
    }

    private fun handlePinEntry(pin: String) {
        if (userPreferences.isLockedOut()) {
            val remaining = userPreferences.getLockoutRemainingSeconds()
            _state.value = AuthState.Locked
            viewModelScope.launch {
                _effects.send(AuthEffect.ShowError(
                    "Conta bloqueada. Tente novamente em ${remaining / 60}m ${remaining % 60}s"
                ))
            }
            return
        }

        val valid = userPreferences.verifyPin(pin)
        if (valid) {
            userPreferences.resetPinAttempts()
            userPreferences.setAuthenticated(true)
            _state.value = AuthState.Authenticated
            viewModelScope.launch { _effects.send(AuthEffect.NavigateToDashboard) }
        } else {
            val attempts = userPreferences.incrementPinAttempts()
            val remaining = maxPinAttempts - attempts
            if (remaining <= 0) {
                val lockoutUntil = System.currentTimeMillis() + lockoutDurationMs
                userPreferences.setLockout(lockoutUntil)
                _state.value = AuthState.Locked
                viewModelScope.launch { _effects.send(AuthEffect.AppLocked) }
            } else {
                _state.value = AuthState.PinEntry(attemptsRemaining = remaining)
            }
        }
    }

    private fun handlePinSetup(pin: String) {
        firstPin = pin
        _state.value = AuthState.PinSetup(step = PinSetupStep.CONFIRM)
    }

    private fun handlePinConfirm(pin: String) {
        if (firstPin == pin) {
            userPreferences.setPin(pin)
            userPreferences.setAuthenticated(true)
            userPreferences.setBiometricEnabled(true)
            _state.value = AuthState.Authenticated
            viewModelScope.launch { _effects.send(AuthEffect.NavigateToDashboard) }
        } else {
            firstPin = null
            _state.value = AuthState.PinSetup(step = PinSetupStep.CREATE)
        }
    }

    private fun handlePinFallback() {
        _state.value = AuthState.PinEntry()
    }

    private fun handleLock() {
        _state.value = AuthState.Locked
    }

    private fun handleUnlock() {
        userPreferences.resetPinAttempts()
        _state.value = AuthState.PinEntry()
    }

    private fun handleRetry() {
        _state.value = AuthState.BiometricAvailable
    }

    private fun handleUseEmailLogin() {
        val deviceEmail = getDeviceEmail()
        _state.value = AuthState.EmailLogin(
            isRegistration = true,
            deviceEmail = deviceEmail,
            email = deviceEmail
        )
    }

    private fun handleSetEmail(email: String) {
        val current = _state.value
        if (current is AuthState.EmailLogin) {
            _state.value = current.copy(email = email, error = null)
        }
    }

    private fun handleSetPassword(password: String) {
        val current = _state.value
        if (current is AuthState.EmailLogin) {
            _state.value = current.copy(password = password, error = null)
        }
    }

    private fun handleSetConfirmPassword(password: String) {
        val current = _state.value
        if (current is AuthState.EmailLogin) {
            _state.value = current.copy(confirmPassword = password, error = null)
        }
    }

    private fun handleSubmitEmailLogin() {
        val current = _state.value
        if (current !is AuthState.EmailLogin) return

        if (current.email.isBlank()) {
            _state.value = current.copy(error = "Informe o email")
            return
        }
        if (!isValidEmail(current.email)) {
            _state.value = current.copy(error = "Email inválido")
            return
        }
        if (current.password.isBlank()) {
            _state.value = current.copy(error = "Informe a senha")
            return
        }
        if (current.isRegistration) {
            if (current.password.length < 6) {
                _state.value = current.copy(error = "Senha deve ter pelo menos 6 caracteres")
                return
            }
            if (current.password != current.confirmPassword) {
                _state.value = current.copy(error = "Senhas não conferem")
                return
            }
        }

        viewModelScope.launch {
            if (current.isRegistration) {
                userPreferences.saveEmailCredentials(current.email, current.password)
                _state.value = AuthState.PinSetup(step = PinSetupStep.CREATE)
            } else {
                val valid = userPreferences.validateCredentials(current.email, current.password)
                if (!valid) {
                    _state.value = current.copy(error = "Email ou senha inválidos")
                    return@launch
                }
                if (userPreferences.hasPin()) {
                    _state.value = AuthState.PinRequired
                } else {
                    userPreferences.setAuthenticated(true)
                    _state.value = AuthState.Authenticated
                    _effects.send(AuthEffect.NavigateToDashboard)
                }
            }
        }
    }

    private fun handleSkipEmail() {
        val hasPin = userPreferences.hasPin()
        _state.value = if (hasPin) AuthState.PinRequired else AuthState.PinSetup()
    }

    private fun getDeviceEmail(): String {
        return try {
            val accountManager = AccountManager.get(context)
            val accounts = accountManager.getAccountsByType("com.google")
            accounts.firstOrNull()?.name ?: ""
        } catch (_: SecurityException) {
            ""
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
