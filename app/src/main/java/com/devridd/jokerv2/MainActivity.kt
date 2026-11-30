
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devridd.jokerv2.ui.theme.*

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
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        containerColor = JokerBackground,
        bottomBar = {
            NavigationBar(
                containerColor = JokerSurface
            ) {
                val tabs = listOf(
                    "Home", "Fitur", "History", "Statistik", "Settings"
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
                        onClick = { selectedTab = index },
                        icon = { Icon(icons[index], contentDescription = title) },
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
                0 -> HomeScreen()
                1 -> FeaturesScreen()
                2 -> SimpleScreen("HISTORY", "Riwayat aktivitas AI akan tampil di sini.")
                3 -> SimpleScreen("STATISTIK", "Statistik penggunaan aplikasi akan tampil di sini.")
                4 -> SimpleScreen("SETTINGS", "Pengaturan aplikasi akan tampil di sini.")
            }
        }
    }
}

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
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
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = JokerSurface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("SYSTEM STATUS", color = JokerGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("● APPLICATION ACTIVE", color = JokerWhite)
                Text("● AI STATUS: NOT CONNECTED", color = JokerGray)
                Text("● FLOATING: INACTIVE", color = JokerGray)
            }
        }

        Text("OVERVIEW", color = JokerGreen, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("JAWABAN", "0", Modifier.weight(1f))
            StatCard("SESI", "0", Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("SCAN", "0", Modifier.weight(1f))
            StatCard("ERROR", "0", Modifier.weight(1f))
        }

        Text("PERMISSION CENTER", color = JokerGreen, fontWeight = FontWeight.Bold)

        PermissionCard("Accessibility Service", "Diperlukan untuk fitur aksesibilitas")
        PermissionCard("Display Over Other Apps", "Diperlukan untuk Floating Assistant")
        PermissionCard("Notification Permission", "Untuk notifikasi status layanan")

        Text("QUICK ACCESS", color = JokerGreen, fontWeight = FontWeight.Bold)

        FeatureButton("BUKA WEB", Icons.Default.Language)
        FeatureButton("PENGATURAN", Icons.Default.Settings)
        FeatureButton("FLOATING ASSISTANT", Icons.Default.Layers)
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = JokerSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = JokerGray, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, color = JokerGreen, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PermissionCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = JokerSurface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Text(title, color = JokerWhite, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(description, color = JokerGray, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text("BELUM DIPERIKSA", color = JokerGreen, fontSize = 11.sp)
        }
    }
}

@Composable
fun FeatureButton(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = JokerSurface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = JokerGreen)
            Spacer(Modifier.width(12.dp))
            Text(title, color = JokerWhite, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun FeaturesScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("AI FEATURES", color = JokerGreen, fontSize = 24.sp, fontWeight = FontWeight.Bold)

        listOf(
            "AI CHAT",
            "SCAN OCR",
            "AUTO ANSWER",
            "TRANSLATE",
            "RINGKAS",
            "AREA SCAN",
            "AI WEB",
            "FLOATING ASSISTANT"
        ).forEach {
            FeatureButton(it, Icons.Default.AutoAwesome)
        }
    }
}

@Composable
fun SimpleScreen(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, color = JokerGreen, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(description, color = JokerGray)
    }
}
