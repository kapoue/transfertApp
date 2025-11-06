package com.kapoue.transfertapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Couleurs personnalisées pour TransfertApp selon les spécifications
 */
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3B82F6),        // Bleu principal
    onPrimary = Color(0xFFFFFFFF),      // Blanc sur bleu
    primaryContainer = Color(0xFFDBEAFE), // Bleu clair
    onPrimaryContainer = Color(0xFF1E40AF), // Bleu foncé
    
    secondary = Color(0xFF6B7280),       // Gris
    onSecondary = Color(0xFFFFFFFF),     // Blanc sur gris
    secondaryContainer = Color(0xFFF3F4F6), // Gris très clair
    onSecondaryContainer = Color(0xFF374151), // Gris foncé
    
    tertiary = Color(0xFF8B5CF6),        // Violet
    onTertiary = Color(0xFFFFFFFF),      // Blanc sur violet
    tertiaryContainer = Color(0xFFEDE9FE), // Violet clair
    onTertiaryContainer = Color(0xFF5B21B6), // Violet foncé
    
    error = Color(0xFFEF4444),           // Rouge d'erreur
    errorContainer = Color(0xFFFEE2E2),  // Rouge clair
    onError = Color(0xFFFFFFFF),         // Blanc sur rouge
    onErrorContainer = Color(0xFFDC2626), // Rouge foncé
    
    background = Color(0xFFF9FAFB),      // Gris très clair (spécifications)
    onBackground = Color(0xFF111827),    // Gris très foncé
    
    surface = Color(0xFFFFFFFF),         // Blanc (spécifications)
    onSurface = Color(0xFF111827),       // Gris très foncé
    surfaceVariant = Color(0xFFF3F4F6),  // Gris clair
    onSurfaceVariant = Color(0xFF6B7280), // Gris moyen
    
    outline = Color(0xFFD1D5DB),         // Gris pour les bordures
    inverseOnSurface = Color(0xFFF9FAFB), // Inverse
    inverseSurface = Color(0xFF1F2937),   // Gris très foncé
    inversePrimary = Color(0xFF93C5FD),   // Bleu clair
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF93C5FD),         // Bleu clair en mode sombre
    onPrimary = Color(0xFF1E40AF),       // Bleu foncé
    primaryContainer = Color(0xFF1E40AF), // Bleu foncé
    onPrimaryContainer = Color(0xFFDBEAFE), // Bleu clair
    
    secondary = Color(0xFF9CA3AF),       // Gris clair
    onSecondary = Color(0xFF374151),     // Gris foncé
    secondaryContainer = Color(0xFF374151), // Gris foncé
    onSecondaryContainer = Color(0xFFF3F4F6), // Gris clair
    
    tertiary = Color(0xFFC4B5FD),        // Violet clair
    onTertiary = Color(0xFF5B21B6),      // Violet foncé
    tertiaryContainer = Color(0xFF5B21B6), // Violet foncé
    onTertiaryContainer = Color(0xFFEDE9FE), // Violet clair
    
    error = Color(0xFFF87171),           // Rouge clair
    errorContainer = Color(0xFFDC2626),  // Rouge foncé
    onError = Color(0xFFDC2626),         // Rouge foncé
    onErrorContainer = Color(0xFFFEE2E2), // Rouge clair
    
    background = Color(0xFF111827),      // Gris très foncé
    onBackground = Color(0xFFF9FAFB),    // Gris très clair
    
    surface = Color(0xFF1F2937),         // Gris foncé
    onSurface = Color(0xFFF9FAFB),       // Gris très clair
    surfaceVariant = Color(0xFF374151),  // Gris moyen foncé
    onSurfaceVariant = Color(0xFF9CA3AF), // Gris moyen
    
    outline = Color(0xFF6B7280),         // Gris pour les bordures
    inverseOnSurface = Color(0xFF111827), // Inverse
    inverseSurface = Color(0xFFF9FAFB),   // Gris très clair
    inversePrimary = Color(0xFF3B82F6),   // Bleu principal
)

/**
 * Thème principal de TransfertApp
 * Supporte le mode sombre et les couleurs dynamiques (Android 12+)
 */
@Composable
fun TransfertAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}