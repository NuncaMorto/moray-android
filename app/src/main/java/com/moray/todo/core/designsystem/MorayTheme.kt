package com.moray.todo.core.designsystem

import android.app.Activity
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.moray.todo.R
import com.moray.todo.domain.model.AppThemePalette
import com.moray.todo.domain.model.ProjectShapeToken
import com.moray.todo.domain.model.ThemeMode

val LocalReducedMotion = staticCompositionLocalOf { false }

/**
 * Paleta 1 (Padrão Autoral): Papel & Maré / Carvão & Maré
 * Temperatura neutra editorial quente + acento mineral contido (<= 10%).
 */
private val MorayTealLight = lightColorScheme(
    primary = Color(0xFF0F6A5D),
    onPrimary = Color(0xFFFCFBF8),
    primaryContainer = Color(0xFFD5EBE5),
    onPrimaryContainer = Color(0xFF09362F),
    secondary = Color(0xFF55605D),
    onSecondary = Color(0xFFFCFBF8),
    secondaryContainer = Color(0xFFE6E8E4),
    onSecondaryContainer = Color(0xFF222927),
    tertiary = Color(0xFF935E24),
    onTertiary = Color(0xFFFCFBF8),
    tertiaryContainer = Color(0xFFF3E7D7),
    onTertiaryContainer = Color(0xFF3E2408),
    error = Color(0xFFB83B2A),
    onError = Color(0xFFFCFBF8),
    errorContainer = Color(0xFFF8E0DC),
    onErrorContainer = Color(0xFF4A120A),
    background = Color(0xFFF5F3EE),
    onBackground = Color(0xFF141413),
    surface = Color(0xFFF5F3EE),
    onSurface = Color(0xFF141413),
    surfaceVariant = Color(0xFFEAE7E0),
    onSurfaceVariant = Color(0xFF68645D),
    outline = Color(0xFF837E75),
    outlineVariant = Color(0xFFE0DCD3),
    surfaceContainerLowest = Color(0xFFFCFBF8),
    surfaceContainerLow = Color(0xFFF5F3EE),
    surfaceContainer = Color(0xFFEEECE5),
    surfaceContainerHigh = Color(0xFFE7E4DC),
    surfaceContainerHighest = Color(0xFFDFDCD3)
)

private val MorayTealDark = darkColorScheme(
    primary = Color(0xFF62C7B7),
    onPrimary = Color(0xFF062923),
    primaryContainer = Color(0xFF173D37),
    onPrimaryContainer = Color(0xFFC9EAE3),
    secondary = Color(0xFFAAB4B1),
    onSecondary = Color(0xFF1A2220),
    secondaryContainer = Color(0xFF232627),
    onSecondaryContainer = Color(0xFFDCE0DE),
    tertiary = Color(0xFFD8A86C),
    onTertiary = Color(0xFF362209),
    tertiaryContainer = Color(0xFF3A2D1D),
    onTertiaryContainer = Color(0xFFF2DFC5),
    error = Color(0xFFE87B6B),
    onError = Color(0xFF44110A),
    errorContainer = Color(0xFF4A201B),
    onErrorContainer = Color(0xFFF9D7D2),
    background = Color(0xFF0E0E0F),
    onBackground = Color(0xFFF4F2ED),
    surface = Color(0xFF0E0E0F),
    onSurface = Color(0xFFF4F2ED),
    surfaceVariant = Color(0xFF212124),
    onSurfaceVariant = Color(0xFF9C978E),
    outline = Color(0xFF78746C),
    outlineVariant = Color(0xFF2A292C),
    surfaceContainerLowest = Color(0xFF161618),
    surfaceContainerLow = Color(0xFF0E0E0F),
    surfaceContainer = Color(0xFF1B1B1E),
    surfaceContainerHigh = Color(0xFF222226),
    surfaceContainerHighest = Color(0xFF2B2B30)
)

/**
 * Paleta 2: Linho & Terracota
 */
