package eu.kanade.tachiyomi.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.presentation.components.KyonimeBlockAction
import eu.kanade.presentation.components.KyonimeBlue
import eu.kanade.presentation.components.KyonimeEmptyState
import eu.kanade.presentation.components.KyonimeRed
import eu.kanade.presentation.components.KyonimeSpacing
import eu.kanade.presentation.components.KyonimeType
import eu.kanade.presentation.components.KyonimeYellow
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.GlobalSearchScreen
import tachiyomi.presentation.core.components.BauhausStroke

/**
 * KYONIME search entry: query field with persisted history below it. Submitting hands the query
 * to the existing global search screen.
 */
class KyonimeSearchScreen : Screen() {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var query by rememberSaveable { mutableStateOf("") }
        var history by remember { mutableStateOf(KyonimeSearchHistory.load()) }
        val focusRequester = remember { FocusRequester() }
        val outline = MaterialTheme.colorScheme.onSurface

        val submit: (String) -> Unit = { raw ->
            val clean = raw.trim()
            if (clean.isNotEmpty()) {
                history = KyonimeSearchHistory.add(clean)
                navigator.push(GlobalSearchScreen(clean))
            }
        }

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KyonimeSpacing.sm, vertical = KyonimeSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { navigator.pop() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = outline,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = KyonimeType.subheading.copy(color = outline),
                    cursorBrush = SolidColor(KyonimeRed),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submit(query) }),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BauhausStroke, outline)
                        .padding(horizontal = KyonimeSpacing.md, vertical = KyonimeSpacing.md),
                    decorationBox = { innerTextField ->
                        Box {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Cari judul atau genre...",
                                    style = KyonimeType.subheading,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                Spacer(Modifier.width(KyonimeSpacing.sm))
                KyonimeBlockAction(
                    text = "Cari",
                    color = KyonimeYellow,
                    onClick = { submit(query) },
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = KyonimeSpacing.lg,
                    end = KyonimeSpacing.lg,
                    top = KyonimeSpacing.md,
                    bottom = KyonimeSpacing.xxl,
                ),
            ) {
                if (history.isEmpty()) {
                    item(key = "history_empty") {
                        KyonimeEmptyState(
                            title = "Belum ada riwayat",
                            message = "Pencarian yang kamu lakukan akan tersimpan di sini dan bisa dihapus satu per satu.",
                            modifier = Modifier.padding(top = KyonimeSpacing.xl),
                            accent = KyonimeBlue,
                        )
                    }
                } else {
                    item(key = "history_header") {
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
                                    .clickable { history = KyonimeSearchHistory.clear() }
                                    .padding(KyonimeSpacing.xs),
                            )
                        }
                    }
                    items(
                        items = history,
                        key = { "history_$it" },
                    ) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = KyonimeSpacing.xs)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(BauhausStroke, outline)
                                .clickable { submit(entry) }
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
                            IconButton(
                                onClick = { history = KyonimeSearchHistory.remove(entry) },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Hapus riwayat",
                                    tint = outline,
                                )
                            }
                        }
                    }
                }
                item(key = "history_bottom_space") {
                    Spacer(Modifier.height(KyonimeSpacing.xxl))
                }
            }
        }
    }
}
