package fr.isep.interviewmirror.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF1E3A5F)
val LightBlue = Color(0xFF9CC3F0)
val Teal = Color(0xFF2A9D8F)
val Coral = Color(0xFFE76F51)

private val LightColors = lightColorScheme(primary = Navy, secondary = Teal, tertiary = Coral)
private val DarkColors = darkColorScheme(primary = LightBlue, secondary = Teal, tertiary = Coral)

@Composable
fun InterviewMirrorTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
