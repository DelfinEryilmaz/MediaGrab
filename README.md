# MediaGrab

MediaGrab is a modern, cross-platform desktop application built in Java that allows users to download high-quality MP3 and MP4 files from YouTube. It leverages the power of `yt-dlp` for media extraction and provides a clean, responsive GUI using Java Swing and FlatLaf.

## 🚀 Features

* **Multithreaded Downloads**: Utilizes a fixed thread pool based on the user's CPU cores to handle multiple downloads efficiently without freezing the UI.
* **Real-time Progress Tracking**: Features a dynamic progress bar and a live terminal log to track download status, speed, and ETA.
* **Automatic Updates**: Checks for and applies `yt-dlp` updates on startup to ensure compatibility with the latest YouTube changes.
* **Cross-Platform Support**: Automatically detects and uses the correct binary for Windows and macOS.
* **Persistent Settings**: Remembers your preferred download directory between sessions using the Java Preferences API.
* **Modern UI**: Styled with **FlatLaf** for a professional, dark-themed look and feel.

## ⬇️ Download

Get the installer for Windows or macOS from the [latest release](https://github.com/DelfinEryilmaz/MediaGrab/releases/latest). No Java install needed: the runtime, yt-dlp and FFmpeg are bundled.

## 📦 Building installers

* **Locally:** `bash scripts/build.sh` creates a runnable app folder in `dist/`. Use `bash scripts/build.sh exe` (needs WiX) or `bash scripts/build.sh dmg` (on macOS) for installers.
* **Releases:** pushing a tag such as `v1.0.0` runs `.github/workflows/release.yml`, which builds the Windows and macOS installers and attaches them to a GitHub Release.
* **Website:** the landing page lives in `docs/`. Enable GitHub Pages with source "main branch / docs".

Per-user data (the self-updating yt-dlp copy and the optional `cookies.txt`) is stored in `%APPDATA%\MediaGrab` on Windows and in `~/Library/Application Support/MediaGrab` on macOS.

## 🛠️ Architecture

The project follows a modular design to separate concerns:
* **`MediaGrabGUI`**: The view layer, managing the GridBagLayout interface and user interactions.
* **`DownloadManager`**: The controller layer, managing the `ExecutorService` thread pool and `SwingWorker` tasks.
* **`Downloader`**: The logic layer, responsible for process execution, command-line arguments, and `yt-dlp` communication.

## 📋 Prerequisites

To run this project, you need:
* **Java JDK 17** or higher.
* **FFmpeg**: Required for merging video and audio streams for MP4 downloads. Ensure `ffmpeg` and `ffprobe` are placed in the `lib` folder corresponding to your OS.
* **FlatLaf Library**: Include `flatlaf-3.7.jar` in your project's classpath.

## 📂 Project Structure

```text
MediaGrab/
├── lib/
│   ├── windows/           # yt-dlp.exe, ffmpeg.exe
│   ├── mac/               # yt-dlp_macos, ffmpeg
│   └── flatlaf-3.7.jar    # UI Look and Feel library
├── src/
│   ├── Main.java          # Entry point
│   ├── MediaGrabGUI.java  # Swing Interface
│   ├── DownloadManager.java# Thread and Process Management
│   └── Downloader.java    # yt-dlp logic
└── README.md
```

## 🔧 Installation & Setup

1. **Clone the repository**:
   ```bash
   git clone [https://github.com/DelfinEryilmaz/MediaGrab.git](https://github.com/DelfinEryilmaz/MediaGrab.git)

2. **Add Dependencies**: Add the flatlaf-3.7.jar to your IDE's referenced libraries or classpath.

3. **Binaries**: Ensure the lib folder contains the necessary yt-dlp and ffmpeg binaries for your operating system.

4. **Run**: Execute the Main.java class.