# Bohaterowie: grupy, przyrost i historie

**Status:** pomysł historii w oknie zgłoszenia pochodzi od użytkownika (2026-12-28). Historie i zgłoszenia działają w grze od 2026-12-28 na polecenie użytkownika. Same teksty to propozycja Claude'a, `OPEN`; można je zmieniać w `source/konfiguracja/bohaterowie.ini`.

## Zgłoszenia w grze

Zasady z [Hero](https://masterofmagic.fandom.com/wiki/Hero) i [Random Abilities](https://masterofmagic.fandom.com/wiki/Random_Abilities), wzorzec 1.31. Liczby są w `zasady.ini`, sekcja `[bohaterowie]`.

- Szansa na turę: (3% + chwała / 25) / N, najwyżej 10%. N to 1 bez bohaterów, 2 przy jednym lub dwóch, 3 przy trzech lub czterech, 4 przy pięciu. Szóstka to komplet. Famous podwaja szansę.
- Trudność według [F-5](rozbieznosci.md). Żeby połowa z 1% na Normal nie zaokrągliła się do zera, kostka ma 1000 ścianek.
- Przychodzi losowy bohater, dla którego gracz ma dość chwały i, jeśli trzeba, księgę Life albo Death. Torin nie przychodzi sam. Deth Stryke mimo imienia nie wymaga księgi, jak w oryginale (`ACCEPTED`, 2026-12-28).
- Cena: 100 + 10 × wymagana chwała, za każdy poziom ponad pierwszy 25% więcej. Charismatic płaci połowę.
- Odmowa daje bohaterowi poziom, najwyżej do Championa. Tak samo działa koniec tury bez odpowiedzi i brak złota. Oryginał o braku złota milczy; jMoM mówi, kto chciał przyjść, bo udany rzut i tak widać.
- Umiejętności losują się raz, na początku gry.
- Bohater staje w stolicy. Nie je żywności. Bez żołdu odchodzi i może wrócić z tym samym doświadczeniem.
- Działają: Noble, Sage, Legendary, Armsmaster, zasięg widzenia i zmniejszanie utrzymania przez chwałę. Reszta czeka na walkę, czary i drogi. Ruch na razie jak u wszystkich: jedno pole.
- W pliku są też czary, których Morgana, Elana, Ravashack i Torin przez błędy nie dostawali w 1.31.

## Skąd są dane

- Strony „Hero Compendium” (autor podpisany rearls, 1996, [masterofmagic.info](https://www.masterofmagic.info/Document/brax.php)), zapisane przez użytkownika w `knowledge-local/HeroCompendium/`. Wersja gry nieokreślona.
- „Collecting Heroes” i „Understanding Heroes” z tej samej witryny: skąd się biorą bohaterowie i jak ich dobierać.
- Podział na 5 grup jest ten sam co na Fandomie ([Hero](https://masterofmagic.fandom.com/wiki/Hero)). Historie z tych stron w bazie Fandomu nie występują; Fandom opisuje wygląd i użycie w walce.
- Osobnej strony nie mają Deth Stryke i Torin. Roland ma stronę z wartościami, ale komentarz autora przepadł. Krótką historię na stronach grup ma cała trójka.
- Teksty niżej są napisane od nowa po polsku. Główny wątek postaci zwykle pochodzi z Compendium, a cele i część szczegółów są wymyślone dla jMoM. Oryginalnych tekstów nie kopiujemy do repozytorium.
- Imiona według Fandomu. Compendium pisze Allora, Gunthar i Death Stryke.
- Poradnik PG (10.11) podaje listę 35 bohaterów z ich czarami. Według niego Torin z powodu błędu nie dostaje własnych czarów, a dodatkowych czarów Morgany autor nigdy nie widział w grze.

## Historie

### Low Level Heroes (chwała 0)

**Bahgtru the Orc Warrior.** Książę z najstarszego rodu orków, równie twardy, co brzydki. Dworskie uczty znudziły go szybciej niż bitwy, więc zabrał topór i ruszył po sławę na własny rachunek.  
*Cel:* dowieść, że tron należy się temu, kto na niego zapracował.

**Brax the Dwarf.** Wnuki mówiły mu, że czas odłożyć topór i pilnować kuźni. Brax wysłuchał, trzasnął drzwiami i zszedł z gór. Od tamtej pory puka do każdego, kto szuka żołnierzy, zwykle jako pierwszy.  
*Cel:* pokazać młodym, że stary krasnolud jeszcze potrafi się bić.

**B'Shan the Dervish.** Kupiec, który dorobił się majątku na jedwabiu i korzeniach, a marzył o wojaczce. Łucznik z niego średni, za to tancerz dobry. Sam dokłada do kasy, byle zabrać go na wyprawę.  
*Cel:* przeżyć przygodę, o której da się opowiadać na targu.

**Gunther the Barbarian.** Rudobrody wojownik z północy, głośny, wesoły i niezbyt bystry. Jednym rzutem topora wygrał zakład o beczkę miodu i uznał, że to jego powołanie.  
*Cel:* znaleźć przeciwnika, który ustoi po pierwszym ciosie.

**Rakir the Beastmaster.** Znaleziono go w lesie jako dziecko i to las go wychował. Tropy czyta jak inni księgi, a ze zwierzętami dogaduje się lepiej niż z ludźmi. W otwartej bitwie czuje się zagubiony.  
*Cel:* ochronić puszczę przed armiami, które ją wycinają.

**Serena the Healer.** Uczyła się leczyć w przytułku przy trakcie, którym wracali ranni. Zrozumiała, że łatwiej ich ocalić na polu bitwy niż po niej, więc spakowała zioła i poszła za wojskiem.  
*Cel:* sprawić, by jak najwięcej żołnierzy wróciło do domu.

**Shuri the Huntress.** Zna ścieżki, których nie ma na żadnej mapie. Przez lata prowadziła karawany przez góry i lasy, a jej strzały nigdy nie wracały do kołczana czyste.  
*Cel:* wytropić bestię, która wymknęła się jej jeden jedyny raz.

**Theria the Thief.** Z każdego miasta wychodziła bogatsza i trochę szybciej, niż zamierzała. Straże pięciu krain znają jej plecy, twarzy nikt. W wojsku szuka schronienia, a może i łupów.  
*Cel:* ukraść coś, czego nie da się sprzedać, bo jest bezcenne.

**Valana the Bard.** W dzień walczy, wieczorem śpiewa przy ognisku, a żołnierze idą za jej głosem chętniej niż za sztandarem. Wrogom miesza w głowach inną melodią.  
*Cel:* ułożyć pieśń o wojnie, którą sama widziała od początku do końca.

**Zaldron the Sage.** Tak stary, że nikt nie pamięta go młodym. Podobno znalazł sposób na upływ lat, lecz zapomniał go zapisać. W każdej bibliotece czuje się jak u siebie.  
*Cel:* odnaleźć brakującą kartę własnych notatek.

### Mid Level Heroes (chwała 5–10)

**Aureus the Golden One.** Kochał złoto ponad wszystko, więc obrażony czarodziej dał mu go tyle, ile zdołał: zamienił w nie jego skórę. Odtąd w każdej karczmie patrzą na niego jak na skarb albo na dziwoląga.  
*Cel:* znaleźć kogoś, kto zdejmie klątwę, i nie zapłacić za to złotem.

**Fang the Draconian.** Urodził się ze skrzydłami i ogniem w piersi, jak cały jego lud, ale to jego ogień widać z sąsiedniej doliny. Ziemia jest dla niego tylko miejscem, na którym leżą pokonani.  
*Cel:* zasłużyć na imię, które smoki wymówią z szacunkiem.

**Greyfairer the Druid.** Należy do tajnego kręgu, który pilnuje źródeł i starych drzew. Gdy ziemia zaczęła chorować od złej magii, krąg wysłał jego, bo najmniej lubił ludzi.  
*Cel:* oczyścić skażone ziemie i ukarać winnych.

**Jaer the Wind Mage.** Jako chłopiec skoczył z wieży, przekonany, że wiatr go poniesie. Złamał nogę i przysiągł, że wiatr jeszcze go posłucha. Dziś niesie na nim całe oddziały.  
*Cel:* dolecieć tam, gdzie wiatr się zaczyna.

**Marcus the Ranger.** Strażnik pogranicza, który widział zbyt wiele spalonych wiosek, by dalej tylko patrzeć. Mówi mało, strzela celnie, a obóz rozbija zawsze tak, żeby widzieć góry.  
*Cel:* zatrzymać następną armię, zanim dojdzie do granicy.

**Reywind the Warrior Mage.** Młodszy brat Takiego. Gdy tamten ćwiczył ciało w klasztorze, on uciekł do gildii czarodziejów, choć miecza nigdy nie odłożył. Mistrzowie mieli mu za złe i jedno, i drugie.  
*Cel:* udowodnić bratu, że zaklęcie i ostrze mogą iść w parze.

**Taki the War Monk.** Sierota wychowany przez mnichów, którzy uczyli go unikać ciosu, zanim nauczyli zadawać. Klasztor opuścił z błogosławieństwem i jedną miską.  
*Cel:* nieść naukę mistrzów i odnaleźć spokój w środku bitwy.

**Tumu the Assassin.** Wychowanek gildii zabójców. Zna każdy trujący korzeń i cenę każdego życia. Zlecenia przyjmuje grzecznie, a zapłatę zawsze z góry.  
*Cel:* wykupić się z gildii, z której nikt dotąd nie odszedł żywy.

### High Level Heroes (chwała 5–20)

**Malleus the Magician.** Badał ogień Chaosu tak długo, aż ogień zaczął badać jego. Odtąd rozmawia z kimś, kogo nikt inny nie widzi, a jego kule ognia są coraz większe.  
*Cel:* dokończyć doświadczenie, którego nie chcieli mu dokończyć w szkole.

**Morgana the Witch.** Mówią, że wędrowny tabor zostawił ją na rozstajach, bo bały się jej nawet konie. Mówią też, że za swą moc oddała duszę. Morgana nie zaprzecza, tylko się uśmiecha.  
*Cel:* odzyskać to, co sprzedała, najlepiej cudzym kosztem.

**Shalla the Amazon.** Królowa plemienia wojowniczek z głębi dżungli. Wyszła z niej, gdy usłyszała, że na świecie są silniejsi od niej, i dotąd żadnego nie znalazła.  
*Cel:* wrócić do swoich z opowieścią o godnym przeciwniku.

**Shin Bo the Ninja.** Jego klan nie istnieje, w każdym razie tak odpowie każdy, kto go zna. Lata ćwiczeń nauczyły go znikać, a znikniętego nikt nie zapyta o imię.  
*Cel:* wypełnić ostatni rozkaz mistrza, o którym nie mówi nikomu.

**Spyder the Rogue.** Połowa opowieści o nim jest zmyślona, a zmyślił je sam. Druga połowa bywa jeszcze dziwniejsza. Żołnierze go uwielbiają, a karczmarze liczą przy nim łyżki.  
*Cel:* dorównać kiedyś własnej legendzie.

**Yramrag the Warlock.** Mroczny elf wygnany za to, że czytał księgi, których starsi zabronili mu nawet dotykać. Zapamiętał z nich najwięcej o błyskawicach.  
*Cel:* wrócić do rodzinnego lasu i odczytać resztę.

### Mid Level Champions (chwała 40, Mystic X 20)

**Aerie the Illusionist.** Córka wędrownych kuglarzy. Długo sądziła, że jej sztuczki to tylko zręczność, aż widownia uciekła przed smokiem, którego nie było. Własnej siły nadal trochę się boi.  
*Cel:* dowiedzieć się, gdzie kończy się złudzenie.

**Alorra the Elven Archer.** Szlachetnie urodzona elfka, uczona przez najlepszych łuczników swego ludu. Bogactwo jej nie cieszy, a łatwe cele nudzą. Służy tylko tym, których sprawę uzna za godną.  
*Cel:* oddać strzał, o którym elfy będą śpiewać przez wieki.

**Deth Stryke the Swordsman.** Zabił więcej smoków, niż większość ludzi widziała. Twierdzi, że odpoczywa i szuka tylko lekkiego zajęcia, żeby nie zardzewieć. Jego lekkie zajęcia przechodzą do kronik.  
*Cel:* znaleźć walkę, po której naprawdę będzie mógł odpocząć.

**Mystic X the Unknown.** Jedni widzą w nim istotę boską, inni przybysza z obcego świata. Za każdym razem umie co innego, jakby dopiero wybierał, kim ma być.  
*Cel:* nieznany; pytany o to, patrzy w niebo.

**Sir Harold the Knight.** Bohater pieśni, które śpiewali już ojcowie dzisiejszych żołnierzy. Ma zamek, majątek i wygodny fotel, i tego fotela znieść nie może. Za miejsce w szeregu sam zapłaci.  
*Cel:* jeszcze raz poprowadzić wojsko do zwycięstwa.

**Warrax the Chaos Warrior.** W noc jego narodzin zgasło niebo i zadrżała ziemia, a Zaldron, który przy tym był, do dziś mówi o tym szeptem. W jego żyłach płynie krew smoka i czysty Chaos. Twarz kryje pod przyłbicą.  
*Cel:* zapanować nad Chaosem, zanim Chaos zapanuje nad nim.

### High Level Champions (chwała 40 i księgi Life albo Death; Torin tylko z czaru Incarnation)

**Elana the Priestess.** Łagodna uzdrowicielka, która pochowała zbyt wielu. Pewnego dnia odłożyła bandaże i podniosła różdżkę. Często podróżuje z Rolandem, a po piętach depcze jej Ravashack.  
*Cel:* zakończyć wojnę i pokonać Ravashacka.

**Mortu the Black Knight.** Stare rękopisy mówią o paladynie, który dla miłości porzucił Bogów Życia i za karę ma wiecznie błąkać się samotnie. Czy to on? Kto pytał, ten już nie opowie.  
*Cel:* uciszyć ostatnich, którzy pamiętają jego prawdziwe imię.

**Ravashack the Necromancer.** Tak długo radził się umarłych, że przejął ich głód. Żywi się cudzym życiem, a sojuszników traktuje jak zapasy. Z Mortu łączy go pogarda dla żywych, z Elaną zadawniona nienawiść.  
*Cel:* własny plan, do którego jesteś mu na razie potrzebny.

**Roland the Paladin.** Jako młody rycerz złożył śluby Bogom Życia i nigdy ich nie złamał. Uderza pierwszy, po bitwie sam opatruje rannych. Bogowie powierzyli mu zadanie, którego nikt inny nie chciał.  
*Cel:* odnaleźć Mortu i położyć kres jego wędrówce.

**Torin the Chosen.** Syn Bogów Życia, zesłany, gdy ważyły się losy świata. Śmierć jest dla niego tylko przerwą: wezwany ponownie, wraca taki, jaki odszedł, z całą pamięcią bitew.  
*Cel:* rozstrzygnąć wojnę po stronie życia.

## Przyrost od poziomu Hero do Demi-God

Według Hero Compendium, bez losowanych umiejętności i przedmiotów. Hero to pierwszy poziom, Demi-God ostatni. Trafienie: 3 oznacza 30%, 10 oznacza 100%.

| Bohater | Atak | Dystans | Obrona | Odporność | Życie | Trafienie | Mana |
|---|---|---|---|---|---|---|---|
| Bahgtru the Orc Warrior | 6 → 14 | rzut 3 → 11 | 4 → 8 | 6 → 14 | 8 → 16 | 3 → 6 | – |
| Brax the Dwarf | 5 → 13 | – | 4 → 8 | 10 → 18 | 10 → 27 | 3 → 6 | – |
| B'Shan the Dervish | 4 → 12 | łuk 4 → 12 | 4 → 8 | 6 → 14 | 6 → 14 | 3 → 6 | – |
| Gunther the Barbarian | 5 → 22 | rzut 3 → 11 | 3 → 7 | 6 → 14 | 9 → 17 | 3 → 6 | – |
| Rakir the Beastmaster | 5 → 13 | – | 4 → 8 | 6 → 14 | 7 → 15 | 3 → 6 | 5 → 45 |
| Serena the Healer | 3 → 11 | magia 6 → 14 | 5 → 9 | 7 → 15 | 5 → 13 | 3 → 6 | 7 → 67 |
| Shuri the Huntress | 5 → 13 | łuk 4 → 12 | 3 → 7 | 6 → 14 | 7 → 15 | 3 → 10 | – |
| Theria the Thief | 5 → 13 | – | 5 → 18 | 6 → 14 | 7 → 15 | 3 → 6 | – |
| Valana the Bard | 4 → 12 | – | 5 → 9 | 6 → 14 | 6 → 14 | 3 → 6 | 5 → 45 |
| Zaldron the Sage | 1 → 9 | magia 6 → 14 | 4 → 8 | 6 → 14 | 5 → 13 | 3 → 6 | 7 → 67 |
| Aureus the Golden One | 6 → 14 | magia 6 → 14 | 6 → 10 | 6 → 14 | 6 → 14 | 3 → 6 | 5 → 45 |
| Fang the Draconian | 7 → 24 | zionięcie 5 → 13 | 5 → 9 | 6 → 14 | 8 → 16 | 3 → 6 | – |
| Greyfairer the Druid | 1 → 9 | magia 8 → 16 | 5 → 9 | 6 → 14 | 5 → 13 | 3 → 6 | 7 → 67 |
| Jaer the Wind Mage | 1 → 9 | magia 6 → 14 | 5 → 9 | 6 → 14 | 5 → 13 | 3 → 6 | 7 → 67 |
| Marcus the Ranger | 6 → 23 | łuk 5 → 13 | 5 → 9 | 6 → 14 | 8 → 16 | 3 → 6 | 5 → 45 |
| Reywind the Warrior Mage | 4 → 12 | magia 4 → 12 | 4 → 8 | 6 → 14 | 7 → 15 | 3 → 6 | 5 → 45 |
| Taki the War Monk | 6 → 14 | – | 5 → 22 | 6 → 14 | 6 → 14 | 3 → 6 | – |
| Tumu the Assassin | 3 → 11 | trucizna 5 | 5 → 9 | 6 → 14 | 6 → 14 | 3 → 10 | – |
| Malleus the Magician | 1 → 9 | magia 8 → 25 | 5 → 9 | 10 → 18 | 5 → 13 | 3 → 6 | 10 → 90 |
| Morgana the Witch | 1 → 9 | magia 8 → 16 | 5 → 9 | 36 → 44 | 5 → 13 | 3 → 6 | 10 → 90 |
| Shalla the Amazon | 7 → 24 | rzut 4 → 12 | 4 → 8 | 36 → 44 | 8 → 16 | 3 → 10 | – |
| Shin Bo the Ninja | 6 → 14 | – | 5 → 9 | 6 → 14 | 7 → 15 | 3 → 10 | – |
| Spyder the Rogue | 7 → 15 | – | 5 → 9 | 6 → 14 | 8 → 16 | 3 → 6 | – |
| Yramrag the Warlock | 1 → 9 | magia 8 → 16 | 5 → 9 | 10 → 18 | 5 → 13 | 3 → 6 | 15 → 135 |
| Aerie the Illusionist | 1 → 9 | magia 5 → 13 | 4 → 8 | 6 → 14 | 5 → 13 | 3 → 6 | 10 → 90 |
| Alorra the Elven Archer | 5 → 13 | łuk 8 → 16 | 6 → 10 | 6 → 14 | 6 → 14 | 3 → 10 | – |
| Mystic X the Unknown | 5 → 13 | magia 5 → 13 | 4 → 8 | 10 → 18 | 8 → 16 | 3 → 6 | 5 → 45 |
| Sir Harold the Knight | 8 → 16 | – | 5 → 9 | 6 → 14 | 9 → 26 | 3 → 6 | – |
| Warrax the Chaos Warrior | 8 → 16 | magia 8 → 25 | 5 → 9 | 9 → 17 | 8 → 25 | 3 → 6 | 10 → 90 |
| Elana the Priestess | 2 → 10 | magia 8 → 25 | 5 → 9 | 6 → 14 | 5 → 13 | 3 → 6 | 12 → 112 |
| Mortu the Black Knight | 9 → 26 | – | 5 → 9 | 6 → 14 | 10 → 27 | 3 → 10 | – |
| Ravashack the Necromancer | 1 → 9 | magia 7 → 24 | 5 → 9 | 6 → 14 | 5 → 13 | 3 → 6 | 12 → 112 |
| Roland the Paladin | 9 → 30 | – | 5 → 9 | 6 → 14 | 8 → 16 | 3 → 6 | – |

Deth Stryke i Torin: brak danych w zapisanych stronach. Odporność 36 u Morgany i Shalli to 6 i premia 30 z Charmed.
