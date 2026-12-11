# Déngé ☕

<p align="center">
  <b>A lightweight, privacy-first, and completely ad-free music streaming client for Android.</b>
  <br />
  <sub><code>android</code> &nbsp;•&nbsp; <code>kotlin</code> &nbsp;•&nbsp; <code>jetpack-compose</code> &nbsp;•&nbsp; <code>music-player</code> &nbsp;•&nbsp; <code>innertube</code> &nbsp;•&nbsp; <code>ad-free</code></sub>
</p>

<p align="center">
  <a href="https://github.com/masrigaa/Denge-MusicApp/releases/latest">
    <img src="https://img.shields.io/github/v/release/masrigaa/Denge-MusicApp?color=8D6E63&label=Latest%20Release&style=for-the-badge&logo=github" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-12%2B-3E322E?style=for-the-badge&logo=android" alt="Android 12+" />
  <img src="https://img.shields.io/badge/Kotlin-2.0%2B-7F52FF?style=for-the-badge&logo=kotlin" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-1.7%2B-4285F4?style=for-the-badge&logo=jetpackcompose" alt="Compose" />
  <img src="https://img.shields.io/badge/Ad--Free-100%25-2E7D32?style=for-the-badge" alt="Ad-Free" />
</p>

<p align="center">
  <a href="https://github.com/masrigaa/Denge-MusicApp/releases/latest/download/Denge.apk">
    <img src="https://img.shields.io/badge/📥_Download_APK-Direct_Download-8D6E63?style=for-the-badge&logo=android&logoColor=white" height="42" alt="Download APK" />
  </a>
  &nbsp;
  <a href="https://github.com/masrigaa/Denge-MusicApp/releases">
    <img src="https://img.shields.io/badge/View_All_Releases-Changelog-3E322E?style=for-the-badge&logo=github" height="42" alt="All Releases" />
  </a>
</p>

---

## 📸 Screenshots Showcase

### 🌟 Core Experience & Navigation (9 Screens)
<p align="center">
  <img src="./docs/screenshots/01_get_started.jpg" width="28%" alt="Get Started / Onboarding" />
  &nbsp;
  <img src="./docs/screenshots/02_home.jpg" width="28%" alt="Home Screen" />
  &nbsp;
  <img src="./docs/screenshots/03_search.jpg" width="28%" alt="Search Screen" />
</p>
<p align="center">
  <sub><i>1. Get Started &nbsp;•&nbsp; 2. Home Feed &nbsp;•&nbsp; 3. Search & Genres</i></sub>
</p>

<br />

<p align="center">
  <img src="./docs/screenshots/04_library.jpg" width="28%" alt="Library Screen" />
  &nbsp;
  <img src="./docs/screenshots/05_settings.jpg" width="28%" alt="Settings Screen" />
  &nbsp;
  <img src="./docs/screenshots/06_now_playing_1.jpg" width="28%" alt="Now Playing (Light Theme)" />
</p>
<p align="center">
  <sub><i>4. Library & Liked &nbsp;•&nbsp; 5. Settings &nbsp;•&nbsp; 6. Now Playing 1 (Light)</i></sub>
</p>

<br />

<p align="center">
  <img src="./docs/screenshots/07_now_playing_2.jpg" width="28%" alt="Now Playing (Dark Theme)" />
  &nbsp;
  <img src="./docs/screenshots/08_queue.jpg" width="28%" alt="Queue Bottom Sheet" />
  &nbsp;
  <img src="./docs/screenshots/09_lyrics_flip_card.jpg" width="28%" alt="Swipe Flip-Card Lyrics & Romaji" />
</p>
<p align="center">
  <sub><i>7. Now Playing 2 (Dark) &nbsp;•&nbsp; 8. Queue Sheet &nbsp;•&nbsp; 9. Swipe Flip-Card Lyrics & Romaji</i></sub>
</p>

<br />

### 🎨 HD Artwork Preview Modal (6 Styles)
<p align="center">
  <img src="./docs/screenshots/artwork_01.jpg" width="31%" alt="Artwork Preview 1 - DYNA MIND" />
  &nbsp;
  <img src="./docs/screenshots/artwork_02.jpg" width="31%" alt="Artwork Preview 2 - BALALAIKA" />
  &nbsp;
  <img src="./docs/screenshots/artwork_03.jpg" width="31%" alt="Artwork Preview 3 - Rokudenashi" />
</p>
<br />
<p align="center">
  <img src="./docs/screenshots/artwork_04.jpg" width="31%" alt="Artwork Preview 4 - Ado Vivarium" />
  &nbsp;
  <img src="./docs/screenshots/artwork_05.jpg" width="31%" alt="Artwork Preview 5 - Samuel Kim" />
  &nbsp;
  <img src="./docs/screenshots/artwork_06.jpg" width="31%" alt="Artwork Preview 6 - Sunflower" />
</p>
<p align="center">
  <sub><i>Full-cover HD artwork modal with one-tap inspection and quick share</i></sub>
</p>

---

## 🌟 Key Features

- **🚫 100% Ad-Free Streaming**  
  High-speed audio streaming with zero audio ads, sponsored interruptions, or video pauses.

- **🎧 True Background Playback**  
  Playback stays smooth and uninterrupted with the screen locked or while multitasking across other apps. Fully integrated with system media notifications, lock screen controls, and dynamic status bars.

- **☕ Dual Theme Engine (Brew & Bean & Warm Charcoal)**  
  Seamlessly switch between **Light (Brew & Bean)** warm latte aesthetic and **Dark (Warm Charcoal)** deep roasted ambiance with automatic system theme synchronization.

