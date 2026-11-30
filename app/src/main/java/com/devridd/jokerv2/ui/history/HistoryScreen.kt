import kotlinx.coroutines.launch

package com.devridd.jokerv2.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.devridd.jokerv2.JokerApplication
import com.devridd.jokerv2.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen() {
    val context = LocalContext.current
    val database = (context.applicationContext as JokerApplication).database

    val history by database.historyDao()
        .getAllHistory()
        .collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "RIWAYAT AKTIVITAS",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Riwayat aktivitas belajar yang tersimpan.",
            color = JokerGray
        )

        Spacer(Modifier.height(16.dp))

        if (history.isEmpty()) {
            Text(
                text = "Belum ada riwayat aktivitas.",
                color = JokerGray
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = JokerSurface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = item.title,
                                color = JokerGreen,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = item.content,
                                color = JokerWhite
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = item.type,
                                color = JokerGray
                            )

                            Text(
                                text = SimpleDateFormat(
                                    "dd MMM yyyy, HH:mm",
                                    Locale.getDefault()
                                ).format(Date(item.createdAt)),
                                color = JokerGray,
                                style = MaterialTheme.typography.labelSmall
                            )

                            Spacer(Modifier.height(8.dp))

                            TextButton(
                                onClick = {
                                    kotlinx.coroutines.CoroutineScope(
                                        kotlinx.coroutines.Dispatchers.IO
                                    ).launch {
                                        database.historyDao()
                                            .deleteHistory(item.id)
                                    }
                                }
                            ) {
                                Text(
                                    "HAPUS RIWAYAT",
                                    color = JokerRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
