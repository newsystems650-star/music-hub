# MusicHub (Android)

A modern, high-fidelity Android music downloader and player built with Kotlin and Jetpack Compose.

## Features

- **Offline Music Downloader & Streamer**:
  - Discover curated high-quality tracks across Synthwave, Lofi Chill, Cyberpunk, Acoustic, and Electronic genres.
  - Direct URL audio downloader for downloading web MP3/WAV/audio streams directly into your offline library.
  - Authentic offline audio playback powered by real 16-bit PCM WAV audio synthesis and cache storage.
  - Download manager with real-time download progress, bitrate indicators, and offline storage management.

- **Full-Featured Audio Player**:
  - Background audio playback powered by Android `MediaPlayer`.
  - Real-time animated audio visualizer spectrum dancing to track tempo and amplitude.
  - Scrubbable seek bar with current elapsed and remaining time.
  - Repeat modes (Off, All, One) and Shuffle toggle.
  - Variable playback speed controls (0.75x, 1.0x, 1.25x, 1.5x) and master volume slider.
  - Persistent bottom MiniPlayer with instant expand to full Now Playing sheet.

- **Audio Equalizer & Sound Enhancements**:
  - 5-Band Graphic Equalizer (60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz) with individual dB sliders.
  - Sound presets (Flat, Bass Boost, Electronic, Rock, Vocal Boost, Lofi Chill, Acoustic).
  - Deep Bass Boost and 3D Virtualizer / Surround acoustic enhancers.

- **Playlists & Library Organization**:
  - Custom playlist creation, track addition, deletion, and quick play.
  - Segmented library view (All Songs, Offline Downloaded, Favorites).
  - Offline storage stats with one-tap "Play All".

## Architecture & Tech Stack

- **UI Framework**: Jetpack Compose & Material Design 3 (M3).
- **Language**: Kotlin 2.2 with Android Gradle Plugin 9.1.
- **Image Loading**: Coil Compose.
- **Audio Engine**: Android `MediaPlayer` & custom audio PCM synthesis engine.
- **Design**: Immersive dark neon music theme with adaptive app icon and hero visuals.
