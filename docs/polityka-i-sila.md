# Polityka, siła i chwała

**Status:** zasady oryginału z lokalnej bazy Fandomu (2026-12-28), do przeglądu. Wersja 1.31, gdy tak podano, w innych miejscach nieokreślona. Na samotnej wyspie nie ma innych czarodziejów, więc polityka jest na później.

## Życzenia użytkownika (2026-12-28)

- W [oknie początku tury](interfejs.md#okno-wydarzeń-na-początku-tury) płaski pas z najwyżej 4 czarodziejami, znanymi i nieznanymi: jaki mają stosunek do gracza i czy się zmienia.
- Na dole okna paski siły gracza, osobno wojsko i gospodarka, oraz wynik gry na tle maksimum.
- Wygląd całości `ACCEPTED` (2026-12-28): [szkic](szkic-wydarzenia-rzuty.png).
- Siłę liczymy po swojemu, a nie wzorem oryginału: `ACCEPTED` (2026-12-28). Sam wzór to na razie propozycja, patrz [niżej](#własny-wzór-na-siłę-propozycja).
- Czerwony znacznik na pasku w szkicu to najsilniejszy znany rywal. Znacznik dla każdego znanego czarodzieja, w jego kolorze i z pierwszą literą imienia: `ACCEPTED` (2026-12-28).

## Jak gra mierzy siłę

| Ekran | Co pokazuje | Źródło |
|---|---|---|
| Astrologer (F5) | Trzy paski na czarodzieja: Army Strength, Magic Power, Spell Research | [SW Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen), [Event](https://masterofmagic.fandom.com/wiki/Event) |
| Historian (F4) | Wykres łącznej siły w czasie | [SW Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen) |
| Chancellor (F6) | Wszystkie wiadomości z początku tury jeszcze raz | [SW Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen) |

- W łatce 1.50 wykres Historian to suma ludności, siły wojska i produkcji mocy, a pasek wojska ma wartość 1–200 z sumy siły bojowej wszystkich oddziałów ([Unofficial Patch 1.50](https://masterofmagic.fandom.com/wiki/Unofficial_Patch_1.50), [Military Modifier](https://masterofmagic.fandom.com/wiki/Military_Modifier)).
- Dokładnego wzoru pasków z 1.31 w bazie nie ma. W dyplomacji 1.31 wojsko liczono według kosztu oddziałów i tylko na kontynencie z twierdzą tego czarodzieja ([Military Modifier](https://masterofmagic.fandom.com/wiki/Military_Modifier)).
- Paska samej gospodarki oryginał nie ma, więc będzie to dodatek jMoM. Oba paski liczymy według własnego wzoru.

## Własny wzór na siłę (propozycja)

**Status:** druga wersja, po uwagach użytkownika; przyjęta na początek i do zmiany po testach (użytkownik, 2026-12-28). W grze jeszcze nie działa.

**Oddział.** Siła = pierwiastek z (atak × wytrzymałość), przeliczony tak, żeby rekruci Barbarian Spearmen mieli 10 punktów.

- Atak: ile obrażeń cały oddział średnio zadaje jednym atakiem, średnia dla przeciwników z obroną 3, 6 i 10. Przebijanie pancerza (także Lightning Breath) liczy połowę obrony. Strzał liczy się podwójnie. Gdy oddział walczy wręcz i strzela, słabszy atak liczy się w połowie. Zionięcia i rzuty liczą się w połowie. First Strike daje 15%. Spojrzenia, trucizna, wysysanie życia i czary bojowe dają dodatek.
- Wytrzymałość: życie wszystkich figur razy to, ile obrażeń zatrzymuje obrona. Mnożniki: Magic Immunity 2; Invisibility 1,5; latanie 1,4; Regeneration, Weapon Immunity, Cause Fear i Life Steal po 1,3; Lucky 1,2. Każdy punkt odporności ponad 6 dodaje 3%.
- Doświadczenie wchodzi samo, bo poprawia atak, trafienie, obronę, odporność i życie.

**Wojsko** to pierwiastek z sumy kwadratów siły oddziałów (propozycja Claude'a, `OPEN`). Silne oddziały liczą się przez to więcej niż tłum słabych, a wynik nie rośnie do dziesiątek tysięcy. Przykłady: 100 oddziałów War Trolls to 630, 3 Sky Drake to 568, 16 Great Drake to 1232. Skutek uboczny: dwa razy większe takie samo wojsko daje wynik większy o 41%, a nie o 100%.

**Gospodarka** to suma ze wszystkich miast na turę: tysiące mieszkańców + produkcja + złoto + moc + badania.

**Pasek:** pełny oznacza najsilniejszego znanego czarodzieja, razem z graczem.

| Oddział (najniższy poziom, stwory bez poziomu) | Siła |
|---|---|
| Barbarian Spearmen | 10 |
| High Men Swordsmen | 13 |
| Phantom Warriors | 23 |
| Slingers | 25 |
| Warlocks | 33 |
| High Men Pikemen | 42 |
| Phantom Beast | 51 |
| Golem | 56 |
| Berserkers | 57 |
| War Trolls | 63 |
| Hammerhands | 75 |
| Paladins | 100 |
| Great Wyrm | 295 |
| Great Drake | 308 |
| Sky Drake | 328 |
| Death Knights | 336 |

Barbarian Spearmen z doświadczeniem: Regular 14, Veteran 15, Elite 35, Ultra-Elite 44, Champion 78.

Sprawdzenie w symulatorze pojedynku: 149 jednostek z atakiem, każda z każdą, po 12 walk na parę. Tam, gdzie wynik był wyraźny, wyższą siłę miał zwycięzca w 94,5% par. Wagę strzału i czarów dobrano na tych samych walkach, a pozostałe mnożniki ustalił Claude na oko.

- Najbardziej zawyżone są Phantom Warriors, a zaniżone Warlocks i Night Stalker. Sumy wojska, bitew wielu oddziałów i bohaterów nie sprawdzono.
- Opinie graczy z poradnika PG (10.3): najlepszy przywoływany stwór to Sky Drake, dalej Great Wyrm i Great Drake. Zgadza się to z oceną Sky Drake. Death Knights autorzy stawiają wyraźnie niżej, a u nas są najwyżej, więc ich ocena jest do sprawdzenia.
- Sky Drake i Great Drake: gdy pierwszy rusza Great Drake, Sky Drake wygrywa 57% walk, a przegrywa 3%; gdy pierwszy rusza Sky Drake, przegrywa 98%. W symulatorze ten, kto podchodzi, zwykle daje przeciwnikowi pierwszy cios.
- W pojedynku nie ma czarów czarodzieja ani wsparcia, więc Magic Immunity widać tam za słabo. Jej mnożnik podniesiono po uwagach użytkownika o Sky Drake i Paladins. W samym pojedynku Paladins częściej przegrywają z Hammerhands.

## Wynik gry

[Score](https://masterofmagic.fandom.com/wiki/Score), wersja nieokreślona. Punkty liczy się na końcu gry:

| Za co | Punkty |
|---|---|
| Znany czar | 1 |
| Tysiąc mieszkańców | ½ |
| Pokonany czarodziej | 50 |
| Chwała | 2 za każdy punkt |
| Czas, tylko przy wygranej | 2000 minus 2 za każdą turę |
| Spell of Mastery | 250 |

Mnożnik trudności: Intro ½, Easy ¾, Normal 1, Hard 2, Impossible 3. Gra podaje wynik jako procent z 8000. To punkt odniesienia, a nie maksimum.

## Chwała

[Fame](https://masterofmagic.fandom.com/wiki/Fame), wersja nieokreślona. Artykuł nie mówi, żeby trudność zmieniała zdobywanie chwały.

| Mieszkańcy miasta (tys.) | Zdobycie | Zrównanie z ziemią albo utrata |
|---|---|---|
| 1–4 | 0 | −1 |
| 5–8 | 0 | −2 |
| 9–12 | +1 | −3 |
| 13–16 | +2 | −4 |
| 17 i więcej | +3 | −5 |

- Zdobycie twierdzy czarodzieja: dodatkowo +5. Pokonanie albo wygnanie go: jeszcze +5.
- Wygrana bitwa: +1 za zabicie co najmniej 4 oddziałów, +1 za zabicie stwora Very Rare. Liczba własnych oddziałów nie ma znaczenia.
- Przegrana bitwa: tak samo na minus, a za poległego bohatera dodatkowo minus połowa jego poziomu.
- Famous: +10 na start. Just Cause: +10, dopóki trwa. Bohater z Legendary: +3 za każdy jego poziom.
- Każdy punkt chwały obniża utrzymanie wojska o 1 złota na turę. Chwała nie spada poniżej zera.

## Polityka

Stosunek dwóch czarodziejów to liczba od −100 do +100 ([Visible Relation](https://masterofmagic.fandom.com/wiki/Visible_Relation)). Oryginał pokazuje tylko słowo:

Hate (do −81), Troubled (−80), Tense (−60), Restless (−40), Unease (−20), Neutral (0), Relaxed (+20), Calm (+40), Peaceful (+60), Friendly (+80), Harmony (+100). W nawiasach początek przedziału od strony skrajnej.

Co zmienia stosunek ([Diplomatic Reaction](https://masterofmagic.fandom.com/wiki/Diplomatic_Reaction), 1.31):

| Kiedy | Zmiana przed poprawkami |
|---|---|
| Wizard's Pact, co turę, szansa 50% | +1 do +3 |
| Alliance, co turę, szansa 50% | +1 do +6 |
| Gracz ma większe wojsko, do 5% na turę | −10 |
| Gracz ma za dużo miast: 3, 6 albo 9 zależnie od wielkości lądu; szansa 25% na turę | do −15 |
| Oddział w zasięgu cudzego miasta, szansa 5% na turę | −1 do −5 |
| Zdobycie cudzego miasta | −40 i wojna |
| Pokonanie albo wygnanie innego czarodzieja | −40 albo −20 u wszystkich |
| Crusade i inne wrogie czary globalne | zależnie od czaru, np. −10 |

Potem gra poprawia tę zmianę według obecnego stosunku i charakteru czarodzieja. Lawful bierze urazy podwójnie, a Charismatic gracza zmniejsza je o połowę.

- Ostrzeżenie „budujesz za dużo wojska” w 1.31 dotyczy tylko gracza; łatka 1.50 je usuwa.
- Przed turą 100 AI nie wypowiada wojny graczowi ([Need for War](https://masterofmagic.fandom.com/wiki/Need_for_War)).
- Co turę z szansą 1/7 AI rozważa propozycję dla gracza ([AI to Player Diplomacy](https://masterofmagic.fandom.com/wiki/AI_to_Player_Diplomacy)).

### Nawiązanie kontaktu

| Czar | Co odsłania | Kontakt z czarodziejami |
|---|---|---|
| [Nature Awareness](https://masterofmagic.fandom.com/wiki/Nature_Awareness) (Nature, 800 many) | obie płaszczyzny, miasta i oddziały | tak, od razu ze wszystkimi i na stałe |
| [Awareness](https://masterofmagic.fandom.com/wiki/Awareness) (Arcane, 500 many) | miasta na obu płaszczyznach | nie |
| [Earth Lore](https://masterofmagic.fandom.com/wiki/Earth_Lore) | część mapy | nie |

Wersja nieokreślona. Źródła opisują czar rzucony przez gracza. Co dzieje się, gdy Nature Awareness rzuci AI, w bazie nie znaleziono.

## Co jeszcze gra losuje co turę

Przegląd zdań o turze i losowaniu w całej lokalnej bazie Fandomu (2026-12-28). Poza gośćmi, zdarzeniami, najeźdźcami i potworami:

| Co | Szansa | Źródło |
|---|---|---|
| Osada rośnie o 1–3 domki albo maleje o 1–2 | zależnie od miejsca / 5% | [Outpost](https://masterofmagic.fandom.com/wiki/Outpost) |
| Trwające zdarzenie się kończy, najwcześniej po 5 turach | 5% albo rosnąca | [Event](https://masterofmagic.fandom.com/wiki/Event) |
| Wulkan zmienia się w górę | 2% | [Raise Volcano](https://masterofmagic.fandom.com/wiki/Raise_Volcano), 1.31 |
| Czary na miasta i czary globalne | zależnie od czaru | [faza-mapa-i-zdarzenia.md](faza-mapa-i-zdarzenia.md) |
| Stosunki i propozycje czarodziejów | tabela wyżej | jak wyżej |

## Obserwacje użytkownika o walce

- AI atakuje wszystkim naraz i nie wycofuje osłabionych oddziałów.
- Użytkownik wygrywał, wymieniając osłabione oddziały na świeże, bez strat własnych. Pole walki w jMoM musi na to pozwalać.
- Czarodziej z Trollami bywa słaby gospodarczo, a silny militarnie. Trolls nie mogą budować University ([Trolls](https://masterofmagic.fandom.com/wiki/Trolls)). To powód, żeby pokazywać dwa osobne paski.
