package eu.kanade.tachiyomi.ui.player

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.components.KyonimeBlockAction
import eu.kanade.presentation.components.KyonimeBlue
import eu.kanade.presentation.components.KyonimeCream
import eu.kanade.presentation.components.KyonimeInk
import eu.kanade.presentation.components.KyonimeRed
import eu.kanade.presentation.components.KyonimeYellow
import eu.kanade.tachiyomi.ui.player.controls.components.sheets.HosterState
import eu.kanade.tachiyomi.ui.player.loader.HosterLoader
import tachiyomi.presentation.core.components.BauhausStroke
import tachiyomi.presentation.core.i18n.stringResource
import java.io.File
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen Bauhaus failure card shown when a video fails to play mid-session.
 * Names the failing hoster/source and offers Retry, Pindah Mirror, Simpan laporan.
 */
@Composable
fun KyonimePlaybackOverlay(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val failure by viewModel.kyonimePlaybackFailure.collectAsState()
    val hosterState by viewModel.hosterState.collectAsState()
    val context = LocalContext.current
    val current = failure ?: return
    val message = when (val error = current.error) {
        is PlayerViewModel.ExceptionWithStringResource -> stringResource(error.stringResource)
        is UnknownHostException, is ConnectException ->
            "Server tidak bisa dihubungi. Periksa koneksi internet, lalu tekan Coba Lagi."
        is SocketTimeoutException ->
            "Server terlalu lama merespons. Coba Lagi, atau Pindah Mirror ke hoster lain."
        is SSLException ->
            "Koneksi ke server ditolak (sertifikat). Coba Pindah Mirror ke hoster lain."
        else -> error.message?.takeIf { it.isNotBlank() } ?: error.javaClass.simpleName
    }
    val hostLine = listOfNotNull(
        current.hosterName?.takeIf { it.isNotBlank() }?.let { "HOSTER: $it" },
        current.sourceName?.takeIf { it.isNotBlank() }?.let { "SUMBER: $it" },
    ).joinToString("  ·  ").ifBlank { "HOSTER TIDAK DIKETAHUI" }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KyonimeInk.copy(alpha = 0.94f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KyonimeCream)
                .border(BauhausStroke, KyonimeInk),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(KyonimeRed)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "PEMUTARAN GAGAL",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    ),
                    color = KyonimeCream,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = current.videoTitle?.takeIf { it.isNotBlank() } ?: "VIDEO",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = KyonimeYellow,
                    maxLines = 1,
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = current.animeTitle?.takeIf { it.isNotBlank() }
                        ?.let { "$it — ${current.episodeTitle ?: "Episode"}" }
                        ?: (current.episodeTitle ?: "Episode"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = KyonimeInk,
                    maxLines = 2,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = hostLine,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = KyonimeBlue,
                    maxLines = 2,
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(KyonimeInk)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KyonimeCream,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KyonimeBlockAction(
                        text = "Coba Lagi",
                        color = KyonimeYellow,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.kyonimeRetryPlayback() },
                    )
                    KyonimeBlockAction(
                        text = "Pindah Mirror",
                        color = KyonimeBlue,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.kyonimeSwitchMirror() },
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KyonimeBlockAction(
                        text = "Simpan Laporan",
                        color = KyonimeCream,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val file = KyonimePlaybackReport.write(
                                context = context,
                                text = KyonimePlaybackReport.build(
                                    failure = current,
                                    message = message,
                                    hosterState = hosterState,
                                ),
                            )
                            Toast.makeText(
                                context,
                                "Laporan tersimpan: ${file.absolutePath}",
                                Toast.LENGTH_LONG,
                            ).show()
                        },
                    )
                    KyonimeBlockAction(
                        text = "Tutup",
                        color = KyonimeCream,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.dismissKyonimePlaybackFailure() },
                    )
                }
            }
        }
    }
}

/** Writes the playback report into the app's own storage (no external permissions needed). */
object KyonimePlaybackReport {
    private val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US)

    fun build(
        failure: PlayerViewModel.KyonimePlaybackFailure,
        message: String,
        hosterState: List<HosterState>,
    ): String = buildString {
        appendLine("KYONIME — LAPORAN PEMUTARAN")
        appendLine("Waktu      : ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(Date())}")
        appendLine("Episode    : ${failure.animeTitle ?: "-"} — ${failure.episodeTitle ?: "-"}")
        appendLine("Sumber     : ${failure.sourceName ?: "-"}")
        appendLine("Hoster     : ${failure.hosterName ?: "-"}")
        appendLine("Video      : ${failure.videoTitle ?: "-"}")
        appendLine("URL video  : ${failure.videoUrl ?: "-"}")
        appendLine("Error      : ${failure.error::class.java.name}")
        appendLine("Pesan      : $message")
        appendLine()
        appendLine("DAFTAR HOSTER")
        hosterState.forEachIndexed { index, hoster ->
            appendLine("[$index] ${hoster.name} — ${hoster::class.simpleName}")
            if (hoster is HosterState.Ready) {
                hoster.videoList.forEachIndexed { videoIndex, video ->
                    val state = hoster.videoState.getOrNull(videoIndex)?.let { it::class.simpleName } ?: "-"
                    appendLine("    ${video.videoTitle.ifBlank { "-" }} | $state | ${video.videoUrl}")
                }
            }
        }
        appendLine()
        appendLine("Catatan: laporan ditulis lokal oleh KYONIME. Tidak ada data yang dikirim keluar.")
    }

    fun write(context: Context, text: String): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        val dir = File(base, "kyonime-laporan").apply { mkdirs() }
        val file = File(dir, "pemutaran-${stamp.format(Date())}.txt")
        file.writeText(text)
        File(dir, "pemutaran-terbaru.txt").writeText(text)
        return file
    }
}
