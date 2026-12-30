package eu.kanade.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tachiyomi.presentation.core.components.BauhausStroke

/** KYONIME Bauhaus palette, fixed values so hero blocks hold their contrast in both themes. */
val KyonimeRed = Color(0xFFD62828)
val KyonimeYellow = Color(0xFFF4C300)
val KyonimeBlue = Color(0xFF1F4E9C)
val KyonimeCream = Color(0xFFF2EBDD)
val KyonimeInk = Color(0xFF111111)

private fun KyonimeOnColor(block: Color): Color =
    if (block.luminance() > 0.45f) KyonimeInk else KyonimeCream

/**
 * Full-width Bauhaus header block: colour field, hard ink outline, an offset second colour as a
 * zero-blur block shadow, a square accent and one explicit figure on the right.
 */
@Composable
fun KyonimeHero(
    title: String,
    kicker: String,
    statValue: String,
    statLabel: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val onColor = KyonimeOnColor(color)
    val offsetColor = if (color == KyonimeYellow) KyonimeRed else KyonimeYellow

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 6.dp, bottom = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = 6.dp, y = 6.dp)
                .height(104.dp)
                .background(offsetColor)
                .border(BauhausStroke, KyonimeInk),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color)
                .border(BauhausStroke, KyonimeInk)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).background(onColor))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = kicker.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = onColor,
                        maxLines = 1,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp,
                    ),
                    color = onColor,
                    maxLines = 2,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = statValue,
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = onColor,
                    maxLines = 1,
                )
                Text(
                    text = statLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                    color = onColor,
                )
            }
        }
    }
}

/** Square, outlined empty-state block with a colour bar on top. Replaces generic empty screens. */
@Composable
fun KyonimeEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    accent: Color = KyonimeBlue,
) {
    val outline = MaterialTheme.colorScheme.onSurface
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .background(MaterialTheme.colorScheme.surface)
            .border(BauhausStroke, outline),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(accent),
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Square, bordered action block used on the player failure card and report prompts. */
@Composable
fun KyonimeBlockAction(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val onColor = KyonimeOnColor(color)
    Box(
        modifier = modifier
            .background(color)
            .border(BauhausStroke, KyonimeInk)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            ),
            color = onColor,
            maxLines = 1,
        )
    }
}
