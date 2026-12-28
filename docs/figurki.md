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
- [Wszystkie zwykłe jednostki razem](figurki/wszystkie.png)

Stwory:

- [Arcane](figurki/stwory-arcane.png)
- [Chaos](figurki/stwory-chaos.png)
- [Death](figurki/stwory-death.png)
- [Life](figurki/stwory-life.png)
- [Nature](figurki/stwory-nature.png)
- [Sorcery](figurki/stwory-sorcery.png)
- [Wszystkie stwory razem](figurki/wszystkie-stwory.png)

Bohaterowie:

- [Zwykli](figurki/bohaterowie-zwykli.png) (24, wymagana chwała 0–20)
- [Najsilniejsi](figurki/bohaterowie-najsilniejsi.png) (11: Mystic X, bohaterowie od 40 chwały i Torin)
- [Wszyscy razem](figurki/wszyscy-bohaterowie.png)

[Portrety bohaterów](figurki/portrety.png): rysowane kodem (`Portraits`), do okna, w którym bohater zgłasza się do służby. Styl przyjęty przez użytkownika 2026-12-28 na czterech próbnych (Aerie, Torin, Warrax, Mystic X); resztę przyjął po obejrzeniu, z dwiema poprawkami: Fang to rycerz ze smokiem w tle, a Mystic X ma oczy turkusowe.

Shin Bo jest niewidzialny, a zgłasza się osobiście. Użytkownik wybrał portret B: rozpływa się w dymie ([trzy wersje](figurki/portret-shin-bo.png)).

[Niewidzialni](figurki/niewidzialni.png): ta sama jednostka bez niewidzialności i z nią.

Po zmianie rysunków arkusze odświeża `source/figurki.sh`.

## Dwie postaci

| Gdzie | Co widać |
|---|---|
| Mapa | Jedna figurka na podstawce w kolorze gracza. W mieście zostaje mały znaczek tarczy |
| Walka | Cały oddział, tyle figur, ile ma jednostka; polegli są ledwie widoczni. Obrońca patrzy w lewo |

Jednostki latające wiszą nad swoim cieniem: Draconians, Manticores, Nightmares, Pegasai, Griffins, Doom Drakes, Wyvern Riders i Air Ship. Nightmares nie mają skrzydeł, bo według opisu galopują w powietrzu.

Kolor gracza jest na ubraniach, tarczach, kropierzach i żaglach.

Każdy bohater jedzie konno i wiezie sztandar w kolorze gracza; Fang leci na Doom Drake'u.

Hydra ma dziewięć figur, ale jedno ciało: figury to jej głowy. Zabita głowa znika i zostaje kikut szyi.

## Uwagi użytkownika do stworów (2026-12-28), naniesione

- Magic Spirit: prosty, przezroczysty duszek, bez zbroi.
- Night Stalker: prawie przezroczysty obrys z obiema rękami, bo ma Invisibility.
- Earth Elemental: wysoki słup ciemnej ziemi, bez kamieni.
- Air Elemental: samo tornado, bez twarzy, prawie przezroczyste, bo ma Invisibility. Bez błyskawic, bo walczy tylko wręcz.
- Guardian Spirit: bez aureoli.
- Storm Giant: przezroczysty miecz z błyskawicy. Opis z wiki mówi o wielkiej szabli, więc to świadoma zmiana.

Po tych poprawkach figurki stworów, bohaterów i postać niewidzialna są przyjęte.

Każda jednostka ma drugą postać: półprzezroczysty obrys, gdy jest niewidzialna, z natury (Nightblades, Shin Bo) albo od czaru.

Na później: wróg w ogóle nie widzi oddziału z Invisibility na mapie, więc strzeżone miejsce może wyglądać na puste, a walka zaczyna się po wejściu na pole. W walce widać go dopiero na sąsiednim polu ([Invisibility](https://masterofmagic.fandom.com/wiki/Invisibility), wersja nieokreślona). Obrys jest dla właściciela i dla tych, którzy go wykryli.

Do zrobienia razem z czarami (Fandom, wersja nieokreślona):

- Zaczarowany oddział świeci poświatą w kolorze magii: Sorcery niebieska, Life biała, Nature zielona, Chaos czerwona, Death fioletowa. Widać poświatę najsilniejszego czaru (np. [Flight](https://masterofmagic.fandom.com/wiki/Flight)).
- [Blur](https://masterofmagic.fandom.com/wiki/Blur) działa na całą armię do końca bitwy: każdy punkt obrażeń od ciosu wroga ma 10% szans przepaść. Użytkownik pamięta drżące jednostki z jasnoniebieską obwódką; opis czaru o wyglądzie nie mówi, do sprawdzenia na zrzucie. Oryginał ma w Blur dwa błędy, poprawione w łatce 1.50.

## Różnice względem opisów

- Mystic X: opis mówi o zielonym blasku oczu; użytkownik pamięta turkusowe albo niebieskie i takie są.
- Fang: opis mówi, że na portrecie sam zieje ogniem; u nas robi to jego Doom Drake.
- Sprites mają strój z liści, a Nagas łuskowy gorset.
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

- Okna, w którym bohater zgłasza się do służby. Pokaże portret i figurkę.
- Bohaterów w grze. Są tylko ich rysunki; dane, umiejętności i przychodzenie do gracza to następny krok.
- Animacji. Figurki składają się z osobnych części (ręce, nogi, broń, skrzydła), więc da się je później poruszyć.
- Pola walki w rzucie ukośnym; użytkownik przygotuje zrzuty z oryginału.
