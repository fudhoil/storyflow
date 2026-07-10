# Storyflow

A modern Wattpad-style reading app for Android — cleaner, faster, and distraction-free.

## What makes it better than Wattpad

- **No ads or social clutter** — focused reading experience
- **Beautiful reader** — adjustable font size, line spacing, margins
- **4 reading themes** — Light, Dark, Sepia, OLED Black
- **Personal library** — favorites, reading progress, continue reading
- **Offline downloads** — save chapters for reading without network
- **Reading time estimates** — know how long each chapter takes
- **Immersive mode** — tap to show/hide chrome while reading

## Architecture

```
storyflow/
├── backend/     # Node.js REST API (wattpad-scraper)
└── android/     # Kotlin + Jetpack Compose app
```

The Android app talks to the local API server, which wraps the unofficial [wattpad-scraper](https://github.com/gauhsoj/wattpad-scraper) npm package.

> **Note:** This uses unofficial scraping. Wattpad may change their site structure; respect authors and terms of use.

## Quick start

### 1. Start the API server

```bash
cd backend
npm install
npm start
```

API runs at `http://localhost:3847`

Endpoints:
- `GET /api/search?q=query`
- `GET /api/story?url=<wattpad-story-url>`
- `GET /api/chapter?url=<wattpad-chapter-url>`

### 2. Open Android app

1. Install [Android Studio](https://developer.android.com/studio)
2. Open the `android/` folder
3. Sync Gradle and run on emulator or device

**Emulator API URL:** The app defaults to `http://10.0.2.2:3847` (Android emulator → host machine).

**Physical device (local):** Change the server URL in Settings to your computer's LAN IP, e.g. `http://192.168.1.10:3847`.

### 3. Deploy API to production

| Platform | Guide |
|----------|-------|
| **Fly.io** | [backend/DEPLOY-FLY.md](backend/DEPLOY-FLY.md) — recommended for SEA (`sin` region) |
| **Railway** | [backend/DEPLOY.md](backend/DEPLOY.md) |

Summary (Fly.io):

```bash
cd backend
fly auth login
fly launch --no-deploy --copy-config --name storyflow-api-fudhoil --region sin
fly deploy
```

Then set the Android app **Settings → API URL** to `https://storyflow-api-fudhoil.fly.dev`.

## Requirements

- Node.js 18+
- Android Studio Ladybug or newer
- JDK 17
