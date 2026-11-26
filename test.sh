#!/bin/bash
# Runs the filter self-check on the Mac (no Android needed).
set -euo pipefail
cd "$(dirname "$0")"
rm -rf build/test && mkdir -p build/test
javac --release 17 -d build/test src/it/sirena/tapo/AlarmFilter.java test/AlarmFilterTest.java
java -cp build/test AlarmFilterTest
