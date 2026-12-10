#!/usr/bin/env bash
set -euo pipefail
GRADLE_VERSION=8.9
TOOLS_DIR="${HOME}/.wrcpulse-tools"
GRADLE_HOME="${TOOLS_DIR}/gradle-${GRADLE_VERSION}"
GRADLE_BIN="${GRADLE_HOME}/gradle-${GRADLE_VERSION}/bin/gradle"
if [[ ! -x "$GRADLE_BIN" ]]; then
  mkdir -p "$TOOLS_DIR"
  curl -fL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "${TOOLS_DIR}/gradle-${GRADLE_VERSION}-bin.zip"
  unzip -oq "${TOOLS_DIR}/gradle-${GRADLE_VERSION}-bin.zip" -d "$GRADLE_HOME"
fi
"$GRADLE_BIN" --no-daemon :app:assembleDebug
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
