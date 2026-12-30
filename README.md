<div align="center">

<img src="./.github/assets/icon.png" alt="KYONIME icon" title="KYONIME" width="96"/>

# KYONIME

### Anime app, built on Aniyomi
Watch anime from your sources on Android, with tracking, downloads, and a Bauhaus theme foundation.

[![CI](https://github.com/RyuVault/kyonime/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/RyuVault/kyonime/actions/workflows/ci.yml)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](/LICENSE)

</div>

## Status

Stage 1 foundation: KYONIME rebrand, `app.kyonime.anime` applicationId, adaptive/monochrome launcher icon, and the Bauhaus theme tokens. Screen restyling, APK release, and release signing are not done yet. See [`kyonime-build-log.md`](./kyonime-build-log.md).

## Build

Requires JDK 17 and Android SDK 36.

```bash
./gradlew :app:assembleDebug
```

The debug build does not need Firebase, Google Drive, or any release signing secrets. Telemetry and the in-app updater stay off unless `-Pinclude-telemetry` / `-Penable-updater` are passed with their own configuration.

## Theme foundation

| Token | Value |
|---|---|
| Red | `#D62828` |
| Yellow | `#F4C300` |
| Blue | `#1F4E9C` |
| Cream | `#F2EBDD` |
| Ink | `#111111` |

Jost (SIL OFL 1.1, see `licenses/Jost-OFL.txt`), 0 dp corner radius, 2 dp borders. Palette lives in `BauhausColorScheme.kt` and `KyonimeTypography`, mapped to `AppTheme.DEFAULT`.

## Lineage and license

KYONIME is a fork of [Anikku](https://github.com/komikku-app/anikku), which is based on [Aniyomi](https://github.com/aniyomiorg/aniyomi) and [Mihon](https://github.com/mihonapp/mihon) / Tachiyomi. Git history from the upstream project is preserved.

**License: GNU General Public License v3.0** (see [`LICENSE`](./LICENSE)). Upstream Anikku relicensed to GPL-3.0 on 28 December 2026; earlier Apache-2.0 license text is kept in `licenses/Apache-2.0.txt` for attribution of the code that was distributed under it. KYONIME is distributed under GPL-3.0 as a whole.

Anime-only scope, no manga or novel features.
