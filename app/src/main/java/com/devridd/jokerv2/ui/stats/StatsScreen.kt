package com.devridd.jokerv2.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.devridd.jokerv2.JokerApplication
import com.devridd.jokerv2.ui.theme.*

@Composable
fun StatsScreen() {
    val context = LocalContext.current
    val database = (context.applicationContext as JokerApplication).database

    val history by database.historyDao()
        .getAllHistory()
        .collectAsState(initial = emptyList())

    val total = history.size
    val chat = history.count { it.type.equals("CHAT", true) }
    val scan = history.count { it.type.equals("SCAN", true) }
    val translate = history.count { it.type.equals("TRANSLATE", true) }
    val summary = history.count { it.type.equals("SUMMARY", true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "STATISTIK AKTIVITAS",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Ringkasan aktivitas belajar kamu.",
            color = JokerGray
        )

        Spacer(Modifier.height(20.dp))

        StatItem("TOTAL AKTIVITAS", total.toString())
        StatItem("CHAT AI", chat.toString())
        StatItem("SCAN OCR", scan.toString())
        StatItem("TERJEMAHAN", translate.toString())
        StatItem("RINGKASAN", summary.toString())
    }
}

@Composable
private fun StatItem(title: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = JokerSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = JokerWhite
            )

            Text(
                text = value,
                color = JokerGreen,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
