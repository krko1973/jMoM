# Rejestr rozbieżności i luk w źródłach

Rozstrzyga użytkownik. Do czasu decyzji pozycja ma status `OPEN` i nie wolno na niej opierać kodu.

**Źródło SW:** StrategyWiki, 29 stron zapisanych 2026-12-27, lokalna baza `knowledge-local/strategywiki.sqlite`. Wersję 1.31 podaje tylko [strona główna](https://strategywiki.org/wiki/Master_of_Magic) („Latest version”). Pozostałe strony nie wskazują wersji.

**Źródło LP:** [LP Archive](https://lparchive.org/Master-of-Magic/), relacja z rozgrywki z lat 2014–2015, zapisane lokalnie: strona główna, komplet 79 odcinków: rozgrywka (1–35), lore (36–74) i mechaniki (75–79, dział „Reiska's Mechanics Corner”), baza `knowledge-local/lparchive.sqlite`. W żadnym z nich nie ma numeru wersji gry ani wskazania, które reguły zmienił mod. Lore to fabuła autora, nie źródło reguł; dotyczy to także odcinka 68 o podatkach. **Autor grał na modzie własnego projektu**, według niego z niewielkimi zmianami („relatively minor”), opisanymi w osobnym [dokumencie](https://drive.google.com/file/d/0B8wmvPcl58BDaUdfNzk1YUJWMTQ/). Strona główna nie podaje wersji gry bazowej; użytkownik pamięta 1.11, do potwierdzenia. Różnice między LP a SW mogą wynikać z moda lub wersji gry, dlatego liczb z LP nie przyjmować bez sprawdzenia w dokumencie moda.

**Źródło F:** [Fandom](https://masterofmagic.fandom.com/), eksport zapisany lokalnie 2026-12-27: 806 artykułów (komplet z listy) i 166 przekierowań znanych tylko z tytułów, baza `knowledge-local/fandom.sqlite`. Wiele artykułów osobno opisuje wersje 1.31, 1.40 i 1.50, ale nie wszystkie podają wersję.

**Źródło PG:** „Master of Magic: The Complete Strategy Guide”, wersja 4.01 z 2005 r. (Bryan Jacobson, Dan Simpson, dopiski Dirka Pelletta), plik użytkownika `knowledge-local/HeroCompendium/master_of_magic.txt`. Opisuje głównie 1.31 i zawiera listę zmian z pliku README łatki 1.31. To w dużej części opinie i obserwacje graczy, więc przy sprzeczności ważniejszy jest Fandom.

## Co wyjaśnia Fandom (2026-12-27)

**Status: `ACCEPTED` (2026-12-27)** na podstawie decyzji użytkownika, że Fandom jest najbardziej wiarygodnym źródłem. LP-5 rozstrzyga wzór z 1.50, przyjęty w grupie B ([nowosci-1.50.md](nowosci-1.50.md)). Nadal `OPEN`: przebieg walki automatycznej w SW-5. Ta tabela zastępuje statusy z dalszych sekcji. Gdy wersji nie wpisano, źródło jej nie podaje.

| Nr | Co mówi Fandom | Rekomendacja |
|---|---|---|
| SW-1 | Ship Yard mają tylko: Barbarian, Gnoll, High Elf, High Men, Nomads, Orcs, Dark Elves, Draconian ([Ship Yard](https://masterofmagic.fandom.com/wiki/Ship_Yard)). Beastmeni mają z okrętów tylko Trireme ([Beastmen](https://masterofmagic.fandom.com/wiki/Beastmen)) | Beastmeni bez Galleys |
| SW-2 | Maritime Guild budują tylko Barbarian, High Men i Orcs ([Maritime Guild](https://masterofmagic.fandom.com/wiki/Maritime_Guild)) | High Elfowie bez Maritime Guild |
| SW-3 | 30 punktów życia ([Warship](https://masterofmagic.fandom.com/wiki/Warship)) | 30 |
| SW-4 | Lo Pan to wyjątek z 12 punktami, prawdopodobnie przez niedopatrzenie przy zmianie Channelera w łatce ([Lo Pan](https://masterofmagic.fandom.com/wiki/Lo_Pan)); Channeler kosztuje 2 ([Treasure](https://masterofmagic.fandom.com/wiki/Treasure)) | 12, tylko dla Lo Pana |
| SW-5 | Bohater w walce czaruje z własnej puli many, nie zużywa many ani umiejętności czarodzieja, a odległość od twierdzy go nie dotyczy ([Spell Casting Skill](https://masterofmagic.fandom.com/wiki/Spell_Casting_Skill), [Caster](https://masterofmagic.fandom.com/wiki/Caster)) | Własna pula. Hipotezy o walce automatycznej Fandom nie potwierdza ani nie opisuje |
| SW-6 | [Arcanus](https://masterofmagic.fandom.com/wiki/Arcanus) | Arcanus |
| SW-7 | Mechanicians' Guild: High Elves, High Men, Nomads, Orcs, Beastmen, Dark Elves ([Mechanicians' Guild](https://masterofmagic.fandom.com/wiki/Mechanicians'_Guild)). Merchants' Guild: High Elves, High Men, Nomads, Orcs, Dark Elves, Draconians ([Merchants' Guild](https://masterofmagic.fandom.com/wiki/Merchants'_Guild)) | Braki w tabeli SW potwierdzone; brać listy z F |
| SW-8 | Armory wymaga Barracks i Smithy ([Armory](https://masterofmagic.fandom.com/wiki/Armory)); Mechanicians' Guild wymaga Miners' Guild i University. Fantastic Stable wymaga Armorers' Guild i Animists' Guild, a Animists' Guild wymaga Stables i Temple ([Fantastic Stable](https://masterofmagic.fandom.com/wiki/Fantastic_Stable), [Animists' Guild](https://masterofmagic.fandom.com/wiki/Animists'_Guild)) | Wszystkie trzy potwierdzone, Stables pośrednio |
| LP-1 | Orkowie mają szamanów, nie mają kapłanów ([Orcs](https://masterofmagic.fandom.com/wiki/Orcs)) | Szamani |
| LP-2 | Beastmen Magicians istnieją ([Magicians](https://masterofmagic.fandom.com/wiki/Magicians), [Beastmen](https://masterofmagic.fandom.com/wiki/Beastmen)) | Mają Magicians |
| LP-3 | Zyski −25%, straty +50% ([Personality](https://masterofmagic.fandom.com/wiki/Personality)) | Wersja B |
| LP-4 | Ani −40, ani −12. Relacja widoczna spada o 1–20. Kara bazowa do relacji ukrytej to 10 za pakt i 20 za sojusz, ale przez błąd w oficjalnej grze **poprawia** nastawienie poszkodowanego; naprawia to 1.50 ([Break Treaty](https://masterofmagic.fandom.com/wiki/Break_Treaty)) | Po poprawce z 1.50, zgodnie z [wersja-wzorcowa.md](wersja-wzorcowa.md) (`ACCEPTED` 2026-12-27) |
| LP-5 | Wojna, gdy suma czterech składników wynosi −150 lub mniej ([Need for War](https://masterofmagic.fandom.com/wiki/Need_for_War)). Wzoru na składnik wojskowy sprzed 1.50 autorzy nie badali ([Military Modifier](https://masterofmagic.fandom.com/wiki/Military_Modifier)) | Próg potwierdzony, znak nadal nieznany; kompletny wzór jest tylko dla 1.50 |
| LP-6 | Przed turą 100 AI nie wypowiada wojny graczowi, ale może ją wypowiedzieć innemu AI. Szansa Chaotic to poziom trudności (0–4) / 300, czyli najwyżej 1,33% ([Need for War](https://masterofmagic.fandom.com/wiki/Need_for_War)) | Obie wersje do pogodzenia; zamiast 2% przyjąć wzór z F |
| LP-7 | +25% do produkcji mieszkańców, zaokrąglane w dół; las jest tylko warunkiem budowy ([Sawmill](https://masterofmagic.fandom.com/wiki/Sawmill)) | Wersja LP |
| LP-8 | Air Ship nie przewozi jednostek od wersji 1.2 ([Air Ship](https://masterofmagic.fandom.com/wiki/Air_Ship)) | Dla 1.31: nie przewozi |
| LP-9 | Rozwój umiejętności +50% oraz stałe +10 do umiejętności ([Archmage](https://masterofmagic.fandom.com/wiki/Archmage)) | +50% |
| LP-10 | Oba czary dają +100% ([Prosperity](https://masterofmagic.fandom.com/wiki/Prosperity), [Inspirations](https://masterofmagic.fandom.com/wiki/Inspirations)), więc to nie skutek moda | +100% |
| C-1 | Heavenly Light daje w każdej bitwie w mieście efekt True Light, utrzymanie 2 many ([Heavenly Light](https://masterofmagic.fandom.com/wiki/Heavenly_Light)). Podwojony wzrost, brak niepokojów i leczenie daje Stream of Life ([Town Enchantment](https://masterofmagic.fandom.com/wiki/Town_Enchantment)) | Rozdzielić oba czary jak w F |

### Nowe rozbieżności

| Nr | Temat | Wersja A | Wersja B | Status |
|---|---|---|---|---|
| F-1 | Nowe wulkany z Armageddonu na turę | [Armageddon](https://masterofmagic.fandom.com/wiki/Armageddon): 4–6 | [Volcano](https://masterofmagic.fandom.com/wiki/Volcano): 3–6 | OPEN |
| F-2 | Kiedy przyznawane jest +1 doświadczenia | [Experience Level](https://masterofmagic.fandom.com/wiki/Experience_Level): na końcu tury | [Armsmaster](https://masterofmagic.fandom.com/wiki/Armsmaster): na początku tury | OPEN |
| F-3 | Gospodarka a ruch AI | Użytkownik (z pamięci): najpierw rozliczenie gospodarki i komunikaty z miast, potem ruch AI | [Town](https://masterofmagic.fandom.com/wiki/Town): zdarzenia podczas tury AI mogą jeszcze zmniejszyć zbiory, zanim zostaną policzone na początku następnej tury, więc AI rusza się wcześniej | ACCEPTED (2026-12-27): wersja B, AI przed gospodarką. Użytkownik uznał, że źle pamiętał |
| F-4 | Moc z adamantium przy Miners' Guild | [Adamantium Ore](https://masterofmagic.fandom.com/wiki/Adamantium_Ore), wstęp: premia się podwaja (+4) | Ten sam artykuł, dalej: +3 zamiast +2 | OPEN |
| F-5 | Szansa na zgłoszenie bohatera na Intro | [Fame](https://masterofmagic.fandom.com/wiki/Fame): na Intro podwojona, jak z Famous | [Hero](https://masterofmagic.fandom.com/wiki/Hero): wzór 3% + chwała / 25 bez wpływu trudności | ACCEPTED (2026-12-28): Intro × 2, Normal × ½ (zmiana jMoM), Easy, Hard i Impossible bez zmian |

### Hero Compendium a Fandom

Wartości pierwszego poziomu zgadzają się u wszystkich 33 bohaterów ze strony Compendium; Morgana i Shalla mają tam odporność 36, bo doliczono 30 z Charmed. Jedna różnica: koszt rzucenia Summon Hero to 500 many według Compendium („Collecting Heroes”), a 300 według [Fandomu](https://masterofmagic.fandom.com/wiki/Arcane), gdzie 500 to koszt badania. Według hierarchii źródeł przyjmujemy Fandom.

### Poradnik PG a nasze dane (2026-12-28)

- **Zgodne:** wszystkie 630 pól tabeli średnich obrażeń (10.16) zgadza się z naszą zasadą ataku i obrony; wartości 26 jednostek z listy zmian 1.31 (10.13) zgadzają się z naszymi plikami. Obrona każdej figury liczona od nowa (4.5) i premia z drogi 0,5% albo 1% za mieszkańca (3.11) też są takie same.
- **Summon Hero** kosztuje 300 many (3.6), jak na Fandomie; 500 z Hero Compendium to pomyłka albo koszt badania.
- **Kilka czarów w jednej turze** (3.6): drogi czar może się dokończyć, a za resztę umiejętności rzuca się następny. Wniosek: Summon Hero i Summon Champion w jednej turze są możliwe przy wysokiej umiejętności, bez błędu gry.
- **Kara za zrównanie miasta z ziemią:** README 1.31 podaje 1 chwały za każdy stopień wielkości (osada 1, wioska 2, miasteczko 3), tak samo jak tabela z [Fame](https://masterofmagic.fandom.com/wiki/Fame).
- **Błąd oryginału, którego nie powtarzamy:** gdy limit mieszkańców spadnie poniżej ich liczby, miasto zamiast maleć rośnie dalej, nawet do 25 (10.5, wersja 1.31).

### Łatka Insecticide 1.40: wpis autora (2026-12-28)

Strona użytkownika `knowledge-local/HeroCompendium/Master of Magic unofficial patch (latest version).html`, wpis kyruba z forum [Realms Beyond](https://www.realmsbeyond.net/forums/showthread.php?tid=3663). To poprzedniczka łatki 1.50. Listę jej zmian mamy też z [Fandomu](https://masterofmagic.fandom.com/wiki/Insecticide). Dotyczy naszych zasad:

- **Lucky:** w 1.31 przez błąd dodatkowo utrudniał wrogowi trafienie o 10 punktów. Symulator pojedynku liczy bez tego błędu.
- **Bohaterowie:** poprawka pozwala wszystkim używać własnych czarów (autor wymienia Morganę, Ravashacka i Torina). Zgadza się to z uwagami poradnika PG o Torinie i Morganie. W jMoM mają je mieć.
- **Rasy AI na Impossible w 1.31:** na Arcanusie tylko Halflings, High Elves, High Men, Klackons i Nomads. Na Myrrorze bez ograniczeń. Łatka to znosi.
- **Wczytanie gry:** od 1.40l nie zmienia już wezwanego bohatera ani łupu z legowiska. Łatka 1.51 to cofnęła ([Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone)). W jMoM jak w 1.31, patrz [interfejs.md](interfejs.md#losowanie-bohatera-i-łupu).

### Luki po dodaniu Fandomu

| Nr | Stan |
|---|---|
| L-1 | Jest: 214 czarów z kosztem, rzadkością, utrzymaniem i badaniami ([List of Spells](https://masterofmagic.fandom.com/wiki/List_of_Spells)) |
| L-2 | Jest: [Comparative List of Normal Units](https://masterofmagic.fandom.com/wiki/Comparative_List_of_Normal_Units) |
| L-3 | Jest: tabele jednostek podają osobno żywność i złoto, np. Hammerhands 1 żywności i 4 złota ([Dwarves](https://masterofmagic.fandom.com/wiki/Dwarves)). Zapis SW „4+F” najpewniej znaczy to samo |
| L-4 | Są artykuły o trafieniach, obronie, odporności i typach ataku, m.in. [To Hit](https://masterofmagic.fandom.com/wiki/To_Hit), [Defense Roll](https://masterofmagic.fandom.com/wiki/Defense_Roll), [Attack Type](https://masterofmagic.fandom.com/wiki/Attack_Type). Znalezione, jeszcze nieopracowane |
| L-5 | Są artykuły o bohaterach i stworach. Znalezione, jeszcze nieopracowane |
| L-6 | Są artykuły o typach terenu, np. [Grassland](https://masterofmagic.fandom.com/wiki/Grassland) i [Forest](https://masterofmagic.fandom.com/wiki/Forest). Znalezione, jeszcze nieopracowane |
| L-7 | Podatki: stawka 0 / ½ / 1 / 1½ / 2 / 2½ / 3 daje niepokoje 0 / 10 / 20 / 30 / 45 / 60 / 75% ([Unrest](https://masterofmagic.fandom.com/wiki/Unrest)), zgodnie z LP. Wzrost: [Population Growth](https://masterofmagic.fandom.com/wiki/Population_Growth), jeszcze nieopracowany |
| L-8 | 30 węzłów: 16 na Arcanusie, 14 na Myrrorze ([Node](https://masterofmagic.fandom.com/wiki/Node)). Zawartość i nagrody: [Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone), [Treasure](https://masterofmagic.fandom.com/wiki/Treasure), jeszcze nieopracowane |
| L-9 | Mechanicians' Guild ([Catapult](https://masterofmagic.fandom.com/wiki/Catapult)) |
| L-10 | Krasnoludy nie mają Bowmen; ich jedyna jednostka strzelająca to Steam Cannon ([Dwarves](https://masterofmagic.fandom.com/wiki/Dwarves)) |
| L-11 | Główny przebieg jest, część kolejności nadal nieznana: [tura.md](tura.md) |
| L-12 | Jest: 35 bohaterów ([List of Heroes](https://masterofmagic.fandom.com/wiki/List_of_Heroes)) |

## Sprzeczności wewnątrz StrategyWiki

| Nr | Temat | Wersja A | Wersja B | Status |
|---|---|---|---|---|
| SW-1 | Galery Beastmenów | [Beastmen](https://strategywiki.org/wiki/Master_of_Magic/Beastmen): mogą budować Galleys | Ta sama strona: nie mogą zbudować Shipyard, a według [Buildings](https://strategywiki.org/wiki/Master_of_Magic/Buildings) to Shipyard daje Galleys | OPEN |
| SW-2 | Maritime Guild u High Elfów | [High Elf](https://strategywiki.org/wiki/Master_of_Magic/High_Elf): nie mogą budować | [Buildings](https://strategywiki.org/wiki/Master_of_Magic/Buildings): brak ich na liście zakazów | OPEN |
| SW-3 | Punkty życia Warship | [Barbarian](https://strategywiki.org/wiki/Master_of_Magic/Barbarian): 20 | [High Men](https://strategywiki.org/wiki/Master_of_Magic/High_Men): 30 | OPEN |
| SW-4 | Punkty Lo Pana | [Your wizard](https://strategywiki.org/wiki/Master_of_Magic/Your_wizard): limit 11 | [Wizards and spells](https://strategywiki.org/wiki/Master_of_Magic/Wizards_and_spells): 5 Sorcery + 5 Chaos + Channeler, który według [Abilities](https://strategywiki.org/wiki/Master_of_Magic/Abilities) kosztuje 2, czyli razem 12 | OPEN |
| SW-5 | Czary bohatera w walce | [Magic](https://strategywiki.org/wiki/Master_of_Magic/Magic): poziom czarowania bohatera powiększa limit czarodzieja | [Heroes](https://strategywiki.org/wiki/Master_of_Magic/Heroes): bohater czaruje niezależnie od czarodzieja | OPEN |
| SW-6 | Nazwa zwykłego świata | [Strona główna](https://strategywiki.org/wiki/Master_of_Magic): Arcanus | [Basic concepts](https://strategywiki.org/wiki/Master_of_Magic/Basic_concepts): Arcana; [Your race](https://strategywiki.org/wiki/Master_of_Magic/Your_race) i [Orc](https://strategywiki.org/wiki/Master_of_Magic/Orc): Arcanum | OPEN |

### Wstępne uwagi użytkownika (2026-12-27)

Zapisane z pamięci, **nie są rozstrzygnięciem**. Wszystkie pozycje pozostają `OPEN` do porównania z dwoma kolejnymi serwisami, a w razie potrzeby z uruchomioną oryginalną grą.

| Nr | Co pamięta użytkownik | Pewność |
|---|---|---|
| SW-1 | Beastmeni raczej nie mogą budować stoczni | średnia |
| SW-2 | High Elfowie raczej nie mogą budować Maritime Guild | średnia |
| SW-3 | Warship miał chyba zawsze 30 punktów życia | średnia |
| SW-4 | Zakłada, że Lo Pan ma 12 punktów | założenie |
| SW-5 | Możliwe, że chodzi o zależność czarów w walce od odległości od wieży czarodzieja; nie korzystał z tego | niska |
| SW-6 | Świat nazywa się Arcanus, pozostałe formy to raczej literówki | wysoka |

Do SW-5: odległość od twierdzy opisuje osobna reguła ([Your wizard](https://strategywiki.org/wiki/Master_of_Magic/Your_wizard)): im dalej, tym więcej many kosztuje czar bojowy. Trzeba sprawdzić dwie rzeczy: czy bohater ma własną pulę many oraz czy odległość wpływa na koszt jego czarów.

#### SW-5: hipoteza użytkownika o trybie walki (2026-12-27)

Z pamięci, bez pewności. StrategyWiki nie opisuje różnicy między walką ręczną a automatyczną.

- **Walka ręczna:** czarodziej sam rzuca czary, np. wzmocnienie jednostek światła (True Light, nazwę potwierdził użytkownik), a bohater czaruje osobno.
- **Walka automatyczna:** mana czarodzieja przechodzi na bohatera, który rzuca czary, dopóki jej wystarcza.

**Wątpliwość:** taki transfer pozwalałby ominąć regułę, że czar bojowy kosztuje tym więcej many, im dalej od twierdzy toczy się walka.

Do sprawdzenia w kolejnych źródłach i w oryginalnej grze:

1. Czy bohater ma własną pulę many, czy korzysta z many czarodzieja?
2. Czy w walce automatycznej czary rzuca czarodziej, bohater, czy obaj?
3. Czy odległość od twierdzy podnosi koszt czarów bohatera?
4. Czy limit umiejętności czarodzieja obowiązuje tak samo w obu trybach?

Test w grze: ta sama bitwa z bohaterem czarującym, daleko od twierdzy, raz ręcznie i raz automatycznie. Porównać zapas many przed walką i po niej.

#### SW-5: co mówi LP Archive

[Odcinek 78](https://lparchive.org/Master-of-Magic/Update%2078/): bohaterowie z magicznym atakiem dystansowym mają **własną pulę many**. Płacą z niej za zwykłe czary i za ataki (3 many za strzał). Wspiera to wersję B (strona Heroes) i podważa hipotezę o przekazywaniu many przez czarodzieja. Potwierdzają to komentarze z rozgrywki: [LP 18](https://lparchive.org/Master-of-Magic/Update%2018/) (własna pula Djinna) i [LP 34](https://lparchive.org/Master-of-Magic/Update%2034/) (bohater wyczerpał własną pulę na Counter Magic). Bohater w mieście z twierdzą dodaje połowę swojej umiejętności czarodziejowi ([LP 19](https://lparchive.org/Master-of-Magic/Update%2019/), zgodnie z SW Heroes). Nadal nie wiadomo, jak działa walka automatyczna i czy odległość od twierdzy podnosi koszt czarów bohatera.

## Sprzeczności LP Archive

| Nr | Temat | Wersja A | Wersja B | Status |
|---|---|---|---|---|
| LP-1 | Szamani i kapłani Orków | SW [Orc](https://strategywiki.org/wiki/Master_of_Magic/Orc): wszystkie zwykłe jednostki oprócz Shamans | [LP 78](https://lparchive.org/Master-of-Magic/Update%2078/): Orkowie mają Shamans, a nie ma ich wśród ras z Priests | OPEN |
| LP-2 | Magicians u Beastmenów | SW [Beastmen](https://strategywiki.org/wiki/Master_of_Magic/Beastmen): mogą budować | [LP 78](https://lparchive.org/Master-of-Magic/Update%2078/): brak ich na liście. Prawdopodobnie przeoczenie: autor podaje 21 jednostek, a lista daje 20 | OPEN |
| LP-3 | Osobowość Maniacal: zmiany relacji (DP) | [LP 77](https://lparchive.org/Master-of-Magic/Update%2077/) i koniec [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/): zyski o połowę mniejsze, straty podwójne | Początek [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/): zyski −25%, straty +50% | OPEN |
| LP-4 | Kara za zerwanie paktu lub sojuszu | [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/): natychmiast −40 DP | Ten sam odcinek, dalej: natychmiast −12 DP | OPEN |
| LP-5 | Wzór na paranoję AI | [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/): wojna, gdy suma z paranoją spadnie poniżej −150 | Ten sam odcinek: podany wzór daje wynik dodatni, więc zagrożenie zmniejszałoby ryzyko wojny. Prawdopodobnie błąd znaku | OPEN |
| LP-6 | Wojna przed 100. turą | [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/): AI nigdy jej nie wypowiada | [LP 77](https://lparchive.org/Master-of-Magic/Update%2077/): Chaotic ma 2% szans co turę, bez wzmianki o wyjątku | OPEN |
| LP-7 | Tartak (Sawmill) | SW [Buildings](https://strategywiki.org/wiki/Master_of_Magic/Buildings): +25% produkcji do pól lasu | [LP 4](https://lparchive.org/Master-of-Magic/Update%2004/): +25% do bazowej produkcji ludności; las jest tylko warunkiem budowy, a opis w grze myli | OPEN |
| LP-8 | Air Ship Drakonian | SW [Draconian](https://strategywiki.org/wiki/Master_of_Magic/Draconian): przewozi 2 jednostki | [LP 22](https://lparchive.org/Master-of-Magic/Update%2022/): nie może przewozić jednostek | OPEN |
| LP-9 | Archmage: rozwój umiejętności | SW [Abilities](https://strategywiki.org/wiki/Master_of_Magic/Abilities): +50% do many przeznaczonej na rozwój | [LP 16](https://lparchive.org/Master-of-Magic/Update%2016/): podwaja tempo rozwoju | OPEN |
| LP-10 | Prosperity i Inspirations | Opis w grze (według LP): +50% | [LP 15](https://lparchive.org/Master-of-Magic/Update%2015/) i [LP 29](https://lparchive.org/Master-of-Magic/Update%2029/): faktycznie +100% bazowego złota lub produkcji. Może to być skutek moda | OPEN |

### Niepewne według samego autora

- [LP 75](https://lparchive.org/Master-of-Magic/Update%2075/): liczba miast neutralnych; limit węzłów Sorcery w Myrrorze (jego zdaniem 8, oficjalny poradnik podaje 4); czy miasta neutralne budują niemal wyłącznie jednostki.
- [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/): czy pakt pozwala atakować jednostki, które nie bronią miasta, węzła ani wieży.

### Poszlaki do wcześniejszych punktów

- **SW-1:** [LP 28](https://lparchive.org/Master-of-Magic/Update%2028/) wspomina, że Beastmeni nie lubią morza. To fabuła, a nie reguła.
- **LP-2:** [LP 28](https://lparchive.org/Master-of-Magic/Update%2028/) opisuje akademię magii i magów w mieście Beastmenów, co przemawia za tym, że mają Magicians. Też tylko fabuła.

## Do sprawdzenia, gdy będzie lista czarów

- **C-1 (OPEN): Heavenly Light.** Użytkownik pamięta stały czar na miasto: poświata, szybszy wzrost, lepsza praca, większe zadowolenie. Claude pamięta (niezweryfikowane), że Heavenly Light daje w mieście efekt True Light podczas walki, a wzrost i zadowolenie daje Stream of Life. Sprawdzić działanie obu czarów. Częściowe potwierdzenie: według [LP 76](https://lparchive.org/Master-of-Magic/Update%2076/) Stream of Life zwiększa szansę wzrostu osady o 10 punktów procentowych, a Heavenly Light nie jest tam wymieniony. [LP 24](https://lparchive.org/Master-of-Magic/Update%2024/): Stream of Life podwaja wzrost ludności, usuwa niepokoje i co turę leczy jednostki w mieście. Opis w oryginalnej grze (zrzut użytkownika, 2026-12-27): Heavenly Light oświetla miasto czarem True Light, koszt badań 740. O wzroście i zadowoleniu opis nie wspomina.

## Niekompletności tabeli Buildings

- **SW-7 (OPEN):** lista zakazów pomija rasy, które nie mogą zbudować budynku wymaganego wcześniej. Mechanician's Guild: Barbarian, Gnoll, Halfling, Klackon, Dwarven. Merchant's Guild: Barbarian, Gnoll, Halfling, Lizardman. Propozycja: wyliczać zakazy z drzewa wymagań.
- **SW-8 (OPEN):** trzy zależności zapisano tylko po stronie „Needed”: Armory wymaga Smithy, Fantastic Stables wymaga Stables, Mechanician's Guild wymaga University. Propozycja: za obowiązującą przyjąć kolumnę „Needed”.

## Luki

| Nr | Czego brakuje |
|---|---|
| L-1 | Lista czarów: koszty, efekty, rzadkość |
| L-2 | Uzupełnione z Fandomu (2026-12-28): statystyki bazowe zwykłych jednostek, [symulator-walki.md](symulator-walki.md) |
| L-3 | Utrzymanie jednostek specjalnych: „?” u 9 ras Arcanusa i u Beastmenów; zapis typu „4+F” u pozostałych nie jest objaśniony |
| L-4 | Zasady walki: kolejność, trafienia, obrona, obrażenia. Pojedynek opisany według Fandomu w [symulator-walki.md](symulator-walki.md) i instrukcji gry; walkę zaczyna obrońca. Wcześniej: rzuty k10 w [LP 2](https://lparchive.org/Master-of-Magic/Update%2002/), odporności w [LP 18](https://lparchive.org/Master-of-Magic/Update%2018/) i [LP 23](https://lparchive.org/Master-of-Magic/Update%2023/) |
| L-5 | Statystyki bohaterów. Stwory uzupełnione z Fandomu (2026-12-28) |
| L-6 | Teren: typy, żywność, produkcja, koszt ruchu. Częściowo: generator mapy i złoża w [LP 75](https://lparchive.org/Master-of-Magic/Update%2075/) |
| L-7 | Wzory wzrostu miast, niepokojów i podatków. Częściowo: stawki podatku i niepokoje (0,5 złota na mieszkańca: 10%; 1: 20%; 2: 45%; maks. stawka 3) w [LP 3](https://lparchive.org/Master-of-Magic/Update%2003/), [LP 10](https://lparchive.org/Master-of-Magic/Update%2010/) i [LP 23](https://lparchive.org/Master-of-Magic/Update%2023/); niepokoje rasowe, handel i produkcja w [LP 6](https://lparchive.org/Master-of-Magic/Update%2006/), [LP 9](https://lparchive.org/Master-of-Magic/Update%2009/) i [LP 10](https://lparchive.org/Master-of-Magic/Update%2010/), wzrost osad w [LP 76](https://lparchive.org/Master-of-Magic/Update%2076/) |
| L-8 | Węzły, wieże i leża: zawartość i nagrody. Częściowo: liczba i rozmieszczenie w [LP 75](https://lparchive.org/Master-of-Magic/Update%2075/) |
| L-9 | Budynek wymagany do Catapults |
| L-10 | Dwarven: strona nie mówi, czy mogą budować Bowmen |
| L-11 | Kolejność kroków tury. Zebrane fragmenty: [tura.md](tura.md) |
| L-12 | Pełna lista bohaterów. Znane: Torin ([SW Heroes](https://strategywiki.org/wiki/Master_of_Magic/Heroes)), Unknown ([LP 34](https://lparchive.org/Master-of-Magic/Update%2034/)) i 14 z magicznym atakiem: Aureus, Greyfairer, Jaer, Malleus, Morgana, Reywind, Serena, Yramrag, Zaldron, Aerie, Elana, Mystic X, Ravashack, Warrax ([LP 78](https://lparchive.org/Master-of-Magic/Update%2078/)). Autor LP zmieniał imiona najętym bohaterom, więc imion z rozgrywki nie traktować jako oryginalnych |
