#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VARIANT="${1:-graphs}"
if [[ "$VARIANT" != "graphs" ]]; then
  echo "Only the graphs icon is supported: build-icons.sh [graphs]" >&2
  exit 2
fi
SOURCES="$ROOT/enclosurefx-app/src/main/packaging/icons"
BACKGROUND="$SOURCES/background-graphs.png"
FOREGROUND="$SOURCES/foreground.png"
OUT="$ROOT/enclosurefx-app/target/generated-icons/$VARIANT"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"

if [[ ! -f "$BACKGROUND" || ! -f "$FOREGROUND" ]]; then
  echo "Missing layered icon source files:" >&2
  echo "  $BACKGROUND" >&2
  echo "  $FOREGROUND" >&2
  echo "Use the original high-resolution icon layers; output is resized during packaging." >&2
  exit 1
fi

"$JAVA" "$ROOT/scripts/icon-build/BuildIcons.java" "$BACKGROUND" "$FOREGROUND" "$OUT"
# Icon Composer expects the layer artwork beneath the .icon/Assets directory.
mkdir -p "$OUT/AppIcon.icon/Assets"
mv "$OUT/AppIcon.icon/background-graphs.png" "$OUT/AppIcon.icon/Assets/background-graphs.png"
mv "$OUT/AppIcon.icon/foreground.png" "$OUT/AppIcon.icon/Assets/foreground.png"
cp "$ROOT/enclosurefx-app/src/main/packaging/macos/EnclosureFX.icon/icon.json" "$OUT/AppIcon.icon/icon.json"

if [[ "$(uname -s)" == "Darwin" ]]; then
  command -v xcodebuild >/dev/null || { echo "Full Xcode 26+ is required for layered app icons" >&2; exit 1; }
  command -v xcrun >/dev/null || { echo "xcrun is required for layered app icons" >&2; exit 1; }
  command -v iconutil >/dev/null || { echo "iconutil is required for the legacy .icns fallback" >&2; exit 1; }

  # Capture the complete output before parsing. Closing a pipe early can cause
  # xcodebuild to crash with NSFileHandleOperationException (broken pipe).
  XCODE_VERSION_OUTPUT="$(xcodebuild -version)"
  XCODE_VERSION="$(awk '/^Xcode / {print $2}' <<< "$XCODE_VERSION_OUTPUT")"
  XCODE_MAJOR="${XCODE_VERSION%%.*}"
  if [[ ! "$XCODE_MAJOR" =~ ^[0-9]+$ ]] || (( XCODE_MAJOR < 26 )); then
    echo "Layered icon compilation requires Xcode 26 or newer, found: $(xcodebuild -version)" >&2
    exit 1
  fi
  echo "Compiling layered icon with Xcode $XCODE_VERSION at $(xcrun --find actool)"

  mkdir -p "$OUT/native"
  # actool needs both the .xcassets catalog and its sibling .icon package.
  xcrun actool "$OUT/Assets.xcassets" "$OUT/AppIcon.icon" \
    --app-icon AppIcon \
    --compile "$OUT/native" \
    --output-partial-info-plist "$OUT/native/icon-info.plist" \
    --target-device mac \
    --minimum-deployment-target 14.0 \
    --platform macosx

  if [[ ! -s "$OUT/native/Assets.car" ]]; then
    echo "Xcode actool did not produce Assets.car; verify the .icon source and Xcode selection" >&2
    exit 1
  fi

  # Some Xcode 26+ versions do not emit a compatibility .icns.
  # Build it from our conventional iconset when absent.
  if [[ -s "$OUT/native/EnclosureFX.icns" ]]; then
    cp "$OUT/native/EnclosureFX.icns" "$OUT/EnclosureFX.icns"
  else
    iconutil -c icns "$OUT/EnclosureFX.iconset" -o "$OUT/EnclosureFX.icns"
  fi
  test -s "$OUT/EnclosureFX.icns" || { echo "Missing legacy EnclosureFX.icns" >&2; exit 1; }
  echo "Generated native Assets.car and legacy EnclosureFX.icns in $OUT"
fi
echo "Generated icons in $OUT"
