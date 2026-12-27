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
| Klackons | 80 | 11 | 20 120 | 98 | 66 | 1 |
| Lizardmen | 86 | 9 | 22 600 | 34 | 39 | 3 |
| Halflings | 104 | 14 | 21 210 | 70 | 43 | 6 |
| Trolls | 104 | 11 | 18 120 | 44 | 35 | 3 |
| Barbarians | 105 | 14 | 23 680 | 68 | 45 | 6 |
| Gnolls | 107 | 12 | 19 560 | 61 | 41 | 3 |
| Dwarves (własna lista) | 113 | 13 | 17 740 | 82 | 70 | 6 |
| Draconians | 128 | 16 | 19 560 | 61 | 39 | 15 |
| Beastmen | 133 | 17 | 20 950 | 72 | 40 | 16 |
| High Men, Orcs | 133 | 17 | 20 950 | 72 | 40 | 6 |
| Nomads | 138 | 17 | 19 560 | 75 | 50 | 6 |
| Dark Elves | 144 | 17 | 18 120 | 69 | 36 | 24 |
| High Elves | 144 | 17 | 18 120 | 69 | 36 | 15 |

Tabela przeliczona 2026-12-28, po zmianie zasady nadwyżki mieszkańców. Uwagi niżej o liście krasnoludów i dopłatach są sprzed zmiany.

- Kolejność budowy liczono dla ludzi. Dla innych ras może nie być najlepsza.
- Krasnoludy ze wspólną listą z sekcji `[domyslny]` scenariusza bezpieczeństwa kończą 14 budynków w turze 105, czyli szybciej niż z własną listą. Własna lista do przeglądu, `OPEN`.
- Scenariusz bezpieczeństwa wymaga dopłat u ras Dark Elves, High Elves (15 tur), Klackons (11), Draconians (7), Trolls (4) i Halflings (1).
