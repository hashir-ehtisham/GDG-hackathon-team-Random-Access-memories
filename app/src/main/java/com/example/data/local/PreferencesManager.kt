package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "mohalla_preferences")

class PreferencesManager(private val context: Context) {
    companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode") // "SYSTEM", "LIGHT", "DARK"
        val KEY_LANGUAGE = stringPreferencesKey("language") // "EN", "UR"
        val KEY_CURRENT_USER_ID = stringPreferencesKey("current_user_id")
        val KEY_CURRENT_ROLE = stringPreferencesKey("current_role") // "NONE", "CITIZEN", "GOVERNMENT"
        val KEY_WHATSAPP_OFFICER_NUMBER = stringPreferencesKey("whatsapp_officer_number")
    }

    val themeModeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_THEME_MODE] ?: "SYSTEM"
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE] ?: "EN"
    }

    val currentUserIdFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_USER_ID] ?: ""
    }

    val currentRoleFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_ROLE] ?: "NONE"
    }

    val whatsappOfficerNumberFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_WHATSAPP_OFFICER_NUMBER] ?: "03355316899"
    }

    suspend fun setWhatsappOfficerNumber(number: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_WHATSAPP_OFFICER_NUMBER] = number
        }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode
        }
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = lang
        }
    }

    suspend fun setUserSession(userId: String, role: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CURRENT_USER_ID] = userId
            prefs[KEY_CURRENT_ROLE] = role
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs[KEY_CURRENT_USER_ID] = ""
            prefs[KEY_CURRENT_ROLE] = "NONE"
        }
    }
}
