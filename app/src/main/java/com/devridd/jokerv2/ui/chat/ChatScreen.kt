
package com.devridd.jokerv2.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.devridd.jokerv2.JokerApplication
import com.devridd.jokerv2.data.local.SecureApiKeyStore
import com.devridd.jokerv2.data.local.PreferencesManager
import com.devridd.jokerv2.data.local.HistoryEntity
import com.devridd.jokerv2.data.remote.AiRepository
import com.devridd.jokerv2.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class ChatItem(
    val question: String,
    val answer: String,
    val isUser: Boolean
)

@Composable
fun ChatScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val database = remember {
        (context.applicationContext as JokerApplication).database
    }

    val keyStore = remember {
        SecureApiKeyStore(context)
    }

    val preferences = remember {
        PreferencesManager(context)
    }

    val repository = remember {
        AiRepository { provider ->
            keyStore.getApiKey(provider)
        }
    }

    val provider by preferences.aiProvider.collectAsState(
        initial = "Gemini"
    )

    var question by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf<ChatItem>()
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(12.dp)
    ) {
        Text(
            text = "JOKER AI CHAT",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Text(
            text = "Provider aktif: $provider",
            color = JokerGray
        )

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { item ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (item.isUser)
                        Alignment.End else Alignment.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.isUser)
                                JokerBlue else JokerSurface
                        )
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                text = if (item.isUser)
                                    "KAMU" else "JOKER AI",
                                color = JokerGreen,
                                style = MaterialTheme.typography.labelSmall
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                text = item.answer,
                                color = JokerWhite
                            )
                        }
                    }
                }
            }

            if (loading) {
                item {
                    CircularProgressIndicator(
                        color = JokerGreen,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        if (errorMessage.isNotBlank()) {
            Text(
                text = errorMessage,
                color = JokerRed,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("Tulis pertanyaan...")
                },
                enabled = !loading,
                maxLines = 4
            )

            Button(
                enabled = question.isNotBlank() && !loading,
                onClick = {
                    val prompt = question.trim()
                    question = ""
                    errorMessage = ""

                    messages.add(
                        ChatItem(
                            question = prompt,
                            answer = prompt,
                            isUser = true
                        )
                    )

                    loading = true

                    scope.launch {
                        val result = repository.ask(
                            provider = provider,
                            question = prompt
                        )

                        result.fold(
                            onSuccess = { answer ->
                                messages.add(
                                    ChatItem(
                                        question = prompt,
                                        answer = answer,
                                        isUser = false
                                    )
                                )

                                try {
                                    withContext(Dispatchers.IO) {
                                        database.historyDao().insertHistory(
                                            HistoryEntity(
                                                title = prompt.take(60),
                                                content = answer,
                                                type = "AI CHAT"
                                            )
                                        )
                                    }
                                } catch (e: Exception) {
                                    errorMessage =
                                        "Jawaban berhasil, tetapi gagal disimpan ke riwayat."
                                }
                            },
                            onFailure = { error ->
                                errorMessage = error.message
                                    ?: "Terjadi kesalahan saat menghubungi AI."
                            }
                        )

                        loading = false
                    }
                }
            ) {
                Text("KIRIM")
            }
        }
    }
}
