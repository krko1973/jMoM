#!/bin/sh
# Kompiluje i uruchamia grę. Wymaga Javy 21 lub nowszej z modułem jdk.compiler; niczego nie instaluje.
set -e
cd "$(dirname "$0")"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d build/gra $(find src -name '*.java')
exec java -cp build/gra jmom.ui.Main
