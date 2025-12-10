package org.example.projectmanagementsystem.project.techcore.auth.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore("auth_tokens")

@Singleton
class TokenRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val ID_TOKEN = stringPreferencesKey("id_token")
    }

    val accessToken: Flow<String?> = context.dataStore.data.map { it[ACCESS_TOKEN] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[REFRESH_TOKEN] }
    val idToken: Flow<String?> = context.dataStore.data.map { it[ID_TOKEN] }

    suspend fun saveTokens(
        accessToken: String?,
        refreshToken: String?,
        idToken: String?
    ) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = accessToken ?: ""
            prefs[REFRESH_TOKEN] = refreshToken ?: ""
            prefs[ID_TOKEN] = idToken ?: ""
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun getAccessTokenOnce(): String? {
        return context.dataStore.data.map { it[ACCESS_TOKEN] }.firstOrNull()
    }

}