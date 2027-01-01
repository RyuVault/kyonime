package eu.kanade.presentation.more.settings.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.GetApp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.KyonimeBlue
import eu.kanade.presentation.components.KyonimeCard
import eu.kanade.presentation.components.KyonimeIconTile
import eu.kanade.presentation.components.KyonimeRed
import eu.kanade.presentation.components.KyonimeYellow
import eu.kanade.presentation.more.settings.screen.about.AboutScreen
import eu.kanade.presentation.more.settings.screen.player.PlayerSettingsAdvancedScreen
import eu.kanade.presentation.more.settings.screen.player.PlayerSettingsAudioScreen
import eu.kanade.presentation.more.settings.screen.player.PlayerSettingsDecoderScreen
import eu.kanade.presentation.more.settings.screen.player.PlayerSettingsGesturesScreen
import eu.kanade.presentation.more.settings.screen.player.PlayerSettingsPlayerScreen
import eu.kanade.presentation.more.settings.screen.player.PlayerSettingsSubtitleScreen
import eu.kanade.presentation.more.settings.screen.player.custombutton.PlayerSettingsCustomButtonScreen
import eu.kanade.presentation.more.settings.screen.player.editor.PlayerSettingsEditorScreen
import eu.kanade.presentation.util.LocalBackPress
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.ui.browse.extension.ExtensionsScreen
import kotlinx.collections.immutable.persistentListOf
import tachiyomi.i18n.MR
import tachiyomi.i18n.ank.AMR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.components.BauhausStroke
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import cafe.adriel.voyager.core.screen.Screen as VoyagerScreen

object SettingsMainScreen : Screen() {
    @Suppress("unused")
    private fun readResolve(): Any = SettingsMainScreen

    @Composable
    override fun Content() {
        Content(twoPane = false)
    }

