
package com.devridd.jokerv2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.devridd.jokerv2.ui.theme.*
import com.devridd.jokerv2.ui.chat.ChatScreen
import com.devridd.jokerv2.ui.history.HistoryScreen
import com.devridd.jokerv2.ui.stats.StatsScreen
import com.devridd.jokerv2.ui.settings.SettingsScreen
import com.devridd.jokerv2.ui.api.ApiSettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JokerTheme {
                JokerApp()
            }
        }
    }
}

@Composable
fun JokerApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedFeature by remember { mutableStateOf("") }

    Scaffold(
        containerColor = JokerBackground,
        bottomBar = {
            NavigationBar(containerColor = JokerSurface) {
                val tabs = listOf(
                    "Home",
                    "Fitur",
                    "History",
                    "Statistik",
                    "Settings"
                )

                val icons = listOf(
                    Icons.Default.Home,
                    Icons.Default.Apps,
                    Icons.Default.History,
                    Icons.Default.BarChart,
                    Icons.Default.Settings
                )

                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            selectedFeature = ""
                        },
                        icon = {
                            Icon(icons[index], contentDescription = title)
                        },
                        label = { Text(title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = JokerGreen,
                            selectedTextColor = JokerGreen,
                            indicatorColor = JokerBlue,
                            unselectedIconColor = JokerGray,
                            unselectedTextColor = JokerGray
                        )
                    )
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {

                0 -> HomeScreen(
                    onOpenFeature = {
                        selectedTab = 1
                        selectedFeature = it
                    },
                    onOpenSettings = {
                        selectedTab = 4
                        selectedFeature = ""
                    }
                )

                1 -> {
                    if (selectedFeature.isEmpty()) {
                        FeaturesScreen {
                            selectedFeature = it
                        }
                    } else {
                        when (selectedFeature) {

                            "AI CHAT" -> ChatScreen()

                            else -> FeatureDetailScreen(
                                feature = selectedFeature,
                                onBack = {
                                    selectedFeature = ""
                                }
                            )
                        }
                    }
                }

                2 -> HistoryScreen()

                3 -> StatsScreen()

                4 -> {
                    when (selectedFeature) {
                        "API SETTINGS" -> ApiSettingsScreen()

                        "GENERAL SETTINGS" -> SettingsScreen()

                        else -> SettingsMenuScreen(
                            onOpenApi = {
                                selectedFeature = "API SETTINGS"
                            },
                            onOpenGeneral = {
                                selectedFeature = "GENERAL SETTINGS"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsMenuScreen(
    onOpenApi: () -> Unit,
    onOpenGeneral: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "SETTINGS",
            color = JokerGreen,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Atur aplikasi dan sambungan AI.",
            color = JokerGray
        )

        FeatureButton(
            "API SETTINGS - GEMINI / OPENAI",
            Icons.Default.Key,
            onOpenApi
        )

        FeatureButton(
            "PENGATURAN UMUM",
            Icons.Default.Settings,
            onOpenGeneral
        )
    }
}

@Composable
fun HomeScreen(
    onOpenFeature: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "DEV RIDD JOKER",
            color = JokerGreen,
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            "FLOATING AI ASSISTANT V2",
            color = JokerGray,
            fontSize = 12.sp
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = JokerSurface
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "SYSTEM STATUS",
                    color = JokerGreen,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text("● APPLICATION ACTIVE", color = JokerWhite)
                Text("● AI STATUS: CHECK API KEY", color = JokerGray)
                Text("● FLOATING: INACTIVE", color = JokerGray)
            }
        }

        Text(
            "OVERVIEW",
            color = JokerGreen,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("JAWABAN", "0", Modifier.weight(1f))
            StatCard("SESI", "0", Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("SCAN", "0", Modifier.weight(1f))
            StatCard("ERROR", "0", Modifier.weight(1f))
        }

        Text(
            "PERMISSION CENTER",
            color = JokerGreen,
            fontWeight = FontWeight.Bold
        )

        PermissionCard(
            "Accessibility Service",
            "Izin aksesibilitas belum diatur."
        )

        PermissionCard(
            "Display Over Other Apps",
            "Izin untuk Floating Assistant."
        )

        PermissionCard(
            "Notification Permission",
            "Izin notifikasi aplikasi."
        )

        Text(
            "QUICK ACCESS",
            color = JokerGreen,
            fontWeight = FontWeight.Bold
        )

        FeatureButton("BUKA WEB", Icons.Default.Language) {
            onOpenFeature("AI WEB")
        }

        FeatureButton("PENGATURAN", Icons.Default.Settings) {
            onOpenSettings()
        }

        FeatureButton("FLOATING ASSISTANT", Icons.Default.Layers) {
            onOpenFeature("FLOATING ASSISTANT")
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = JokerSurface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = JokerGray, fontSize = 11.sp)

            Spacer(Modifier.height(8.dp))

            Text(
                value,
                color = JokerGreen,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PermissionCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = JokerSurface
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Text(
                title,
                color = JokerWhite,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                description,
                color = JokerGray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "BELUM DIPERIKSA",
                color = JokerGreen,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun FeatureButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = JokerSurface
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = title,
                tint = JokerGreen
            )

            Spacer(Modifier.width(12.dp))

            Text(
                title,
                color = JokerWhite,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.weight(1f))

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = JokerGray
            )
        }
    }
}

@Composable
fun FeaturesScreen(
    onFeatureClick: (String) -> Unit
) {
    val features = listOf(
        "AI CHAT",
        "SCAN OCR",
        "TRANSLATE",
        "RINGKAS",
        "AREA SCAN",
        "AI WEB",
        "FLOATING ASSISTANT"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "AI FEATURES",
            color = JokerGreen,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Pilih fitur yang ingin dibuka.",
            color = JokerGray
        )

        features.forEach { feature ->
            FeatureButton(
                feature,
                Icons.Default.AutoAwesome
            ) {
                onFeatureClick(feature)
            }
        }
    }
}

@Composable
fun FeatureDetailScreen(
    feature: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JokerBackground)
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text("KEMBALI")
        }

        Spacer(Modifier.height(20.dp))

        Text(
            feature,
            color = JokerGreen,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Halaman fitur ini belum dihubungkan.",
            color = JokerGray
        )
    }
}
