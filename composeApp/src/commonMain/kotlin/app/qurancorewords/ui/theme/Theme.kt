package app.qurancorewords.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import app.qurancorewords.domain.ThemeMode
import quran_core_words.composeapp.generated.resources.Res
import quran_core_words.composeapp.generated.resources.noto_naskh_arabic

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B5E20),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD7E8D4),
    onPrimaryContainer = Color(0xFF0F3817),
    secondary = Color(0xFF496548),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE1E7DA),
    onSecondaryContainer = Color(0xFF253321),
    tertiary = Color(0xFF8A5A00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5E3BB),
    onTertiaryContainer = Color(0xFF3D2A00),
    background = Color(0xFFFBF7EF),
    onBackground = Color(0xFF1D211B),
    surface = Color(0xFFFFFCF7),
    onSurface = Color(0xFF1D211B),
    surfaceVariant = Color(0xFFE7E3D8),
    onSurfaceVariant = Color(0xFF45483F),
    surfaceDim = Color(0xFFDED8CC),
    surfaceBright = Color(0xFFFFFCF7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF6EE),
    surfaceContainer = Color(0xFFF3EEE4),
    surfaceContainerHigh = Color(0xFFEDE7DB),
    surfaceContainerHighest = Color(0xFFE7E1D5),
    outline = Color(0xFF6B7064),
    outlineVariant = Color(0xFFC5C9BB),
    inverseSurface = Color(0xFF32362E),
    inverseOnSurface = Color(0xFFF2F1E9),
    inversePrimary = Color(0xFFA8D5A2),
    surfaceTint = Color(0xFF1B5E20),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color(0xFF000000),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8D5A2),
    onPrimary = Color(0xFF0D3815),
    primaryContainer = Color(0xFF24512A),
    onPrimaryContainer = Color(0xFFC4E9BE),
    secondary = Color(0xFFB6C9AA),
    onSecondary = Color(0xFF22311D),
    secondaryContainer = Color(0xFF34452F),
    onSecondaryContainer = Color(0xFFD2E5C7),
    tertiary = Color(0xFFF0C46C),
    onTertiary = Color(0xFF452F00),
    tertiaryContainer = Color(0xFF654600),
    onTertiaryContainer = Color(0xFFFFE9B5),
    background = Color(0xFF121510),
    onBackground = Color(0xFFE3E6DC),
    surface = Color(0xFF191C16),
    onSurface = Color(0xFFE3E6DC),
    surfaceVariant = Color(0xFF41483C),
    onSurfaceVariant = Color(0xFFC4C9BA),
    surfaceDim = Color(0xFF121510),
    surfaceBright = Color(0xFF383D34),
    surfaceContainerLowest = Color(0xFF0D100B),
    surfaceContainerLow = Color(0xFF191C16),
    surfaceContainer = Color(0xFF1D211B),
    surfaceContainerHigh = Color(0xFF272C23),
    surfaceContainerHighest = Color(0xFF32372D),
    outline = Color(0xFF8E9586),
    outlineVariant = Color(0xFF444A3F),
    inverseSurface = Color(0xFFE3E6DC),
    inverseOnSurface = Color(0xFF2E312A),
    inversePrimary = Color(0xFF1B5E20),
    surfaceTint = Color(0xFFA8D5A2),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

val ArabicFontFamily: FontFamily
    @Composable get() = FontFamily(
        org.jetbrains.compose.resources.Font(
            resource = Res.font.noto_naskh_arabic,
            weight = FontWeight.Normal,
        )
    )

@Composable
fun QcwTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content,
    )
}
