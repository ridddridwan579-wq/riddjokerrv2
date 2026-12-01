
package com.devridd.jokerv2.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.devridd.jokerv2.data.local.PreferencesManager
import com.devridd.jokerv2.service.FloatingService
import com.devridd.jokerv2.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val preferences = remember {
        PreferencesManager(context)
    }

    val scope = rememberCoroutineScope()

    val autoAnswer by preferences.autoAnswer.collectAsState(initial = false)
    val floatingEnabled by preferences.floatingEnabled.collectAsState(initial = false)
    val aiProvider by preferences.aiProvider.collectAsState(initial = "Gemini")
    val floatingAlpha by preferences.floatingAlpha.collectAsState(initial = 1f)

    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "PENGATURAN",
            style = MaterialTheme.typography.headlineMedium,
            color = JokerGreen
        )

        Text(
            text = "Atur cara kerja DEV RIDD JOKER V2",
            color = JokerGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        SettingCard(title = "FITUR UTAMA") {
            SettingSwitch(
                title = "Auto Answer",
                description = "Aktifkan bantuan jawaban untuk latihan belajar",
                checked = autoAnswer,
                onCheckedChange = {
                    scope.launch {
                        preferences.setAutoAnswer(it)
                        message = "Pengaturan Auto Answer disimpan."
                    }
                }
            )

            HorizontalDivider(color = JokerGray.copy(alpha = 0.2f))

            SettingSwitch(
                title = "Floating Assistant",
                description = "Aktifkan tombol asisten mengambang",
                checked = floatingEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        if (Settings.canDrawOverlays(context)) {
                            try {
                                context.startService(
                                    Intent(context, FloatingService::class.java)
                                )
                                scope.launch {
                                    preferences.setFloatingEnabled(true)
                                    message = "Floating Assistant diaktifkan."
                                }
                            } catch (e: Exception) {
                                message = e.message ?: "Gagal mengaktifkan Floating."
                            }
                        } else {
                            message = "Izin overlay diperlukan. Silakan aktifkan izin."
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        }
                    } else {
                        context.stopService(
                            Intent(context, FloatingService::class.java)
                        )
                        scope.launch {
                            preferences.setFloatingEnabled(false)
                            message = "Floating Assistant dimatikan."
                        }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingCard(title = "AI PROVIDER") {
            Text(
                text = "Pilih layanan AI yang digunakan",
                color = JokerGray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            preferences.setAiProvider("Gemini")
                            message = "Provider Gemini dipilih."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (aiProvider == "Gemini")
                            JokerGreen else JokerSurface,
                        contentColor = if (aiProvider == "Gemini")
                            JokerBackground else JokerWhite
                    )
                ) {
                    Text("Gemini")
                }

                Button(
                    onClick = {
                        scope.launch {
                            preferences.setAiProvider("OpenAI")
                            message = "Provider OpenAI dipilih."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (aiProvider == "OpenAI")
                            JokerGreen else JokerSurface,
                        contentColor = if (aiProvider == "OpenAI")
                            JokerBackground else JokerWhite
                    )
                ) {
                    Text("OpenAI")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Provider aktif: $aiProvider",
                color = JokerGreen
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingCard(title = "FLOATING DISPLAY") {
            Text(
                text = "Transparansi: ${(floatingAlpha * 100).toInt()}%",
                color = JokerWhite
            )

            Slider(
                value = floatingAlpha,
                onValueChange = {
                    scope.launch {
                        preferences.setFloatingAlpha(it)
                    }
                },
                valueRange = 0.2f..1f
            )

            Text(
                text = "Pengaturan transparansi tersimpan.",
                color = JokerGray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(message, color = JokerGreen)
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingCard(title = "INFORMASI") {
            Text(
                text = "DEV RIDD JOKER V2",
                color = JokerGreen
            )

            Text(
                text = "Versi aplikasi: 1.0",
                color = JokerGray
            )

            Text(
                text = "Pengaturan disimpan otomatis di perangkat.",
                color = JokerGray
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = JokerSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                color = JokerGreen,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = JokerWhite
            )

            Text(
                text = description,
                color = JokerGray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
