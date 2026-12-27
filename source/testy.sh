#!/bin/sh
# Kompiluje grę razem z testami logiki i uruchamia testy.
set -e
cd "$(dirname "$0")"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d build/testy $(find src test -name '*.java')
exec java -cp build/testy jmom.Tests
