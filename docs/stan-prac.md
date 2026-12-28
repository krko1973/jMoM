# Stan prac

**Stan na:** 2026-12-28. Punkt startowy dla nowego czatu. Decyzje są w `CLAUDE.md`, szczegóły w pozostałych plikach `docs/`.

## Co działa

Nowa gra w krokach, mapa samotnej wyspy, ruch i rozkazy oddziałów, miasta ze scenariuszami budowy, osadnicy i osady, podgląd miejsca pod miasto, automatyczny bilans żywności, dziennik tury, symulacja pojedynku (przycisk po prawej na górnej belce). Uruchamianie: `source/uruchom.sh` albo ikona z menu aplikacji (`source/skrot.sh`), wszystkie testy (logika i ekrany): `source/testy.sh`. Java w terminalu VS Code jest niepełna, więc testy uruchamiamy w zwykłym terminalu albo z inną kopią Javy 21 w `PATH`.

## Co robimy teraz

Użytkownik gra w oryginał (1.31) kolejnymi rasami po 25–30 tur, wyłącznie ekonomicznie, i robi zrzuty do `/home/krko/Pictures/Screenshots`. Na jego znak agent czyta nowe zrzuty, odtwarza grę w silniku, dopisuje test i serię w `porownanie-z-oryginalem.md`. Gotowe: Klackons (`shenKhi`), Barbarians (`hannover`), Gnolls (`creymona`). Zostało 11 ras. Ostatni przejrzany zrzut: `Screenshot_2026-12-28_00-00-06.png`.

- Numer tury liczymy z daty albo many (+3 na turę przy mocy 10, +4 po Shrine, +5 przy mocy 14).
- Testy porównawcze używają `C131`: zasady 1.31, czyli nadwyżka produkcji i mieszkańców przepada.
- W testach wyłączony jest automatyczny bilans żywności, bo oryginał go nie ma.
- Zrzutów nie kopiujemy do repozytorium.

## Symulator pojedynku

Powstał 2026-12-28 na polecenie użytkownika, który zapowiedział dokładną weryfikację. Decyzje z tego dnia: limit 25 tur, obrońca też atakuje w swoim ruchu; pierwszy rusza się obrońca, tak mówi instrukcja gry. Zasady, założenia, pytania i lista scenariuszy testów: [symulator-walki.md](symulator-walki.md). Kod: `source/src/jmom/combat`, okienko `DuelPanel`, dane w `jednostki.ini`, `stwory.ini` i `walka.ini`.

Następne kroki: decyzje z sekcji „Do decyzji użytkownika”, porównanie ze zrzutami walk z oryginału, potem bohaterowie i potwory.

## Figurki

Gotowe dla 118 zwykłych jednostek i 44 stworów (mapa i symulator pojedynku) oraz dla 35 bohaterów (na razie same rysunki, [figurki.md](figurki.md)). Następny krok: bohaterowie w grze, z losowanymi umiejętnościami. Zostały też animacje i pole walki w rzucie ukośnym, na podstawie zrzutów użytkownika.

## Do ustalenia ze zrzutów

- Złoto na start na poziomach Normal i Hard (Easy: 100). Hipoteza: 75 i 50.
- Czy kolejne nowe miasta też zaczynają od 1000 mieszkańców i wzrostu dla wielkości 0 (zgadzają się dwa przypadki).

## Odłożone

Wybór budowy po zakończeniu scenariusza (razem z ekranem miasta), trwałe grupy oddziałów, walka na mapie, potwory z ruin, bohaterowie, czary i badania (w tym Sage Master), umiejętność początkowa, wpływ trudności i magii, drogi, ekran Cities, zapisy gry, zmiana podatku.
