package eu.kanade.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import eu.kanade.presentation.components.KyonimeBlockAction
import eu.kanade.presentation.components.KyonimeBlue
import eu.kanade.presentation.components.KyonimeCream
import eu.kanade.presentation.components.KyonimeEmptyState
import eu.kanade.presentation.components.KyonimeGeoAccent
import eu.kanade.presentation.components.KyonimeHardShadow
import eu.kanade.presentation.components.KyonimeInk
import eu.kanade.presentation.components.KyonimeRed
import eu.kanade.presentation.components.KyonimeSegmentedPills
import eu.kanade.presentation.components.KyonimeShimmer
import eu.kanade.presentation.components.KyonimeSpacing
import eu.kanade.presentation.components.KyonimeType
import eu.kanade.presentation.components.KyonimeYellow
import eu.kanade.tachiyomi.ui.home.KyonimeHomeEntry
import eu.kanade.tachiyomi.ui.home.KyonimeHomeScreenModel
import tachiyomi.presentation.core.components.BauhausStroke

private val HOME_SEGMENTS = listOf("Untuk Kamu", "Lanjut Nonton", "Update")
private val THUMB_RATIO = 16f / 9f
private val ROW_CARD_WIDTH = 208.dp

/**
 * YouTube-shaped KYONIME home: wordmark bar, pill segments, 16:9 continue-watching hero with a
 * progress bar, then horizontally scrolling trending / updates / recommendation rails.
 */
