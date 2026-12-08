#!/usr/bin/env bash
# Builds MediaGrab into a self-contained app (bundled Java runtime + yt-dlp + ffmpeg).
#
# Usage:  scripts/build.sh [app-image|exe|msi|dmg|pkg]
#   default: app-image (a folder you can zip; needs no extra tools)
#   exe/msi need the WiX Toolset on Windows; dmg/pkg must run on macOS.
#
# Output lands in dist/.
set -euo pipefail

VERSION="${APP_VERSION:-1.0.0}"
TYPE="${1:-app-image}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*|Windows_NT) PLATFORM=windows; ICON=assets/icon.ico ;;
  Darwin)                          PLATFORM=mac;     ICON=assets/icon.icns ;;
  *) echo "Unsupported build platform: $(uname -s)" >&2; exit 1 ;;
esac

BUILD=build
INPUT="$BUILD/input"
rm -rf "$BUILD" dist
mkdir -p "$BUILD/classes" "$INPUT/lib" dist

echo "==> Compiling"
javac --release 17 -encoding UTF-8 -d "$BUILD/classes" -cp lib/flatlaf-3.7.jar src/*.java

echo "==> Packaging jar"
cat > "$BUILD/manifest.txt" <<EOF
Main-Class: Main
Class-Path: flatlaf-3.7.jar
EOF
jar --create --file "$INPUT/MediaGrab.jar" --manifest "$BUILD/manifest.txt" -C "$BUILD/classes" .
cp lib/flatlaf-3.7.jar "$INPUT/"

# Only this platform's binaries; never the cookies file.
cp -R "lib/$PLATFORM" "$INPUT/lib/$PLATFORM"
cp -R LICENSES "$INPUT/LICENSES" 2>/dev/null || true
if [ "$PLATFORM" = mac ]; then chmod +x "$INPUT/lib/mac/"*; fi

ICON_ARGS=()
if [ -f "$ICON" ]; then ICON_ARGS=(--icon "$ICON"); fi

PLATFORM_ARGS=()
if [ "$PLATFORM" = windows ] && [ "$TYPE" != app-image ]; then
  PLATFORM_ARGS=(--win-menu --win-shortcut --win-dir-chooser --win-per-user-install
                 --win-upgrade-uuid 5b1f6a3e-8c2d-4f7a-9e0b-6d4c3a2b1f00)
fi

echo "==> jpackage ($TYPE)"
jpackage \
  --type "$TYPE" \
  --name MediaGrab \
  --app-version "$VERSION" \
  --vendor "MediaGrab" \
  --description "Download MP3 and MP4 files with yt-dlp" \
  --input "$INPUT" \
  --main-jar MediaGrab.jar \
  --main-class Main \
  --add-modules java.desktop,java.prefs,java.logging \
  --jlink-options "--strip-debug --no-man-pages --no-header-files" \
  --dest dist \
  ${ICON_ARGS[@]+"${ICON_ARGS[@]}"} ${PLATFORM_ARGS[@]+"${PLATFORM_ARGS[@]}"}

echo "==> Done:"
ls -la dist
