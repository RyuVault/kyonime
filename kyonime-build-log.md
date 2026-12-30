# KYONIME Build Log — Stage 1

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
