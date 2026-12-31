package com.sifuu.icon.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.sifuu.icon.data.ThemeMode

@Immutable
data class GlassPalette(
    val background: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentCyan: Color,
    val accentTeal: Color,
    val accentViolet: Color,
    val isDark: Boolean
)

val LocalGlassPalette = staticCompositionLocalOf {
    GlassPalette(
        background = Color(0xFF060911),
        glassSurface = Color(0x14FFFFFF),
        glassSurfaceStrong = Color(0x22FFFFFF),
        glassBorder = Color(0x2EFFFFFF),
        glassHighlight = Color(0x45FFFFFF),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8),
        accentCyan = Color(0xFF38BDF8),
        accentTeal = Color(0xFF2DD4BF),
        accentViolet = Color(0xFFA78BFA),
        isDark = true
    )
}

private val SifuuDarkScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF031523),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF03211D),
    tertiary = Color(0xFFA78BFA),
    background = Color(0xFF060911),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0D1322),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF172033),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0x33FFFFFF)
)

private val SifuuAmoledScheme = SifuuDarkScheme.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF080A0F),
    surfaceVariant = Color(0xFF121620)
)

private val SifuuLightScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    secondary = Color(0xFF0D9488),
    tertiary = Color(0xFF7C3AED),
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0x260F172A)
)

@Composable
fun SifuuXIconTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    useMaterialYou: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDark = when (themeMode) {
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        useMaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dynamic = if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (themeMode == ThemeMode.AMOLED) dynamic.copy(background = Color.Black, surface = Color(0xFF080A0F))
            else dynamic
        }
        themeMode == ThemeMode.AMOLED -> SifuuAmoledScheme
        useDark -> SifuuDarkScheme
        else -> SifuuLightScheme
    }

    val glassPalette = if (useDark) {
        GlassPalette(
            background = if (themeMode == ThemeMode.AMOLED) Color(0xFF000000) else Color(0xFF060911),
            glassSurface = Color(0x14FFFFFF),
            glassSurfaceStrong = Color(0x22FFFFFF),
            glassBorder = Color(0x2EFFFFFF),
            glassHighlight = Color(0x52FFFFFF),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF94A3B8),
            accentCyan = colorScheme.primary,
            accentTeal = colorScheme.secondary,
            accentViolet = colorScheme.tertiary,
            isDark = true
        )
    } else {
        GlassPalette(
            background = Color(0xFFF1F5F9),
            glassSurface = Color(0xBFFFFFFF),
            glassSurfaceStrong = Color(0xE6FFFFFF),
            glassBorder = Color(0x220F172A),
            glassHighlight = Color(0xFFFFFFFF),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            accentCyan = colorScheme.primary,
            accentTeal = colorScheme.secondary,
            accentViolet = colorScheme.tertiary,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalGlassPalette provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
