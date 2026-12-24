#!/usr/bin/env bash
# Instala la app de demo en el emulador (o móvil) conectado y ejecuta los flujos de Maestro.
#
# Uso:  mobile-tests/run.sh [flows|known-bugs|all]     (por defecto: flows)
#   flows       flujos normales
#   known-bugs  flujos de bugs conocidos (fallan a propósito)
#   all         ambos; solo los normales deciden el resultado
# Requisitos: adb con un dispositivo conectado, Maestro CLI y Java 17+.
# Resultado: reports/maestro/<suite>.xml (JUnit) y reports/maestro/<suite>/ (capturas y registros).
set -euo pipefail
cd "$(dirname "$0")/.."

SUITE="${1:-flows}"
APP_VERSION="2.3.0"
APK_NAME="mda-2.3.0-27.apk"
APK_SHA256="bd3a3d6f2d50e076b2701ed2cc6a0ca82157b40a7033cf5be9f5d084b6591ec8"
APK="mobile-tests/.cache/$APK_NAME"
OUT="reports/maestro"

export MAESTRO_CLI_NO_ANALYTICS=1

mkdir -p "$(dirname "$APK")" "$OUT"
if [ ! -f "$APK" ]; then
  curl -fsSL --retry 3 -o "$APK" \
    "https://github.com/saucelabs/my-demo-app-android/releases/download/$APP_VERSION/$APK_NAME"
fi
# La versión está fijada: si el archivo publicado cambia, la ejecución se detiene aquí
echo "$APK_SHA256  $APK" | sha256sum --check --quiet

run_suite() {
  maestro test "mobile-tests/maestro/$1" \
    --format junit --output "$OUT/$1.xml" \
    --test-output-dir "$OUT/$1"
}

adb install -r "$APK"

if [ "$SUITE" = "all" ]; then
  status=0
  run_suite flows || status=$?
  run_suite known-bugs || echo "Los bugs conocidos siguen reproduciéndose (esperado)."
  exit "$status"
fi
run_suite "$SUITE"
