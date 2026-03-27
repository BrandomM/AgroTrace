package com.agrotrace.app.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "agrotrace_session")

/**
 * Maneja la sesión del usuario: almacena/recupera JWT y datos de perfil.
 * Usa DataStore para persistencia local.
 */
class SessionManager(private val context: Context) {

    companion object {
        private val KEY_TOKEN    = stringPreferencesKey("auth_token")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_ROLE     = stringPreferencesKey("user_role")
        private val KEY_USER_ID  = stringPreferencesKey("user_id")
        private val KEY_EMAIL    = stringPreferencesKey("email")
    }

    fun saveSession(token: String, username: String, role: String, userId: Int, email: String) {
        runBlocking {
            context.dataStore.edit { prefs ->
                prefs[KEY_TOKEN]    = token
                prefs[KEY_USERNAME] = username
                prefs[KEY_ROLE]     = role
                prefs[KEY_USER_ID]  = userId.toString()
                prefs[KEY_EMAIL]    = email
            }
        }
    }

    fun getToken(): String? = runBlocking {
        context.dataStore.data.first()[KEY_TOKEN]
    }

    fun getUsername(): String? = runBlocking {
        context.dataStore.data.first()[KEY_USERNAME]
    }

    fun getRole(): String? = runBlocking {
        context.dataStore.data.first()[KEY_ROLE]
    }

    fun isLoggedIn(): Boolean = getToken() != null

    fun isProducer(): Boolean = getRole() == "producer"

    fun clearSession() {
        runBlocking {
            context.dataStore.edit { it.clear() }
        }
    }
}
