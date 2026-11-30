# Midnight

A dark, purple-and-blue Android music player built with Kotlin and Jetpack Compose.

## Current starter features
- Midnight AMOLED-inspired interface
- Scans local device audio with permission
- Lists tracks from Android MediaStore
- Plays, pauses and skips local tracks using AndroidX Media3 ExoPlayer

## Build
Open this repository in Android Studio (JDK 17, Android SDK 35), let Gradle sync, then run the `:app` configuration.

## Upstream project and licensing
This project is intended to be developed from the OpenTune Android music-player project by justshivv:
https://github.com/justshivv/Opentune

OpenTune is licensed under GPL-3.0. This repository includes the GPL-3.0 license text. This initial commit is a new Midnight Android starter and does not yet contain the upstream OpenTune source tree. When upstream code is incorporated, retain its copyright notices, mark modifications, and provide the corresponding source as required by GPL-3.0.

## Status
Early development starter. Not yet a complete OpenTune port; background playback service, media-session notification, artwork, playlists, lyrics, streaming integrations, and release automation remain to be implemented.
