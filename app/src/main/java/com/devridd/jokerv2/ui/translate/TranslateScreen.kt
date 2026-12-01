
package com.devridd.jokerv2.ui.translate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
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
fun TranslateScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val database = remember {
        (context.applicationContext as JokerApplication).database
    }

    val preferences = remember {
        PreferencesManager(context)
    }

    val keyStore = remember {
        SecureApiKeyStore(context)
    }

    val repository = remember {
        AiRepository { provider ->
            keyStore.getApiKey(provider)
        }
    }

    val provider by preferences.aiProvider.collectAsState(
        initial = "Gemini"
    )

    var sourceText by remember { mutableStateOf("") }
    var translatedText by remember { mutableStateOf("") }
    var targetLanguage by remember { mutableStateOf("Indonesia") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val languages = listOf(
        "Indonesia",
        "English",
        "Japanese",
        "Korean",
        "Chinese",
        "Arabic",
        "French",
        "German",
        "Spanish"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "TRANSLATE",
            style = MaterialTheme.typography.headlineMedium,
            color = JokerGreen
        )

        Text(
            "Penerjemah teks dengan bantuan AI",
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
            label = { Text("Teks yang ingin diterjemahkan") },
            minLines = 5
        )

        Spacer(Modifier.height(14.dp))

        Text("Bahasa tujuan", color = JokerWhite)

        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(targetLanguage)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                languages.forEach { language ->
                    DropdownMenuItem(
                        text = { Text(language) },
                        onClick = {
                            targetLanguage = language
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                val text = sourceText.trim()

                if (text.isNotBlank()) {
                    loading = true
                    errorMessage = ""
                    savedMessage = ""
                    translatedText = ""

                    val prompt = """
                        Terjemahkan teks berikut ke bahasa $targetLanguage.
                        Pertahankan makna dan susunan kalimat.
                        Berikan hasil terjemahan saja.

                        Teks:
                        $text
                    """.trimIndent()

                    scope.launch {
                        val result = repository.ask(
                            provider = provider,
                            question = prompt
                        )

                        result.fold(
                            onSuccess = { translation ->
                                translatedText = translation

                                try {
                                    withContext(Dispatchers.IO) {
                                        database.historyDao().insertHistory(
                                            HistoryEntity(
                                                title = "Terjemahan ke $targetLanguage",
                                                content = translation,
                                                type = "TRANSLATE"
                                            )
                                        )
                                    }
                                    savedMessage =
                                        "Terjemahan berhasil disimpan ke History."
                                } catch (e: Exception) {
                                    errorMessage =
                                        "Terjemahan berhasil, tetapi gagal disimpan ke History."
                                }
                            },
                            onFailure = {
                                errorMessage = it.message
                                    ?: "Terjemahan gagal."
                            }
                        )

                        loading = false
                    }
                } else {
                    errorMessage = "Masukkan teks terlebih dahulu."
                }
            },
            enabled = !loading && sourceText.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "MENERJEMAHKAN..." else "TERJEMAHKAN")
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
                    "HASIL TERJEMAHAN",
                    color = JokerGreen,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    translatedText.ifBlank {
                        "Hasil terjemahan akan muncul di sini."
                    },
                    color = JokerWhite
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                sourceText = ""
                translatedText = ""
                errorMessage = ""
                savedMessage = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("BERSIHKAN")
        }
    }
}
