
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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen() {
    val context = LocalContext.current
    val database = (context.applicationContext as JokerApplication).database
    val scope = rememberCoroutineScope()

    val history by database.historyDao()
        .getAllHistory()
        .collectAsState(initial = emptyList())

    var showDeleteAllDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(16.dp)
    ) {
        Text(
            "RIWAYAT AKTIVITAS",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Total: ${history.size} aktivitas",
                color = JokerGray
            )

            TextButton(
                enabled = history.isNotEmpty(),
                onClick = { showDeleteAllDialog = true }
            ) {
                Text("HAPUS SEMUA", color = JokerRed)
            }
        }

        Spacer(Modifier.height(12.dp))

        if (history.isEmpty()) {
            Text(
                "Belum ada riwayat aktivitas.",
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
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                item.title,
                                color = JokerGreen,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(item.content, color = JokerWhite)

                            Spacer(Modifier.height(8.dp))

                            Text(item.type, color = JokerGray)

                            Text(
                                SimpleDateFormat(
                                    "dd MMM yyyy, HH:mm",
                                    Locale.getDefault()
                                ).format(Date(item.createdAt)),
                                color = JokerGray,
                                style = MaterialTheme.typography.labelSmall
                            )

                            TextButton(
                                onClick = {
                                    scope.launch {
                                        database.historyDao()
                                            .deleteHistory(item.id)
                                    }
                                }
                            ) {
                                Text("HAPUS RIWAYAT", color = JokerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Hapus semua riwayat?") },
            text = { Text("Semua aktivitas yang tersimpan akan dihapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            database.historyDao().deleteAll()
                            showDeleteAllDialog = false
                        }
                    }
                ) {
                    Text("HAPUS", color = JokerRed)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteAllDialog = false }
                ) {
                    Text("BATAL")
                }
            }
        )
    }
}
