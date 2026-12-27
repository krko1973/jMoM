# Scenariusz bazowy rozwoju miasta

**Status:** kolejność bez wojska ustawiona przez użytkownika jako bazowy scenariusz produktywności (2026-12-27), wpisana jako `produktywnosc` w `scenariusze.ini`. Są tam też scenariusze zrównoważony i bezpieczeństwo. Warianty z wojskiem: propozycje.
Wzorzec 1.31 z ustalonymi zmianami jMoM. Liczby pochodzą z silnika jMoM, a nie z oryginalnej gry.

## Założenia

- Rasa High Men. Miasto powstało z osady: 1000 mieszkańców, bez budynków. Pierwszy jest Builders' Hall.
- 21 pól: 11 Grassland, 4 Forest, 2 Hill, 2 Mountain, 2 Shore; bez minerałów. Miasto stoi na Grassland i sąsiaduje z Shore.
- Podatek 1, bez garnizonu, jednostek, Housing, zakupów i wojen. Nadwyżka produkcji przechodzi na następny budynek.
- Po ukończeniu listy miasto produkuje Trade Goods.
- Cel użytkownika: 17 budynków z tabeli w najmniejszej liczbie tur. Razem 2850 produkcji i 33 złota utrzymania na turę.

## Najszybsza znaleziona kolejność

| Nr | Budynek | Tura ukończenia |
|---|---|---|
| 1 | Builders' Hall | 27 |
| 2 | Granary | 37 |
| 3 | Shrine | 52 |
| 4 | Sawmill | 62 |
| 5 | Foresters' Guild | 75 |
| 6 | Smithy | 77 |
| 7 | Marketplace | 81 |
| 8 | Farmers' Market | 86 |
| 9 | Miners' Guild | 96 |
| 10 | Temple | 102 |
| 11 | Library | 104 |
| 12 | Sages' Guild | 106 |
| 13 | University | 113 |
| 14 | Mechanicians' Guild | 126 |
| 15 | Barracks | 127 |
| 16 | Bank | 131 |
| 17 | Alchemists' Guild | 135 |

![Przebieg rozwoju](scenariusz-bazowy.svg)

## Porównanie

| Kolejność | Komplet w turze |
|---|---|
| Najszybsza znaleziona | 135 |
| Najpierw komplet budynków produkcyjnych | 142 (produkcyjne w 123 zamiast 126) |
| Poprzedni profil gospodarczy z `scenariusze.ini`, ograniczony do tej listy, Barracks na końcu | 143 |
| Od najtańszych | 151 |
| Losowa, średnio z 20 000 | 184 |

Kolejność znalazło przeszukanie wszystkich dozwolonych układów z odrzucaniem stanów wyraźnie gorszych. Niezależne szukanie losowe też nie zeszło poniżej 135 tur. Przebieg w silniku gry dał te same tury ukończenia.

## Warianty z wojskiem i inną kolejnością

