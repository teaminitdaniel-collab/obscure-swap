#!/usr/bin/env bash
# build-macos-linux.sh
# Downloads a local Gradle and builds the plugin without requiring any prior install.
set -euo pipefail

GRADLE_VERSION="8.10.2"
ZIP_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
TMP_DIR="$(pwd)/.gradle-tmp"

mkdir -p "$TMP_DIR"
cd "$TMP_DIR"

echo "Downloading Gradle ${GRADLE_VERSION} ..."
curl -L -o gradle.zip "$ZIP_URL"

echo "Unzipping ..."
unzip -q -o gradle.zip

cd - >/dev/null

GRADLE_BIN="${TMP_DIR}/gradle-${GRADLE_VERSION}/bin/gradle"
echo "Running Gradle build ..."
"$GRADLE_BIN" build

echo
echo "Build complete. Check build/libs for the JAR."