#!/usr/bin/env bash
# Arranca el servidor de Appium, ejecuta los tests contra el emulador conectado y lo detiene.
#
# Requisitos: Java 17+, Maven, Appium con el driver uiautomator2 y un dispositivo visible en adb.
set -euo pipefail
cd "$(dirname "$0")/.."

mobile-tests/download_app.sh

mkdir -p appium-tests/target
appium --log appium-tests/target/appium.log --log-level error:info > /dev/null 2>&1 &
APPIUM_PID=$!
trap 'kill "$APPIUM_PID" 2>/dev/null || true' EXIT

# Espera a que el servidor acepte sesiones
curl -fsS --retry 30 --retry-delay 1 --retry-all-errors -o /dev/null http://127.0.0.1:4723/status

cd appium-tests
mvn -B test "$@"
