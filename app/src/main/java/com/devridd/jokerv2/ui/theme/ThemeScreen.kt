
package com.devridd.jokerv2.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.devridd.jokerv2.data.local.PreferencesManager
import kotlinx.coroutines.launch

@Composable
fun ThemeScreen() {
    val context = LocalContext.current
    val preferences = remember { PreferencesManager(context) }
    val scope = rememberCoroutineScope()

    val selectedTheme by preferences.appTheme.collectAsState(
        initial = "Joker Green"
    )

    val themes = listOf(
        "Joker Green" to Color(0xFF39FF88),
        "Cyber Blue" to Color(0xFF38BDF8),
        "Purple" to Color(0xFFB388FF),
        "Dark Red" to Color(0xFFFF5252)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(16.dp)
    ) {
        Text(
            "TEMA APLIKASI",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Pilih warna aksen aplikasi DEV RIDD JOKER V2.",
            color = JokerGray
        )

        Spacer(Modifier.height(20.dp))

        themes.forEach { (name, color) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = JokerSurface
                ),
                onClick = {
                    scope.launch {
                        preferences.setAppTheme(name)
                    }
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    color,
                                    RoundedCornerShape(50)
                                )
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            name,
                            color = JokerWhite
                        )
                    }

                    if (selectedTheme == name) {
                        Text(
                            "AKTIF",
                            color = color
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Tema tersimpan otomatis.",
            color = JokerGray
        )
    }
}
