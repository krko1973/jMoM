#!/bin/sh
# Rysuje arkusze figurek PNG do ../docs/figurki: rasy, okręty z katapultą, stwory, bohaterowie i arkusze zbiorcze.
cd "$(dirname "$0")" || exit 1
java -m jdk.compiler/com.sun.tools.javac.Main -Xlint:all -encoding UTF-8 -d build/figurki $(find src test -name '*.java') || exit 1
java -Djava.awt.headless=true -cp build/figurki jmom.ui.figure.Sheets ../docs/figurki
