#!/bin/sh
set -eu
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WRAPPER_DIR="$ROOT/.mvn/wrapper"
mkdir -p "$WRAPPER_DIR"
URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"
if [ -f "$WRAPPER_DIR/maven-wrapper.properties" ]; then
  LINE=$(grep '^wrapperUrl=' "$WRAPPER_DIR/maven-wrapper.properties" | head -1 || true)
  if [ -n "$LINE" ]; then
    URL="${LINE#wrapperUrl=}"
  fi
fi
curl -fsSL "$URL" -o "$WRAPPER_DIR/maven-wrapper.jar"
echo "Maven Wrapper JAR ready."
