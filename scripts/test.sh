#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build
javac -encoding UTF-8 -d build src/taskflow/*.java tests/taskflow/*.java
java -cp build taskflow.TaskServiceTest
