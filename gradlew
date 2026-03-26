#!/bin/sh

set -eu

BASE_DIR=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
PROPERTIES_FILE="$BASE_DIR/gradle/wrapper/gradle-wrapper.properties"
CACHE_DIR="$BASE_DIR/.gradle/wrapper/dists"

if [ ! -f "$PROPERTIES_FILE" ]; then
  echo "Missing $PROPERTIES_FILE" >&2
  exit 1
fi

distributionUrl=$(grep '^distributionUrl=' "$PROPERTIES_FILE" | cut -d= -f2- | sed 's#\\:#:#g')
distributionArchive=$(basename "$distributionUrl")
distributionName=$(basename "$distributionUrl" .zip)
distributionDirName=$(printf '%s' "$distributionName" | sed 's/-bin$//')
distributionDir="$CACHE_DIR/$distributionDirName"
zipFile="$CACHE_DIR/$distributionArchive"

if [ ! -x "$distributionDir"/bin/gradle ]; then
  mkdir -p "$CACHE_DIR"
  if [ ! -f "$zipFile" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fsSL "$distributionUrl" -o "$zipFile"
    elif command -v wget >/dev/null 2>&1; then
      wget -q "$distributionUrl" -O "$zipFile"
    else
      echo "Neither curl nor wget is available to download Gradle." >&2
      exit 1
    fi
  fi
  rm -rf "$distributionDir"
  unzip -q "$zipFile" -d "$CACHE_DIR"
fi

exec "$distributionDir"/bin/gradle "$@"
