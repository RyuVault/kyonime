package eu.kanade.tachiyomi.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.TabOptions
import eu.kanade.presentation.home.KyonimeHomeScreen
import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.ui.main.MainActivity
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import eu.kanade.tachiyomi.ui.player.settings.PlayerPreferences
import eu.kanade.tachiyomi.ui.search.KyonimeSearchScreen
import kotlinx.coroutines.launch
import uy.kohesive.injekt.injectLazy

/**
 * First tab of the bottom bar. Feed comes from local library + history only; tapping the hero
 * resumes the latest episode in the built-in player (or the external player if preferred).
 */
data object HomeTab : Tab {
    @Suppress("unused")
    private fun readResolve(): Any = HomeTab

    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 0u,
            title = "Beranda",
            icon = rememberVectorPainter(Icons.Filled.Home),
        )

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current
        val screenModel = rememberScreenModel { KyonimeHomeScreenModel() }
        val state by screenModel.state.collectAsState()
        val scope = rememberCoroutineScope()

        KyonimeHomeScreen(
            state = state,
            onRefresh = screenModel::refresh,
            onSearchClick = { navigator.push(KyonimeSearchScreen()) },
            onClickEntry = { entry -> navigator.push(MangaScreen(entry.mangaId)) },
            onResume = { entry ->
                val chapterId = entry.chapterId
                if (chapterId != null) {
                    scope.launch {
                        val playerPreferences: PlayerPreferences by injectLazy()
                        MainActivity.startPlayerActivity(
                            context = context,
                            animeId = entry.mangaId,
                            episodeId = chapterId,
                            extPlayer = playerPreferences.alwaysUseExternalPlayer().get(),
                        )
                    }
                } else {
                    navigator.push(MangaScreen(entry.mangaId))
                }
            },
        )

        LaunchedEffect(Unit) {
            (context as? MainActivity)?.ready = true
        }
    }
}
