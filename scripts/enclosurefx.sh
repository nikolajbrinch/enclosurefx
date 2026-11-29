#!/bin/sh
# EnclosureFX Maven Wrapper entry point. Invoke with: sh scripts/enclosurefx.sh <command>
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"

if [ ! -f "./mvnw" ]; then
  echo "Missing Maven Wrapper at $ROOT/mvnw" >&2
  exit 1
fi

# A release supplies the SemVer explicitly; trunk uses its neutral default.
maven() {
  if [ -n "${ENCLOSUREFX_VERSION:-}" ]; then
    sh ./mvnw "-Drevision=$ENCLOSUREFX_VERSION" \
      "-Denclosurefx.commit=${ENCLOSUREFX_COMMIT:-local}" \
      "-Denclosurefx.build=${ENCLOSUREFX_BUILD_ID:-local}" "$@"
  else
    sh ./mvnw "$@"
  fi
}

# Native package versions cannot carry SemVer prerelease/build qualifiers.
if [ -n "${ENCLOSUREFX_VERSION:-}" ]; then
  PACKAGE_VERSION="${ENCLOSUREFX_PACKAGE_VERSION:-${ENCLOSUREFX_VERSION%%[-+]*}}"
else
  PACKAGE_VERSION="${ENCLOSUREFX_PACKAGE_VERSION:-0.1.0}"
fi
usage() {
  cat <<'USAGE'
Usage: sh scripts/enclosurefx.sh <command>

Commands:
  test       Run all unit tests
  build      Package all modules in the reactor, skipping tests
  verify     Clean build and run all tests
  run        Package app and dependencies in reactor, then launch JavaFX
  jlink      Package app and dependencies in reactor, then run jlink
  image-run  Launch the previously generated runtime image
  dmg        Build jlink image and package an unsigned macOS DMG
  msi        Build jlink image and package an unsigned Windows MSI
  linux-packages  Build jlink image and native Linux DEB and RPM packages

Requires JDK 27 and the Maven Wrapper (./mvnw). All commands run from
the repository root. No global Maven installation is required.
USAGE
}

