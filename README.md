# Al-Madih (አል-ማዲህ)

## አማርኛ

አል-ማዲህ የአማርኛ መንዙማ እና ነሺዳ የ Android app ነው።

**ለማውረድ፦** <https://github.com/khovo/al-madih-android/releases>
ከላይ ያለውን አዲሱን release ከፍተው የ `.apk` ፋይሉን ያውርዱ። Android ሲጠይቅ "ከዚህ ምንጭ መጫን ፍቀድ" ይበሉ።

**ምንጭ ኮድ፦** ይህ repository ራሱ ነው።

**ፈቃድ፦** ይህ app የ [LastWave-Native](https://github.com/Clash-Projects/LastWave-Native)
(በ LastWave ደራሲዎች፣ ስሪት 5.5.0) የተሻሻለ ነው፤ ለስራቸው እናመሰግናለን። ነፃ software ሲሆን
ፈቃዱ **GNU GPL v3** ነው (`LICENSE` ይመልከቱ)። ምንም ዋስትና የለውም።

**"Al-Madih" (አል-ማዲህ) የሚለው ስም እና logo የተጠበቁ ናቸው፤** በ GPL ፈቃድ ውስጥ አይካተቱም።
የተሻሻለ ቅጂ የሚያሰራጭ ሰው ሌላ ስምና logo መጠቀም አለበት።

## English

Al-Madih is an Android app for Amharic menzuma and neshida.

**Download:** <https://github.com/khovo/al-madih-android/releases>
Open the newest release at the top and download the `.apk` file. Allow "install from this source" when Android asks.

**Source code:** this repository.

**Licence and credit:** Al-Madih is a modified version of
[LastWave-Native](https://github.com/Clash-Projects/LastWave-Native) by the LastWave authors,
starting from their release 5.5.0 and changed from 2026-12-29 on. It is free software under
the **GNU GPL v3** (see `LICENSE`), without any warranty. Their README is kept in `README.upstream.md`.

**The name "Al-Madih" (አል-ማዲህ) and the Al-Madih logo are reserved.** They are not part of the
GPL licence; anyone distributing a modified copy must use a different name and logo.

## Changes from LastWave

- Own application id, name and icon.
- No crash reporting, lyrics upload or lookup on the upstream project's server,
  and no donate or support prompt.
- In-app updates come only from this repository's releases. Once a day the app sends a random
  install number and its version, to count how many phones use it.
- The app shows only approved menzuma and neshida, with no publisher names as categories.
  Radio, mixes, autoplay of similar tracks, links to other services, Android Auto browsing and
  assistant search are off.
- Their GitHub workflows are replaced by `.github/workflows/apk.yml`.

## Build

`./gradlew :app:assembleRelease -PminSdk=24` with your own signing key
(`RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`).