private val CoralLight = lightColorScheme(
    primary = Color(0xFFB44327),
    onPrimary = Color(0xFFFCFBF8),
    primaryContainer = Color(0xFFF6DFD8),
    onPrimaryContainer = Color(0xFF471509),
    secondary = Color(0xFF675A54),
    onSecondary = Color(0xFFFCFBF8),
    secondaryContainer = Color(0xFFEBE4DF),
    onSecondaryContainer = Color(0xFF29211D),
    tertiary = Color(0xFF8B6528),
    onTertiary = Color(0xFFFCFBF8),
    tertiaryContainer = Color(0xFFF2E7D3),
    onTertiaryContainer = Color(0xFF362507),
    error = Color(0xFFB83B2A),
    onError = Color(0xFFFCFBF8),
    errorContainer = Color(0xFFF8E0DC),
    onErrorContainer = Color(0xFF4A120A),
    background = Color(0xFFF6F3EE),
    onBackground = Color(0xFF151413),
    surface = Color(0xFFF6F3EE),
    onSurface = Color(0xFF151413),
    surfaceVariant = Color(0xFFEBE6DF),
    onSurfaceVariant = Color(0xFF6B655E),
    outline = Color(0xFF857D74),
    outlineVariant = Color(0xFFE2DBD2),
    surfaceContainerLowest = Color(0xFFFCFBF8),
    surfaceContainerLow = Color(0xFFF6F3EE),
    surfaceContainer = Color(0xFFEFEBE4),
    surfaceContainerHigh = Color(0xFFE8E3DB),
    surfaceContainerHighest = Color(0xFFE0DAD1)
)

private val CoralDark = darkColorScheme(
    primary = Color(0xFFE4896E),
    onPrimary = Color(0xFF3B1207),
    primaryContainer = Color(0xFF4A2318),
    onPrimaryContainer = Color(0xFFF7DFD8),
    secondary = Color(0xFFC0B3AC),
    onSecondary = Color(0xFF251E1A),
    secondaryContainer = Color(0xFF262322),
    onSecondaryContainer = Color(0xFFE2DCD8),
    tertiary = Color(0xFFD6B072),
    onTertiary = Color(0xFF352408),
    tertiaryContainer = Color(0xFF3B2E1B),
    onTertiaryContainer = Color(0xFFF1E1C6),
    error = Color(0xFFE87B6B),
    onError = Color(0xFF44110A),
    errorContainer = Color(0xFF4A201B),
    onErrorContainer = Color(0xFFF9D7D2),
    background = Color(0xFF0F0E0E),
    onBackground = Color(0xFFF4F1EC),
    surface = Color(0xFF0F0E0E),
    onSurface = Color(0xFFF4F1EC),
    surfaceVariant = Color(0xFF232120),
    onSurfaceVariant = Color(0xFF9F9890),
    outline = Color(0xFF7B756F),
    outlineVariant = Color(0xFF2D2A28),
    surfaceContainerLowest = Color(0xFF171616),
    surfaceContainerLow = Color(0xFF0F0E0E),
    surfaceContainer = Color(0xFF1D1B1B),
    surfaceContainerHigh = Color(0xFF242221),
    surfaceContainerHighest = Color(0xFF2E2B2A)
)

/**
 * Paleta 3: Pedra & Pinho
 */
private val ForestLight = lightColorScheme(
    primary = Color(0xFF275E41),
    onPrimary = Color(0xFFFCFBF8),
    primaryContainer = Color(0xFFD9EAE0),
    onPrimaryContainer = Color(0xFF0E2C1C),
    secondary = Color(0xFF586159),
    onSecondary = Color(0xFFFCFBF8),
    secondaryContainer = Color(0xFFE6E9E4),
    onSecondaryContainer = Color(0xFF222923),
    tertiary = Color(0xFF8E6229),
    onTertiary = Color(0xFFFCFBF8),
    tertiaryContainer = Color(0xFFF2E8D8),
    onTertiaryContainer = Color(0xFF39250A),
    error = Color(0xFFB83B2A),
    onError = Color(0xFFFCFBF8),
    errorContainer = Color(0xFFF8E0DC),
    onErrorContainer = Color(0xFF4A120A),
    background = Color(0xFFF4F4EE),
    onBackground = Color(0xFF141513),
    surface = Color(0xFFF4F4EE),
    onSurface = Color(0xFF141513),
    surfaceVariant = Color(0xFFE8E8E0),
    onSurfaceVariant = Color(0xFF66665E),
    outline = Color(0xFF808076),
    outlineVariant = Color(0xFFDFDFD5),
    surfaceContainerLowest = Color(0xFFFCFBF8),
    surfaceContainerLow = Color(0xFFF4F4EE),
    surfaceContainer = Color(0xFFECECE4),
    surfaceContainerHigh = Color(0xFFE5E5DC),
    surfaceContainerHighest = Color(0xFFDDDDD3)
)

