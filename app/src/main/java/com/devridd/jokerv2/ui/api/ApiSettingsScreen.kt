
package com.devridd.jokerv2.ui.api

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.devridd.jokerv2.data.local.SecureApiKeyStore
import com.devridd.jokerv2.data.local.PreferencesManager
import com.devridd.jokerv2.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ApiSettingsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val keyStore = remember { SecureApiKeyStore(context) }
    val preferences = remember { PreferencesManager(context) }

    val provider by preferences.aiProvider.collectAsState(initial = "Gemini")

    var apiKey by remember(provider) {
        mutableStateOf(keyStore.getApiKey(provider).orEmpty())
    }

    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(16.dp)
    ) {
        Text(
            "API SETTINGS",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Hubungkan akun AI menggunakan API Key milikmu.",
            color = JokerGray
        )

        Spacer(Modifier.height(20.dp))

        Text("PILIH PROVIDER", color = JokerWhite)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Gemini", "OpenAI").forEach { item ->
                FilterChip(
                    selected = provider == item,
                    onClick = {
                        scope.launch {
                            preferences.setAiProvider(item)
                        }
                    },
                    label = { Text(item) }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text("API KEY $provider", color = JokerWhite)

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = apiKey,
            onValueChange = {
                apiKey = it
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            placeholder = { Text("Masukkan API Key") }
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (apiKey.isBlank()) {
                    message = "API Key tidak boleh kosong."
                } else {
                    loading = true
                    try {
                        keyStore.saveApiKey(provider, apiKey.trim())
                        message = "API Key $provider berhasil disimpan."
                    } catch (error: Exception) {
                        message = error.message ?: "Gagal menyimpan API Key."
                    }
                    loading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = JokerGreen
            )
        ) {
            Text("SIMPAN API KEY", color = JokerBackground)
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                try {
                    keyStore.deleteApiKey(provider)
                    apiKey = ""
                    message = "API Key $provider berhasil dihapus."
                } catch (error: Exception) {
                    message = error.message ?: "Gagal menghapus API Key."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("HAPUS API KEY", color = JokerRed)
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Text(message, color = JokerGreen)
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "API KEY DISIMPAN SECARA TERENKRIPSI DI PERANGKAT.",
            color = JokerGray,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
