package al.expresso.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF6F4E37), onPrimary = Color.White,
    primaryContainer = Color(0xFFF3DFCF), onPrimaryContainer = Color(0xFF2A1608),
    secondary = Color(0xFFB3261E), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD5), onSecondaryContainer = Color(0xFF410002),
    tertiary = Color(0xFF2E6B30), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC8EFC4), onTertiaryContainer = Color(0xFF002106),
    error = Color(0xFFB3261E), onError = Color.White,
    background = Color(0xFFFFFBF8), onBackground = Color(0xFF1F1B18),
    surface = Color(0xFFFFFBF8), onSurface = Color(0xFF1F1B18),
    surfaceVariant = Color(0xFFF0E0D5), onSurfaceVariant = Color(0xFF50443C),
    surfaceTint = Color(0xFF6F4E37),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF2EC),
    surfaceContainer = Color(0xFFF5ECE6),
    surfaceContainerHigh = Color(0xFFEFE6E0),
    surfaceContainerHighest = Color(0xFFE9E0DA),
    outline = Color(0xFF82746B), outlineVariant = Color(0xFFD5C3B7),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE2C2A6), onPrimary = Color(0xFF3F2A18),
    primaryContainer = Color(0xFF573F2C), onPrimaryContainer = Color(0xFFFFDCC2),
    secondary = Color(0xFFFFB4AA), onSecondary = Color(0xFF690003),
    secondaryContainer = Color(0xFF8C1D18), onSecondaryContainer = Color(0xFFFFDAD5),
    tertiary = Color(0xFFA6D3A2), onTertiary = Color(0xFF0F3813),
    tertiaryContainer = Color(0xFF2C5A2D), onTertiaryContainer = Color(0xFFC8EFC4),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    background = Color(0xFF17120F), onBackground = Color(0xFFECE0D9),
    surface = Color(0xFF17120F), onSurface = Color(0xFFECE0D9),
    surfaceVariant = Color(0xFF50443C), onSurfaceVariant = Color(0xFFD5C3B7),
    surfaceTint = Color(0xFFE2C2A6),
    surfaceContainerLowest = Color(0xFF120D0A),
    surfaceContainerLow = Color(0xFF1F1A17),
    surfaceContainer = Color(0xFF241E1B),
    surfaceContainerHigh = Color(0xFF2F2825),
    surfaceContainerHighest = Color(0xFF3A3330),
    outline = Color(0xFF9D8E84), outlineVariant = Color(0xFF50443C),
)

data class ExpressoColors(
    val bus: Color,
    val metro: Color,
    val train: Color,
    val onTransport: Color,
    val statusBadge: Color,
    val statusReady: Color,
    val statusActive: Color,
    val statusExpired: Color,
    val gateAccepted: Color,
    val gateRejected: Color,
    val onGateResult: Color,
    val qrDark: Color,
    val qrLight: Color,
    val taxi: Color,
    val mapStation: Color,
    val mapStationSelected: Color,
    val mapStationStroke: Color,
    val mapWalk: Color,
)

private val LightExpressoColors = ExpressoColors(
    bus = Color(0xFFC62828),
    metro = Color(0xFF1565C0),
    train = Color(0xFF2E7D32),
    onTransport = Color.White,
    statusBadge = Color.White,
    statusReady = Color(0xFF0D47A1),
    statusActive = Color(0xFF1B5E20),
    statusExpired = Color(0xFF424242),
    gateAccepted = Color(0xFF1B5E20),
    gateRejected = Color(0xFFB71C1C),
    onGateResult = Color.White,
    qrDark = Color.Black,
    qrLight = Color.White,
    taxi = Color(0xFFE65100),
    mapStation = Color(0xFF3E2723),
    mapStationSelected = Color(0xFFB3261E),
    mapStationStroke = Color.White,
    mapWalk = Color(0xFF424242),
)

private val DarkExpressoColors = LightExpressoColors.copy(
    bus = Color(0xFFB71C1C),
    metro = Color(0xFF0D47A1),
    train = Color(0xFF1B5E20),
    statusBadge = Color(0xFFF5F5F5),
)

data class Spacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
)

data class Dimens(
    val cardCorner: Dp = 20.dp,
    val cardMinHeight: Dp = 150.dp,
    val qrSize: Dp = 240.dp,
    val emptyIcon: Dp = 72.dp,
    val fabClearance: Dp = 88.dp,
    val readerSize: Dp = 168.dp,
    val readerIcon: Dp = 72.dp,
    val passPickerWidth: Dp = 280.dp,
    val selectedBorder: Dp = 3.dp,
    val resultPanelMax: Dp = 340.dp,
    val mapStation: Dp = 9.dp,
    val mapStationSelected: Dp = 20.dp,
    val mapLineWidth: Dp = 3.dp,
    val mapRouteWidth: Dp = 7.dp,
)

private val LocalSpacing = staticCompositionLocalOf { Spacing() }
private val LocalDimens = staticCompositionLocalOf { Dimens() }
private val LocalExpressoColors = staticCompositionLocalOf { LightExpressoColors }

@Composable
fun ExpressoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalDimens provides Dimens(),
        LocalExpressoColors provides if (darkTheme) DarkExpressoColors else LightExpressoColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography(),
            content = content,
        )
    }
}

object ExpressoTheme {
    val spacing: Spacing @Composable get() = LocalSpacing.current
    val dimens: Dimens @Composable get() = LocalDimens.current
    val colors: ExpressoColors @Composable get() = LocalExpressoColors.current
}
