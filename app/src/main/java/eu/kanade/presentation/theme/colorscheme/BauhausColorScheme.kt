package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * KYONIME Bauhaus palette.
 * Merah #D62828, kuning #F4C300, biru #1F4E9C, krem #F2EBDD, tinta #111111.
 */
internal object BauhausColorScheme : BaseColorScheme() {
    private val red = Color(0xFFD62828)
    private val yellow = Color(0xFFF4C300)
    private val blue = Color(0xFF1F4E9C)
    private val cream = Color(0xFFF2EBDD)
    private val ink = Color(0xFF111111)

    override val lightScheme = lightColorScheme(
        primary = blue,
        onPrimary = cream,
        primaryContainer = blue,
        onPrimaryContainer = cream,
        inversePrimary = yellow,
        secondary = red,
        onSecondary = cream,
        secondaryContainer = yellow,
        onSecondaryContainer = ink,
        tertiary = yellow,
        onTertiary = ink,
        tertiaryContainer = cream,
        onTertiaryContainer = ink,
        background = cream,
        onBackground = ink,
        surface = cream,
        onSurface = ink,
        surfaceVariant = cream,
        onSurfaceVariant = ink,
        surfaceTint = blue,
        inverseSurface = ink,
        inverseOnSurface = cream,
        error = red,
        onError = cream,
        errorContainer = red,
        onErrorContainer = cream,
        outline = ink,
        outlineVariant = ink,
        scrim = ink,
        surfaceBright = cream,
        surfaceDim = cream,
        surfaceContainerLowest = cream,
        surfaceContainerLow = cream,
        surfaceContainer = cream,
        surfaceContainerHigh = cream,
        surfaceContainerHighest = cream,
    )

    // Bauhaus 2.0 dark: softened ink surface (#141414) with desaturated accents so long
    // reading stays calm. Light stays pure Bauhaus.
    private val dSurface = Color(0xFF141414)
    private val dSurfaceLow = Color(0xFF1A1A1A)
    private val dSurfaceMid = Color(0xFF1F1F1F)
    private val dSurfaceHigh = Color(0xFF242424)
    private val dSurfaceTop = Color(0xFF2A2A2A)
    private val dText = Color(0xFFEDE6D8)
    private val dRed = Color(0xFFC0504D)
    private val dYellow = Color(0xFFD9B23F)
    private val dBlue = Color(0xFF4B78B8)
    private val dOutline = Color(0xFFBFB7A8)

    override val darkScheme = darkColorScheme(
        primary = dYellow,
        onPrimary = dSurface,
        primaryContainer = Color(0xFF3A3013),
        onPrimaryContainer = dYellow,
        inversePrimary = dBlue,
        secondary = dRed,
        onSecondary = dText,
        secondaryContainer = Color(0xFF3A1F1E),
        onSecondaryContainer = Color(0xFFE8B4B1),
        tertiary = dBlue,
        onTertiary = dText,
        tertiaryContainer = Color(0xFF1E2E45),
        onTertiaryContainer = Color(0xFFB4C8E6),
        background = dSurface,
        onBackground = dText,
        surface = dSurface,
        onSurface = dText,
        surfaceVariant = dSurfaceMid,
        onSurfaceVariant = Color(0xFFCFC7B8),
        surfaceTint = dYellow,
        inverseSurface = dText,
        inverseOnSurface = dSurface,
        error = dRed,
        onError = dText,
        errorContainer = Color(0xFF3A1F1E),
        onErrorContainer = Color(0xFFE8B4B1),
        outline = dOutline,
        outlineVariant = Color(0xFF4A463E),
        scrim = Color(0xFF000000),
        surfaceBright = dSurfaceTop,
        surfaceDim = dSurface,
        surfaceContainerLowest = dSurface,
        surfaceContainerLow = dSurfaceLow,
        surfaceContainer = dSurfaceMid,
        surfaceContainerHigh = dSurfaceHigh,
        surfaceContainerHighest = dSurfaceTop,
    )
}
