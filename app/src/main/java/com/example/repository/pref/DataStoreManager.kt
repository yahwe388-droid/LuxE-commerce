package com.example.repository.pref

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aura_luxury_prefs")

class DataStoreManager(private val context: Context) {

    companion object {
        val USER_TOKEN = stringPreferencesKey("user_token")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_ADDRESS = stringPreferencesKey("user_address")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_TIER = stringPreferencesKey("user_tier")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    val userToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_TOKEN]
    }

    val userEmail: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_EMAIL] ?: "eleonora.vance@vanguard.com"
    }

    val userName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_NAME] ?: "Eleonora Vance"
    }

    val userAddress: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_ADDRESS] ?: "820 Fifth Avenue, New York, NY 10065"
    }

    val userPhone: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_PHONE] ?: "+1 (212) 555-0199"
    }

    val userTier: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_TIER] ?: "Aura Gold Elite"
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_LOGGED_IN] ?: false
    }

    val hasCompletedOnboarding: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[HAS_COMPLETED_ONBOARDING] ?: false
    }

    suspend fun saveSession(token: String, email: String, name: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_TOKEN] = token
            prefs[USER_EMAIL] = email
            prefs[USER_NAME] = name
            prefs[IS_LOGGED_IN] = true
        }
    }

    suspend fun updateProfile(name: String, email: String, address: String, phone: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME] = name
            prefs[USER_EMAIL] = email
            prefs[USER_ADDRESS] = address
            prefs[USER_PHONE] = phone
        }
    }

    suspend fun updateTier(tier: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_TIER] = tier
        }
    }

    suspend fun completeOnboarding() {
        context.dataStore.edit { prefs ->
            prefs[HAS_COMPLETED_ONBOARDING] = true
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(USER_TOKEN)
            prefs[IS_LOGGED_IN] = false
        }
    }
}
