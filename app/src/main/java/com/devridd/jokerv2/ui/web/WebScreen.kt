
package com.devridd.jokerv2.ui.web

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import com.devridd.jokerv2.JokerApplication
import com.devridd.jokerv2.data.local.HistoryEntity
import com.devridd.jokerv2.ui.theme.JokerBackground
import com.devridd.jokerv2.ui.theme.JokerGreen
import com.devridd.jokerv2.ui.theme.JokerGray
import com.devridd.jokerv2.ui.theme.JokerSurface
import com.devridd.jokerv2.ui.theme.JokerWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder

@Composable
fun WebScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val database = remember {
        (context.applicationContext as JokerApplication).database
    }

    var searchText by remember { mutableStateOf("") }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "AI WEB SEARCH",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Cari materi dan sumber belajar dari internet.",
            color = JokerGray
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Masukkan kata pencarian...")
            },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                val text = searchText.trim()

                if (text.isNotBlank()) {
                    val query = URLEncoder.encode(text, "UTF-8")

                    webView?.loadUrl(
                        "https://www.google.com/search?q=$query"
                    )

                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                database.historyDao().insertHistory(
                                    HistoryEntity(
                                        title = text.take(60),
                                        content = "Pencarian internet: $text",
                                        type = "AI WEB"
                                    )
                                )
                            }

                            message = "Pencarian tersimpan di History."
                        } catch (e: Exception) {
                            message = "Pencarian berjalan, tetapi gagal disimpan."
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = JokerGreen
            ),
            enabled = searchText.isNotBlank()
        ) {
            Text("CARI DI INTERNET", color = JokerBackground)
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(message, color = JokerGreen)
        }

        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = JokerSurface
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = false
                        settings.domStorageEnabled = false
                        webViewClient = WebViewClient()
                        webView = this
                    }
                }
            )
        }
    }
}