@Composable
fun KyonimeHomeScreen(
    state: KyonimeHomeScreenModel.State,
    onRefresh: () -> Unit,
    onSearchClick: () -> Unit,
    onClickEntry: (KyonimeHomeEntry) -> Unit,
    onResume: (KyonimeHomeEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    var segment by rememberSaveable { mutableIntStateOf(0) }
    val outline = MaterialTheme.colorScheme.onSurface

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = KyonimeSpacing.lg,
                end = KyonimeSpacing.lg,
                top = KyonimeSpacing.md,
                bottom = 96.dp,
            ),
        ) {
            item(key = "home_appbar", contentType = "home_appbar") {
                HomeAppBar(onSearchClick = onSearchClick)
            }

            item(key = "home_segments", contentType = "home_segments") {
                KyonimeSegmentedPills(
                    options = HOME_SEGMENTS,
                    selectedIndex = segment,
                    onSelect = { segment = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = KyonimeSpacing.sm),
                )
            }

            if (state.isLoading) {
                item(key = "home_skeleton", contentType = "home_skeleton") {
                    HomeSkeleton()
                }
            } else {
                when (segment) {
                    0 -> {
                        val hero = state.continueWatching.firstOrNull()
                        if (hero != null) {
                            item(key = "home_hero", contentType = "home_hero") {
                                ContinueHero(
                                    entry = hero,
                                    onOpen = { onClickEntry(hero) },
                                    onResume = { onResume(hero) },
                                )
                                if (state.continueWatching.size > 1) {
                                    Spacer(Modifier.height(KyonimeSpacing.lg))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(KyonimeSpacing.md)) {
                                        items(
                                            items = state.continueWatching.drop(1),
                                            key = { "continue_${it.mangaId}" },
                                        ) { entry ->
                                            ThumbCard(
                                                entry = entry,
                                                modifier = Modifier.width(ROW_CARD_WIDTH),
                                                onClick = { onClickEntry(entry) },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (hero == null && state.trending.isEmpty()) {
                            item(key = "home_empty", contentType = "home_empty") {
                                KyonimeEmptyState(
                                    title = "Belum ada tontonan",
                                    message = "Tambahkan judul ke perpustakaan atau buka Ekstensi untuk mulai menonton.",
                                    modifier = Modifier.padding(top = KyonimeSpacing.lg),
                                    accent = KyonimeRed,
                                )
                            }
                        } else {
                            if (state.trending.isNotEmpty()) {
                                item(key = "row_trending", contentType = "home_row") {
                                    HomeRail(
                                        title = "Trending",
                                        accent = KyonimeRed,
                                        entries = state.trending,
                                        onClick = onClickEntry,
                                    )
                                }
                            }
                            if (state.updates.isNotEmpty()) {
                                item(key = "row_updates", contentType = "home_row") {
                                    HomeRail(
                                        title = "Update Terbaru",
                                        accent = KyonimeYellow,
                                        entries = state.updates,
                                        onClick = onClickEntry,
                                    )
                                }
                            }
                            if (state.recommendations.isNotEmpty()) {
                                item(key = "row_recs", contentType = "home_row") {
                                    HomeRail(
                                        title = "Rekomendasi",
                                        accent = KyonimeBlue,
                                        entries = state.recommendations,
                                        onClick = onClickEntry,
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        if (state.continueWatching.isEmpty()) {
                            item(key = "continue_empty", contentType = "home_empty") {
                                KyonimeEmptyState(
                                    title = "Belum ada riwayat",
                                    message = "Episode yang kamu tonton akan muncul di sini untuk dilanjutkan.",
                                    modifier = Modifier.padding(top = KyonimeSpacing.lg),
                                    accent = KyonimeBlue,
                                )
                            }
                        } else {
                            items(
                                items = state.continueWatching,
                                key = { "continue_wide_${it.mangaId}" },
                            ) { entry ->
                                HomeWideCard(
                                    entry = entry,
                                    onClick = { onClickEntry(entry) },
                                    onResume = { onResume(entry) },
                                )
                            }
                        }
                    }
                    else -> {
                        if (state.updates.isEmpty()) {
                            item(key = "updates_empty", contentType = "home_empty") {
                                KyonimeEmptyState(
                                    title = "Belum ada update",
                                    message = "Episode baru dari judul di perpustakaanmu muncul di sini.",
                                    modifier = Modifier.padding(top = KyonimeSpacing.lg),
                                    accent = KyonimeYellow,
                                )
                            }
                        } else {
                            items(
                                items = state.updates,
                                key = { "update_wide_${it.mangaId}" },
                            ) { entry ->
                                HomeWideCard(
                                    entry = entry,
                                    onClick = { onClickEntry(entry) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeAppBar(onSearchClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(KyonimeBlue)
                .border(BauhausStroke, KyonimeInk),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "K",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = KyonimeCream,
            )
        }
        Spacer(Modifier.width(KyonimeSpacing.sm))
        Text(
            text = "KYONIME",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        IconButton(onClick = onSearchClick) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Cari",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ContinueHero(
    entry: KyonimeHomeEntry,
    onOpen: () -> Unit,
    onResume: () -> Unit,
) {
    KyonimeHardShadow(
        modifier = Modifier.padding(top = KyonimeSpacing.md),
        shadowColor = KyonimeYellow,
        offset = 6.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(THUMB_RATIO)
                .background(KyonimeInk)
                .clickable(onClick = onOpen),
        ) {
            AsyncImage(
                model = entry.cover,
                contentDescription = entry.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                KyonimeInk.copy(alpha = 0.55f),
                                KyonimeInk.copy(alpha = 0.94f),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(KyonimeSpacing.md),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(KyonimeRed))
                    Spacer(Modifier.width(KyonimeSpacing.xs))
                    Text(
                        text = "LANJUT NONTON",
                        style = KyonimeType.kicker,
                        color = KyonimeCream,
                        maxLines = 1,
                    )
                    entry.badge?.let { badge ->
                        Spacer(Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .background(KyonimeCream)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = badge,
                                style = KyonimeType.kicker,
                                color = KyonimeInk,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(KyonimeSpacing.xs))
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = KyonimeCream,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(KyonimeSpacing.sm))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        entry.meta?.let { meta ->
                            Text(
                                text = meta,
                                style = KyonimeType.caption,
                                color = KyonimeCream.copy(alpha = 0.86f),
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(KyonimeSpacing.xs))
                        }
                        ProgressBar(progress = entry.progress ?: 0f)
                    }
                    Spacer(Modifier.width(KyonimeSpacing.md))
                    KyonimeBlockAction(
                        text = "Tonton",
                        color = KyonimeYellow,
                        onClick = onResume,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressBar(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(KyonimeInk.copy(alpha = 0.55f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(KyonimeYellow),
        )
    }
}

@Composable
private fun HomeRail(
    title: String,
    accent: Color,
    entries: List<KyonimeHomeEntry>,
    onClick: (KyonimeHomeEntry) -> Unit,
) {
    Column(modifier = Modifier.padding(top = KyonimeSpacing.xl)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(12.dp).background(accent))
            Spacer(Modifier.width(KyonimeSpacing.sm))
            Text(
                text = title.uppercase(),
                style = KyonimeType.kicker,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            KyonimeGeoAccent()
        }
        Spacer(Modifier.height(KyonimeSpacing.md))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(KyonimeSpacing.md)) {
            items(
                items = entries,
                key = { "${title}_${it.mangaId}" },
            ) { entry ->
                ThumbCard(
                    entry = entry,
                    modifier = Modifier.width(ROW_CARD_WIDTH),
                    onClick = { onClick(entry) },
                )
            }
        }
    }
}

@Composable
private fun ThumbCard(
    entry: KyonimeHomeEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(THUMB_RATIO)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(BauhausStroke, MaterialTheme.colorScheme.onSurface),
        ) {
            AsyncImage(
                model = entry.cover,
                contentDescription = entry.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            entry.badge?.let { badge ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(KyonimeSpacing.xs)
                        .background(KyonimeInk)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = badge,
                        style = KyonimeType.kicker,
                        color = KyonimeCream,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.height(KyonimeSpacing.sm))
        Text(
            text = entry.title,
            style = KyonimeType.cardTitle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        entry.meta?.let { meta ->
            Spacer(Modifier.height(KyonimeSpacing.xxs))
            Text(
                text = meta,
                style = KyonimeType.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HomeWideCard(
    entry: KyonimeHomeEntry,
    onClick: () -> Unit,
    onResume: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = KyonimeSpacing.md)
            .background(MaterialTheme.colorScheme.surface)
            .border(BauhausStroke, MaterialTheme.colorScheme.onSurface)
            .clickable(onClick = onClick)
            .padding(KyonimeSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(148.dp)
                .aspectRatio(THUMB_RATIO)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = entry.cover,
                contentDescription = entry.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            entry.badge?.let { badge ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(KyonimeSpacing.xxs)
                        .background(KyonimeInk)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = badge,
                        style = KyonimeType.kicker,
                        color = KyonimeCream,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.width(KyonimeSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = KyonimeType.cardTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            entry.meta?.let { meta ->
                Spacer(Modifier.height(KyonimeSpacing.xxs))
                Text(
                    text = meta,
                    style = KyonimeType.caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            entry.progress?.let { progress ->
                Spacer(Modifier.height(KyonimeSpacing.sm))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(KyonimeRed),
                    )
                }
            }
            if (onResume != null) {
                Spacer(Modifier.height(KyonimeSpacing.sm))
                KyonimeBlockAction(
                    text = "Lanjut",
                    color = KyonimeYellow,
                    onClick = onResume,
                )
            }
        }
    }
}

@Composable
private fun HomeSkeleton() {
    Column(modifier = Modifier.padding(top = KyonimeSpacing.md)) {
        KyonimeShimmer(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(THUMB_RATIO),
        )
        repeat(2) { rail ->
            Spacer(Modifier.height(KyonimeSpacing.xl))
            KyonimeShimmer(
                modifier = Modifier
                    .width(128.dp)
                    .height(14.dp),
            )
            Spacer(Modifier.height(KyonimeSpacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(KyonimeSpacing.md)) {
                repeat(3) {
                    Column(modifier = Modifier.width(168.dp)) {
                        KyonimeShimmer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(THUMB_RATIO),
                        )
                        Spacer(Modifier.height(KyonimeSpacing.sm))
                        KyonimeShimmer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp),
                        )
                        Spacer(Modifier.height(KyonimeSpacing.xs))
                        KyonimeShimmer(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(12.dp),
                        )
                    }
                }
            }
        }
    }
}
