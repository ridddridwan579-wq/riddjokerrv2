
package com.devridd.jokerv2.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.devridd.jokerv2.JokerApplication
import com.devridd.jokerv2.data.local.HistoryEntity
import com.devridd.jokerv2.data.local.PreferencesManager
import com.devridd.jokerv2.data.local.SecureApiKeyStore
import com.devridd.jokerv2.data.remote.AiRepository
import com.devridd.jokerv2.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SummaryScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val database = remember {
        (context.applicationContext as JokerApplication).database
    }

    val preferences = remember { PreferencesManager(context) }
    val keyStore = remember { SecureApiKeyStore(context) }

    val repository = remember {
        AiRepository { provider ->
            keyStore.getApiKey(provider)
        }
    }

    val provider by preferences.aiProvider.collectAsState(
        initial = "Gemini"
    )

    var sourceText by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "RINGKAS TEKS",
            style = MaterialTheme.typography.headlineMedium,
            color = JokerGreen
        )

        Text(
            "Ubah teks panjang menjadi rangkuman yang mudah dipahami.",
            color = JokerGray
        )

        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = sourceText,
            onValueChange = {
                sourceText = it
                savedMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Masukkan teks panjang") },
            minLines = 6
        )

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                val text = sourceText.trim()

                if (text.isBlank()) {
                    errorMessage = "Masukkan teks terlebih dahulu."
                } else {
                    loading = true
                    summary = ""
                    errorMessage = ""
                    savedMessage = ""

                    val prompt = """
                        Ringkas teks berikut dalam bahasa yang sama.
                        Buat rangkuman yang jelas dan mudah dipahami.
                        Susun menjadi poin-poin penting.
                        Jangan menambahkan informasi yang tidak ada di teks.

                        TEKS:
                        $text
                    """.trimIndent()

                    scope.launch {
                        val result = repository.ask(
                            provider = provider,
                            question = prompt
                        )

                        result.fold(
                            onSuccess = { resultText ->
                                summary = resultText

                                try {
                                    withContext(Dispatchers.IO) {
                                        database.historyDao().insertHistory(
                                            HistoryEntity(
                                                title = "Ringkasan teks",
                                                content = resultText,
                                                type = "SUMMARY"
                                            )
                                        )
                                    }
                                    savedMessage =
                                        "Rangkuman berhasil disimpan ke History."
                                } catch (e: Exception) {
                                    errorMessage =
                                        "Rangkuman berhasil, tetapi gagal disimpan ke History."
                                }
                            },
                            onFailure = {
                                errorMessage = it.message
                                    ?: "Gagal membuat rangkuman."
                            }
                        )

                        loading = false
                    }
                }
            },
            enabled = !loading && sourceText.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "MEMPROSES..." else "BUAT RANGKUMAN")
        }

        if (loading) {
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(color = JokerGreen)
        }

        if (errorMessage.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(errorMessage, color = JokerRed)
        }

        if (savedMessage.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(savedMessage, color = JokerGreen)
        }

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = JokerSurface
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "HASIL RANGKUMAN",
                    color = JokerGreen,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    summary.ifBlank {
                        "Hasil rangkuman akan muncul di sini."
                    },
                    color = JokerWhite
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                sourceText = ""
                summary = ""
                errorMessage = ""
                savedMessage = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("BERSIHKAN")
        }
    }
}
