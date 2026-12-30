package tachiyomi.presentation.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import tachiyomi.presentation.core.R

/** Jost family bundled under the OFL; all Material 3 roles use it. */
val JostFontFamily = FontFamily(
    Font(R.font.jost_regular, FontWeight.Normal),
    Font(R.font.jost_medium, FontWeight.Medium),
    Font(R.font.jost_semibold, FontWeight.SemiBold),
    Font(R.font.jost_bold, FontWeight.Bold),
)

private val Base = Typography()

val KyonimeTypography = Typography(
    displayLarge = Base.displayLarge.copy(fontFamily = JostFontFamily),
    displayMedium = Base.displayMedium.copy(fontFamily = JostFontFamily),
    displaySmall = Base.displaySmall.copy(fontFamily = JostFontFamily),
    headlineLarge = Base.headlineLarge.copy(fontFamily = JostFontFamily),
    headlineMedium = Base.headlineMedium.copy(fontFamily = JostFontFamily),
    headlineSmall = Base.headlineSmall.copy(fontFamily = JostFontFamily),
    titleLarge = Base.titleLarge.copy(fontFamily = JostFontFamily),
    titleMedium = Base.titleMedium.copy(fontFamily = JostFontFamily),
    titleSmall = Base.titleSmall.copy(fontFamily = JostFontFamily),
    bodyLarge = Base.bodyLarge.copy(fontFamily = JostFontFamily),
    bodyMedium = Base.bodyMedium.copy(fontFamily = JostFontFamily),
    bodySmall = Base.bodySmall.copy(fontFamily = JostFontFamily),
    labelLarge = Base.labelLarge.copy(fontFamily = JostFontFamily),
    labelMedium = Base.labelMedium.copy(fontFamily = JostFontFamily),
    labelSmall = Base.labelSmall.copy(fontFamily = JostFontFamily),
)

val Typography.header: TextStyle
    @Composable
    get() = bodyMedium.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
    )
