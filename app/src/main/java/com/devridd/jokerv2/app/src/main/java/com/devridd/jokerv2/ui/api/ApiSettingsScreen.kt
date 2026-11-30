
package com.devridd.jokerv2.ui.api

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.devridd.jokerv2.data.local.SecureApiKeyStore
import com.devridd.jokerv2.ui.theme.*

@Composable
fun ApiSettingsScreen() {
    val context = LocalContext.current
    val store = remember { SecureApiKeyStore(context) }

    var geminiKey by remember {
        mutableStateOf(store.getApiKey("Gemini") ?: "")
    }
    var openAiKey by remember {
        mutableStateOf(store.getApiKey("OpenAI") ?: "")
    }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "PENGATURAN API",
            style = MaterialTheme.typography.headlineMedium,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Masukkan API Key milikmu untuk menghubungkan layanan AI.",
            color = JokerGray
        )

        Spacer(Modifier.height(20.dp))

        ApiKeyCard(
            title = "GOOGLE GEMINI",
            value = geminiKey,
            onValueChange = { geminiKey = it },
            onSave = {
                if (geminiKey.isNotBlank()) {
                    store.saveApiKey("Gemini", geminiKey.trim())
                    message = "API Key Gemini tersimpan."
                } else {
                    message = "Masukkan API Key terlebih dahulu."
                }
            },
            onDelete = {
                store.deleteApiKey("Gemini")
                geminiKey = ""
                message = "API Key Gemini dihapus."
            }
        )

        Spacer(Modifier.height(16.dp))

        ApiKeyCard(
            title = "OPENAI",
            value = openAiKey,
            onValueChange = { openAiKey = it },
            onSave = {
                if (openAiKey.isNotBlank()) {
                    store.saveApiKey("OpenAI", openAiKey.trim())
                    message = "API Key OpenAI tersimpan."
                } else {
                    message = "Masukkan API Key terlebih dahulu."
                }
            },
            onDelete = {
                store.deleteApiKey("OpenAI")
                openAiKey = ""
                message = "API Key OpenAI dihapus."
            }
        )

        Spacer(Modifier.height(16.dp))

        if (message.isNotBlank()) {
            Text(message, color = JokerGreen)
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Catatan: jangan bagikan API Key kepada orang lain. Untuk aplikasi yang dirilis ke publik, penggunaan backend lebih aman daripada menyimpan kunci langsung di aplikasi.",
            color = JokerGray,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ApiKeyCard(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = JokerSurface
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = JokerGreen)

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("API Key") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("SIMPAN")
                }

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("HAPUS")
                }
            }
        }
    }
}
