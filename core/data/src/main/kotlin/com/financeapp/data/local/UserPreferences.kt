package com.financeapp.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class EmailCredentials(
    val email: String,
    val passwordHash: String
)

class UserPreferences(
    private val dataStore: DataStore<Preferences>,
    context: Context
) {

    companion object {
        private val DEFAULT_CURRENCY_KEY = stringPreferencesKey("default_currency")
        private const val ENCRYPTED_PREFS_NAME = "encrypted_secure_prefs"
        private const val KEY_REGISTERED_EMAIL = "registered_email"
        private const val KEY_PASSWORD_HASH = "email_password_hash"
        private const val KEY_PASSWORD_SALT = "email_password_salt"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_IS_AUTHENTICATED = "is_authenticated"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_LOCKOUT_UNTIL = "lockout_until"
        private const val KEY_PIN_ATTEMPTS = "pin_attempts"
        private const val PBKDF2_ITERATIONS = 100_000
        private const val SALT_LENGTH = 32
        private const val KEY_LENGTH = 256
    }

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedPrefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        ENCRYPTED_PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    val emailCredentials: Flow<EmailCredentials?> = flow {
        val email = encryptedPrefs.getString(KEY_REGISTERED_EMAIL, null)
        val hash = encryptedPrefs.getString(KEY_PASSWORD_HASH, null)
        emit(if (email != null && hash != null) EmailCredentials(email, hash) else null)
    }

    val defaultCurrency: Flow<String> = dataStore.data.map { prefs ->
        prefs[DEFAULT_CURRENCY_KEY] ?: "BRL"
    }

    val settings: Flow<Map<String, String>> = dataStore.data.map { prefs ->
        mapOf(
            "defaultCurrency" to (prefs[DEFAULT_CURRENCY_KEY] ?: "BRL")
        )
    }

    val isAuthenticated: Flow<Boolean> = flow {
        emit(encryptedPrefs.getBoolean(KEY_IS_AUTHENTICATED, false))
    }

    val biometricEnabled: Flow<Boolean> = flow {
        emit(encryptedPrefs.getBoolean(KEY_BIOMETRIC_ENABLED, false))
    }

    suspend fun saveDefaultCurrency(currency: String) {
        dataStore.edit { prefs ->
            prefs[DEFAULT_CURRENCY_KEY] = currency
        }
    }

    suspend fun saveEmailCredentials(email: String, password: String) {
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        encryptedPrefs.edit()
            .putString(KEY_REGISTERED_EMAIL, email)
            .putString(KEY_PASSWORD_HASH, hash)
            .putString(KEY_PASSWORD_SALT, salt)
            .apply()
    }

    suspend fun clearEmailCredentials() {
        encryptedPrefs.edit()
            .remove(KEY_REGISTERED_EMAIL)
            .remove(KEY_PASSWORD_HASH)
            .remove(KEY_PASSWORD_SALT)
            .apply()
    }

    suspend fun validateCredentials(email: String, password: String): Boolean {
        val storedEmail = encryptedPrefs.getString(KEY_REGISTERED_EMAIL, null)
        val storedHash = encryptedPrefs.getString(KEY_PASSWORD_HASH, null)
        val storedSalt = encryptedPrefs.getString(KEY_PASSWORD_SALT, null)

        if (storedEmail == null || storedHash == null || storedSalt == null) return false
        if (storedEmail != email) return false

        val computedHash = hashPassword(password, storedSalt)
        return computedHash == storedHash
    }

    fun setPin(pin: String) {
        val salt = generateSalt()
        val hash = hashPassword(pin, salt)
        encryptedPrefs.edit()
            .putString(KEY_PIN_HASH, hash)
            .putString(KEY_PIN_SALT, salt)
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val storedHash = encryptedPrefs.getString(KEY_PIN_HASH, null)
        val storedSalt = encryptedPrefs.getString(KEY_PIN_SALT, null)

        if (storedHash == null || storedSalt == null) return false

        val computedHash = hashPassword(pin, storedSalt)
        return computedHash == storedHash
    }

    fun hasPin(): Boolean {
        return encryptedPrefs.getString(KEY_PIN_HASH, null) != null
    }

    fun setAuthenticated(authenticated: Boolean) {
        encryptedPrefs.edit()
            .putBoolean(KEY_IS_AUTHENTICATED, authenticated)
            .apply()
    }

    fun setBiometricEnabled(enabled: Boolean) {
        encryptedPrefs.edit()
            .putBoolean(KEY_BIOMETRIC_ENABLED, enabled)
            .apply()
    }

    fun getPinAttempts(): Int {
        return encryptedPrefs.getInt(KEY_PIN_ATTEMPTS, 0)
    }

    fun incrementPinAttempts(): Int {
        val current = getPinAttempts() + 1
        encryptedPrefs.edit()
            .putInt(KEY_PIN_ATTEMPTS, current)
            .apply()
        return current
    }

    fun resetPinAttempts() {
        encryptedPrefs.edit()
            .putInt(KEY_PIN_ATTEMPTS, 0)
            .remove(KEY_LOCKOUT_UNTIL)
            .apply()
    }

    fun setLockout(untilTimestamp: Long) {
        encryptedPrefs.edit()
            .putLong(KEY_LOCKOUT_UNTIL, untilTimestamp)
            .apply()
    }

    fun getLockoutUntil(): Long {
        return encryptedPrefs.getLong(KEY_LOCKOUT_UNTIL, 0L)
    }

    fun isLockedOut(): Boolean {
        val lockoutUntil = getLockoutUntil()
        return lockoutUntil > 0 && System.currentTimeMillis() < lockoutUntil
    }

    fun getLockoutRemainingSeconds(): Long {
        val lockoutUntil = getLockoutUntil()
        if (lockoutUntil <= 0) return 0
        val remaining = (lockoutUntil - System.currentTimeMillis()) / 1000
        return remaining.coerceAtLeast(0)
    }

    private fun generateSalt(): String {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)
        return salt.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(password: String, saltHex: String): String {
        val salt = saltHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun <T> flow(block: suspend () -> T): Flow<T> = kotlinx.coroutines.flow.flow {
        emit(block())
    }
}
