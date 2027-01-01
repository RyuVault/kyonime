package eu.kanade.tachiyomi.ui.home

import androidx.compose.runtime.Immutable
import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tachiyomi.domain.history.interactor.GetHistory
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.interactor.GetLibraryManga
import tachiyomi.domain.manga.model.asMangaCover
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.util.Locale
import kotlin.math.roundToInt

/**
 * One row on the KYONIME home feed. [progress] is a 0..1 fraction of the watched episode.
 */
@Immutable
data class KyonimeHomeEntry(
    val mangaId: Long,
    val chapterId: Long? = null,
    val title: String,
    val cover: tachiyomi.domain.manga.model.MangaCover,
    val badge: String? = null,
    val meta: String? = null,
    val progress: Float? = null,
)

/**
 * Feeds the YouTube-style home: continue watching pulled from history, plus trending, latest
 * updates and recommendations computed from the library table. No network call is made here.
 */
class KyonimeHomeScreenModel(
    private val getLibraryManga: GetLibraryManga = Injekt.get(),
    private val getHistory: GetHistory = Injekt.get(),
) : StateScreenModel<KyonimeHomeScreenModel.State>(State()) {

    private val refreshTrigger = MutableStateFlow(0)

    data class State(
        val isLoading: Boolean = true,
        val isRefreshing: Boolean = false,
        val continueWatching: List<KyonimeHomeEntry> = emptyList(),
        val trending: List<KyonimeHomeEntry> = emptyList(),
        val updates: List<KyonimeHomeEntry> = emptyList(),
        val recommendations: List<KyonimeHomeEntry> = emptyList(),
    )

    init {
        screenModelScope.launch {
            combine(
                getLibraryManga.subscribe(),
                getHistory.subscribe("", null, null, null),
                refreshTrigger,
            ) { library, history, _ ->
                build(library, history)
            }.collectLatest { next ->
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        continueWatching = next.continueWatching,
                        trending = next.trending,
                        updates = next.updates,
                        recommendations = next.recommendations,
                    )
                }
            }
        }
    }

    fun refresh() {
        mutableState.update { it.copy(isRefreshing = true) }
        refreshTrigger.update { it + 1 }
    }

    private fun build(
        library: List<LibraryManga>,
        history: List<HistoryWithRelations>,
    ): State {
        val continueWatching = history
            .distinctBy { it.mangaId }
            .take(10)
            .map { h ->
                KyonimeHomeEntry(
                    mangaId = h.mangaId,
                    chapterId = h.chapterId,
                    title = h.title,
                    cover = h.coverData,
                    badge = episodeLabel(h.chapterNumber),
                    meta = if (h.unreadCount > 0) "${h.unreadCount} episode tersisa" else "Episode terakhir",
                    progress = if (h.totalPages > 0L) {
                        (h.lastPageRead.toFloat() / h.totalPages).coerceIn(0f, 1f)
                    } else {
                        0f
                    },
                )
            }

        val trending = library
            .sortedWith(compareByDescending<LibraryManga> { it.readCount }.thenByDescending { it.latestUpload })
            .take(15)
            .map { entry(it, badge = episodeCountBadge(it)) }

        val updates = library
            .sortedByDescending { it.latestUpload }
            .take(15)
            .map { item ->
                val unread = item.unreadCount
                entry(item, badge = if (unread > 0) "+$unread" else null)
            }

        val unwatched = library.filter { it.readCount == 0L }
        val pool = if (unwatched.size >= 5) unwatched else library
        val recommendations = pool
            .sortedByDescending { it.latestUpload }
            .take(15)
            .map { entry(it, badge = episodeCountBadge(it)) }

        return State(
            isLoading = false,
            isRefreshing = false,
            continueWatching = continueWatching,
            trending = trending,
            updates = updates,
            recommendations = recommendations,
        )
    }

    private fun entry(item: LibraryManga, badge: String?): KyonimeHomeEntry {
        val total = item.totalChapters
        val read = item.readCount.coerceAtMost(total)
        return KyonimeHomeEntry(
            mangaId = item.manga.id,
            title = item.manga.title,
            cover = item.manga.asMangaCover(),
            badge = badge,
            meta = if (total > 0L) "$read/$total eps" else null,
            progress = if (total > 0L) (read.toFloat() / total).coerceIn(0f, 1f) else null,
        )
    }

    private fun episodeCountBadge(item: LibraryManga): String? =
        if (item.totalChapters > 0L) "${item.totalChapters} EP" else null

    private fun episodeLabel(number: Double): String {
        val whole = number.roundToInt()
        return if (number == whole.toDouble()) {
            "EP $whole"
        } else {
            "EP " + String.format(Locale.US, "%.1f", number)
        }
    }
}
