# Third-party components bundled with MediaGrab

MediaGrab ships the following programs unmodified. Each one runs as a separate
program; MediaGrab only calls it.

| Component | License | Source |
|---|---|---|
| **yt-dlp** | The Unlicense (public domain): `Unlicense-yt-dlp.txt` | https://github.com/yt-dlp/yt-dlp |
| **FFmpeg / FFprobe** (Windows: gyan.dev "essentials" build; macOS: static build) | GNU GPL v3 (built with `--enable-gpl --enable-version3`): `GPL-3.0-ffmpeg.txt` | https://ffmpeg.org/download.html · Windows build: https://www.gyan.dev/ffmpeg/builds/ |
| **FlatLaf** | Apache License 2.0: `Apache-2.0-FlatLaf.txt` | https://github.com/JFormDesigner/FlatLaf |
| **Java runtime** (bundled by jpackage) | GPL v2 with Classpath Exception | https://adoptium.net |

The complete corresponding source code for the FFmpeg binaries is available
from the links above. Per GPL v3 §6, the MediaGrab maintainers will also
provide it on request.

## Usage notice

MediaGrab is a tool for downloading media that you have the right to download,
such as your own uploads, Creative Commons material, or public-domain works.
You are responsible for complying with copyright law and the terms of service
of the sites you use it with.
