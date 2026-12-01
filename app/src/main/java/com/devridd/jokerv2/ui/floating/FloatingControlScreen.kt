
package com.devridd.jokerv2.ui.floating

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.devridd.jokerv2.data.local.PreferencesManager
import com.devridd.jokerv2.service.FloatingService
import com.devridd.jokerv2.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun FloatingControlScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val preferences = remember {
        PreferencesManager(context)
    }

    val floatingEnabled by preferences.floatingEnabled.collectAsState(
        initial = false
    )

    var hasPermission by remember {
        mutableStateOf(Settings.canDrawOverlays(context))
    }

    var message by remember {
        mutableStateOf("")
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = Settings.canDrawOverlays(context)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(16.dp)
    ) {
        Text(
            "FLOATING ASSISTANT",
            style = MaterialTheme.typography.headlineSmall,
            color = JokerGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Tampilkan panel JOKER di atas aplikasi lain.",
            color = JokerGray
        )

        Spacer(Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = JokerSurface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("IZIN OVERLAY", color = JokerGreen)

                Spacer(Modifier.height(8.dp))

                Text(
                    if (hasPermission)
                        "Izin overlay sudah diberikan."
                    else
                        "Berikan izin agar floating dapat muncul.",
                    color = JokerGray
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("BUKA PENGATURAN IZIN")
                }

                OutlinedButton(
                    onClick = {
                        hasPermission = Settings.canDrawOverlays(context)
                        message = if (hasPermission) {
                            "Izin overlay tersedia."
                        } else {
                            "Izin overlay belum diberikan."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("PERIKSA IZIN")
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = JokerSurface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("KONTROL FLOATING", color = JokerGreen)

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        hasPermission = Settings.canDrawOverlays(context)

                        if (!hasPermission) {
                            message = "Aktifkan izin overlay terlebih dahulu."
                        } else {
                            try {
                                context.startService(
                                    Intent(context, FloatingService::class.java)
                                )

                                scope.launch {
                                    preferences.setFloatingEnabled(true)
                                }

                                message = "Floating Assistant diaktifkan."
                            } catch (e: Exception) {
                                message = e.message
                                    ?: "Gagal mengaktifkan Floating Assistant."
                            }
                        }
                    },
                    enabled = hasPermission && !floatingEnabled,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("AKTIFKAN FLOATING")
                }

                OutlinedButton(
                    onClick = {
                        context.stopService(
                            Intent(context, FloatingService::class.java)
                        )

                        scope.launch {
                            preferences.setFloatingEnabled(false)
                        }

                        message = "Floating Assistant dimatikan."
                    },
                    enabled = floatingEnabled,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("MATIKAN FLOATING")
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    if (floatingEnabled) "Status: AKTIF"
                    else "Status: NONAKTIF",
                    color = if (floatingEnabled) JokerGreen else JokerGray
                )

                if (message.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = JokerGray)
                }
            }
        }
    }
}
