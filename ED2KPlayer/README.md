# ED2K Player (Android 15)

A Kotlin + Jetpack Compose Android app.

## Current build scope

- Parse standard `ed2k://|file|name|size|MD4|/` links and display filename, size, and ED2K MD4.
- Open a browser search for candidate BitTorrent resources using the parsed filename and exact byte size.
- Accept a pasted `magnet:` link and parse its BitTorrent v1 `btih` info hash (40-character hex or 32-character Base32).
- Select and play local video files using Android's system document picker and Media3.

## Important limitations

An ED2K MD4 hash cannot be mathematically converted into a BitTorrent info hash. The search button finds *candidates* by filename and size; search results are not proof that the content is identical. Verify the source and file contents before relying on a match.

This build does **not** connect to the eD2K/eMule network, automatically crawl torrent indexes, download either protocol, verify cross-network file identity, or play while downloading. A magnet hash parser is not a torrent downloader.

## Build

The repository workflow `.github/workflows/ed2kplayer-android.yml` builds a debug APK with Android SDK 35 and uploads it as a GitHub Actions artifact.
