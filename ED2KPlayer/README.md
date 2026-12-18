# ED2K Player (Android 15)

A Kotlin + Jetpack Compose Android app.

## Current build scope

- Parse standard `ed2k://|file|name|size|MD4|/` links.
- Display the file name, byte size, and MD4 hash.
- Select and play local video files using Android's system document picker and Media3.

## Not implemented yet

This initial build does **not** connect to the eD2K/eMule network. Source discovery, peer connections, chunk scheduling, MD4/AICH integrity verification, resumable downloading, and download-while-playing are not implemented. An ED2K link is a file reference, not a direct HTTP media URL.

## Build

The repository workflow `.github/workflows/ed2kplayer-android.yml` builds a debug APK with Android SDK 35 and uploads it as a GitHub Actions artifact.
