
package com.devridd.jokerv2.ui.scan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.devridd.jokerv2.data.remote.AiRepository
import com.devridd.jokerv2.data.remote.SecureApiKeyStore
import com.devridd.jokerv2.ui.theme.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ScanScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val database = remember {
        (context.applicationContext as JokerApplication).database
    }

    val preferences = remember {
        PreferencesManager(context)
    }

    val apiKeyStore = remember {
        SecureApiKeyStore(context)
    }

    val repository = remember {
        AiRepository { provider ->
            apiKeyStore.getApiKey(provider)
        }
    }

    val provider by preferences.aiProvider.collectAsState(
        initial = "Gemini"
    )

    val autoAnswer by preferences.autoAnswer.collectAsState(
        initial = false
    )

    var selectedImage by remember {
        mutableStateOf<Uri?>(null)
    }
    var recognizedText by remember {
        mutableStateOf("")
    }
    var answerText by remember {
        mutableStateOf("")
    }
    var loading by remember {
        mutableStateOf(false)
    }
    var answering by remember {
        mutableStateOf(false)
    }
    var errorMessage by remember {
        mutableStateOf("")
    }
    var savedMessage by remember {
        mutableStateOf("")
    }

    val recognizer = remember {
        TextRecognition.getClient(
            TextRecognizerOptions.DEFAULT_OPTIONS
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            recognizer.close()
        }
    }

    fun answerQuestion(question: String) {
        if (question.isBlank()) return

        answering = true
        answerText = ""
        errorMessage = ""

        scope.launch {
            val result = repository.ask(
                provider,
                "Jawab soal berikut dengan benar dan jelaskan langkah-langkahnya secara singkat:\n\n$question"
            )

            result.onSuccess { answer ->
                answerText = answer

                try {
                    withContext(Dispatchers.IO) {
                        database.historyDao().insertHistory(
                            HistoryEntity(
                                title = "Jawaban AI dari Scan",
                                content = "SOAL:\n$question\n\nJAWABAN:\n$answer",
                                type = "AUTO ANSWER"
                            )
                        )
                    }
                    savedMessage = "Soal dan jawaban berhasil disimpan ke History."
                } catch (_: Exception) {
                    savedMessage = "Jawaban berhasil, tetapi gagal disimpan ke History."
                }
            }.onFailure { error ->
                errorMessage = error.message
                    ?: "Gagal mendapatkan jawaban AI."
            }

            answering = false
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImage = uri
            recognizedText = ""
            answerText = ""
            errorMessage = ""
            savedMessage = ""
            loading = true

            try {
                val image = InputImage.fromFilePath(context, uri)

                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        recognizedText = result.text

                        if (result.text.isBlank()) {
                            errorMessage = "Tidak ada teks yang berhasil dibaca."
                            loading = false
                        } else {
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) {
                                        database.historyDao().insertHistory(
                                            HistoryEntity(
                                                title = "Scan OCR",
                                                content = result.text,
                                                type = "SCAN OCR"
                                            )
                                        )
                                    }
                                    savedMessage = "Hasil scan berhasil disimpan ke History."
                                } catch (_: Exception) {
                                    savedMessage = "Teks terbaca, tetapi gagal disimpan ke History."
                                }

                                loading = false

                                if (autoAnswer) {
                                    answerQuestion(result.text)
                                }
                            }
                        }
                    }
                    .addOnFailureListener { error ->
                        errorMessage = error.message
                            ?: "Gagal membaca gambar."
                        loading = false
                    }
            } catch (error: Exception) {
                errorMessage = error.message
                    ?: "Gambar tidak dapat dibuka."
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "SCAN OCR",
            style = MaterialTheme.typography.headlineMedium,
            color = JokerGreen
        )

        Text(
            text = "Scan gambar dan jawab soal otomatis menggunakan AI.",
            color = JokerGray
        )

        Spacer(Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = JokerSurface
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    text = "AUTO ANSWER",
                    color = JokerGreen,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (autoAnswer)
                        "Aktif: AI otomatis menjawab setelah scan."
                    else
                        "Nonaktif: hasil scan hanya menampilkan teks.",
                    color = JokerWhite
                )
                Text(
                    text = "Provider AI: $provider",
                    color = JokerGray
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                imagePicker.launch("image/*")
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading && !answering
        ) {
            Text("PILIH GAMBAR DARI GALERI")
        }

        Spacer(Modifier.height(16.dp))

        if (selectedImage != null) {
            Text(
                text = "Gambar berhasil dipilih.",
                color = JokerGreen
            )
        }

        if (loading) {
            CircularProgressIndicator(color = JokerGreen)
            Text("Sedang membaca teks...", color = JokerGray)
        }

        if (answering) {
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(color = JokerGreen)
            Text("AI sedang menjawab soal...", color = JokerGray)
        }

        if (errorMessage.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(errorMessage, color = JokerRed)
        }

        if (savedMessage.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(savedMessage, color = JokerGreen)
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = JokerSurface
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "HASIL PEMBACAAN",
                    color = JokerGreen,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = recognizedText.ifBlank {
                        "Hasil teks akan muncul di sini."
                    },
                    color = JokerWhite
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (recognizedText.isNotBlank() && !autoAnswer) {
            Button(
                onClick = {
                    answerQuestion(recognizedText)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !answering
            ) {
                Text("JAWAB DENGAN AI")
            }
        }

        if (answerText.isNotBlank()) {
            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = JokerSurface
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "JAWABAN AI",
                        color = JokerGreen,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = answerText,
                        color = JokerWhite
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                recognizedText = ""
                answerText = ""
                errorMessage = ""
                savedMessage = ""
                selectedImage = null
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("BERSIHKAN HASIL")
        }
    }
}
