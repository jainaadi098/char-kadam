package com.charkadam.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Brand palette — calm, focused emerald/teal study identity
private val EmeraldPrimaryLight = Color(0xFF059669)
private val EmeraldOnPrimaryLight = Color(0xFFFFFFFF)
private val EmeraldContainerLight = Color(0xFFD1FAE5)
private val EmeraldOnContainerLight = Color(0xFF064E3B)

private val SlateSecondaryLight = Color(0xFF334155)
private val SlateContainerLight = Color(0xFFE2E8F0)
private val BackgroundLight = Color(0xFFF8FAFC)
private val SurfaceLight = Color(0xFFFFFFFF)
private val SurfaceVariantLight = Color(0xFFF1F5F9)
private val OnSurfaceLight = Color(0xFF0F172A)
private val OnSurfaceVariantLight = Color(0xFF475569)
private val OutlineLight = Color(0xFFCBD5E1)
private val OutlineVariantLight = Color(0xFFE2E8F0)

private val EmeraldPrimaryDark = Color(0xFF34D399)
private val EmeraldOnPrimaryDark = Color(0xFF022C22)
private val EmeraldContainerDark = Color(0xFF065F46)
private val EmeraldOnContainerDark = Color(0xFFA7F3D0)

private val SlateSecondaryDark = Color(0xFFCBD5E1)
private val SlateContainerDark = Color(0xFF334155)
private val BackgroundDark = Color(0xFF0B1120)
private val SurfaceDark = Color(0xFF131C2E)
private val SurfaceVariantDark = Color(0xFF1E293B)
private val OnSurfaceDark = Color(0xFFF1F5F9)
private val OnSurfaceVariantDark = Color(0xFF94A3B8)
private val OutlineDark = Color(0xFF475569)
private val OutlineVariantDark = Color(0xFF1E293B)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = EmeraldOnPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldOnContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = OnSurfaceLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = OnSurfaceDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA)
)

@Immutable
data class IntensityPalette(
    val level0: Color,
    val level1: Color,
    val level2: Color,
    val level3: Color,
    val level4: Color,
    val level4Glow: Color
) {
    fun colorForLevel(level: Int): Color = when {
        level <= 0 -> level0
        level == 1 -> level1
        level == 2 -> level2
        level == 3 -> level3
        else -> level4
    }
}

object CalendarIntensityColors {
    private val light = IntensityPalette(
        level0 = Color.Transparent,
        level1 = Color(0xFFBBF7D0),
        level2 = Color(0xFF4ADE80),
        level3 = Color(0xFF16A34A),
        level4 = Color(0xFF15803D),
        level4Glow = Color(0xFF86EFAC)
    )

    private val dark = IntensityPalette(
        level0 = Color.Transparent,
        level1 = Color(0xFF064E3B),
        level2 = Color(0xFF047857),
        level3 = Color(0xFF10B981),
        level4 = Color(0xFF34D399),
        level4Glow = Color(0xFFA7F3D0)
    )

    @Composable
    fun palette(): IntensityPalette = if (isSystemInDarkTheme()) dark else light

    @Composable
    fun contentColorForLevel(level: Int): Color {
        val isDark = isSystemInDarkTheme()
        return when {
            level <= 0 -> MaterialTheme.colorScheme.onSurface
            isDark && level >= 4 -> Color(0xFF022C22)
            isDark -> Color(0xFFECFDF5)
            level >= 3 -> Color.White
            else -> Color(0xFF052E16)
        }
    }
}

val PresetDomainColors = listOf(
    "#F97316", // Orange (01 DSA)
    "#3B82F6", // Blue (02 System Design)
    "#10B981", // Emerald (03 SQL)
    "#8B5CF6", // Violet (04 APIs)
    "#06B6D4", // Cyan (06 Computer Networks)
    "#EAB308", // Yellow (07 Linux)
    "#EF4444", // Red
    "#EC4899", // Pink
    "#6366F1", // Indigo
    "#14B8A6"  // Teal
)

fun parseHexColor(hex: String, fallback: Color = Color(0xFF3B82F6)): Color {
    return try {
        val cleaned = hex.trim()
        Color(android.graphics.Color.parseColor(if (cleaned.startsWith("#")) cleaned else "#$cleaned"))
    } catch (_: IllegalArgumentException) {
        fallback
    }
}

@Composable
fun CharKadamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
