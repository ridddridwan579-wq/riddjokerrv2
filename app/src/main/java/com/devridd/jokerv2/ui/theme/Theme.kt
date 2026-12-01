
package com.devridd.jokerv2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.devridd.jokerv2.data.local.PreferencesManager

@Composable
fun JokerTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val preferences = androidx.compose.runtime.remember {
        PreferencesManager(context)
    }

    val selectedTheme by preferences.appTheme.collectAsState(
        initial = "Joker Green"
    )

    val accentColor = when (selectedTheme) {
        "Cyber Blue" -> Color(0xFF38BDF8)
        "Purple" -> Color(0xFFB388FF)
        "Dark Red" -> Color(0xFFFF5252)
        else -> JokerGreen
    }

    val colorScheme = darkColorScheme(
        primary = accentColor,
        secondary = accentColor,
        tertiary = JokerBlue,
        background = JokerBackground,
        surface = JokerSurface,
        onPrimary = JokerBackground,
        onBackground = JokerWhite,
        onSurface = JokerWhite
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
