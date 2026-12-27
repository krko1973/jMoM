# Nowości z łatki 1.50: wybór

**Status (2026-12-27):** grupy A, B i C `ACCEPTED` przez użytkownika. Pozycje oznaczone „Później” omówimy po uruchomieniu podstawowej wersji.

Źródło: [Unofficial Patch 1.50](https://masterofmagic.fandom.com/wiki/Unofficial_Patch_1.50), działy „AI changes” (128), „Gameplay and interface changes” (90) i „Optional files” (27). Numery w nawiasach to numery łatek ze źródła. Tu są pozycje ważne dla rozgrywki; pominięto drobne zmiany grafiki, komunikatów i wag pojedynczych czarów. Poprawki błędów opisuje [wersja-wzorcowa.md](wersja-wzorcowa.md).

## A. Od początku: `ACCEPTED`

Wygoda i lepsza informacja, bez zmiany równowagi gry.

**Miasta**
- Nadwyżka ludności przechodzi dalej po osiągnięciu kolejnego tysiąca (213).
- Miasto na Housing po osiągnięciu maksimum przechodzi na Trade Goods (512).
- Wzrost miasta jest zawsze zgłaszany (439).

**Informacje na ekranie**
- Utrzymanie i ruch jednostki jako liczby (305, 352).
- Widoczne modyfikatory trafienia i obrony, także ujemne (142, 304, 306, 693).
- Numer tury w walce (109): `ACCEPTED`, w postaci licznika do limitu, np. „5 z 25”. W oryginale użytkownikowi go brakowało.
- Amunicja i mana widoczne razem (110).
- Lista czarów znanych bohaterowi (284).
- Zawsze widać, do kogo należy węzeł i wieża (508, 692).
- Przy zwiadzie ruin: „a few” to 3–4 potwory, „many” to 5 lub więcej (307).

**Wygoda**
- Zapis gry po każdej turze (508).
- Alchemia do 10 000 naraz zamiast 999 (046).
- Jednostka mijająca statek nie przechodzi sama na patrol (345).
- Gdy na polu jest ponad 9 jednostek, przesuwana jest nowa, a nie najtańsza w utrzymaniu (149).

## B. AI, wprowadzane po kolei: `ACCEPTED`

W 1.31 AI wielu rzeczy nie umie. Uwaga: według źródła część tych zmian strojono pod mod Caster of Magic, więc do 1.31 mogą nie pasować idealnie.

- Przewozi wojska statkami i atakuje na morzu (265, 334 i inne).
- Przechodzi między światami (340–343).
- Nie zostawia miast bez obrony podczas zbierania armii (244).
- Na bieżąco zmienia rozkazy, zamiast iść do nieaktualnego celu (357, 487).
- Rzuca kilka czarów na turę, jeśli pozwala na to umiejętność (179).
- Rozsądniej dzieli moc (224) i lepiej wybiera miejsca na miasta (448).
- Nie rzuca czarów bez skutku.
- Ocenia siłę całej armii, a nie tylko wojsk na swoim kontynencie (089, 090). To rozwiązuje LP-5, którego wzoru dla 1.31 nikt nie zbadał.

## C. Zmieniają zasady: `ACCEPTED`

| Nr | Zmiana | Jak jest w 1.31 | Decyzja |
|---|---|---|---|
| N-1 | Potwory mogą zniszczyć stolicę i wyeliminować gracza (283) | Nie mogą | **Tak**, wbrew rekomendacji Claude'a: kto nie broni stolicy, ten przegrywa |
| N-2 | Skarbiec na 8 przedmiotów (292) | 4 | Tak |
| N-3 | W sojuszu można wchodzić na teren AI bez kary (092) | Kara | Tak |
| N-4 | AI prosi sojusznika o wypowiedzenie wojny (281, 282) | Nie prosi | Później |
| N-5 | Łup z miasta zależy od jego produkcji (162) | Zależy od skarbca właściciela | Później |
| N-6 | Wygnanie czarodzieja nie daje połowy jego many (105) | Daje | Nie |
| N-7 | Przy braku złota bohater odchodzi ostatni (434) | Może odejść wcześniej | Tak |
| N-8 | Bitwa automatyczna rozkłada obrażenia na wszystkie jednostki (112) | Jednostki giną po kolei | Tak |
| N-9 | Nowe wzory dyplomacji (060, 064, 072–074) | Wzory 1.31 | Później |
| N-10 | Rozmiar lądu „Tiny” (003) | Brak | Później |
| N-11 | Statki i katapulty nie jedzą (opcja, 436) | Jedzą | Nie |
| N-12 | Zakup budowy zawsze ×2 (opcja, 038) | ×2, ×3 albo ×4 | Nie. Wyższa cena za pośpiech zostaje |
| N-13 | Myrran kosztuje 2 punkty (opcja, 006) | 3 punkty | Nie |
| N-14 | Życie i Śmierć w jednym czarodzieju (opcja, 005) | Zakazane | Nie |
| N-15 | Walka o połowę krótsza (opcja, 033) | 50 tur | Własna wartość: **25 tur**, w walce ręcznej i automatycznej, z widocznym licznikiem ([walka.md](walka.md)) |

## D. Nie dotyczy nas

- Zmiany łupów i strażników ruin (013–025): większość cofnęła następna łatka, Community Patch.
- Grand Vizier nie buduje jednostek (212): zastępują go [scenariusze](scenariusze-miast.md).
- Limity pamięci, liczby jednostek i długości nazw.
