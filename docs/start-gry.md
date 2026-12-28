# Start gry: tryby, mapy, czarodziej

**Status:** decyzje użytkownika z 2026-12-27 są `ACCEPTED`. Propozycje Claude'a i lista „Do ustalenia” są `OPEN`.

## Tryby gry

| Tryb | Opis |
|---|---|
| **Samotna wyspa** | Bez czarodziejów AI. Gracz rozwija miasta i broni wyspy przed światem. Nowość względem oryginału, w którym jest od 1 do 4 przeciwników |
| **Z czarodziejami AI** | Zwykła rozgrywka jak w oryginale |

Użytkownik nazwał te tryby „single player” i „multiplayer”. Claude rozumie „multiplayer” jako grę przeciw czarodziejom AI, a nie grę kilku osób przez sieć: do potwierdzenia.

### Samotna wyspa

- Mapa 30 × 20: jedna duża wyspa z węzłami i ruinami.
- Na wyspie są miasta neutralne („brązowe”), a ich zdobycie należy do celu.
- Faza 3 tury (ruch czarodziejów AI) jest pomijana. Pozostałe fazy działają.
- Potwory wychodzą częściej niż normalnie.
- Gracz wybiera, czy wyspa leży na Arcanusie, czy na Myrrorze. Dalszy start przebiega jak w zwykłej grze.
- To wariant bardziej ekonomiczny: rozbudować miasta, a potem zdobyć ruiny, węzły i resztę celów.
- **Koniec (roboczo):** gdy na wyspie nie ma już nic do zdobycia, gra ogłasza wykonanie scenariusza i pyta, czy grać dalej.
- **Później**, gdy ekonomia i tury będą sprawdzone: na wyspę przypływają obce wojska innych ras. W oryginale najeźdźcy nie używają statków ([Raiders](https://masterofmagic.fandom.com/wiki/Raiders)), więc to nowa zasada.
- Służy też jako mapa testowa: od niej zaczynamy.

## Rozmiary mapy

Szerokość × wysokość w polach. Wymiary są w pliku zewnętrznym ([konfiguracja.md](konfiguracja.md)).

| Mapa | Wymiary | Pól | Kiedy |
|---|---|---|---|
| Mała, testowa | 30 × 20 | 600 | Na początek |
| Standardowa, jak w oryginale | 60 × 40 | 2400 | Gdy zadziała zwykła rozgrywka |
| Ogromna | 80 × 50 (przykład użytkownika) | 4000 | Później |

Liczba węzłów, ruin i miast neutralnych musi zależeć od wielkości mapy. Wzór: `OPEN`; w etapie 1 liczby z mapy 60 × 40 są przeliczane według liczby pól.

## Początkowy spokój ze strony AI

- Przez pierwsze tury czarodziej AI, nawet nastawiony wojennie, skupia się na własnym rozwoju i nie wysyła wojsk przeciw innym czarodziejom.
- Długość okresu jest w pliku zewnętrznym. Użytkownik podał 20–30 albo 50 tur.
- Powód: użytkownik pamięta, że w 1.31 i starszych AI od początku szukał jego twierdzy najtańszą jednostką i prawdopodobnie znał jej położenie.
- Co mówią źródła: przed turą 100 AI nie wypowiada graczowi wojny ([Need for War](https://masterofmagic.fandom.com/wiki/Need_for_War)), ale o atakach decyduje osobna wrogość ([Hostility](https://masterofmagic.fandom.com/wiki/Hostility)). Ataki bez wojny są więc możliwe. O znajomości położenia twierdzy źródła milczą.

Propozycje Claude'a, `OPEN`: 30 tur na początek; w tym czasie AI może się bronić i zdobywać ruiny oraz miasta neutralne; AI nie zna położenia twierdzy, dopóki jej nie odkryje.

## Kolejność ekranów

1. Tryb gry: samotna wyspa albo z czarodziejami AI (nowość).
2. Trudność i ustawienia świata; przy samotnej wyspie także Arcanus albo Myrror.
   Od razu przewidziane miejsce na charakter każdego przeciwnika AI (mniej lub bardziej agresywny) i długość początkowego spokoju. Same ustawienia zadziałają, gdy powstanie AI.
3. Czarodziej: gotowy albo własny.
4. Czary początkowe, rasa, kolor.

Ustawienia świata w oryginale ([StrategyWiki](https://strategywiki.org/wiki/Master_of_Magic/Starting_a_game)):

| Ustawienie | Wartości |
|---|---|
| Trudność | Intro, Easy, Normal, Hard, Impossible |
| Przeciwnicy | 1–4 |
| Ląd | Small, Medium, Large |
| Magia | Weak, Normal, Powerful |

### Na co wpływają ustawienia (sprawdzone 2026-12-27)

| Trudność w 1.31 | Intro | Easy | Normal | Hard | Impossible |
|---|---|---|---|---|---|
| Siła strażników ruin, wież i węzłów ([Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone)) | 25% | 50% | 75% | 100% | 125% |
| Najeźdźcy z miast neutralnych, średnio co ile tur ([Raiders](https://masterofmagic.fandom.com/wiki/Raiders)) | 30 | 20 | 15 | 12 | 10 |
| Potwory wychodzące z ruin i węzłów, średnio co ile tur, od tury 50 ([Rampaging Monster](https://masterofmagic.fandom.com/wiki/Rampaging_Monster)) | 50 | 30 | 20 | 14 | 10 |

- Skarby rosną wyraźnie dopiero na Impossible. Poniżej gra wyrównuje je mimo słabszych strażników.
- Bohaterowie: szansa na ofertę zależy od sławy i liczby posiadanych bohaterów ([Hero](https://masterofmagic.fandom.com/wiki/Hero)). W oryginale tylko na Intro jest podwojona ([Fame](https://masterofmagic.fandom.com/wiki/Fame)). W jMoM: Intro × 2, Normal × ½, reszta bez zmian (użytkownik, 2026-12-28).
- **Magia** zmienia węzły: moc × 0,5, × 1 albo × 1,5 ([Node](https://masterofmagic.fandom.com/wiki/Node)) i w tym samym stopniu siłę ich strażników, a przez to skarby.
- O liczbie czarów do zbadania decydują księgi, nie ustawienie magii ([Wizard](https://masterofmagic.fandom.com/wiki/Wizard)). Silniejsza magia pomaga pośrednio, przez lepsze skarby.
- **Wielkość lądu:** 15%, 20% albo 30% mapy ([Arcanus](https://masterofmagic.fandom.com/wiki/Arcanus)). W jMoM na wyspie 30 × 20: 22%, 30% i 45%, w `swiat.ini`. Domyślnie Large.

Od 1 do 4 przeciwników oznacza najwyżej 5 czarodziejów razem z graczem. W trybie samotnej wyspy to ustawienie znika.

## Rodzaje węzłów na obu światach (sprawdzone 2026-12-27)

- Są trzy rodzaje: Sorcery, Nature i Chaos. Każdy może wystąpić na Arcanusie i na Myrrorze. Węzłów Death i Life nie ma ([Node](https://masterofmagic.fandom.com/wiki/Node), [Myrror](https://masterofmagic.fandom.com/wiki/Myrror), wersja 1.31).
- Losowanie daje 60% Sorcery, 22% Nature i 18% Chaos. Potem gra zamienia nadmiar Sorcery (ponad 9 na Arcanusie, ponad 4 na Myrrorze) na Chaos i Nature.
- Najczęstszy wynik (Sorcery / Nature / Chaos): Arcanus 4 / 6 / 6, Myrror 8 / 3 / 3. Średnia na Myrrorze to około 7 / 4 / 3.
- jMoM losuje osobno dla każdego świata, w proporcjach najczęstszego wyniku: Arcanus 4 / 6 / 6, Myrror 8 / 3 / 3. `ACCEPTED` (użytkownik, 2026-12-27), liczby w `swiat.ini`. Na wyspie są 4 węzły, więc pojedyncza gra może się od tego różnić.

### Przejmowanie węzłów, do etapu walki i czarów (sprawdzone 2026-12-27)

- Węzeł przyłącza Magic Spirit (Arcane, dla każdego) albo Guardian Spirit (Life) ([Meld](https://masterofmagic.fandom.com/wiki/Meld)).
- Gdy inny czarodziej trzyma węzeł przez Guardian Spirit, próba przejęcia udaje się tylko w 25%. Duch, który próbuje, ginie zawsze, także po udanej próbie ([Guardian Spirit](https://masterofmagic.fandom.com/wiki/Guardian_Spirit)).
- Nie zależy to od ustawienia Magia. Ono zmienia moc węzła i siłę potworów, które go pilnują.

## Punkty czarodzieja

- Do wydania jest 11 punktów na księgi i zdolności. Każda księga kosztuje 1.
- Myrran kosztuje 3 punkty ([Myrran](https://masterofmagic.fandom.com/wiki/Myrran)), więc zostaje najwyżej **8** ksiąg. Inne zdolności też zmniejszają liczbę ksiąg.
- Kolejne księgi zdobywa się w skarbach. Najlepszy skarb specjalny daje dwie pozycje: 2 księgi, 2 zdolności albo po jednej ([Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone)).
- Księgi z węzła są zawsze tej magii co węzeł. Ksiąg Life i Death w węzłach nie ma ([Treasure](https://masterofmagic.fandom.com/wiki/Treasure)).

## Miasta neutralne („brązowe”)

- Istnieją od początku gry, mają mieszkańców, budynki i garnizon, a gracz może je zdobyć. Im większe na starcie, tym więcej mają budynków ([LP 75](https://lparchive.org/Master-of-Magic/Update%2075/)).
- Wychodzą z nich najeźdźcy ([Raiders](https://masterofmagic.fandom.com/wiki/Raiders)).
- Występują na obu światach, razem 15 według [Roads](https://masterofmagic.fandom.com/wiki/Roads). LP 75 zaznacza, że źródła podają różne liczby.
- **Zdobycie ostatniego nie daje wygranej.** W oryginale wygrywa się przez zdobycie wszystkich miast wszystkich czarodziejów albo rzucenie Spell of Mastery ([Score](https://masterofmagic.fandom.com/wiki/Score)).

## Niechęć między rasami

Źródło: [Unrest](https://masterofmagic.fandom.com/wiki/Unrest), tabela dla wersji 1.2–1.31.

- Liczy się rasa miasta z twierdzą. Miasto innej rasy dostaje od 0 do +40% niepokojów, według tabeli par ras.
- **Klackons** to rasa, o której mówił użytkownik: każda inna rasa ma z nimi +20%. Gdy twierdza jest klackońska, miasta Klackonów mają −20%.
- **Halflings** (ci ze Slingers) mają najlepsze stosunki: z większością ras 0.
- Dwarves źle znoszą Trolls (+40%), Dark Elves, High Elves i Orcs (po +30%).

## Do ustalenia

1. Czy na wyspie wybór Myrroru kosztuje 3 punkty jak zdolność Myrran. Zrobione jak w oryginale (użytkownik 2026-12-27: „dopasuj” do ekranów startowych).
2. Kiedy gracz przegrywa na wyspie. Propozycja: po utracie ostatniego miasta, jak w oryginale.
3. Skąd i jak często przypływają obce wojska.
