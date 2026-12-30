# KYONIME Build Log — Stage 1 & Stage 2

Last updated: 2026-12-30 (WIB)

## Basis

| Item | Value |
|---|---|
| Upstream | `komikku-app/anikku` (fork, full Git history kept) |
| Upstream tip at import | `3a4009d8b9e569ae04d65ebad9791b457a068873` (`master`, 2026-12-29) |
| Repo | https://github.com/RyuVault/kyonime (public) |
| Default branch | `main` |
| License | GPL-3.0 (`LICENSE`); upstream relicensed from Apache-2.0 on 2026-12-28, old text kept in `licenses/Apache-2.0.txt` |
| App ID | `app.kyonime.anime` (debug suffix `.dev`) |
| Version | `0.1.0` (versionCode 1) |
| Scope | Anime only — no manga/novel features brought in |

## Commits on `main`

| Commit | Message |
|---|---|
| `acd96a73cbec81b7eb278e676a00f5a260868ca5` | KYONIME Stage 1: rebrand, Bauhaus theme foundation, debug CI |
| `7ec1441e01e217616251954897bba7b2efcd5b5b` | ci: use preinstalled Android SDK on runner |
| `65d5a5814411010654d5008c7892f1f5c7a33eb1` | docs: add Stage 1 build log |

The first commit sits directly on top of upstream `3a4009d8`; no upstream history was squashed or rewritten.

## CI

Workflow: `.github/workflows/ci.yml` (push / PR / manual, `main` only, no secrets).

