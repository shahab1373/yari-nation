package com.yariration.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// رنگ‌های سبز برای کشاورزی و دامپروری
private val md_theme_light_primary = Color(0xFF2E7D32) // سبز تیره
private val md_theme_light_onPrimary = Color(0xFFFFFFFF)
private val md_theme_light_primaryContainer = Color(0xFFA5D6A7)
private val md_theme_light_onPrimaryContainer = Color(0xFF1B5E20)
private val md_theme_light_secondary = Color(0xFF558B2F) // سبز زیتونی
private val md_theme_light_onSecondary = Color(0xFFFFFFFF)
private val md_theme_light_secondaryContainer = Color(0xFFDCEDC8)
private val md_theme_light_onSecondaryContainer = Color(0xFF33691E)
private val md_theme_light_tertiary = Color(0xFF6D4C41) // قهوه‌ای برای غذا
private val md_theme_light_onTertiary = Color(0xFFFFFFFF)
private val md_theme_light_tertiaryContainer = Color(0xFFD7CCC8)
private val md_theme_light_onTertiaryContainer = Color(0xFF3E2723)
private val md_theme_light_error = Color(0xFFB00020)
private val md_theme_light_errorContainer = Color(0xFFFCD8E0)
private val md_theme_light_onError = Color(0xFFFFFFFF)
private val md_theme_light_onErrorContainer = Color(0xFF8C0009)
private val md_theme_light_background = Color(0xFFFBFDF8)
private val md_theme_light_onBackground = Color(0xFF1A1C1A)
private val md_theme_light_surface = Color(0xFFFBFDF8)
private val md_theme_light_onSurface = Color(0xFF1A1C1A)
private val md_theme_light_surfaceVariant = Color(0xFFDFE4DD)
private val md_theme_light_onSurfaceVariant = Color(0xFF43483F)
private val md_theme_light_outline = Color(0xFF73796E)

private val md_theme_dark_primary = Color(0xFF81C784) // سبز روشن
private val md_theme_dark_onPrimary = Color(0xFF003910)
private val md_theme_dark_primaryContainer = Color(0xFF00531A)
private val md_theme_dark_onPrimaryContainer = Color(0xFFA5D6A7)
private val md_theme_dark_secondary = Color(0xFF9CCC65)
private val md_theme_dark_onSecondary = Color(0xFF1B3A00)
private val md_theme_dark_secondaryContainer = Color(0xFF2E5300)
private val md_theme_dark_onSecondaryContainer = Color(0xFFDCEDC8)
private val md_theme_dark_tertiary = Color(0xFFA1887F)
private val md_theme_dark_onTertiary = Color(0xFF2C1A13)
private val md_theme_dark_tertiaryContainer = Color(0xFF543428)
private val md_theme_dark_onTertiaryContainer = Color(0xFFD7CCC8)
private val md_theme_dark_error = Color(0xFFCF6679)
private val md_theme_dark_errorContainer = Color(0xFF93000A)
private val md_theme_dark_onError = Color(0xFF690005)
private val md_theme_dark_onErrorContainer = Color(0xFFFCD8E0)
private val md_theme_dark_background = Color(0xFF1A1C1A)
private val md_theme_dark_onBackground = Color(0xFFE2E3DD)
private val md_theme_dark_surface = Color(0xFF1A1C1A)
private val md_theme_dark_onSurface = Color(0xFFE2E3DD)
private val md_theme_dark_surfaceVariant = Color(0xFF43483F)
private val md_theme_dark_onSurfaceVariant = Color(0xFFC3C8BC)
private val md_theme_dark_outline = Color(0xFF8D9387)

private val LightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    error = md_theme_light_error,
    errorContainer = md_theme_light_errorContainer,
    onError = md_theme_light_onError,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    outline = md_theme_light_outline
)

private val DarkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    error = md_theme_dark_error,
    errorContainer = md_theme_dark_errorContainer,
    onError = md_theme_dark_onError,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    surfaceVariant = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    outline = md_theme_dark_outline
)

@Composable
fun YariRationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
