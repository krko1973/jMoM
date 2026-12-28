# Symulator pojedynku

**Stan:** działa od 2026-12-28, czeka na weryfikację użytkownika. Otwiera go przycisk „Symulacja pojedynku” po prawej stronie górnej belki.

Zasady pochodzą z wiki Fandom (kopia lokalna) i z oficjalnej instrukcji: [instrukcja gry](https://ftp.matrixgames.com/pub/MasterOfMagicClassic/manual.pdf), strony 91–95. Jeśli nie napisano inaczej, źródło nie podaje wersji gry („wersja nieokreślona”).

## Założenia użytkownika (2026-12-28)

- Atakującym i obrońcą może być dowolna jednostka dowolnej rasy.
- Jednostki stoją 5 pól od siebie na wirtualnym placu, więc atakujący musi podejść.
- Tury przełącza się ręcznie, a po każdej widać parametry obu stron.
- Walka uwzględnia ataki na odległość, dużą tarczę, truciznę, Haste, strach, rzuty i cechy bierne oraz kamienienie.
- Pełne scenariusze bohaterów i potworów powstaną później.

## Okienko

| Element | Działanie |
|---|---|
| Listy po obu stronach | Rasa albo „Stwory: magia”, jednostka, poziom doświadczenia, Haste. Zmiana zaczyna walkę od nowa |
| Parametry | Stan po ostatniej turze. Na czerwono to, co się zużyło |
| Tabela | Stan przed walką i po każdej turze. A: atakujący, O: obrońca |
| Opis | Kroki walki, najnowsza tura na górze. „Pokaż kości” dodaje wynik każdej kości |
| Następna tura, Do końca | Jedna tura albo reszta walki |
| Powtórz te same rzuty, Nowe rzuty | Ta sama walka od początku albo nowe losowanie |
| Seria 1000 walk | Procent zwycięstw, średnia liczba tur i życie, które zostaje |
| Obrońca sam atakuje wręcz | Domyślnie włączone. Po wyłączeniu obrońca tylko strzela i kontratakuje |

„Walka nr” na końcu opisu razem z wyborem jednostek i ustawieniami wyznacza wszystkie rzuty. Wystarczy je podać, żeby odtworzyć walkę przy sprawdzaniu błędu.

Symulator nie zmienia niczego w trwającej grze.

## Tura

Najpierw rusza się obrońca, potem atakujący i tak na zmianę. Atakujący to ten, kto wszedł na pole przeciwnika, np. do ruin. Źródła:

- instrukcja, s. 91: obrońca pierwszy rusza swoje jednostki, potem atakujący;
- [Elemental Armor](https://masterofmagic.fandom.com/wiki/Elemental_Armor): obrońcy zawsze strzelają pierwsi.

Dlatego pająk w ruinach może rzucić sieć, zanim gracz się ruszy. Kolejność zmienia wpis `zaczyna` w `walka.ini`.

**`ACCEPTED` (użytkownik, 2026-12-28):** obie strony atakują w swoim ruchu. A atakuje, B kontratakuje, potem B atakuje, A kontratakuje. Na kontratak nikt nie odpowiada.

Każda strona, dopóki ma ruch, robi pierwszą możliwą rzecz z listy:

1. czar jednostki, raz na walkę: leczenie, gdy brakuje 5 życia albo połowy; Doom Bolt; Fireball, gdy daje więcej kości ataku niż strzał albo nie da się strzelać;
2. strzał, dopóki ma amunicję, także z sąsiedniego pola;
3. atakujący podchodzi;
4. walka wręcz z sąsiedniego pola.

To zachowanie jest założeniem jMoM, zastępuje decyzje gracza. Koszty ruchu są z oryginału ([Movement Allowance](https://masterofmagic.fandom.com/wiki/Movement_Allowance)): krok kosztuje 1, walka wręcz połowę pełnego ruchu, strzał 10 albo wszystko, co zostało, czar wszystko. Kto ma jeszcze pół punktu, może wykonać następną czynność. Dlatego jednostka, która nie musi iść, atakuje wręcz dwa razy w swoim ruchu. Tak samo jest w przykładzie z instrukcji (s. 93–95): Basilisk atakuje Elven Lords dwa razy w jednej turze i dwa razy dostaje kontratak.

Walka trwa najwyżej 25 tur ([walka.md](walka.md)).

## Kolejność w walce wręcz

Źródła: [Melee Attack](https://masterofmagic.fandom.com/wiki/Melee_Attack), [Counter Attack](https://masterofmagic.fandom.com/wiki/Counter_Attack), [Haste](https://masterofmagic.fandom.com/wiki/Haste).

| Krok | Kto | Co |
|---|---|---|
| 1 | Atakujący | Rzut albo zionięcie; z Haste dwa razy |
| 2 | Atakujący | Spojrzenie |
| 3 | Obrońca | Spojrzenie |
| 4 | Obaj | Strach |
| 5 | Obaj naraz | Cios i kontratak; z Haste każda strona po dwa |

- Figury zabite we wcześniejszym kroku później już nie walczą.
- **First Strike** działa tylko u tego, kto sam atakuje: jego pierwszy cios wyprzedza kontratak. Wtedy kolejność to strach obrońcy, pierwszy cios, strach atakującego, reszta ciosów. Drugi cios z Haste nie korzysta z First Strike. Negate First Strike u obrońcy przywraca zwykłą kolejność.
- Trucizna, kamienny dotyk, wysysanie życia i Immolation towarzyszą każdemu atakowi, który ma siłę co najmniej 1.
- Jednostka naziemna sama nie zaatakuje latającej, chyba że rzuca, zionie albo ma spojrzenie. Kontratakować może zawsze.

## Obrażenia

Źródła: [Conventional Damage](https://masterofmagic.fandom.com/wiki/Conventional_Damage), [Defense](https://masterofmagic.fandom.com/wiki/Defense), [To Hit](https://masterofmagic.fandom.com/wiki/To_Hit).

- Każda figura atakuje osobno. Za każdy punkt siły rzuca kością dziesięciościenną, trafia zwykle przy 8, 9 i 10 (30%).
- Pierwsza figura celu rzuca kością za każdy punkt obrony, blokuje też przy 30%. Gdy zginie, reszta trafień przechodzi na następną, która broni się od nowa. Przy ciosach i strzałach oryginał liczy każdą figurę jak zdrową.
- Łuk, proca i głaz tracą 10 punktów szansy za każde pełne 3 pola odległości, magia nie traci nic. Z 5 pól jest to 10 punktów. Long Range ogranicza karę do 10.
- Każde dwa ataki przyjęte w tym samym ruchu przeciwnika obniżają szansę kontrataku o 10 punktów. Szansa nigdy nie spada poniżej 10%.

| Cecha | Działanie w symulatorze |
|---|---|
| Large Shield | Obrona +2 przeciw wszystkiemu poza walką wręcz |
| Armor Piercing, Lightning Breath | Obrona celu dzielona przez 2, w dół |
| Missile, Magic, Fire Immunity | Obrona 50 przeciw swojemu rodzajowi ataku |
| Weapon Immunity | Obrona co najmniej 10 przeciw zwykłym jednostkom, bez magicznych ataków |
| Illusion | Obrona celu 0, chyba że ma Illusions Immunity |
| Invisibility | Nie da się do niego strzelać, ataki trafiają o 10 punktów rzadziej |
| Lucky | Trafienie i blok +10 punktów, odporność +1 |
| Poison Touch N | Każda atakująca figura wymusza N rzutów na odporność, nieudany zabiera 1 życie |
| Cause Fear | Każda figura wroga rzuca na odporność; nieudany oznacza brak ciosu w tym starciu |
| Stoning Gaze, Death Gaze | Każda figura celu rzuca na odporność z karą; nieudany zabija figurę |
| Stoning Touch | Rzut za każdą atakującą figurę; nieudany zabiera życie całej figury |
| Doom Gaze, Doom Bolt | Pewne obrażenia bez obrony |
| Life Steal | Obrażenia równe różnicy między rzutem a odpornością, połowa wraca do atakującego |
| Immolation, Fireball | Osobny atak na każdą figurę; figura nie traci więcej, niż ma życia |
| Regeneration | 1 życie na koniec własnego ruchu; skamienienia nie leczy |

Rzut na odporność jest udany, gdy wynik nie przekracza odporności, więc od 10 w górę jednostka jest bezpieczna.

## Dane jednostek

- `source/konfiguracja/jednostki.ini`: 118 zwykłych jednostek 14 ras. Okręty i katapulty są wspólne dla kilku ras.
- `source/konfiguracja/stwory.ini`: 44 stwory. Żadna zwykła jednostka nie zamienia w kamień ani nie budzi strachu, więc bez stworów nie dałoby się tego sprawdzić.
- `source/konfiguracja/walka.ini`: szanse, kary, premie z poziomów, odległość.

| Rasa | Jednostek | Rasa | Jednostek |
|---|---|---|---|
| Barbarians | 10 | High Elves | 12 |
| Beastmen | 13 | High Men | 14 |
| Dark Elves | 12 | Klackons | 7 |
| Draconians | 12 | Lizardmen | 7 |
| Dwarves | 8 | Nomads | 12 |
| Gnolls | 8 | Orcs | 14 |
| Halflings | 7 | Trolls | 8 |

Dane zwykłych jednostek sprawdzono dwiema drogami:

- wyliczone wartości dla poziomów porównano z tabelami na stronach jednostek: 3592 zgodne, 23 różne;
- wartości bazowe porównano z [Comparative Table of Normal Units](https://masterofmagic.fandom.com/wiki/Comparative_Table_of_Normal_Units): 702 zgodne, 1 różna. Tabela nie pozwoliła porównać pięciu jednostek Engineers.

Danych stworów nie porównano z drugim źródłem.

### Rozbieżności w źródle

| Jednostka | Problem | Przyjęto |
|---|---|---|
| Gnoll Settlers | Odporność 4 w ramce, 5 w tabeli poziomów | 4, jak u innych Gnolls i w tabeli porównawczej |
| Javelineers | Odporność 5 w ramce i tabeli poziomów, 6 w tabeli porównawczej | 5 |
| Troll Shamans | Życie w tabeli poziomów o 1 za duże na poziomach Veteran i Ultra-Elite | Zwykłe premie z poziomu |
| Paladins | Tabela poziomów wyższa o 1 | Zgodne: tabela wlicza ich własny Holy Bonus |
| Nomad Priests | Strona podaje rasę High Men | Nomads, tak mówi treść strony |
| Nomad Magicians | Według strony nie da się ich zbudować w grze | Pominięci |

## Błędy oryginału

Według decyzji o wersji wzorcowej symulator stosuje poprawki z nieoficjalnych łatek:

- Cause Fear w 1.31 nie działa u obrońcy, a u atakującego straszy też jego samego. W symulatorze działa u obu stron.
- Lucky w 1.31 dodatkowo osłabia ataki wręcz na szczęściarza. W symulatorze nie.
- Weapon Immunity razem z Missile Immunity w 1.31 daje obronę tylko 10. W symulatorze wygrywa wyższa.
- Weapon Immunity działa też przeciw rzutom, jak od wersji 1.40.

## Do decyzji użytkownika (`OPEN`)

1. **Czy obrońca może sam podejść.** Teraz stoi w miejscu i czeka, aż atakujący podejdzie. W prawdziwej bitwie mógłby wyjść naprzeciw.
2. **First Strike przeciw Stoning Gaze.** Instrukcja (s. 95) mówi, że działają jednocześnie, więc skamieniała figura zdąży uderzyć. Fandom stawia spojrzenie wcześniej i tak działa symulator.
3. **Lepsza taktyka atakującego.** Teraz strzelec strzela od razu z 5 pól z karą 10 punktów i nie podchodzi, dopóki ma amunicję.

## Niepewne albo uproszczone

- Wysysanie życia leczy połowę zadanych obrażeń, zaokrągloną w dół. Fandom opisuje to jako obserwację („seems”).
- Spojrzenie to jeden ukryty atak o sile 1 na całą jednostkę. Źródło nie mówi, czy każda z czterech figur Gorgons wykonuje go osobno.
- Kara do kontrataku liczy starcie z Haste jako jeden atak.
- Holy Bonus i Resistance to All działają tylko na samą jednostkę, bo w pojedynku nie ma innych.
- Do scenariuszy bohaterów (przykład użytkownika): [Aerie the Illusionist](https://masterofmagic.fandom.com/wiki/Aerie_the_Illusionist) strzela atakiem Illusion, który omija obronę także przy Magic Immunity, więc szybko niszczy Paladins.
- Plac jest pusty: bez terenu, murów, węzłów i broni magicznej. Okręty walczą na nim jak jednostki lądowe.
- Caster, Web Spell, Summon Demons, Dispel Evil, Create Undead, Teleporting i podobne cechy jeszcze nie działają. Okienko wymienia je jako „bez wpływu na symulację”. Dotyczy to także czarów Arch Angel, Djinn i Efreet; dwaj ostatni strzelają, płacąc 3 many za strzał.

## Scenariusze testów

Plik `source/test/jmom/combat/CombatTests.java`, uruchamia go `source/testy.sh`. Większość scenariuszy ma z góry ustalone wyniki kości, więc sprawdza dokładny przebieg, a nie średnią.

| Nr | Co sprawdza |
|---|---|
| D1–D4 | Liczba jednostek w rasach, zgodność osadników i budynków z danymi ras, wartości poziomów, odrzucanie błędów w plikach |
| W1 | Przykład z artykułu Defense: 7 trafień w High Men Cavalry |
| W2 | Przykład [Multi-Gaze](https://masterofmagic.fandom.com/wiki/Combat_Examples/Multi-Gaze): Chaos Spawn i Hydra, 54 obrażenia, zostają 4 głowy |
| W3 | Przykład z artykułu [Regeneration](https://masterofmagic.fandom.com/wiki/Regeneration): Elven Lords |
| K1–K5 | Kolejność kroków: zwykła, z Haste, pełna z rzutem, spojrzeniami i strachem, First Strike, Negate First Strike |
| S1–S2 | Szansa trafienia i obrona dla każdego rodzaju ataku i każdej odporności |
| C1–C7 | Trucizna, strach, kamienienie, wysysanie życia, ogień, regeneracja, premie |
| T1–T6 | Dojście przy różnym ruchu, strzały, latający i niewidzialni, czary, limit tur, zachowanie obrońcy |
| T7 | Ustawienia z plików: obrońca rusza się pierwszy, każda strona atakuje, a druga kontratakuje, limit 25 tur |
| M1 | Średnie obrażenia z 40 000 ataków zgodne z osobnym wzorem |
| M2 | Ten sam numer walki daje te same rzuty |
| M3 | Każda ze 162 jednostek przeciw każdej (26 244 walki): koniec w limicie, życie, figury i amunicja w zakresie |

Ekran sprawdza `Walkthrough`: wybór każdej jednostki po obu stronach, tury, powtórkę, serię i to, że gra pod spodem się nie zmienia. `SmallWindows` sprawdza, czy okienko mieści się w 1200 × 720.

Czego testy nie sprawdzają: zgodności z prawdziwą walką w oryginale. Do tego potrzebne są zrzuty z gry użytkownika.
