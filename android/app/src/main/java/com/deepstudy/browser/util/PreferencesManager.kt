package com.deepstudy.browser.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {

    // Security level: 0 = Standard, 1 = Safer, 2 = Safest
    private val SECURITY_LEVEL = intPreferencesKey("security_level")
    private val JAVASCRIPT_ENABLED = booleanPreferencesKey("javascript_enabled")
    private val USE_BRIDGES = booleanPreferencesKey("use_bridges")
    private val CUSTOM_BRIDGES = stringPreferencesKey("custom_bridges")
    private val DISCLAIMER_ACCEPTED = booleanPreferencesKey("disclaimer_accepted")
    private val DARK_MODE = booleanPreferencesKey("dark_mode")

    val securityLevel: Flow<Int> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[SECURITY_LEVEL] ?: SecurityLevel.STANDARD
        }

    val javascriptEnabled: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[JAVASCRIPT_ENABLED] ?: false
        }

    val useBridges: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[USE_BRIDGES] ?: false
        }

    val customBridges: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[CUSTOM_BRIDGES] ?: ""
        }

    val disclaimerAccepted: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[DISCLAIMER_ACCEPTED] ?: false
        }

    val darkMode: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[DARK_MODE] ?: false
        }

    suspend fun setSecurityLevel(level: Int) {
        context.dataStore.edit { preferences ->
            preferences[SECURITY_LEVEL] = level
        }
    }

    suspend fun setJavascriptEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[JAVASCRIPT_ENABLED] = enabled
        }
    }

    suspend fun setUseBridges(use: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[USE_BRIDGES] = use
        }
    }

    suspend fun setCustomBridges(bridges: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_BRIDGES] = bridges
        }
    }

    suspend fun setDisclaimerAccepted(accepted: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DISCLAIMER_ACCEPTED] = accepted
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE] = enabled
        }
    }

    object SecurityLevel {
        const val STANDARD = 0
        const val SAFER = 1
        const val SAFEST = 2
    }
}
