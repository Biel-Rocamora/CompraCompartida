package cat.bielmatias.compracompartida.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF176B53), onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EFE2), onPrimaryContainer = Color(0xFF073C2B),
    secondary = Color(0xFF695D40), secondaryContainer = Color(0xFFF1E6C9),
    background = Color(0xFFF8FAF7), surface = Color(0xFFF8FAF7),
    surfaceVariant = Color(0xFFE5EBE4), onSurface = Color(0xFF19241E)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF9ED6BB), onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF19513C), onPrimaryContainer = Color(0xFFB9F2D6),
    secondary = Color(0xFFD4C6A1), background = Color(0xFF111914),
    surface = Color(0xFF111914), onSurface = Color(0xFFE0E9E0)
)

@Composable
fun CompraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}

