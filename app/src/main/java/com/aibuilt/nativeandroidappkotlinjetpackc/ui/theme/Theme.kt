package com.aibuilt.nativeandroidappkotlinjetpackc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

data class AccentOption(val name: String, val color: Color)

val AccentOptions: List<AccentOption> = listOf(
    AccentOption("Orange", Color(0xFFFF9000)),
    AccentOption("Red", Color(0xFFE53935)),
    AccentOption("Pink", Color(0xFFEC407A)),
    AccentOption("Purple", Color(0xFFAB47BC)),
    AccentOption("Indigo", Color(0xFF5C6BC0)),
    AccentOption("Blue", Color(0xFF29B6F6)),
    AccentOption("Teal", Color(0xFF26A69A)),
    AccentOption("Green", Color(0xFF66BB6A)),
    AccentOption("Yellow", Color(0xFFFFCA28))
)

fun accentFor(index: Int): Color = AccentOptions[index.coerceIn(0, AccentOptions.lastIndex)].color

@Composable
fun PornPlayerTheme(
    accent: Color,
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val onAccent = if (accent.luminance() > 0.4f) Color.Black else Color.White
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent,
            onPrimaryContainer = onAccent,
            secondary = accent,
            onSecondary = onAccent,
            secondaryContainer = accent,
            onSecondaryContainer = onAccent,
            tertiary = accent,
            onTertiary = onAccent,
            background = Color(0xFF0A0A0C),
            onBackground = Color(0xFFECECEE),
            surface = Color(0xFF141417),
            onSurface = Color(0xFFECECEE),
            surfaceVariant = Color(0xFF222227),
            onSurfaceVariant = Color(0xFFB4B4BC),
            surfaceContainerLowest = Color(0xFF0A0A0C),
            surfaceContainerLow = Color(0xFF111114),
            surfaceContainer = Color(0xFF151518),
            surfaceContainerHigh = Color(0xFF1C1C20),
            surfaceContainerHighest = Color(0xFF242429),
            outline = Color(0xFF3A3A42),
            outlineVariant = Color(0xFF2A2A30),
            error = Color(0xFFFF6B6B),
            onError = Color.Black
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent,
            onPrimaryContainer = onAccent,
            secondary = accent,
            onSecondary = onAccent,
            secondaryContainer = accent,
            onSecondaryContainer = onAccent,
            tertiary = accent,
            onTertiary = onAccent,
            background = Color(0xFFF6F6F8),
            onBackground = Color(0xFF16161A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF16161A),
            surfaceVariant = Color(0xFFE8E8EC),
            onSurfaceVariant = Color(0xFF55555E),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF7F7F9),
            surfaceContainer = Color(0xFFF0F0F3),
            surfaceContainerHigh = Color(0xFFEAEAEE),
            surfaceContainerHighest = Color(0xFFE3E3E8),
            outline = Color(0xFFB8B8C0)
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
