package com.devridd.jokerv2.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.devridd.jokerv2.ui.theme.*

@Composable
fun AiPreferenceScreen() {
    var aiName by remember { mutableStateOf("JOKER AI") }
    var responseStyle by remember { mutableStateOf("Seimbang") }
    var language by remember { mutableStateOf("Indonesia") }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(16.dp)
    ) {
        Text(
            "PREFERENSI AI",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Atur cara AI memberikan bantuan belajar.",
            color = JokerGray
        )

        Spacer(Modifier.height(20.dp))

        Text("NAMA AI", color = JokerWhite)
        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = aiName,
            onValueChange = {
                aiName = it
                saved = false
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(18.dp))

        Text("GAYA JAWABAN", color = JokerWhite)

        listOf("Singkat", "Seimbang", "Detail").forEach { style ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(style, color = JokerWhite)
                RadioButton(
                    selected = responseStyle == style,
                    onClick = {
                        responseStyle = style
                        saved = false
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("BAHASA", color = JokerWhite)

        listOf("Indonesia", "English").forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(item, color = JokerWhite)
                RadioButton(
                    selected = language == item,
                    onClick = {
                        language = item
                        saved = false
                    }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { saved = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = JokerGreen
            )
        ) {
            Text("SIMPAN PREFERENSI", color = JokerBackground)
        }

        if (saved) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Preferensi tersimpan selama halaman ini terbuka.",
                color = JokerGreen
            )
        }
    }
}
