# Stan prac

**Stan na:** 2026-12-28. Punkt startowy dla nowego czatu. Decyzje są w `CLAUDE.md`, szczegóły w pozostałych plikach `docs/`.

## Co działa

Nowa gra w krokach, mapa samotnej wyspy, ruch i rozkazy oddziałów, miasta ze scenariuszami budowy, osadnicy i osady, podgląd miejsca pod miasto, automatyczny bilans żywności, dziennik tury. Uruchamianie: `source/uruchom.sh`, wszystkie testy (logika i ekrany): `source/testy.sh`. Java w terminalu VS Code jest niepełna, więc testy uruchamiamy w zwykłym terminalu albo z inną kopią Javy 21 w `PATH`.

## Co robimy teraz

Użytkownik gra w oryginał (1.31) kolejnymi rasami po 25–30 tur, wyłącznie ekonomicznie, i robi zrzuty do `/home/krko/Pictures/Screenshots`. Na jego znak agent czyta nowe zrzuty, odtwarza grę w silniku, dopisuje test i serię w `porownanie-z-oryginalem.md`. Gotowe: Klackons (`shenKhi`), Barbarians (`hannover`), Gnolls (`creymona`). Zostało 11 ras. Ostatni przejrzany zrzut: `Screenshot_2026-12-28_00-00-06.png`.

- Numer tury liczymy z daty albo many (+3 na turę przy mocy 10, +4 po Shrine, +5 przy mocy 14).
- W testach wyłączony jest automatyczny bilans żywności, bo oryginał go nie ma.
- Zrzutów nie kopiujemy do repozytorium.

## Czeka na odpowiedź użytkownika

1. Czy miasto bez scenariusza ma domyślnie ustawiać Housing, jak oryginał, zamiast Trade Goods? Rekomendacja: tak.
2. Czy nadwyżka mieszkańców ponad pełny tysiąc ma przechodzić dalej, jak w łatce 1.50? Rekomendacja: tak, a w testach porównawczych zasada z 1.31.
3. Czy zrobić ikonę jMoM w menu aplikacji?

## Do ustalenia ze zrzutów

- Złoto na start na poziomach Normal i Hard (Easy: 100). Hipoteza: 75 i 50.
- Czy kolejne nowe miasta też zaczynają od 1000 mieszkańców i wzrostu dla wielkości 0 (zgadzają się dwa przypadki).

## Odłożone

Wybór budowy po zakończeniu scenariusza (razem z ekranem miasta), trwałe grupy oddziałów, walka, potwory z ruin, bohaterowie, czary i badania (w tym Sage Master), umiejętność początkowa, wpływ trudności i magii, drogi, ekran Cities, zapisy gry, zmiana podatku.
