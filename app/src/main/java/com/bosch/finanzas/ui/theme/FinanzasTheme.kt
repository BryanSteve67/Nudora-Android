package com.bosch.finanzas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Colores con significado propio de la app (no existen en Material 3).
@Immutable
data class ColoresFinanzas(
    val ingreso: Color, // texto de importes de ingresos
    val gasto: Color, // texto de importes de gastos
    val barraIngreso: Color, // barras de ingresos
    val barraGasto: Color // barras de gastos
)

private val ColoresClaros = ColoresFinanzas(
    ingreso = VerdeTexto,
    gasto = TerracotaTexto,
    barraIngreso = Verde,
    barraGasto = Terracota
)

private val ColoresOscuros = ColoresFinanzas(
    ingreso = VerdeClaro,
    gasto = TerracotaClara,
    barraIngreso = Verde,
    barraGasto = TerracotaBarraOscura
)

val LocalColoresFinanzas = staticCompositionLocalOf { ColoresClaros }

// Se usa así: MaterialTheme.finanzas.ingreso
val MaterialTheme.finanzas: ColoresFinanzas
    @Composable
    @ReadOnlyComposable
    get() = LocalColoresFinanzas.current

private val EsquemaClaro = lightColorScheme(
    primary = Azul,
    onPrimary = Color.White,
    primaryContainer = AzulContenedor,
    onPrimaryContainer = AzulOscuro,
    inversePrimary = Color(0xFFB3C6E6),
    secondary = Verde,
    onSecondary = AzulOscuro,
    secondaryContainer = VerdeContenedor,
    onSecondaryContainer = AzulOscuro,
    tertiary = Terracota,
    onTertiary = Color.White,
    tertiaryContainer = TerracotaContenedor,
    onTertiaryContainer = MarronOscuro,
    background = Fondo,
    onBackground = AzulOscuro,
    surface = Fondo,
    onSurface = AzulOscuro,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = GrisOliva,
    surfaceTint = Azul,
    inverseSurface = AzulOscuro,
    inverseOnSurface = Fondo,
    error = Error,
    onError = Color.White,
    errorContainer = ErrorContenedor,
    onErrorContainer = SobreErrorContenedor,
    outline = Contorno,
    outlineVariant = ContornoSuave,
    scrim = Color.Black,
    surfaceBright = Fondo,
    surfaceDim = SuperficieAtenuada,
    surfaceContainerLowest = SuperficieMasClara,
    surfaceContainerLow = SuperficieClara,
    surfaceContainer = SuperficieMedia,
    surfaceContainerHigh = SuperficieAlta,
    surfaceContainerHighest = SuperficieMuyAlta
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulClaro,
    onPrimary = AzulOscuro,
    primaryContainer = Azul,
    onPrimaryContainer = Color.White,
    inversePrimary = Azul,
    secondary = Verde,
    onSecondary = AzulOscuro,
    secondaryContainer = VerdeContenedorOscuro,
    onSecondaryContainer = SobreVerdeContenedorOscuro,
    tertiary = TerracotaClara,
    onTertiary = MarronOscuro,
    tertiaryContainer = Terracota,
    onTertiaryContainer = Color.White,
    background = AzulOscuro,
    onBackground = TextoSobreOscuro,
    surface = AzulOscuro,
    onSurface = TextoSobreOscuro,
    surfaceVariant = SuperficieOscuraMuyAlta,
    onSurfaceVariant = TextoSecundarioOscuro,
    surfaceTint = AzulClaro,
    inverseSurface = TextoSobreOscuro,
    inverseOnSurface = AzulOscuro,
    error = ErrorOscuro,
    onError = SobreErrorOscuro,
    errorContainer = ErrorContenedorOscuro,
    onErrorContainer = SobreErrorContenedorOscuro,
    outline = ContornoOscuro,
    outlineVariant = GrisOliva,
    scrim = Color.Black,
    surfaceBright = SuperficieOscuraBrillante,
    surfaceDim = SuperficieOscuraMasBaja,
    surfaceContainerLowest = SuperficieOscuraMasBaja,
    surfaceContainerLow = SuperficieOscuraBaja,
    surfaceContainer = SuperficieOscuraMedia,
    surfaceContainerHigh = SuperficieOscuraAlta,
    surfaceContainerHighest = SuperficieOscuraMuyAlta
)

@Composable
fun FinanzasTheme(
    // Por defecto sigue el ajuste del sistema (claro u oscuro).
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val esquema = if (darkTheme) EsquemaOscuro else EsquemaClaro
    val colores = if (darkTheme) ColoresOscuros else ColoresClaros

    CompositionLocalProvider(LocalColoresFinanzas provides colores) {
        MaterialTheme(
            colorScheme = esquema,
            typography = Typography,
            content = content
        )
    }
}