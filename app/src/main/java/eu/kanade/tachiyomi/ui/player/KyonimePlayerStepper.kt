package eu.kanade.tachiyomi.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.components.KyonimeBlue
import eu.kanade.presentation.components.KyonimeCream
import eu.kanade.presentation.components.KyonimeInk
import eu.kanade.presentation.components.KyonimeYellow
import tachiyomi.presentation.core.components.BauhausStroke
import kotlin.math.roundToInt

/**
 * KYONIME: volume and brightness are stepped with buttons instead of vertical slide gestures.
 * Volume goes through [PlayerViewModel.changeVolumeBy] so the player-only MPV mute and the
 * audio-focus path stay exactly as they were; brightness reuses the existing overlay event.
 */
@Composable
fun KyonimePlayerStepper(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val controlsShown by viewModel.controlsShown.collectAsState()
    val areControlsLocked by viewModel.areControlsLocked.collectAsState()
    val failure by viewModel.kyonimePlaybackFailure.collectAsState()
    if (!controlsShown || areControlsLocked || failure != null) return

    val volume by viewModel.currentVolume.collectAsState()
    val brightness by viewModel.currentBrightness.collectAsState()

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KyonimeStepperColumn(
            label = "CERAH",
            value = "${(brightness.coerceIn(0f, 1f) * 100f).roundToInt()}%",
            accent = KyonimeYellow,
            onPlus = {
                viewModel.changeBrightnessTo((brightness + 0.1f).coerceAtMost(1f))
                viewModel.displayBrightnessSlider()
            },
            onMinus = {
                viewModel.changeBrightnessTo((brightness - 0.1f).coerceAtLeast(-0.75f))
                viewModel.displayBrightnessSlider()
            },
        )
        KyonimeStepperColumn(
            label = "SUARA",
            value = if (volume == 0) "BISU" else "${(volume * 100f / viewModel.maxVolume).roundToInt()}%",
            accent = KyonimeBlue,
            onPlus = {
                viewModel.changeVolumeBy(1)
                viewModel.displayVolumeSlider()
            },
            onMinus = {
                viewModel.changeVolumeBy(-1)
                viewModel.displayVolumeSlider()
            },
        )
    }
}

@Composable
private fun KyonimeStepperColumn(
    label: String,
    value: String,
    accent: Color,
    onPlus: () -> Unit,
    onMinus: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(56.dp)
            .background(KyonimeInk.copy(alpha = 0.78f))
            .border(BauhausStroke, KyonimeInk),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StepperButton(symbol = "+", accent = accent, onClick = onPlus)
        Text(
            text = label,
            modifier = Modifier.padding(top = 5.dp),
            color = KyonimeCream,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = 1.dp, bottom = 5.dp),
            color = accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        StepperButton(symbol = "−", accent = accent, onClick = onMinus)
    }
}

@Composable
private fun StepperButton(
    symbol: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            color = KyonimeInk,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