Dwa oddziały Spearmen usuwają jednego buntownika. Oddział kosztuje 10 produkcji, nie wymaga żadnego budynku i zjada 1 żywności, bez kosztu w złocie ([High Men Spearmen](https://masterofmagic.fandom.com/wiki/High_Men_Spearmen), [Unrest](https://masterofmagic.fandom.com/wiki/Unrest); wersja nieokreślona). Tu miasto karmi je samo.

| Wariant (dalsza część zawsze ułożona najkorzystniej) | Komplet | Produkcyjne |
|---|---|---|
| Najszybsza kolejność, bez wojska | 135 | 126 |
| Kolejność użytkownika: Builders' Hall, Granary, Sawmill, Foresters' Guild, Shrine | 137 | 128 |
| Ta sama, Smithy zaraz po Builders' Hall | 140 | 131 |
| Builders' Hall, Granary, 2 × Spearmen, dalej kolejność użytkownika | 139 | 126 |
| Builders' Hall, Barracks, 2 × Spearmen, dalej kolejność użytkownika | 143 | 131 |
| Barracks, 2 × Spearmen, Builders' Hall | 144 | 132 |
| Alchemists' Guild przed University, 2 × Spearmen pod koniec | 136 | 131 |

Gdy 2 żywności dla oddziałów daje inne miasto imperium (wojsko je ze wspólnej nadwyżki):

| Wariant | Komplet | Produkcyjne |
|---|---|---|
| **Najszybsza kolejność** (niżej) | **131** | **119** |
| Builders' Hall, Granary, 2 × Spearmen, dalej kolejność użytkownika | 132 | 120 |
| Najszybsza z Alchemists' Guild przed University | 132 | 124 |
| Builders' Hall, Barracks, 2 × Spearmen, dalej najkorzystniej | 134 | 123 |
| Builders' Hall, Barracks, 2 × Spearmen, dalej kolejność użytkownika | 136 | 124 |

Najszybsza: Builders' Hall 27, Granary 37, 2 × Spearmen 40, Sawmill 52, Foresters' Guild 68, Smithy 70, Marketplace 75, Farmers' Market 80, Miners' Guild 90, Shrine 93, Library 95, Sages' Guild 98, University 105, Mechanicians' Guild 119, Temple 122, Barracks 123, Alchemists' Guild 127, Bank 131.

Wariantów z wojskiem nie da się jeszcze rozegrać w grze, bo miasta nie produkują tam oddziałów. Liczą je te same wzory gospodarki.

## Scenariusz zrównoważony

Ta sama lista 17 budynków, bez wojska. Cel: równocześnie moc, badania, produkcja i wzrost ludności. Dla każdej z tych czterech wartości policzono sumę z 200 tur i podzielono przez najwyższą możliwą. Wybrano kolejność, w której najsłabszy z czterech wyników jest jak najwyższy. Ta sama kolejność wygrywa też przy 150 i 300 turach.

Builders' Hall 27, Granary 37, Shrine 52, Library 58, Sawmill 67, Foresters' Guild 79, Sages' Guild 85, Temple 93, University 105, Alchemists' Guild 113, Smithy 115, Marketplace 118, Farmers' Market 122, Miners' Guild 131, Mechanicians' Guild 143, Bank 147, Barracks 148.

| Suma z 200 tur (% najwyższej możliwej) | Produktywność | Zrównoważony |
|---|---|---|
| Moc z budynków | 539 (76%) | 623 (88%) |
| Badania z budynków | 909 (71%) | 1104 (87%) |
| Produkcja | 7284 (100%) | 6335 (87%) |
| Ludność (tysiące × tury) | 2146 (97%) | 2034 (92%) |
| Komplet budynków w turze | 135 | 148 |

## Scenariusz bezpieczeństwa

Ta sama lista. Warunek: w żadnej turze miasto nie dopłaca złota (dochód z nadwyżką żywności co najmniej równy utrzymaniu budynków) i zawsze samo się żywi. Spośród takich kolejności wybrano najbardziej zrównoważoną.

Builders' Hall 27, Granary 37, Shrine 52, Library 58, Sawmill 67, Smithy 70, Marketplace 76, Farmers' Market 82, Sages' Guild 88, Temple 97, University 108, Alchemists' Guild 118, Bank 126, Foresters' Guild 132, Miners' Guild 140, Barracks 141, Mechanicians' Guild 153.

| | Produktywność | Zrównoważony | Bezpieczeństwo |
|---|---|---|---|
| Komplet w turze | 135 | 148 | 153 |
| Moc, suma z 200 tur | 539 | 623 | 600 |
| Badania, suma z 200 tur | 909 | 1104 | 1080 |
| Produkcja, suma z 200 tur | 7284 | 6335 | 6198 |

Najszybsza kolejność bez dopłat kończy w turze 143, ale daje mniej mocy (554) i badań (983). Warunek sprawdzono dla miasta bazowego, podatku 1 i bez wojska.
