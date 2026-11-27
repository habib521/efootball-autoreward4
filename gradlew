#!/usr/bin/env sh
# GitHub Actions workflow installs Gradle and invokes `gradle assembleDebug`.
# For local builds, use Android Studio's Gradle integration.
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
fi
echo "Gradle is not installed. Open this project in Android Studio to build." >&2
exit 1
