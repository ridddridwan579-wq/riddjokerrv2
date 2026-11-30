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
import com.devridd.jokerv2.ui.theme.JokerBackground
import com.devridd.jokerv2.ui.theme.JokerGreen
import com.devridd.jokerv2.ui.theme.JokerGray
import com.devridd.jokerv2.ui.theme.JokerSurface
import com.devridd.jokerv2.ui.theme.JokerWhite
import java.net.URLEncoder

@Composable
fun WebScreen() {
    var searchText by remember { mutableStateOf("") }
    var webView by remember { mutableStateOf<WebView?>(null) }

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
            onValueChange = { searchText = it },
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
                val query = URLEncoder.encode(searchText, "UTF-8")
                webView?.loadUrl(
                    "https://www.google.com/search?q=$query"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = JokerGreen
            ),
            enabled = searchText.isNotBlank()
        ) {
            Text("CARI DI INTERNET", color = JokerBackground)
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
                factory = { context ->
                    WebView(context).apply {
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
