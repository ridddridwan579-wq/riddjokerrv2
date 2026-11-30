
package com.devridd.jokerv2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JokerColorScheme = darkColorScheme(
    primary = JokerGreen,
    secondary = JokerBlue,
    background = JokerBackground,
    surface = JokerSurface,
    onPrimary = JokerBackground,
    onBackground = JokerWhite,
    onSurface = JokerWhite
)

@Composable
fun JokerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JokerColorScheme,
        content = content
    )
}
