#!/usr/bin/env bash
# Descarga la app de demo que usan Maestro y Appium. La versión está fijada:
# si el archivo publicado cambia, la comprobación del SHA-256 detiene la ejecución.
set -euo pipefail
cd "$(dirname "$0")"

VERSION="2.3.0"
APK=".cache/mda-2.3.0-27.apk"
SHA256="bd3a3d6f2d50e076b2701ed2cc6a0ca82157b40a7033cf5be9f5d084b6591ec8"

mkdir -p .cache
if [ ! -f "$APK" ]; then
  curl -fsSL --retry 3 -o "$APK" \
    "https://github.com/saucelabs/my-demo-app-android/releases/download/$VERSION/$(basename "$APK")"
fi
echo "$SHA256  $APK" | sha256sum --check --quiet
