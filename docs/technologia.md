# Wybór technologii

**Status:** `OPEN`, rekomendacja Claude'a do zatwierdzenia przez użytkownika (2026-12-27)

## Rekomendacja

**Java 21 + Swing (Java2D), bez Mavena i Gradle na tym etapie.** Tak napisano etap 1. Niczego nie trzeba instalować.

## Ekran

| | Swing / Java2D | JavaFX | libGDX |
|---|---|---|---|
| Instalacja | Jest w zainstalowanej Javie | Osobna biblioteka | Osobna biblioteka i narzędzie budowania |
| Kilka niezależnych okien | Tak | Tak | Możliwe, ale mniej wygodne |
| Tabele, listy, formularze | Gotowe | Gotowe, ładniejsze | Trzeba budować samemu |
| Atlasy PNG + JSON | Tak; JSON trzeba wczytać własnym kodem | Tak; JSON podobnie | Atlasy są wbudowane, w innym formacie |
| Płynne animacje i efekty | Wystarczą do gry turowej | Dobre | Najlepsze |

jMoM jest grą turową z wieloma tabelami i co najmniej trzema oknami, dlatego wygoda okien i tabel waży więcej niż szybkość grafiki. Porównanie opiera się na ogólnej wiedzy Claude'a, a nie na próbach wszystkich trzech rozwiązań.

Zmiana jest możliwa: silnik nie zależy od ekranu, więc wymiany wymagałby tylko pakiet `ui`.

## Java

Zainstalowana jest Java 21. Nowsze wydanie długoterminowe to 25. Etap 1 niczego z niego nie potrzebuje.

## Narzędzie budowania

Teraz wystarczają dwa skrypty. Gdy pojawią się zewnętrzne biblioteki, np. JUnit, warto wprowadzić Mavena albo Gradle. Wymaga to instalacji, więc osobnej zgody.
