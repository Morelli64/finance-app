package com.financeapp.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

data class EmailCredentials(
    val email: String,
    val passwordHash: String
)

class UserPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val EMAIL_KEY = stringPreferencesKey("registered_email")
        private val PASSWORD_HASH_KEY = stringPreferencesKey("email_password_hash")
        private val DEFAULT_CURRENCY_KEY = stringPreferencesKey("default_currency")
    }

    val emailCredentials: Flow<EmailCredentials?> = dataStore.data.map { prefs ->
        val email = prefs[EMAIL_KEY]
        val hash = prefs[PASSWORD_HASH_KEY]
        if (email != null && hash != null) EmailCredentials(email, hash) else null
    }

    val defaultCurrency: Flow<String> = dataStore.data.map { prefs ->
        prefs[DEFAULT_CURRENCY_KEY] ?: "BRL"
    }

    val settings: Flow<Map<String, String>> = dataStore.data.map { prefs ->
        mapOf(
            "defaultCurrency" to (prefs[DEFAULT_CURRENCY_KEY] ?: "BRL")
        )
    }

    suspend fun saveDefaultCurrency(currency: String) {
        dataStore.edit { prefs ->
            prefs[DEFAULT_CURRENCY_KEY] = currency
        }
    }

    suspend fun saveEmailCredentials(email: String, password: String) {
        val hash = hashPassword(password)
        dataStore.edit { prefs ->
            prefs[EMAIL_KEY] = email
            prefs[PASSWORD_HASH_KEY] = hash
        }
    }

    suspend fun clearEmailCredentials() {
        dataStore.edit { prefs ->
            prefs.remove(EMAIL_KEY)
            prefs.remove(PASSWORD_HASH_KEY)
        }
    }

    suspend fun validateCredentials(email: String, password: String): Boolean {
        val hash = hashPassword(password)
        val stored = emailCredentials.first()
        return stored != null && stored.email == email && stored.passwordHash == hash
    }

    fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(password.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
