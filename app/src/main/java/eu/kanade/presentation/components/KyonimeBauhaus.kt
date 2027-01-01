package eu.kanade.presentation.components

import androidx.compose.foundation.background
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.Icon
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

/**
 * Bauhaus 2.0 spacing scale. Every KYONIME surface steps on this scale instead of ad-hoc dp.
 */
object KyonimeSpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
}

/**
 * Bauhaus 2.0 type scale, layered on the Jost Material typography.
 */
object KyonimeType {
    val display: TextStyle
        @Composable get() = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)

    val heading: TextStyle
        @Composable get() = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)

    val subheading: TextStyle
        @Composable get() = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)

    val cardTitle: TextStyle
        @Composable get() = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.SemiBold,
            lineHeight = 18.sp,
        )

    val body: TextStyle
        @Composable get() = MaterialTheme.typography.bodyMedium

    val caption: TextStyle
        @Composable get() = MaterialTheme.typography.bodySmall

    val kicker: TextStyle
        @Composable get() = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
        )
}

/**
 * Hard-offset block shadow: a solid colour rectangle shifted by [offset], zero blur, ink outline.
 */
@Composable
fun KyonimeHardShadow(
    modifier: Modifier = Modifier,
    shadowColor: Color = KyonimeYellow,
    offset: Dp = 5.dp,
    borderColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.padding(end = offset, bottom = offset)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = offset, y = offset)
                .background(shadowColor)
                .border(BauhausStroke, borderColor),
        )
        Box(
            modifier = Modifier.border(BauhausStroke, borderColor),
            content = content,
        )
    }
}

/**
 * Pill segmented tabs. Selected segment fills with [accent] and flips its label to ink.
 */
@Composable
fun KyonimeSegmentedPills(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = KyonimeYellow,
) {
    val pill = RoundedCornerShape(percent = 50)
    val outline = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier.clip(pill).border(BauhausStroke, outline, pill).padding(KyonimeSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(KyonimeSpacing.xs),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(pill)
                    .background(if (selected) accent else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(horizontal = KyonimeSpacing.sm, vertical = KyonimeSpacing.sm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = KyonimeType.kicker,
                    color = if (selected) KyonimeOnColor(accent) else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Infinite shimmer block for skeleton loading states.
 */
@Composable
fun KyonimeShimmer(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.extraSmall,
) {
    val transition = rememberInfiniteTransition(label = "kyonime_shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "kyonime_shimmer_progress",
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val shift = progress * 900f
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(base, highlight, base),
                    start = Offset(shift - 450f, 0f),
                    end = Offset(shift, 450f),
                ),
            ),
    )
}

/**
 * Geometric accent strip: square, circle, triangle in the three Bauhaus primaries.
 */
@Composable
fun KyonimeGeoAccent(
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    Canvas(modifier = modifier.width(size * 4).height(size)) {
        val s = this.size.height
        val gap = s * 0.4f
        val side = (this.size.width - gap * 2) / 3f
        drawRect(color = KyonimeRed, topLeft = Offset(0f, 0f), size = Size(side, s))
        drawCircle(color = KyonimeYellow, radius = side / 2f, center = Offset(side + gap + side / 2f, s / 2f))
        val left = (side + gap) * 2
        val triangle = Path().apply {
            moveTo(left + side / 2f, 0f)
            lineTo(left + side, s)
            lineTo(left, s)
            close()
        }
        drawPath(triangle, color = KyonimeBlue)
    }
}

/**
 * Coloured square icon tile used on settings rows and section headers.
 */
@Composable
fun KyonimeIconTile(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(color)
            .border(BauhausStroke, KyonimeInk),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = KyonimeOnColor(color),
            modifier = Modifier.size(size * 0.55f),
        )
    }
}

/**
 * Outlined content card with the hard-offset block shadow, used on Home rows and Settings groups.
 */
@Composable
fun KyonimeCard(
    modifier: Modifier = Modifier,
    background: Color = MaterialTheme.colorScheme.surface,
    shadowColor: Color = KyonimeYellow,
    offset: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(KyonimeSpacing.lg),
    content: @Composable () -> Unit,
) {
    val outline = MaterialTheme.colorScheme.onSurface
    KyonimeHardShadow(
        modifier = modifier,
        shadowColor = shadowColor,
        offset = offset,
        borderColor = outline,
    ) {
        Column(
            modifier = Modifier
                .background(background)
                .padding(contentPadding),
        ) {
            content()
        }
    }
}
