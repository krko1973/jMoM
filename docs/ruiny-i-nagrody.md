# Ruiny, węzły i nagrody

**Status:** życzenie użytkownika z 2026-12-28. Inspekcja od razu pokazuje klasę i typ przedmiotu: `ACCEPTED` (2026-12-28). Podział przedmiotów i siła strażników: `ACCEPTED` na początek (2026-12-28). Pozostałe szczegóły `OPEN`. W grze jeszcze tego nie ma. Zasady oryginału dotyczą wersji 1.31, źródła: [Treasure](https://masterofmagic.fandom.com/wiki/Treasure), [Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone), [Item Crafting](https://masterofmagic.fandom.com/wiki/Item_Crafting), [Spell Charges](https://masterofmagic.fandom.com/wiki/Spell_Charges_(Item_Power)).

## Jak jest w oryginale

### Zwiad

- Wejście na pole pokazuje główny rodzaj strażników i pyta, czy walczyć. Można się wycofać bez strat.
- Potem ten sam rodzaj pokazuje Surveyor (F1). To jest „inspekcja”, którą pamięta użytkownik.
- Drugi rodzaj strażników widać dopiero po bitwie, której gracz nie wygrał. Liczebności nie widać.
- Rodzaju nagrody gra nie zdradza nigdy.

### Skąd się bierze nagroda

Każde miejsce dostaje przy tworzeniu świata pulę punktów zależną od siły strażników: na Arcanusie 50–125% ich wartości, na Myrrorze 76–175%, najmniej 50. Dopóki zostaje co najmniej 50 punktów, gra rzuca kostką 15:

| Nagroda | Szansa | Potrzeba | Zabiera z puli |
|---|---|---|---|
| Przedmiot, najwyżej 3 | 5/15 | 300 | 400–3000, co 100 |
| Czar: Common, Uncommon, Rare, Very Rare | 3/15 | 50, 200, 450, 800 | tyle samo |
| Złoto, 10–200 | 2/15 | 50 | 200 |
| Mana, 10–200 | 2/15 | 50 | 200 |
| Księga albo zdolność | 2/15 | 1000, dwie od 2000 | wszystko, zastępuje inne nagrody |
| Jeniec, bohater bez opłaty | 1/15 | 400 | 1000 |

Rodzaj nagrody jest ustalony od początku gry. Konkretny przedmiot, czar albo bohater losuje się dopiero po wygranej.

### Klasa i siła przedmiotu

- Oryginał nie dzieli nagród na klasy (tarcza, broń, różdżka, ozdoba) i nie wiąże ich z siłą strażników.
- Gra losuje wartość 400–3000 dla przedmiotu, ale przez błąd w 1.31 jej nie używa. Słabe ruiny mogą dać najdroższy przedmiot, a mocne najtańszy.
- Łatka 1.40 to naprawia: przedmiot jest wart od połowy wylosowanej wartości do całej.
- Gotowych przedmiotów jest 250: 91 może trafić się każdemu, 143 wymaga ksiąg, 14 sprzedaje tylko kupiec, a 2 z mocą Merging nie pojawiają się nigdy. Pełna lista: [przedmioty.md](przedmioty.md).

Wartość gotowych przedmiotów, które mogą trafić się każdemu, w manie:

| Klasa | Sztuk | Od | Połowa kosztuje najwyżej | Do |
|---|---|---|---|---|
| Ozdoba | 10 | 150 | 600 | 1950 |
| Tarcza | 11 | 150 | 600 | 2500 |
| Kolczuga | 11 | 250 | 500 | 900 |
| Zbroja płytowa | 6 | 400 | 700 | 1200 |
| Topór | 9 | 150 | 850 | 1750 |
| Buława | 10 | 200 | 1100 | 1700 |
| Miecz | 7 | 200 | 550 | 1700 |
| Łuk | 9 | 500 | 1050 | 2150 |
| Różdżka | 9 | 250 | 900 | 3050 |
| Kostur | 9 | 400 | 1650 | 9100 |

## Koszt wykonania przedmiotu

| Podstawa | Mana |
|---|---|
| Ozdoba | 50 |
| Miecz, buława, topór, łuk, tarcza, kolczuga | 100 |
| Różdżka | 200 |
| Kostur, zbroja płytowa | 300 |

| Premia | +1 | +2 | +3 | +4 | +5 | +6 |
|---|---|---|---|---|---|---|
| Atak, obrona, odporność | 50 | 100 | 200 | 350 | 550 | 800 |
| Ruch | 100 | 200 | 400 | 800 | – | – |

- W ozdobach te premie kosztują dwa razy więcej, a ruch dochodzi najwyżej do +3.
- Artificer obniża koszt o 50%, Runemaster o 25%, razem o 75%.
- Pierścień użytkownika (+2 ruch, atak, obrona, odporność): 50 + 2 × (200 + 100 + 100 + 100) = 1050 many.
- Ładunki czaru: koszt czaru w walce × 20 × liczba ładunków, najwyżej 4 na bitwę. Po bitwie wracają.

Gotowe przedmioty z ładunkami:

| Przedmiot | Ładunki | Wartość |
|---|---|---|
| Wand of the Mind | Psionic Blast × 2 | 850 |
| Axe of the Caster | High Prayer × 1 | 1700 |
| Wand of Ultimate Might | Disintegrate × 2 | 2700 |
| Wand of the Beast | Phantom Beast × 4 | 3050 |

Phantom Warriors nie ma w żadnym gotowym przedmiocie; taką różdżkę trzeba wykonać samemu przez Create Artifact.

## Kto co nosi

| Miejsce na broń | Bohaterowie |
|---|---|
| Broń biała albo różdżka | Reywind, Mystic X, Warrax |
| Różdżka lub kostur i dwie ozdoby, bez zbroi i tarczy | Zaldron, Greyfairer, Malleus, Jaer, Morgana, Yramrag, Aerie, Elana, Ravashack |
| Łuk albo broń biała | B'Shan, Shuri, Marcus, Alorra |
| Broń biała | pozostali |

Dlatego klasa nagrody jest ważna: tarcza nie przyda się żadnemu magowi z drugiego wiersza.

## Inspekcja w jMoM

Życzenia użytkownika z 2026-12-28:

- Inspekcja od razu pokazuje strażników, klasę i typ przedmiotu oraz ile many kosztuje jego wykonanie. `ACCEPTED`.
- Przedmiot częściej, ale nie zawsze, pochodzi z magii strażników: szkielety i zombie pilnują raczej broni białej Death, Sky Drake przedmiotów magicznych, Arch Angel przedmiotów Life. W miejscach czarodziejów częściej leżą rzeczy dla magów.
- Im trudniejszy strażnik, tym mocniejszy przedmiot, np. w węźle Nature: niedźwiedzie, Earth Elementals, Great Wyrm.
- Na początek trzy grupy bohaterów: wojownicy, magowie i łucznicy.

Propozycja Claude'a; punkt 3 `ACCEPTED` na początek (2026-12-28), reszta `OPEN`:

1. Wejście na pole pokazuje np. „Skeletons. W środku: broń biała, miecz, bez magii, do 900 many”. Potem to samo pokazuje Surveyor.
2. Grupa, typ, magia i siła są ustalone przy tworzeniu świata. Konkretny przedmiot losuje się po wygranej, jak w 1.31.
3. Siłę wyznacza główny strażnik, a grupę i magię losowanie z wagami. Progi, wagi i wynik próby: [przedmioty.md](przedmioty.md).
4. Kto pilnuje jaskiń, lochów, opuszczonych twierdz i legowisk: w 1.31 przez błąd zawsze Nature. Łatka 1.40 daje po połowie Chaos i Nature, 1.52: 40% Chaos, 40% Death, 20% Nature. Do wyboru.
