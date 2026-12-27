# Rasy

**Status:** zasada od użytkownika (2026-12-27): wszystko, co zależy od rasy, jest jej parametrem, a nie wyjątkiem w kodzie. Wartości z Fandomu ([Races](https://masterofmagic.fandom.com/wiki/Races), [Town](https://masterofmagic.fandom.com/wiki/Town)), wersja nieokreślona. Gra czyta je z `rasy.ini`.

## Gospodarka (działa w grze)

Zwykła rasa: rolnik daje 2 żywności i 0,5 produkcji, robotnik 2 produkcji, podatek ×1. Różnice:

| Rasa | Różnica | Przyrost na turę |
|---|---|---|
| Barbarians | – | +20 |
| Beastmen | 0,5 mocy na 1000 mieszkańców | 0 |
| Dark Elves | 1 moc na 1000 mieszkańców, duża niechęć innych ras | −20 |
| Draconians | 0,5 mocy na 1000 mieszkańców | −10 |
| Dwarves | robotnik 3 produkcji, podwójne podatki i minerały | −20 |
| Gnolls | – | −10 |
| Halflings | rolnik 3 żywności | 0 |
| High Elves | 0,5 mocy na 1000 mieszkańców | −20 |
| High Men | – | 0 |
| Klackons | robotnik 3 produkcji, o 20 punktów procentowych mniej niepokojów pod własną władzą | −10 |
| Lizardmen | – | +10 |
| Nomads | +50% premii handlowej | −10 |
| Orcs | mogą zbudować wszystko | 0 |
| Trolls | – | −20 |

Od rasy zależą też: szansa wzrostu osady, tabela niechęci między rasami, niedostępne budynki, jednostki startowe i nazwy miast.

## Wojsko (do zrobienia razem z walką)

| Rasa | Premie zwykłych jednostek | Koszt |
|---|---|---|
| Barbarians | odporność +1 | ×1,5 |
| Beastmen | atak +1, odporność +1, życie ×2 | ×2 |
| Dark Elves | odporność +3, magiczny atak na odległość | ×2,5 |
| Draconians | pancerz +1, odporność +2, latają | ×2,5 |
| Dwarves | odporność +4, życie ×3 | ×2,5 |
| Gnolls | atak +2 | ×1 |
| Halflings | atak −1, odporność +2 | ×1,5 |
| High Elves | trafienie +10%, odporność +2 | ×1,5 |
| Klackons | pancerz +2, odporność +1 | ×2 |
| Lizardmen | pancerz +1, życie ×2, pływają | ×1 |
| Trolls | atak +2, odporność +3, życie ×4, tylko 4 postacie w oddziale | ×3 |

High Men, Nomads i Orcs nie mają premii. Od tabeli są wyjątki, np. jednostki uniwersalne.

## To samo miasto bazowe, różne rasy

Teren i założenia z [scenariusza bazowego](scenariusz-bazowy.md), własna władza, bez premii z ksiąg i twierdzy. Scenariusz produktywności, tylko budynki dostępne dla rasy. Liczby w turze 200; złoto po odjęciu utrzymania i razem z Trade Goods.

| Rasa | Koniec listy w turze | Budynki z listy | Ludność | Produkcja | Złoto | Moc |
|---|---|---|---|---|---|---|
| Klackons | 80 | 11 | 19 490 | 95 | 62 | 1 |
| Lizardmen | 87 | 9 | 21 720 | 33 | 36 | 3 |
| Halflings | 105 | 14 | 20 480 | 66 | 39 | 6 |
| Trolls | 106 | 11 | 17 490 | 44 | 33 | 3 |
| Barbarians | 108 | 14 | 22 630 | 63 | 41 | 6 |
| Gnolls | 109 | 12 | 18 880 | 57 | 38 | 3 |
| Dwarves (własna lista) | 115 | 13 | 17 140 | 82 | 70 | 6 |
| Draconians | 130 | 16 | 18 880 | 57 | 35 | 15 |
| Beastmen | 135 | 17 | 20 240 | 72 | 40 | 16 |
| High Men, Orcs | 135 | 17 | 20 240 | 72 | 40 | 6 |
| Nomads | 141 | 17 | 18 880 | 69 | 44 | 6 |
| Dark Elves | 147 | 17 | 17 490 | 69 | 34 | 23 |
| High Elves | 147 | 17 | 17 490 | 69 | 34 | 14 |

- Kolejność budowy liczono dla ludzi. Dla innych ras może nie być najlepsza.
- Krasnoludy ze wspólną listą z sekcji `[domyslny]` scenariusza bezpieczeństwa kończą 14 budynków w turze 105, czyli szybciej niż z własną listą. Własna lista do przeglądu, `OPEN`.
- Scenariusz bezpieczeństwa wymaga dopłat u ras Dark Elves, High Elves (15 tur), Klackons (11), Draconians (7), Trolls (4) i Halflings (1).
