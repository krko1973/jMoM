#!/bin/sh
# Kompiluje grę i uruchamia wszystkie testy naraz: logikę, walkę, figurki, przejście przez ekrany, pojedynek i małe okna.
# Obrazy ekranów trafiają do build/zrzuty. Kod wyjścia 1 oznacza, że coś nie działa.
cd "$(dirname "$0")" || exit 1
rm -rf build/testy build/zrzuty
java -m jdk.compiler/com.sun.tools.javac.Main -Xlint:all -encoding UTF-8 -d build/testy $(find src test -name '*.java') || exit 1

java -cp build/testy jmom.Tests > build/testy/logika.txt 2>&1 & a=$!
java -Djava.awt.headless=true -cp build/testy jmom.ui.Walkthrough build/zrzuty > build/testy/ekrany.txt 2>&1 & b=$!
java -Djava.awt.headless=true -cp build/testy jmom.ui.SmallWindows build/zrzuty > build/testy/male-okna.txt 2>&1 & c=$!
java -cp build/testy jmom.combat.CombatTests > build/testy/walka.txt 2>&1 & d=$!
java -Djava.awt.headless=true -cp build/testy jmom.ui.figure.Sheets build/zrzuty/figurki > build/testy/figurki.txt 2>&1 & e=$!

java -Djava.awt.headless=true -cp build/testy jmom.ui.Walkthrough build/zrzuty pojedynek > build/testy/pojedynek.txt 2>&1 & f=$!

wynik=0
wait $a || wynik=1
wait $b || wynik=1
wait $c || wynik=1
wait $d || wynik=1
wait $e || wynik=1
wait $f || wynik=1
cat build/testy/logika.txt build/testy/walka.txt build/testy/figurki.txt build/testy/ekrany.txt build/testy/pojedynek.txt build/testy/male-okna.txt
[ $wynik = 0 ] && echo "RAZEM: wszystko działa." || echo "RAZEM: SĄ BŁĘDY, szukaj wyżej słów BŁĄD albo Exception."
exit $wynik