case "${1:-}" in
  test)
    maven test
    ;;
  build)
    maven -DskipTests package
    ;;
  verify)
    maven clean verify
    ;;
  run)
    maven -pl enclosurefx-app -am -DskipTests package javafx:run
    ;;
  jlink)
    maven -pl enclosurefx-app -am -DskipTests package javafx:jlink
    ;;
  msi)
    case "$(uname -s)" in
      MINGW*|MSYS*|CYGWIN*) ;;
      *)
        echo "MSI packaging requires Windows (Git Bash/MSYS/Cygwin)." >&2
        exit 1
        ;;
    esac

    if [ -n "${JAVA_HOME:-}" ] && [ -f "$JAVA_HOME/bin/jpackage.exe" ]; then
      JPACKAGE="$JAVA_HOME/bin/jpackage.exe"
    elif command -v jpackage.exe >/dev/null 2>&1; then
      JPACKAGE=$(command -v jpackage.exe)
    else
      echo "jpackage.exe not found; use a Windows JDK 27 with jpackage." >&2
      exit 1
    fi

    # Use the same Maven Wrapper and modular runtime as all other platforms.
    sh "$0" jlink
    bash "./scripts/build-icons.sh" graphs
    ICON="./enclosurefx-app/target/generated-icons/graphs/EnclosureFX.ico"
    if [ ! -s "$ICON" ]; then
      echo "Windows ICO generation failed: $ICON" >&2
      exit 1
    fi
    DIST="./enclosurefx-app/target/dist"
    APP_NAME="EnclosureFX"
    UPGRADE_UUID="021E81C6-02C4-52ED-8049-FE9161B2A0BA"
    if [ "${ENCLOSUREFX_CHANNEL:-stable}" = "preview" ]; then
      APP_NAME="EnclosureFX Preview"
      UPGRADE_UUID="50305FA3-C0FD-5990-B803-3BA045925DB2"
    fi
    mkdir -p "$DIST"
    "$JPACKAGE" \
      --type msi \
      --name "$APP_NAME" \
      --icon "$ICON" \
      --app-version "$PACKAGE_VERSION" \
      --win-upgrade-uuid "$UPGRADE_UUID" \
      --runtime-image "./enclosurefx-app/target/enclosurefx" \
      --module org.enclosurefx.app/org.enclosurefx.app.EnclosureFxApplication \
      --java-options "--enable-native-access=javafx.graphics,com.sun.jna" \
      --win-menu \
      --win-shortcut \
      --dest "$DIST"

    if ! find "$DIST" -maxdepth 1 -type f -name '*.msi' -size +0c | grep -q .; then
      echo "Windows MSI was not produced in $DIST" >&2
      exit 1
    fi
    ;;
  dmg)
    if [ "$(uname -s)" != "Darwin" ]; then
      echo "DMG packaging requires macOS." >&2
      exit 1
    fi
    if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/jpackage" ]; then
      JPACKAGE="$JAVA_HOME/bin/jpackage"
    elif command -v jpackage >/dev/null 2>&1; then
      JPACKAGE=$(command -v jpackage)
    else
      echo "jpackage not found; use a JDK 27 installation with jpackage." >&2
      exit 1
    fi

    # Package the same modular runtime verified by the jlink and image-run commands.
    sh "$0" jlink
    ICON_VARIANT="${ENCLOSUREFX_ICON_VARIANT:-graphs}"
    bash "./scripts/build-icons.sh" "$ICON_VARIANT"
    ICON_DIR="./enclosurefx-app/target/generated-icons/$ICON_VARIANT"
    ICON="$ICON_DIR/EnclosureFX.icns"
    ASSETS="$ICON_DIR/native/Assets.car"
    if [ ! -s "$ICON" ] || [ ! -s "$ASSETS" ]; then
      echo "Missing compiled macOS icon assets (.icns or Assets.car) in $ICON_DIR" >&2
      exit 1
    fi

    APP_NAME="EnclosureFX"
    APP_ID="org.enclosurefx.app"
    if [ "${ENCLOSUREFX_CHANNEL:-stable}" = "preview" ]; then
      APP_NAME="EnclosureFX Preview"
      APP_ID="org.enclosurefx.preview"
    fi

    # jpackage --icon only installs the legacy .icns. Build the .app first,
    # then insert the native layered asset catalog and bundle icon metadata.
    APP_DIST="./enclosurefx-app/target/app-image"
    APP="$APP_DIST/$APP_NAME.app"
    mkdir -p "$APP_DIST" "./enclosurefx-app/target/dist"
    rm -rf "$APP"
    "$JPACKAGE" \
      --type app-image \
      --name "$APP_NAME" \
      --icon "$ICON" \
      --app-version "$PACKAGE_VERSION" \
      --mac-package-identifier "$APP_ID" \
      --runtime-image "./enclosurefx-app/target/enclosurefx" \
      --module org.enclosurefx.app/org.enclosurefx.app.EnclosureFxApplication \
      --java-options "--enable-native-access=javafx.graphics,com.sun.jna" \
      --java-options "-Dprism.maxTextureSize=16384" \
      --dest "$APP_DIST"

    test -d "$APP/Contents/Resources" || { echo "Missing packaged macOS application" >&2; exit 1; }
    cp "$ASSETS" "$APP/Contents/Resources/Assets.car"
    PLIST="$APP/Contents/Info.plist"
    test -f "$PLIST" || { echo "Missing packaged Info.plist" >&2; exit 1; }
    # actool's partial plist does not consistently include CFBundleIconName;
    # the app icon was compiled under this explicit, matching asset name.
    ICON_NAME=AppIcon
    /usr/libexec/PlistBuddy -c "Set :CFBundleIconName $ICON_NAME" "$PLIST" 2>/dev/null || \
      /usr/libexec/PlistBuddy -c "Add :CFBundleIconName string $ICON_NAME" "$PLIST"

    # Package the already-patched app so Assets.car survives in the DMG.
    "$JPACKAGE" \
      --type dmg \
      --name "$APP_NAME" \
      --app-image "$APP" \
      --dest "./enclosurefx-app/target/dist"
    ;;
  linux-packages)
    if [ "$(uname -s)" != "Linux" ]; then
      echo "DEB and RPM packaging requires Linux." >&2
      exit 1
    fi
    if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/jpackage" ]; then
      JPACKAGE="$JAVA_HOME/bin/jpackage"
    elif command -v jpackage >/dev/null 2>&1; then
      JPACKAGE=$(command -v jpackage)
    else
      echo "jpackage not found; use a Linux JDK 27 with jpackage." >&2
      exit 1
    fi
    for tool in dpkg-deb rpmbuild; do
      command -v "$tool" >/dev/null 2>&1 || {
        echo "$tool is required for native Linux packaging." >&2
        exit 1
      }
    done

    sh "$0" jlink
    bash "./scripts/build-icons.sh" graphs
    ICON="./enclosurefx-app/target/generated-icons/graphs/linux-icon.png"
    test -s "$ICON" || { echo "Missing Linux application icon: $ICON" >&2; exit 1; }

    APP_NAME="EnclosureFX"
    PACKAGE_NAME="enclosurefx"
    if [ "${ENCLOSUREFX_CHANNEL:-stable}" = "preview" ]; then
      APP_NAME="EnclosureFX Preview"
      PACKAGE_NAME="enclosurefx-preview"
    fi

    DIST="./enclosurefx-app/target/dist"
    mkdir -p "$DIST"
    for package_type in deb rpm; do
      "$JPACKAGE" \
        --type "$package_type" \
        --name "$APP_NAME" \
        --linux-package-name "$PACKAGE_NAME" \
        --linux-shortcut \
        --linux-app-category "Science" \
        --icon "$ICON" \
        --app-version "$PACKAGE_VERSION" \
        --runtime-image "./enclosurefx-app/target/enclosurefx" \
        --module org.enclosurefx.app/org.enclosurefx.app.EnclosureFxApplication \
        --java-options "--enable-native-access=javafx.graphics,com.sun.jna" \
        --dest "$DIST"

      if ! find "$DIST" -maxdepth 1 -type f -name "*.$package_type" -size +0c | grep -q .; then
        echo "Linux $package_type package was not produced in $DIST" >&2
        exit 1
      fi
    done
    ;;
  image-run)
    LAUNCHER="./enclosurefx-app/target/enclosurefx/bin/enclosurefx"
    if [ ! -f "$LAUNCHER" ]; then
      echo "Runtime image not found; run: sh scripts/enclosurefx.sh jlink" >&2
      exit 1
    fi
    exec "$LAUNCHER"
    ;;
  -h|--help|help)
    usage
    ;;
  *)
    usage >&2
    exit 2
    ;;
esac
