# Figurki jednostek

**`ACCEPTED` (użytkownik, 2026-12-28):** styl „malowana miniatura”: ciemny kontur, światło i cień ([szkic](szkic-figurek.png), wiersz A). Broń trzymana z przodu.

Wszystkie figurki rysuje kod jMoM. Nie ma w nich grafik z oryginału, więc mogą być w repozytorium. Wygląd ras i jednostek specjalnych oparto na opisach z wiki Fandom (działy „Physical Description”, wersja nieokreślona), np. fioletowa skóra Dark Elves, zielone łuski Draconians, czerwona skóra Orcs.

## Arkusze

Na każdym arkuszu: duży rysunek, oddział w walce i figurka na mapie.

- [Barbarians](figurki/barbarians.png)
- [Beastmen](figurki/beastmen.png)
- [Dark Elves](figurki/dark-elves.png)
- [Draconians](figurki/draconians.png)
- [Dwarves](figurki/dwarves.png)
- [Gnolls](figurki/gnolls.png)
- [Halflings](figurki/halflings.png)
- [High Elves](figurki/high-elves.png)
- [High Men](figurki/high-men.png)
- [Klackons](figurki/klackons.png)
- [Lizardmen](figurki/lizardmen.png)
- [Nomads](figurki/nomads.png)
- [Orcs](figurki/orcs.png)
- [Trolls](figurki/trolls.png)
- [Okręty i katapulta](figurki/okrety-i-katapulta.png)
- [Wszystkie razem](figurki/wszystkie.png)

Po zmianie rysunków arkusze odświeża `source/figurki.sh`.

## Dwie postaci

| Gdzie | Co widać |
|---|---|
| Mapa | Jedna figurka na podstawce w kolorze gracza. W mieście zostaje mały znaczek tarczy |
| Walka | Cały oddział, tyle figur, ile ma jednostka; polegli są ledwie widoczni. Obrońca patrzy w lewo |

Jednostki latające wiszą nad swoim cieniem: Draconians, Manticores, Nightmares, Pegasai, Griffins, Doom Drakes, Wyvern Riders i Air Ship. Nightmares nie mają skrzydeł, bo według opisu galopują w powietrzu.

Kolor gracza jest na ubraniach, tarczach, kropierzach i żaglach.

## Różnice względem opisów

- Minotaurs: opis mówi, że walczą pięściami, a dane dają im Large Shield. Mają tarczę i gołą pięść.
- Settlers jadą wozem z koniem u każdej rasy; Draconian Settlers latają, więc ich wóz dostał skrzydło.
- Slingers mają tuniki w kolorze gracza zamiast różowych i czerwonych.

## Uwagi użytkownika na później (2026-12-28)

Figurki przyjęte, na razie bez zmian. Przy następnym przeglądzie:

- High Elves: wyższe i szczuplejsze;
- Halflings: mniejsze i okrąglejsze.

Dłonie z trzema palcami zostają, tak samo Beastmen podobni do krów i Gnolls podobni do psów.

## Gdzie to jest

- `source/src/jmom/ui/figure/`: kod, który rysuje figurki. Gra nie wczytuje żadnych obrazków, więc nie ma też atlasu.
- `docs/figurki/`: arkusze PNG do oglądania. Gra ich nie używa.

## Jeszcze nie ma

- Stworów (44). W symulatorze pojedynku pozostają kółkami.
- Animacji. Figurki składają się z osobnych części (ręce, nogi, broń, skrzydła), więc da się je później poruszyć.
- Pola walki w rzucie ukośnym; użytkownik przygotuje zrzuty z oryginału.