private val ForestDark = darkColorScheme(
    primary = Color(0xFF7EC19C),
    onPrimary = Color(0xFF0B2A1A),
    primaryContainer = Color(0xFF1B3A2A),
    onPrimaryContainer = Color(0xFFD2E9DC),
    secondary = Color(0xFFB0B8B0),
    onSecondary = Color(0xFF1C231D),
    secondaryContainer = Color(0xFF222623),
    onSecondaryContainer = Color(0xFFDCE1DC),
    tertiary = Color(0xFFD8AE73),
    onTertiary = Color(0xFF362308),
    tertiaryContainer = Color(0xFF3A2D1C),
    onTertiaryContainer = Color(0xFFF1E0C8),
    error = Color(0xFFE87B6B),
    onError = Color(0xFF44110A),
    errorContainer = Color(0xFF4A201B),
    onErrorContainer = Color(0xFFF9D7D2),
    background = Color(0xFF0E0F0E),
    onBackground = Color(0xFFF3F3EE),
    surface = Color(0xFF0E0F0E),
    onSurface = Color(0xFFF3F3EE),
    surfaceVariant = Color(0xFF202220),
    onSurfaceVariant = Color(0xFF9A9B93),
    outline = Color(0xFF767871),
    outlineVariant = Color(0xFF292B28),
    surfaceContainerLowest = Color(0xFF151715),
    surfaceContainerLow = Color(0xFF0E0F0E),
    surfaceContainer = Color(0xFF1B1D1B),
    surfaceContainerHigh = Color(0xFF222522),
    surfaceContainerHighest = Color(0xFF2B2E2B)
)

/**
 * Paleta 4: Grafite & Âmbar (substitui o clichê índigo/azul elétrico)
 */
private val GraphiteAmberLight = lightColorScheme(
    primary = Color(0xFF8F5B1E),
    onPrimary = Color(0xFFFCFBF8),
    primaryContainer = Color(0xFFF3E4CE),
    onPrimaryContainer = Color(0xFF3B2205),
    secondary = Color(0xFF5F5D58),
    onSecondary = Color(0xFFFCFBF8),
    secondaryContainer = Color(0xFFE8E6E1),
    onSecondaryContainer = Color(0xFF252421),
    tertiary = Color(0xFF39615C),
    onTertiary = Color(0xFFFCFBF8),
    tertiaryContainer = Color(0xFFDCEAE8),
    onTertiaryContainer = Color(0xFF122C29),
    error = Color(0xFFB83B2A),
    onError = Color(0xFFFCFBF8),
    errorContainer = Color(0xFFF8E0DC),
    onErrorContainer = Color(0xFF4A120A),
    background = Color(0xFFF5F3EF),
    onBackground = Color(0xFF141413),
    surface = Color(0xFFF5F3EF),
    onSurface = Color(0xFF141413),
    surfaceVariant = Color(0xFFE9E6DF),
    onSurfaceVariant = Color(0xFF69655E),
    outline = Color(0xFF837E75),
    outlineVariant = Color(0xFFE0DCD4),
    surfaceContainerLowest = Color(0xFFFCFBF8),
    surfaceContainerLow = Color(0xFFF5F3EF),
    surfaceContainer = Color(0xFFEEEBE5),
    surfaceContainerHigh = Color(0xFFE7E4DC),
    surfaceContainerHighest = Color(0xFFDFDBD3)
)

private val GraphiteAmberDark = darkColorScheme(
    primary = Color(0xFFDFB26F),
    onPrimary = Color(0xFF342006),
    primaryContainer = Color(0xFF3D2E19),
    onPrimaryContainer = Color(0xFFF4E2C6),
    secondary = Color(0xFFB5B1A9),
    onSecondary = Color(0xFF22201C),
    secondaryContainer = Color(0xFF242426),
    onSecondaryContainer = Color(0xFFE0DDD7),
    tertiary = Color(0xFF7CB8B0),
    onTertiary = Color(0xFF0E2926),
    tertiaryContainer = Color(0xFF1B3633),
    onTertiaryContainer = Color(0xFFD3E9E6),
    error = Color(0xFFE87B6B),
    onError = Color(0xFF44110A),
    errorContainer = Color(0xFF4A201B),
    onErrorContainer = Color(0xFFF9D7D2),
    background = Color(0xFF0D0D0E),
    onBackground = Color(0xFFF4F2ED),
    surface = Color(0xFF0D0D0E),
    onSurface = Color(0xFFF4F2ED),
    surfaceVariant = Color(0xFF202022),
    onSurfaceVariant = Color(0xFF9C9890),
    outline = Color(0xFF78756E),
    outlineVariant = Color(0xFF29292C),
    surfaceContainerLowest = Color(0xFF151517),
    surfaceContainerLow = Color(0xFF0D0D0E),
    surfaceContainer = Color(0xFF1B1B1D),
    surfaceContainerHigh = Color(0xFF222225),
    surfaceContainerHighest = Color(0xFF2B2B2F)
)

val MorayDisplayFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

private val ExpressiveTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = MorayDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 60.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = MorayDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = MorayDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontFamily = MorayDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

/**
 * Swatches de projetos em tons editoriais dessaturados e harmônicos.
 * Versões calibradas para Claro e Escuro garantindo contraste >= 4.5:1.
 */
val ProjectAccentSwatches = listOf(
    Color(0xFF146B5E), // Maré
    Color(0xFFB84A2C), // Terracota
    Color(0xFF3B5978), // Ardósia
    Color(0xFF6E4B7A), // Ameixa seca
    Color(0xFF3E6B48), // Musgo
    Color(0xFF9C6B27)  // Ocre
)

val ProjectAccentSwatchesDark = listOf(
    Color(0xFF62C7B7), // Maré luminosa
    Color(0xFFE4896E), // Terracota clara
    Color(0xFF86ACD0), // Ardósia clara
    Color(0xFFBD95CC), // Ameixa clara
    Color(0xFF82C49E), // Musgo claro
    Color(0xFFDFB26F)  // Ocre luminoso
)

fun projectAccentColor(colorIndex: Int, darkTheme: Boolean): Color {
    val swatches = if (darkTheme) ProjectAccentSwatchesDark else ProjectAccentSwatches
    return swatches[colorIndex.floorMod(swatches.size)]
}

@Composable
fun projectAccentColor(colorIndex: Int): Color {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return projectAccentColor(colorIndex = colorIndex, darkTheme = isDark)
}

private fun Int.floorMod(mod: Int): Int = ((this % mod) + mod) % mod

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun ProjectShapeToken.toMaterialPolygon(): RoundedPolygon = when (this) {
    ProjectShapeToken.COOKIE_6 -> MaterialShapes.Cookie6Sided
    ProjectShapeToken.CLOVER_4 -> MaterialShapes.Clover4Leaf
    ProjectShapeToken.ARCH -> MaterialShapes.Arch
    ProjectShapeToken.GEM -> MaterialShapes.Gem
    ProjectShapeToken.FLOWER -> MaterialShapes.Flower
    ProjectShapeToken.SUNNY -> MaterialShapes.Sunny
    ProjectShapeToken.PILL -> MaterialShapes.Pill
    ProjectShapeToken.HEART -> MaterialShapes.Heart
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MorayTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    palette: AppThemePalette = AppThemePalette.MORAY_TEAL,
    reducedMotionOverride: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    fun readSystemReducedMotion(): Boolean = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }.getOrDefault(false)

    var systemReducedMotion by remember(context) { mutableStateOf(readSystemReducedMotion()) }
    if (!view.isInEditMode) {
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            systemReducedMotion = readSystemReducedMotion()
        }
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }
    val effectiveReducedMotion = reducedMotionOverride || systemReducedMotion

    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> when (palette) {
            AppThemePalette.MORAY_TEAL -> if (darkTheme) MorayTealDark else MorayTealLight
            AppThemePalette.CORAL_SUNSET -> if (darkTheme) CoralDark else CoralLight
            AppThemePalette.FOREST_MOSS -> if (darkTheme) ForestDark else ForestLight
            AppThemePalette.INDIGO_NIGHT -> if (darkTheme) GraphiteAmberDark else GraphiteAmberLight
        }
    }

    CompositionLocalProvider(LocalReducedMotion provides effectiveReducedMotion) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = if (effectiveReducedMotion) MotionScheme.standard() else MotionScheme.expressive(),
            typography = ExpressiveTypography,
            content = content
        )
    }
}
