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

    override val darkScheme = darkColorScheme(
        primary = yellow,
        onPrimary = ink,
        primaryContainer = yellow,
        onPrimaryContainer = ink,
        inversePrimary = blue,
        secondary = red,
        onSecondary = cream,
        secondaryContainer = red,
        onSecondaryContainer = cream,
        tertiary = blue,
        onTertiary = cream,
        tertiaryContainer = blue,
        onTertiaryContainer = cream,
        background = ink,
        onBackground = cream,
        surface = ink,
        onSurface = cream,
        surfaceVariant = ink,
        onSurfaceVariant = cream,
        surfaceTint = yellow,
        inverseSurface = cream,
        inverseOnSurface = ink,
        error = red,
        onError = cream,
        errorContainer = red,
        onErrorContainer = cream,
        outline = cream,
        outlineVariant = cream,
        scrim = ink,
        surfaceBright = ink,
        surfaceDim = ink,
        surfaceContainerLowest = ink,
        surfaceContainerLow = ink,
        surfaceContainer = ink,
        surfaceContainerHigh = ink,
        surfaceContainerHighest = ink,
    )
}
