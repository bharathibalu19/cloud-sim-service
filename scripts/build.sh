#!/usr/bin/env bash
# Usage: scripts/build.sh [test|package]
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf out && mkdir -p out/main out/test
javac -d out/main $(find src/main -name "*.java")
javac -cp out/main -d out/test $(find src/test -name "*.java")
if [ "${1:-test}" = "package" ]; then
  jar --create --file out/app.jar --main-class com.bharathi.cloudsim.App -C out/main .
  echo "Built out/app.jar"
else
  java -cp out/main:out/test com.bharathi.cloudsim.TestRunner
fi