    @Composable
    fun Content(twoPane: Boolean) {
        val navigator = LocalNavigator.currentOrThrow
        val backPress = LocalBackPress.currentOrThrow
        val topBarState = rememberTopAppBarState()
        val selectedClass = if (twoPane) navigator.items.firstOrNull()?.let { it::class } else null
        var query by remember { mutableStateOf("") }
        val groups = settingsGroups()

        Scaffold(
            topBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarState),
            topBar = { scrollBehavior ->
                AppBar(
                    title = stringResource(MR.strings.label_settings),
                    navigateUp = backPress::invoke,
                    actions = {
                        AppBarActions(
                            persistentListOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_search),
                                    icon = Icons.Filled.Search,
                                    onClick = { navigator.navigate(SettingsSearchScreen(), twoPane) },
                                ),
                            ),
                        )
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
            content = { contentPadding ->
                val normalized = query.trim().lowercase()
                LazyColumn(
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    item(key = "kyonime-settings-search") {
                        KyonimeSettingsSearchField(
                            query = query,
                            onQueryChange = { query = it },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                    groups.forEach { group ->
                        val entries = group.entries
                        if (entries.isEmpty()) return@forEach
                        item(key = "kyonime-settings-group-${group.id}") {
                            val visible = entries.filter { entry ->
                                normalized.isEmpty() ||
                                    entry.searchText().contains(normalized)
                            }
                            if (visible.isNotEmpty()) {
                                SettingsGroupCard(
                                    title = group.title,
                                    entries = visible,
                                    selectedClass = selectedClass,
                                    onOpen = { navigator.navigate(it.screen, twoPane) },
                                )
                            }
                        }
                    }
                    if (normalized.isNotEmpty()) {
                        item(key = "kyonime-settings-empty") {
                            val hasAny = groups.any { group ->
                                group.entries.any { it.searchText().contains(normalized) }
                            }
                            if (!hasAny) {
                                Text(
                                    text = "Tidak ada pengaturan yang cocok.",
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    item(key = "kyonime-settings-bottom-space") {
                        Spacer(Modifier.height(24.dp))
                    }
                }
            },
        )
    }

    private fun Navigator.navigate(screen: VoyagerScreen, twoPane: Boolean) {
        if (twoPane) replaceAll(screen) else push(screen)
    }

    private data class Entry(
        val titleRes: StringResource,
        val subtitleRes: StringResource? = null,
        val formatSubtitle: (@Composable () -> String)? = null,
        val icon: ImageVector,
        val color: Color,
        val screen: VoyagerScreen,
        val extraSearch: String = "",
    ) {
        val title: String
            @Composable get() = stringResource(titleRes)

        val subtitle: String
            @Composable get() = formatSubtitle?.invoke() ?: subtitleRes?.let { stringResource(it) } ?: ""

        @Composable
        fun searchText(): String = "$title $subtitle $extraSearch".lowercase()
    }

    private data class Group(
        val id: String,
        val title: String,
        val entries: List<Entry>,
    )

    @Composable
    private fun settingsGroups(): List<Group> = listOf(
        Group(
            id = "umum",
            title = "UMUM",
            entries = listOf(
                Entry(
                    titleRes = MR.strings.pref_category_security,
                    subtitleRes = MR.strings.pref_security_summary,
                    icon = Icons.Outlined.Security,
                    color = KyonimeRed,
                    screen = SettingsSecurityScreen,
                ),
                Entry(
                    titleRes = MR.strings.pref_category_advanced,
                    subtitleRes = MR.strings.pref_advanced_summary,
                    icon = Icons.Outlined.Code,
                    color = KyonimeBlue,
                    screen = SettingsAdvancedScreen,
                ),
            ),
        ),
        Group(
            id = "tampilan",
            title = "TAMPILAN",
            entries = listOf(
                Entry(
                    titleRes = MR.strings.pref_category_appearance,
                    subtitleRes = MR.strings.pref_appearance_summary,
                    icon = Icons.Outlined.Palette,
                    color = KyonimeYellow,
                    screen = SettingsAppearanceScreen,
                ),
            ),
        ),
        Group(
            id = "perpustakaan",
            title = "PERPUSTAKAAN",
            entries = listOf(
                Entry(
                    titleRes = MR.strings.pref_category_library,
                    subtitleRes = AMR.strings.pref_library_summary_episode,
                    icon = Icons.Outlined.CollectionsBookmark,
                    color = KyonimeBlue,
                    screen = SettingsLibraryScreen,
                ),
                Entry(
                    titleRes = MR.strings.pref_category_tracking,
                    subtitleRes = MR.strings.pref_tracking_summary,
                    icon = Icons.Outlined.Sync,
                    color = KyonimeRed,
                    screen = SettingsTrackingScreen,
                ),
            ),
        ),
        Group(
            id = "pemutar",
            title = "PEMUTAR",
            entries = listOf(
                Entry(
                    titleRes = AYMR.strings.pref_player_internal,
                    subtitleRes = AYMR.strings.pref_player_internal_summary,
                    icon = Icons.Outlined.PlayCircleOutline,
                    color = KyonimeYellow,
                    screen = PlayerSettingsPlayerScreen,
                ),
                Entry(
                    titleRes = AYMR.strings.pref_player_audio,
                    subtitleRes = AYMR.strings.pref_player_audio_summary,
                    icon = Icons.Outlined.Audiotrack,
                    color = KyonimeRed,
                    screen = PlayerSettingsAudioScreen,
                ),
                Entry(
                    titleRes = AYMR.strings.pref_player_subtitle,
                    subtitleRes = AYMR.strings.pref_player_subtitle_summary,
                    icon = Icons.Outlined.Subtitles,
                    color = KyonimeBlue,
                    screen = PlayerSettingsSubtitleScreen,
                ),
                Entry(
                    titleRes = AYMR.strings.pref_player_decoder,
                    subtitleRes = AYMR.strings.pref_player_decoder_summary,
                    icon = Icons.Outlined.Memory,
                    color = KyonimeBlue,
                    screen = PlayerSettingsDecoderScreen,
                ),
                Entry(
                    titleRes = AYMR.strings.pref_player_gestures,
                    subtitleRes = AYMR.strings.pref_player_gestures_summary,
                    icon = Icons.Outlined.Gesture,
                    color = KyonimeYellow,
                    screen = PlayerSettingsGesturesScreen,
                ),
                Entry(
                    titleRes = AYMR.strings.pref_player_custom_button,
                    subtitleRes = AYMR.strings.pref_player_custom_button_summary,
                    icon = Icons.Outlined.Terminal,
                    color = KyonimeRed,
                    screen = PlayerSettingsCustomButtonScreen,
                ),
                Entry(
                    titleRes = AYMR.strings.pref_player_editor,
                    subtitleRes = AYMR.strings.pref_player_editor_summary,
                    icon = Icons.Outlined.EditNote,
                    color = KyonimeYellow,
                    screen = PlayerSettingsEditorScreen,
                ),
                Entry(
                    titleRes = AYMR.strings.pref_player_advanced,
                    subtitleRes = AYMR.strings.pref_player_advanced_summary,
                    icon = Icons.Outlined.Code,
                    color = KyonimeBlue,
                    screen = PlayerSettingsAdvancedScreen,
                ),
            ),
        ),
        Group(
            id = "ekstensi",
            title = "EKSTENSI",
            entries = listOf(
                Entry(
                    titleRes = MR.strings.browse,
                    subtitleRes = MR.strings.pref_browse_summary,
                    icon = Icons.Outlined.Explore,
                    color = KyonimeBlue,
                    screen = SettingsBrowseScreen,
                ),
                Entry(
                    titleRes = MR.strings.label_extensions,
                    formatSubtitle = { "Kelola repositori, pasang dan perbarui ekstensi sumber" },
                    icon = Icons.Outlined.Extension,
                    color = KyonimeYellow,
                    screen = ExtensionsScreen(),
                    extraSearch = "extension ekstensi repo repositori sumber source",
                ),
            ),
        ),
        Group(
            id = "data",
            title = "DATA & CADANGAN",
            entries = listOf(
                Entry(
                    titleRes = MR.strings.pref_category_downloads,
                    subtitleRes = MR.strings.pref_downloads_summary,
                    icon = Icons.Outlined.GetApp,
                    color = KyonimeRed,
                    screen = SettingsDownloadScreen,
                ),
                Entry(
                    titleRes = MR.strings.label_data_storage,
                    subtitleRes = MR.strings.pref_backup_summary,
                    icon = Icons.Outlined.Storage,
                    color = KyonimeBlue,
                    screen = SettingsDataScreen,
                ),
            ),
        ),
        Group(
            id = "tentang",
            title = "TENTANG",
            entries = listOf(
                Entry(
                    titleRes = MR.strings.pref_category_about,
                    formatSubtitle = {
                        "${stringResource(MR.strings.app_name)} ${AboutScreen.getVersionName(withBuildDate = false)}"
                    },
                    icon = Icons.Outlined.Info,
                    color = KyonimeYellow,
                    screen = AboutScreen(),
                ),
            ),
        ),
    )

    @Composable
    private fun SettingsGroupCard(
        title: String,
        entries: List<Entry>,
        selectedClass: kotlin.reflect.KClass<*>?,
        onOpen: (Entry) -> Unit,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                text = title,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            KyonimeCard(
                modifier = Modifier.fillMaxWidth(),
                shadowColor = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
                    KyonimeYellow
                } else {
                    KyonimeBlue
                },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            ) {
                entries.forEachIndexed { index, entry ->
                    val selected = selectedClass != null && entry.screen::class == selectedClass
                    SettingsEntryRow(
                        entry = entry,
                        selected = selected,
                        onClick = { onOpen(entry) },
                    )
                    if (index != entries.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)),
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun SettingsEntryRow(
        entry: Entry,
        selected: Boolean,
        onClick: () -> Unit,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (selected) {
                        Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                    } else {
                        Modifier
                    },
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KyonimeIconTile(icon = entry.icon, color = entry.color, size = 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = entry.subtitle
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
            )
        }
    }

    @Composable
    private fun KyonimeSettingsSearchField(
        query: String,
        onQueryChange: (String) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(BauhausStroke, MaterialTheme.colorScheme.onSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = "Cari pengaturan…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Hapus pencarian",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
