package br.com.painelsocialmedia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Verde = Color(0xFF00A862)
val VerdeEscuro = Color(0xFF007A47)
val VerdeClaro = Color(0xFFD7F5E6)
val TextoQuasePreto = Color(0xFF1A1A1A)
val Vermelho = Color(0xFFD93025)
val VermelhoClaro = Color(0xFFFF6B5E)

/** Cores extras usadas em etiquetas, gráfico e agenda. */
@Immutable
data class CoresExtras(
    val positivo: Color,
    val negativo: Color,
    val aviso: Color,
    val avisoFundo: Color,
    val gratis: Color,
    val desconto: Color,
    val pausado: Color,
    val encerrado: Color,
    val video: Color,
    val producao: Color,
    val fatias: List<Color>
)

private val ExtrasClaro = CoresExtras(
    positivo = Verde,
    negativo = Vermelho,
    aviso = Color(0xFF8A5A00),
    avisoFundo = Color(0xFFFFF1D6),
    gratis = Color(0xFF1E6FD9),
    desconto = Color(0xFF8E44AD),
    pausado = Color(0xFF9E6A00),
    encerrado = Color(0xFF6B6B6B),
    video = Color(0xFF8E44AD),
    producao = Color(0xFFE67E22),
    fatias = listOf(
        Color(0xFF00A862), Color(0xFF00754A), Color(0xFF4CC98F), Color(0xFF005C3A),
        Color(0xFF7FDBB0), Color(0xFF2E8B57), Color(0xFF00C774), Color(0xFF0B4F33)
    )
)

private val ExtrasEscuro = ExtrasClaro.copy(
    positivo = Color(0xFF3DDC97),
    negativo = VermelhoClaro,
    aviso = Color(0xFFFFD58A),
    avisoFundo = Color(0xFF3A2E12),
    gratis = Color(0xFF7DB3FF),
    desconto = Color(0xFFD29BF0),
    pausado = Color(0xFFFFC857),
    encerrado = Color(0xFFAAAAAA),
    video = Color(0xFFD29BF0),
    producao = Color(0xFFFFA552),
    fatias = listOf(
        Color(0xFF3DDC97), Color(0xFF00A862), Color(0xFF8BF0C2), Color(0xFF00754A),
        Color(0xFFB8F5D9), Color(0xFF2E8B57), Color(0xFF00C774), Color(0xFF5FE0A8)
    )
)

val LocalCoresExtras = staticCompositionLocalOf { ExtrasClaro }

private val Claro = lightColorScheme(
    primary = Verde,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = Color(0xFF00391F),
    secondary = VerdeEscuro,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3F4EA),
    onSecondaryContainer = Color(0xFF0B3D25),
    background = Color.White,
    onBackground = TextoQuasePreto,
    surface = Color.White,
    onSurface = TextoQuasePreto,
    surfaceVariant = Color(0xFFF1F4F2),
    onSurfaceVariant = Color(0xFF4A524D),
    surfaceContainer = Color(0xFFF4F7F5),
    surfaceContainerLow = Color(0xFFF7F9F8),
    surfaceContainerHigh = Color(0xFFEDF1EF),
    error = Vermelho,
    onError = Color.White,
    outline = Color(0xFFBFC8C2)
)

private val Escuro = darkColorScheme(
    primary = Color(0xFF3DDC97),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF00522F),
    onPrimaryContainer = Color(0xFFB8F5D9),
    secondary = Color(0xFF8BD9B1),
    onSecondary = Color(0xFF00391F),
    secondaryContainer = Color(0xFF1F3A2C),
    onSecondaryContainer = Color(0xFFCDEFDC),
    background = Color(0xFF121212),
    onBackground = Color(0xFFEDEDED),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFEDEDED),
    surfaceVariant = Color(0xFF2A2F2C),
    onSurfaceVariant = Color(0xFFC2C9C4),
    surfaceContainer = Color(0xFF1C1F1D),
    surfaceContainerLow = Color(0xFF181A19),
    surfaceContainerHigh = Color(0xFF242826),
    error = VermelhoClaro,
    onError = Color(0xFF3B0000),
    outline = Color(0xFF59615C)
)

private val Tipografia = Typography().let { t ->
    t.copy(
        bodyLarge = t.bodyLarge.copy(fontSize = 17.sp),
        bodyMedium = t.bodyMedium.copy(fontSize = 15.sp),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        labelLarge = t.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    )
}

@Composable
fun PainelTheme(content: @Composable () -> Unit) {
    val escuro = isSystemInDarkTheme()
    androidx.compose.runtime.CompositionLocalProvider(
        LocalCoresExtras provides if (escuro) ExtrasEscuro else ExtrasClaro
    ) {
        MaterialTheme(
            colorScheme = if (escuro) Escuro else Claro,
            typography = Tipografia,
            content = content
        )
    }
}

/** Atalho: MaterialTheme.extras */
val MaterialTheme.extras: CoresExtras
    @Composable get() = LocalCoresExtras.current

val TextoValorGrande = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.ExtraBold)
