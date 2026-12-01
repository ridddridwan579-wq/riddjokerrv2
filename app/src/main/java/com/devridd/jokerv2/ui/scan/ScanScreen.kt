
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

    var selectedImage by remember {
        mutableStateOf<Uri?>(null)
    }
    var recognizedText by remember {
        mutableStateOf("")
    }
    var loading by remember {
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

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImage = uri
            recognizedText = ""
            errorMessage = ""
            savedMessage = ""
            loading = true

            try {
                val image = InputImage.fromFilePath(
                    context,
                    uri
                )

                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        recognizedText = result.text

                        if (result.text.isBlank()) {
                            errorMessage =
                                "Tidak ada teks yang berhasil dibaca."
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
                                    savedMessage =
                                        "Hasil scan berhasil disimpan ke History."
                                } catch (e: Exception) {
                                    errorMessage =
                                        "Hasil terbaca, tetapi gagal disimpan ke History."
                                }
                            }
                        }

                        loading = false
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
            text = "Ambil teks dari gambar menggunakan OCR.",
            color = JokerGray
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                imagePicker.launch("image/*")
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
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
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(color = JokerGreen)
            Text("Sedang membaca teks...", color = JokerGray)
        }

        if (errorMessage.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = errorMessage,
                color = JokerRed
            )
        }

        if (savedMessage.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = savedMessage,
                color = JokerGreen
            )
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
                    text = if (recognizedText.isBlank())
                        "Hasil teks akan muncul di sini."
                    else recognizedText,
                    color = JokerWhite
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                recognizedText = ""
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
