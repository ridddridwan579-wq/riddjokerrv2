
package com.devridd.jokerv2.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "joker_settings"
)

class PreferencesManager(private val context: Context) {

    companion object {
        val AUTO_ANSWER = booleanPreferencesKey("auto_answer")
        val FLOATING_ENABLED = booleanPreferencesKey("floating_enabled")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val FLOATING_ALPHA = floatPreferencesKey("floating_alpha")
    }

    val autoAnswer: Flow<Boolean> =
        context.dataStore.data.map { it[AUTO_ANSWER] ?: false }

    val floatingEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[FLOATING_ENABLED] ?: false }

    val aiProvider: Flow<String> =
        context.dataStore.data.map { it[AI_PROVIDER] ?: "Gemini" }

    val floatingAlpha: Flow<Float> =
        context.dataStore.data.map { it[FLOATING_ALPHA] ?: 1f }

    suspend fun setAutoAnswer(value: Boolean) {
        context.dataStore.edit { it[AUTO_ANSWER] = value }
    }

    suspend fun setFloatingEnabled(value: Boolean) {
        context.dataStore.edit { it[FLOATING_ENABLED] = value }
    }

    suspend fun setAiProvider(value: String) {
        context.dataStore.edit { it[AI_PROVIDER] = value }
    }

    suspend fun setFloatingAlpha(value: Float) {
        context.dataStore.edit {
            it[FLOATING_ALPHA] = value.coerceIn(0.2f, 1f)
        }
    }
}
