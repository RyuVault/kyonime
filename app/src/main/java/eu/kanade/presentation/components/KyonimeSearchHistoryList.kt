package eu.kanade.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.BauhausStroke

/**
 * Persisted search history rendered as a vertical list of outlined Bauhaus rows. Used on every
 * KYONIME search surface (dedicated search screen and the blank global search screen) so the
 * latest queries are one tap away.
 */
@Composable
fun KyonimeSearchHistoryList(
    history: List<String>,
    onPick: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outline = MaterialTheme.colorScheme.onSurface

    if (history.isEmpty()) {
        KyonimeEmptyState(
            title = "Belum ada riwayat",
            message = "Pencarian yang kamu lakukan akan tersimpan di sini dan bisa dihapus satu per satu.",
            modifier = modifier,
            accent = KyonimeBlue,
        )
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = KyonimeSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(10.dp).background(KyonimeRed))
            Spacer(Modifier.width(KyonimeSpacing.sm))
            Text(
                text = "RIWAYAT PENCARIAN",
                style = KyonimeType.kicker,
                color = outline,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Hapus semua",
                style = KyonimeType.kicker,
                color = KyonimeRed,
                modifier = Modifier
                    .clickable(onClick = onClear)
                    .padding(KyonimeSpacing.xs),
            )
        }
        history.forEach { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = KyonimeSpacing.xs)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(BauhausStroke, outline)
                    .clickable { onPick(entry) }
                    .padding(start = KyonimeSpacing.md, top = KyonimeSpacing.xs, bottom = KyonimeSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(8.dp).background(KyonimeBlue))
                Spacer(Modifier.width(KyonimeSpacing.md))
                Text(
                    text = entry,
                    style = KyonimeType.body,
                    color = outline,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = KyonimeSpacing.sm),
                    maxLines = 1,
                )
                IconButton(onClick = { onRemove(entry) }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Hapus riwayat",
                        tint = outline,
                    )
                }
            }
        }
    }
}