- **⏱️ Smart Sleep Timer, Playlists & Interactive Queue**  
  - **Continuous Queue Reordering**: Hold the drag handle (`≡`) to glide tracks smoothly across multiple positions in one continuous drag, and swipe-to-dismiss without losing your scroll position.
  - **Full Playlist Control**: Add or toggle-remove tracks directly from Now Playing, or manage tracks inside a spacious full-width Playlist bottom sheet in Library.
  - **Granular Sleep Timer**: Set custom duration from 5 to 120 minutes with a single slider, or toggle **"End of track"** mode to finish your current song before pausing.

- **🔒 Zero-Backend & Complete Privacy**  
  Runs entirely on your device. No Google account login required, no intermediary servers or tracking databases. Customize your listener profile name locally anytime.

- **📊 Smart Library & Monthly Reset Counter**  
  - **Your Top Plays**: Displays your top 2 most frequently played tracks with a real-time play counter that automatically resets on the 1st of each month.
  - **Liked Songs (♥)** & Custom Playlists stored safely on your local device.
  - Search history with instant recall and playback history.

- **🎤 Swipe Flip-Card Lyrics & Multi-Script Romaji**  
  Swipe left or right on the Now Playing artwork to flip smoothly to focused, time-synced lyrics powered by **LRCLIB** with automatic cover/remix title sanitization, **Kuromoji** Japanese Kanji/Kana Romaji (auto-released from RAM after conversion), Korean Hangul liaison, and Android ICU transliteration for other scripts. Includes quick **Romaji** & **Sync** toggles plus dedicated defaults in Settings.

- **💾 Offline Audio Cache & Network Resilience**  
  Tracks are keyed per video ID and quality (`customCacheKey`) inside a 150 MB rolling `SimpleCache`. Previously cached songs play offline even after cold-starting the app, backed by progressive retry backoff (`1s → 3s → 6s`) on transient drops.

- **🔋 1-Tap Unrestricted Battery**  
  Gentle one-time prompt and Settings status indicator to grant Unrestricted background battery in a single tap so Android won't pause playback when the screen is off.

- **🖼️ HD Video Thumbnail Cascade & Quick Share**  
  Automatically upgrades video thumbnails (`maxresdefault` → `sddefault` → `hqdefault`) while keeping `800×800` square album covers untouched. Tap the album art in Now Playing to inspect HD cover artwork and share the track link in one tap.

- **🏠 Redesigned Home Feed & Floating MiniPlayer**  
  Features a 2×2 **Recently Played** Quick Picks grid at the top, followed by **Your Top Plays**, **Because You Like**, and swipeable **Horizontal Genre Carousels**, all paired with a transparent floating **MiniPlayer** that dynamically lifts FABs and list spacing.

- **🚀 Continuous Single-Flight Scroll-to-Top**  
  Native frame-driven physics scrolling that glides smoothly from deep lists directly to the top without mid-flight stutters or abrupt jumps.

---

## 📱 Quick Installation Guide

1. **Download APK:**  
   👉 **[Download Latest `Denge.apk`](https://github.com/masrigaa/Denge-MusicApp/releases/latest/download/Denge.apk)**
2. **Install on Device:**  
   Open the downloaded `.apk` file. If prompted with an unknown sources prompt, select **"Allow from this source"**.
3. **Start Listening:**  
   Launch **Déngé**, pick your favorite genres or tracks, and enjoy unlimited music!

> 💡 **Background Playback Optimization Tip:**  
> Déngé includes a built-in **1-Tap Unrestricted Battery** prompt (also accessible anytime under **Settings → Background Battery**). On select OEMs (e.g., Xiaomi/Oppo/Vivo), you may additionally allow Autostart if aggressive battery management pauses playback.

---

## ⚙️ System Requirements

<div align="center">

| Specification | Minimum | Recommended |
|:---|:---:|:---:|
| **Operating System** | Android 12 (API 31) | Android 13, 14, 15, 16+ |
| **App Size** | ~38 MB | ~38 MB |
| **RAM** | 2 GB | 3 GB or more |
| **Storage (Audio Cache)** | 150 MB (LRU rolling) | 200 MB+ free space |
| **Network** | Wi-Fi / Cellular (Offline for cached tracks) | Stable connection |
| **Permissions** | Internet, Media Notification, Battery Exemption | No contacts/camera needed |

</div>

---

## 📚 Project Documentation

Explore technical architecture, design guidelines, and contribution rules in the [`docs/`](docs/) directory:

- 🏛️ [Architecture.md](docs/Architecture.md) — System architecture, data flow, and Koin dependency modules.
- 🎨 [Design.md](docs/Design.md) — UI/UX design guide and Warm Coffee "Brew & Bean" color tokens.
- 📋 [PRD.md](docs/PRD.md) — Product Requirements Document and feature specifications.
- 📏 [Rules.md](docs/Rules.md) — Code style guidelines, conventions, and contribution guardrails.
- 🗄️ [Schema.md](docs/Schema.md) — Room database schema, local entities, and data relations.

---

## ⚖️ Disclaimer

- **Educational Purpose**: Déngé is an open-source media player developed strictly for educational, research, and personal use.
- **Trademarks**: YouTube and YouTube Music are registered trademarks of Google LLC. This project is not affiliated with, sponsored by, or endorsed by Google LLC.
- **Fair Use**: This application does not host or distribute copyrighted audio files; all streams are resolved directly from public endpoints by the client device.
- **Open-Source Libraries**: Built with MIT and Apache-2.0 licensed libraries (including AndroidX Media3, Ktor, Room, Koin, Coil 3, and Atilika Kuromoji IPADIC), with synced lyrics powered by LRCLIB.

---

<p align="center">
  Crafted with ☕ by <b>Asla</b> &nbsp;•&nbsp; <i>Version 2.3.1 &nbsp;•&nbsp; Last Updated: December 2026</i>
</p>

