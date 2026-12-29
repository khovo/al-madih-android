# Al-Madih (አል-ማዲህ)

Android app for Amharic menzuma and neshida.

This app is a modified version of
[LastWave-Native](https://github.com/Clash-Projects/LastWave-Native) by the
LastWave authors, starting from their release 5.5.0 and changed from
2026-12-29 on. It is free software under the **GNU GPL v3** (see `LICENSE`).
Their README is kept in `README.upstream.md`.

The name "Al-Madih" and the Al-Madih logo are not part of the GPL licence.

The plan is in `docs/ANDROID-ARCHITECTURE.md`.

## Changes so far
- Own application id, name and icon.
- No crash reporting, update check, lyrics upload or lookup on the upstream
  project's server, and no donate prompt.
- The app opens on its own screen with only the approved menzuma and neshida,
  with no publisher names or categories
  (from the Al-Madih server's list). Radio, mixes, autoplay of similar songs,
  links to other services, Android Auto browsing and assistant search are off.
- Their GitHub workflows are replaced by `.github/workflows/apk.yml`.

## Build
`./gradlew :app:assembleRelease -PminSdk=24` with a signing key
(`RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`,
`RELEASE_KEY_PASSWORD`).
