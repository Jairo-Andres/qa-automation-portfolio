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
APK="mobile-tests/.cache/mda-2.3.0-27.apk"
OUT="reports/maestro"

export MAESTRO_CLI_NO_ANALYTICS=1

mkdir -p "$OUT"
mobile-tests/download_app.sh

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
