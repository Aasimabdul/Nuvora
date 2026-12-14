# Changelog

All notable changes to Nuvora are documented here. Versions before 1.0.0 were test releases; their highlights are retained below.

## 1.1.0 — UI/UX design upgrade

- **Glassmorphism / neomorphism design pass begins.** Added shared design tokens (`NuvoraTokens.kt`) so spacing, corner radii and component sizes stay consistent across every screen and theme palette.
- **Up Next queue sheet redesigned:** animated now-playing equalizer bars over the current track's artwork, elevated "lift" effect with a subtle scale while dragging rows, a friendly icon-led empty state, track-count subtitle in the header, and rounded rows with consistent spacing.
- Queue behaviour is unchanged: tap to play, long-press the handle to reorder, swipe to remove, clear upcoming — all provider-agnostic callbacks preserved.

## Unreleased

- **Playback recovery:** skip a failed Android queue item when a next track is available; retry a failed desktop stream once before reporting an error.
- **Desktop artwork reliability:** try alternate HTTPS artwork sizes before showing the fallback cover; add regression tests for URL selection.
- **Linux diagnostics:** add a terminal/log collection checklist for investigating blank windows and WebKitGTK/compositor failures. This is diagnostic guidance, not a confirmed root-cause fix.
- **Release validation:** Windows and Linux desktop packages and the Android APK must pass CI before publishing v1.1.1. Long-session playback and real-device performance measurements remain manual validation items.

- **UI responsiveness:** reduce playback progress polling frequency while paused and during playback to avoid unnecessary frequent UI state updates.
- **Tab navigation:** directional slide-and-fade transitions between existing screens, with a subtle selected navigation icon scale animation.
- **Validation note:** Android CI build is in progress; device-level frame timing and playback regression checks are still required before claiming measured performance gains.

- Updated the Android launcher icon to the Nuvora N mark with cyan-to-blue styling and subtle music-wave details.
- Expanded the README with the current feature list, provider-by-provider capabilities, playback architecture, limitations, install/build instructions and troubleshooting details.
- Screenshots are intentionally not included yet; add real app screenshots after they are provided and verified.

## 1.0.0

First stable version name in the current Gradle configuration. The app includes features developed across the 0.x series:

- Search across YouTube Music, Audius and JioSaavn with a source selector, Songs and Playlists search tabs, and support for pasted/shared YouTube or YouTube Music links.
- Media3 player with floating mini-player, Now Playing screen, seek bar, shuffle, repeat, playback speed and background playback with notification and lock-screen controls where supported.
- Up Next queue sheet with tap-to-play, reorder, swipe-to-remove, Play next and Add to queue.
- Favourites, recently played, play counts, local playlists and best-effort import of public YouTube Music and JioSaavn playlists.
- Sleep timer (presets and custom 1 to 720 minutes), equalizer presets, custom five-band levels and saved user presets.
- Multiple themes including AMOLED Black, Pearl Light and Material You Dynamic colour on Android 12+.
- Downloads for source responses that provide a usable downloadable audio URL, plus separate artwork downloads where supported.
- Back navigation returns to Home first; short transitions between main screens.
- Startup hardening: notification permission prompting and MediaSession binding are deferred until the first screen is shown.

## 0.x history

- **0.5.7**: startup stability fixes, Home discovery rendering, thumbnail parsing and fallbacks, persistent library metadata.
- **0.5.5**: compact Home, updated wordmark, provider icons in the source selector, larger mini-player.
- **0.5.4**: Audius trending endpoint, infinite scroll, pull-to-refresh, loading skeletons, state kept across rotation.
- **0.4.0**: initial best-effort in-app YouTube Music audio playback integration through NewPipe Extractor.
