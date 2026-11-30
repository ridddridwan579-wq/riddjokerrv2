
package com.devridd.jokerv2.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureApiKeyStore(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val preferences = EncryptedSharedPreferences.create(
        context,
        "joker_secure_keys",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveApiKey(provider: String, apiKey: String) {
        preferences.edit().putString(provider, apiKey).apply()
    }

    fun getApiKey(provider: String): String? {
        return preferences.getString(provider, null)
    }

    fun deleteApiKey(provider: String) {
        preferences.edit().remove(provider).apply()
    }
}
