package com.moray.todo.widget

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.glance.color.ColorProviders
import androidx.glance.material3.ColorProviders as Material3ColorProviders
import com.moray.todo.domain.model.AppThemePalette
import com.moray.todo.domain.model.ThemeMode

/**
 * Alinha os Widgets Jetpack Glance às 4 paletas autorais do Moray
 * (Papel & Maré, Linho & Terracota, Pedra & Pinho, Grafite & Âmbar),
 * garantindo fidelidade editorial inclusive em Android API 26–30.
 */
object MorayGlanceTheme {

    fun colorProvidersFor(
        palette: AppThemePalette,
        themeMode: ThemeMode
    ): ColorProviders {
        val (light, dark) = when (palette) {
            AppThemePalette.MORAY_TEAL -> lightColorScheme(
                primary = Color(0xFF0F6A5D),
                onPrimary = Color(0xFFFCFBF8),
                primaryContainer = Color(0xFFD5EBE5),
                onPrimaryContainer = Color(0xFF09362F),
                surface = Color(0xFFFCFBF8),
                onSurface = Color(0xFF141413),
                surfaceVariant = Color(0xFFEAE7E0),
                onSurfaceVariant = Color(0xFF68645D),
                outline = Color(0xFF837E75),
                error = Color(0xFFB83B2A)
            ) to darkColorScheme(
                primary = Color(0xFF62C7B7),
                onPrimary = Color(0xFF062923),
                primaryContainer = Color(0xFF173D37),
                onPrimaryContainer = Color(0xFFC9EAE3),
                surface = Color(0xFF161618),
                onSurface = Color(0xFFF4F2ED),
                surfaceVariant = Color(0xFF262629),
                onSurfaceVariant = Color(0xFF9C978E),
                outline = Color(0xFF78746C),
                error = Color(0xFFE87B6B)
            )

            AppThemePalette.CORAL_SUNSET -> lightColorScheme(
                primary = Color(0xFFB44327),
                onPrimary = Color(0xFFFCFBF8),
                primaryContainer = Color(0xFFF6DFD8),
                onPrimaryContainer = Color(0xFF471509),
                surface = Color(0xFFFCFBF8),
                onSurface = Color(0xFF151413),
                surfaceVariant = Color(0xFFEBE6DF),
                onSurfaceVariant = Color(0xFF6B655E),
                outline = Color(0xFF857D74),
                error = Color(0xFFB83B2A)
            ) to darkColorScheme(
                primary = Color(0xFFE4896E),
                onPrimary = Color(0xFF3B1207),
                primaryContainer = Color(0xFF4A2318),
                onPrimaryContainer = Color(0xFFF7DFD8),
                surface = Color(0xFF171616),
                onSurface = Color(0xFFF4F1EC),
                surfaceVariant = Color(0xFF282524),
                onSurfaceVariant = Color(0xFF9F9890),
                outline = Color(0xFF7B756F),
                error = Color(0xFFE87B6B)
            )

            AppThemePalette.FOREST_MOSS -> lightColorScheme(
                primary = Color(0xFF275E41),
                onPrimary = Color(0xFFFCFBF8),
                primaryContainer = Color(0xFFD9EAE0),
                onPrimaryContainer = Color(0xFF0E2C1C),
                surface = Color(0xFFFCFBF8),
                onSurface = Color(0xFF141513),
                surfaceVariant = Color(0xFFE8E8E0),
                onSurfaceVariant = Color(0xFF66665E),
                outline = Color(0xFF808076),
                error = Color(0xFFB83B2A)
            ) to darkColorScheme(
                primary = Color(0xFF7EC19C),
                onPrimary = Color(0xFF0B2A1A),
                primaryContainer = Color(0xFF1B3A2A),
                onPrimaryContainer = Color(0xFFD2E9DC),
                surface = Color(0xFF151715),
                onSurface = Color(0xFFF3F3EE),
                surfaceVariant = Color(0xFF252825),
                onSurfaceVariant = Color(0xFF9A9B93),
                outline = Color(0xFF767871),
                error = Color(0xFFE87B6B)
            )

            AppThemePalette.INDIGO_NIGHT -> lightColorScheme(
                primary = Color(0xFF8F5B1E),
                onPrimary = Color(0xFFFCFBF8),
                primaryContainer = Color(0xFFF3E4CE),
                onPrimaryContainer = Color(0xFF3B2205),
                surface = Color(0xFFFCFBF8),
                onSurface = Color(0xFF141413),
                surfaceVariant = Color(0xFFE9E6DF),
                onSurfaceVariant = Color(0xFF69655E),
                outline = Color(0xFF837E75),
                error = Color(0xFFB83B2A)
            ) to darkColorScheme(
                primary = Color(0xFFDFB26F),
                onPrimary = Color(0xFF342006),
                primaryContainer = Color(0xFF3D2E19),
                onPrimaryContainer = Color(0xFFF4E2C6),
                surface = Color(0xFF151517),
                onSurface = Color(0xFFF4F2ED),
                surfaceVariant = Color(0xFF252528),
                onSurfaceVariant = Color(0xFF9C9890),
                outline = Color(0xFF78756E),
                error = Color(0xFFE87B6B)
            )
        }

        return when (themeMode) {
            ThemeMode.LIGHT -> Material3ColorProviders(light = light, dark = light)
            ThemeMode.DARK -> Material3ColorProviders(light = dark, dark = dark)
            ThemeMode.SYSTEM -> Material3ColorProviders(light = light, dark = dark)
        }
    }
}