| Run | Commit | Result |
|---|---|---|
| [52671000719](https://github.com/RyuVault/kyonime/actions/runs/52671000719) | `acd96a73` | failure — `android-actions/setup-android` could not install the `tools` package |
| [52671206058](https://github.com/RyuVault/kyonime/actions/runs/52671206058) | `7ec1441e` | **success** — JDK 17, Gradle wrapper validation, `:app:assembleDebug`, artifact `kyonime-debug-7ec1441e01e217616251954897bba7b2efcd5b5b` (~458 MB) |

The failed run was an infrastructure step, not a code error; removing that step let the runner's preinstalled Android SDK (compile/target SDK 36) build the debug APK.

## Stage 1 checklist

| Item | Status |
|---|---|
| Full upstream history imported to `RyuVault/kyonime` | Done |
| Default branch set to `main` | Done |
| App name / label → KYONIME | Done |
| `applicationId` → `app.kyonime.anime`, versionName `0.1.0`, versionCode 1 | Done |
| KYONIME adaptive launcher icon (blue field, cream geometric K, yellow circle, red bar) | Done |
| Monochrome (themed) icon — single K silhouette from Jost Bold | Done |
| Legacy launcher PNGs + Android TV banners | Done |
| Splash colors → cream `#F2EBDD` light, ink `#111111` dark | Done |
| Bauhaus palette (`#D62828`, `#F4C300`, `#1F4E9C`, `#F2EBDD`, `#111111`) mapped to `AppTheme.DEFAULT` | Done |
| Jost typography for all Material 3 roles (`licenses/Jost-OFL.txt`) | Done |
| 0 dp corner shapes + 2 dp border token | Done |
| Remove Anikku branding, alternate launcher aliases/icon picker, stale `google-services.json`, old logo | Done |
| Debug CI green | Done |
| README with lineage + GPL-3.0 note | Done |

## Not in Stage 1

| Item | Status |
|---|---|
| Restyling individual screens in Bauhaus style | Not started |
| Release APK / signed builds | Not started |
| Keystore / release signing | Not started |
| Release, preview, benchmark, Codeberg mirror, website workflows | Removed; only debug CI remains |

---

# Stage 2 — Bauhaus screen restyle + signed release

Last updated: 2026-12-30 (WIB)

## Version & tag

| Item | Value |
|---|---|
| Version | `versionName = "0.1.0-kyonime.1"`, `versionCode = 1` |
| Tag | `v0.1.0-kyonime.1` → commit `45b3235c5b8e3c3e1c73d14df2ac7761f1bfa034` |
| Release | https://github.com/RyuVault/kyonime/releases/tag/v0.1.0-kyonime.1 (Latest, not prerelease) |

## Commits on `main`

| Commit | Message |
|---|---|
| `8408e0d76a70e0e45f4cdf424e6de8cd9ed05793` | Tahap 2 KYONIME: restyle Bauhaus, signing rilis, workflow release v0.1.0-kyonime.1 |
| `e7e60aa00b46bf9769c3a5f8cd4978c5f0cf0d54` | fix: release workflow YAML notes block |
| `45b3235c5b8e3c3e1c73d14df2ac7761f1bfa034` | fix: release workflow keystore path outside runner context |

## CI (debug, secretless)

| Run | Commit | Result |
|---|---|---|
| [52681849393](https://github.com/RyuVault/kyonime/actions/runs/52681849393) | `45b3235c` | **success** — `:app:assembleDebug` |

## Release run

Workflow: `.github/workflows/release.yml` (tag `v*` / manual). Secrets: `KYONIME_KEYSTORE_BASE64`, `KYONIME_KEYSTORE_PASSWORD`, `KYONIME_KEY_ALIAS`, `KYONIME_KEY_PASSWORD` (values never committed or logged).

| Run | Ref | Result |
|---|---|---|
| [52681923915](https://github.com/RyuVault/kyonime/actions/runs/52681923915) | `v0.1.0-kyonime.1` | **success** — signed release, apksigner verify passed, GitHub Release published (`--latest`) |

## Release assets

| Asset | Size | SHA-256 |
|---|---|---|
| `KYONIME.apk` | 262,060,264 bytes | `30f40c92b9b52f8e3ab076a36878ffc8502a16b82883686d07d431edb433391c` |
| `KYONIME.apk.sha256` | 78 bytes | matches GitHub asset digest |

Download: https://github.com/RyuVault/kyonime/releases/download/v0.1.0-kyonime.1/KYONIME.apk

## Stage 2 checklist

| Item | Status |
|---|---|
| Bauhaus strokes on shared components: covers (`MangaCover`), cards (`SectionCard`), filled buttons, pills, top app bar divider, navigation bar border | Done |
| Appearance screen cleaned: theme mode (system/light/dark) only, palette locked to Bauhaus, custom/cover-based/AMOLED pickers hidden | Done |
| Jost + 0 dp shapes + Bauhaus palette across library, browse, latest, search, history, detail, settings, about, player surfaces (via Material theme) | Done |
| OAuth scheme `anikku://` and repo extension signature kept intact | Done |
| Dedicated per-screen redesign (hero layouts, custom episode list/player control chrome) | Not in Stage 2 — follow-up polish |
| Release keystore: PKCS12 RSA-4096, alias `kyonime`, valid 25 years, stored outside repo, GitHub Actions secrets set | Done |
| Password file `kyonime-keystore-password.txt` for vault handoff | Ready in workspace (outside repo) |
| Release workflow builds signed APK, `.sha256`, publishes Latest release | Done |

---

# Stage 3 — polish: hero Bauhaus, chrome player, overlay error + fallback hoster

Last updated: 2026-12-30 (WIB)

## Version & tag

| Item | Value |
|---|---|
| Version | `versionName = "0.1.0-kyonime.2"`, `versionCode = 2` |
| Tag | `v0.1.0-kyonime.2` → commit `c134c21962bcd7e89a20d79a4754da7d569f334d` |

## Commits on `main`

| Commit | Message |
|---|---|
| `fb90f598530e45ce6c249acccba8b41c283de161` | feat(kyonime): Bauhaus hero per screen, player chrome, playback error overlay with retry/mirror/report (`0.1.0-kyonime.2`) |
| `e03bb764865ad54bde5f3f02df3035990f3ccfd0` | fix(kyonime): compile errors (imports, HosterState) + host fallback resolver, clearer playback errors |
| `c134c21962bcd7e89a20d79a4754da7d569f334d` | fix(kyonime): resolve CancellationException import clash, non-suspend report, Video.State.Error type check |

Pushed through the GitHub REST API (blobs → tree on existing `main` tree → commit → PATCH ref); local HTTPS git push stayed blocked.

## CI (debug, secretless)

| Run | Commit | Result |
|---|---|---|
| [52688743944](https://github.com/RyuVault/kyonime/actions/runs/52688743944) | `fb90f598` | failure — missing imports (`dp`, `Modifier`), wrong `HosterState` package |
| [52689165483](https://github.com/RyuVault/kyonime/actions/runs/52689165483) | `e03bb764` | failure — `CancellationException` double import, `send()` called from non-suspend helper, `Video.State.Error` used as value |
| [52689699885](https://github.com/RyuVault/kyonime/actions/runs/52689699885) | `c134c219` | **success** — `:app:assembleDebug` |
| [52690282830](https://github.com/RyuVault/kyonime/actions/runs/52690282830) | `8ac5b835` | **success** — `:app:assembleDebug` (setelah commit build log) |

## Stage 3 changes

| Item | Status |
|---|---|
| Hero Bauhaus di 7 layar: Library, Browse/Sumber, GlobalSearch, Updates, History, detail anime, daftar episode | Done — `presentation/components/KyonimeBauhaus.kt` |
| Chrome player: tombol persegi berbingkai, play/pause blok merah 96 dp, seek bar palet, timer gelap berbingkai kuning | Done — `ControlsButton`, `MiddlePlayerControls`, `SeekBar` |
| Overlay error pemutaran: nama hoster/sumber + judul episode, tombol **Coba Lagi** (retry video), **Pindah Mirror** (video lain di hoster Ready lalu reload hoster Error/Idle), **Simpan Laporan**, **Tutup** | Done — `ui/player/KyonimePlaybackOverlay.kt` |
| Laporan pemutaran lokal: waktu, anime/episode, sumber, hoster, judul+URL video, kelas+pesan error, snapshot daftar hoster dan status tiap video → `Android/data/app.kyonime.anime/files/kyonime-laporan/pemutaran-<timestamp>.txt` + `pemutaran-terbaru.txt` | Done — `KyonimePlaybackReport` |
| Pesan error lebih jelas: UnknownHost/Connect, SocketTimeout, SSL, string resource dari extension | Done — mapping di overlay |
| Fallback extractor per host: mp4upload, voe.sx, dood/dsvplay/mp4cache, streamtape; cari URL `.m3u8`/`.mp4` di halaman embed pakai header extension | Done — `loader/KyonimeHostFallback.kt`, dipanggil dari `HosterLoader.getResolvedVideo` saat hasil extension null/`"null"` |
| Activity tetap terbuka saat gagal mid-sesi (overlay yang menangani), `Event.SetVideoLoadError` hanya di-log | Done — `PlayerActivity` |

Catatan fallback: hanya membaca URL yang memang sudah ada di halaman hoster (regex HLS/MP4); host di luar daftar atau halaman yang butuh JS tetap jatuh ke pesan "No available videos" + laporan.

## Release run

| Run | Ref | Result |
|---|---|---|
| [52690293978](https://github.com/RyuVault/kyonime/actions/runs/52690293978) | `v0.1.0-kyonime.2` | **success** — signed release, apksigner verify passed, GitHub Release published non-prerelease (Latest) |

## Release assets

| Asset | Size | SHA-256 |
|---|---|---|
| `KYONIME.apk` | 262,076,652 bytes | `01c5d330436915229b8fd434ca4bab01a11dee2ad3c7e3a661259be6a35a2c9a` |
| `KYONIME.apk.sha256` | 78 bytes | isi file `01c5d330…a2c9a  KYONIME.apk`, cocok dengan asset digest GitHub |

Versi sebelumnya `KYONIME.apk` (262,060,264 bytes, `30f40c92…433391c`) terverifikasi lewat unduhan penuh. Unduhan penuh aset baru lewat proxy sandbox ditolak (`upstream_response_too_large`), jadi verifikasi di sini memakai digest SHA-256 yang dihitung GitHub untuk aset + isi `KYONIME.apk.sha256` yang diunduh utuh.

Release: https://github.com/RyuVault/kyonime/releases/tag/v0.1.0-kyonime.2
Download: https://github.com/RyuVault/kyonime/releases/download/v0.1.0-kyonime.2/KYONIME.apk

## Stage 3 checklist

| Item | Status |
|---|---|
| Hero Bauhaus 7 layar | Done |
| Chrome player (tombol persegi, play/pause blok merah, seek bar palet, timer gelap) | Done |
| Overlay error pemutaran: Coba Lagi / Pindah Mirror / Simpan Laporan / Tutup | Done |
| Laporan pemutaran tersimpan lokal (`kyonime-laporan/`) | Done |
| Pesan error lebih jelas | Done |
| Fallback extractor per host (mp4upload, voe, dood/dsvplay/mp4cache, streamtape) | Done |
| Push ke `main` via REST API | Done |
| CI debug hijau | Done |
| Tag + Release `v0.1.0-kyonime.2` (signed, Latest) | Done |

---

# Stage 4 — fix crash daftar repo extension (adaptive icon)

Last updated: 2026-12-30 (WIB)

## Laporan

Ryo memasang repo extension `https://raw.githubusercontent.com/yuzono/anime-repo/repo/index.min.json` di `0.1.0-kyonime.2`; layar repo extension langsung crash. Dua entri identik di `kyonime_crash_logs.txt` (Infinix X676C, Android 12 / API 31).

## Diagnosis

| Item | Hasil |
|---|---|
| Exception | `java.lang.ClassCastException: android.graphics.drawable.AdaptiveIconDrawable cannot be cast to android.graphics.drawable.BitmapDrawable` di `ImageBitmap.imageResource` |
| Lokasi | `ExtensionReposContent.kt` → `ExtensionRepoListItem` (`Image(bitmap = ImageBitmap.imageResource(id = resId))`) |
| Pemicu | `repo.json` Yūzōnō memakai `signingKeyFingerprint = cbec121a…c45905` = `ANIKKU_SIGNATURE`; `repoResId` memetakan ke `R.mipmap.ic_launcher` |
| Akar masalah | Rebrand Stage 1 mengganti `R.mipmap.anikku` (bitmap) dengan `R.mipmap.ic_launcher` yang sejak upstream berupa adaptive icon (`mipmap-anydpi-v26/ic_launcher.xml`); `ImageBitmap.imageResource` hanya menerima `BitmapDrawable`, jadi di API 26+ selalu gagal cast |
| Repo extension | Valid: `repo.json` (`meta`) diterima `ExtensionRepoService`, `index.min.json` array 267 entri berkey Aniyomi (`apk, code, lang, name, nsfw, pkg, sources, torrent, version`), regex URL cocok. Bukan masalah jaringan/format |
| Sifat | Bug aplikasi (regresi rebrand) |

## Perubahan

| File | Isi |
|---|---|
| `ExtensionReposContent.kt` | ikon repo dimuat via `rememberResourceBitmapPainter` (`Drawable.toBitmap`), aman untuk bitmap/vector/adaptive; `ANIKKU_SIGNATURE` → `R.drawable.ic_kyonime_repo` |
| `app/src/main/res/drawable-nodpi/ic_kyonime_repo.png` | ikon bitmap 192×192 khusus repo bersignature Anikku (warisan launcher PNG) |
| `app/build.gradle.kts` | `versionCode 3`, `versionName "0.1.0-kyonime.3"` |

## Commits on `main`

| Commit | Message |
|---|---|
| `0455cd57d316037bdefec6e282dbb6396dba1d18` | fix(kyonime): crash daftar repo extension saat repo pakai signature Anikku |
| commit log ini | docs: build log Stage 4 |

Pushed via GitHub REST API (blobs → tree → commit → PATCH ref `main`).

## CI (debug, secretless)

| Run | Commit | Result |
|---|---|---|
| [52729715513](https://github.com/RyuVault/kyonime/actions/runs/52729715513) | `0455cd57` | **success** — `:app:assembleDebug` |

## Release run

| Run | Ref | Result |
|---|---|---|
| [52730508133](https://github.com/RyuVault/kyonime/actions/runs/52730508133) | `v0.1.0-kyonime.3` | **success** — signed release, apksigner verify passed, GitHub Release published non-prerelease (Latest) |

## Release assets

| Asset | Size | SHA-256 |
|---|---|---|
| `KYONIME.apk` | 262,081,316 bytes | `1f907f020beb180ce632ff1774a166b45af24818a6e9ed0261a16be0c480c193` |
| `KYONIME.apk.sha256` | 78 bytes | isi file `1f907f02…80c193  KYONIME.apk`, cocok dengan asset digest GitHub |

Release: https://github.com/RyuVault/kyonime/releases/tag/v0.1.0-kyonime.3
Download: https://github.com/RyuVault/kyonime/releases/download/v0.1.0-kyonime.3/KYONIME.apk

## Stage 4 checklist

| Item | Status |
|---|---|
| Log crash dibaca tuntas + akar masalah terkonfirmasi | Done |
| Format `index.min.json` + `repo.json` yuzono dicek terhadap kode KYONIME | Done — valid |
| Fix ikon repo (bitmap + loader aman) | Done |
| Versi 3 / `0.1.0-kyonime.3` | Done |
| Tag + Release signed (Latest) | Done |
| Verifikasi aset + sha256 | Done |

---

# Stage 5 — mute KYONIME tidak membisukan app lain (audio focus)

Last updated: 2026-12-30 (WIB)

## Laporan

Ryo minta saat video KYONIME dimute, suara app lain (TikTok/musik) tetap kedengaran dan KYONIME tetap senyap tanpa pause mendadak.

## Temuan kode player

| Item | Hasil |
|---|---|
| Player | libmpv (`MPV`), bukan ExoPlayer/Media3; tidak ada `setAudioAttributes` di Media3 |
| Audio focus | `AudioFocusRequestCompat` (`AUDIOFOCUS_GAIN`, USAGE_MEDIA / CONTENT_TYPE_MUSIC) di `PlayerActivity.setupPlayerAudio()`, diminta sekali saat player dibuka dan hanya dilepas di `onDestroy` |
| Listener | `AUDIOFOCUS_LOSS` / `LOSS_TRANSIENT` → `viewModel.pause()` + `restoreAudioFocus` unpause saat `GAIN`; `CAN_DUCK` → MPV volume ×0.5 |
| Volume/mute | `PlayerViewModel.changeVolumeTo()` → `AudioManager.setVolume()` = `setStreamVolume(STREAM_MUSIC, v, 0)`. Volume 0 berarti seluruh stream media HP ikut 0, jadi TikTok ikut hening; tidak ada state mute khusus |
| Akar masalah | Mute = system stream 0 (membisukan semua app) dan KYONIME tetap pegang audio focus, jadi saat app lain bunyi KYONIME kena `AUDIOFOCUS_LOSS` lalu pause |

## Perubahan

| File | Isi |
|---|---|
| `PlayerViewModel.kt` | `isMuted` StateFlow; `changeVolumeTo(0)` → `mutePlayback()` set MPV `volume=0` (STREAM_MUSIC dibiarkan, kalau kebetulan 0 diangkat ke volume terakhir), simpan `lastAudibleVolume` + `mpvVolumeBeforeMute`; `changeVolumeTo(>0)` → `unmutePlaybackIfNeeded()` pulihkan MPV volume lalu set stream; `changeVolumeBy` saat muted: naik = unmute ke volume terakhir, turun = no-op. Video tetap jalan karena hanya volume MPV yang 0 |
| `PlayerActivity.kt` | `requestAudioFocusForPlayback()` hanya jalan bila pref nyala, tidak muted, dan belum ada request; `abandonAudioFocus()` dipanggil saat `isMuted` jadi true; `viewModel.isMuted.onEach { muted -> abandon / request }.launchIn(lifecycleScope)`; `onResume` tidak menimpa slider jadi 0/volume stream dan tidak mengubah MPV volume saat muted; listener `LOSS` tetap pause saat tidak muted |
| `AudioPreferences.kt` | Pref `pref_player_audio_focus` default `true` (`audioFocus()`) |
| `PlayerSettingsAudioScreen.kt` | Switch **Pakai audio focus** di Settings > Pemutar > Audio dengan subtitle perilaku mute |
| `PlayerControls.kt` | Label boost netral (mpvVolume 100) saat volume player 0 |
| `app/build.gradle.kts` | `versionCode = 4`, `versionName = "0.1.0-kyonime.4"` |

Tidak ada request audio focus yang dibangun saat muted, jadi audio attributes KYONIME tidak meminta fokus; app lain bebas ambil fokus. Saat unmute, `AUDIOFOCUS_GAIN` diminta lagi.

## Commits on `main`

| Commit | Message |
|---|---|
| `bb67043b8df82d956adf0b53396c8b217f3aa4cf` | feat(kyonime): mute lepas audio focus ke app lain + opsi Pakai audio focus (0.1.0-kyonime.4) |
| `8127f613b2e1695be5b4002fa1ce727365a56e59` | refactor(kyonime): observe mute lewat onEach/launchIn, tanpa import baru |
| commit log ini | docs: build log Stage 5 |

Pushed via GitHub REST API (blobs → tree → commit → PATCH ref `main`).

## CI (debug, secretless)

| Run | Commit | Result |
|---|---|---|
| [52749791490](https://github.com/RyuVault/kyonime/actions/runs/52749791490) | `8127f613` | **success** — `:app:assembleDebug` (5m15s) |

Catatan: run CI untuk commit `bb67043b` dibatalkan sendiri setelah commit refactor di atas masuk.

## Release run

| Run | Ref | Result |
|---|---|---|
| [52750773226](https://github.com/RyuVault/kyonime/actions/runs/52750773226) | `v0.1.0-kyonime.4` | **success** — signed release, apksigner verify passed, GitHub Release published non-prerelease (Latest) |

## Release assets

| Asset | Size | SHA-256 |
|---|---|---|
| `KYONIME.apk` | 262,081,316 bytes | `40215e75bae301f8dffb155dd7ffc2931262c707d959b89c09046368075bcee4` |
| `KYONIME.apk.sha256` | 78 bytes | isi file `40215e75…75bcee4  KYONIME.apk`, cocok dengan asset digest GitHub |

Release: https://github.com/RyuVault/kyonime/releases/tag/v0.1.0-kyonime.4
Download: https://github.com/RyuVault/kyonime/releases/download/v0.1.0-kyonime.4/KYONIME.apk

## Stage 5 checklist

| Item | Status |
|---|---|
| Mute tidak menyetel STREAM_MUSIC ke 0 | Done — hanya MPV volume 0 |
| Mute melepas audio focus (tidak minta lagi sampai unmute) | Done |
| Unmute minta fokus lagi + MPV volume pulih | Done |
| Video tetap jalan saat muted, pause-on-focus-loss unmuted tetap ada | Done |
| Opsi Settings > Pemutar > Audio: "Pakai audio focus" (default nyala) | Done |
| Versi 4 / `0.1.0-kyonime.4`, tag + Release signed (Latest) | Done |
| Verifikasi CI hijau + digest aset | Done |
