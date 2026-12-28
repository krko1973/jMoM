# Struktura tury

**Status:** przebieg odtworzony ze źródeł, `OPEN` do zatwierdzenia przez użytkownika (2026-12-27)

Żadne źródło nie podaje całej tury w jednym miejscu. Poniższy przebieg złożono z kilku artykułów Fandomu. Przeszukano wszystkie 806 artykułów pod kątem wzmianek o turze; artykułów nie czytano w całości. Reguły z LP mogą być zmienione przez mod.

## Podział tury w jMoM

**Status:** kolejność faz `ACCEPTED` roboczo (użytkownik, 2026-12-27), może się zmienić po testach.

Fazy 1–6 są automatyczne, faza 7 jest ręczna.

| Faza | Co się dzieje |
|---|---|
| **1. Czary globalne** | Mana i postęp czarów wszystkich czarodziejów, działanie czarów globalnych (np. Meteor Storm), przeliczenie relacji |
| **2. Mapa i zdarzenia** | Ruch najeźdźców i potworów, nowe grupy z ruin, węzłów i miast neutralnych, zdarzenia losowe, plagi, czary działające na miasta |
| **3. Ruch czarodziejów AI** | Ruch wojsk, bitwy po zetknięciu z jednostkami gracza, potem rozmowy z graczem |
| **4. Gospodarka** (gracz i AI) | Postęp budowy dróg (miejsce: propozycja Claude'a, `OPEN`). Osady rosną, stają się miastami albo wymierają. Potem miasta: ukończone budynki i jednostki, następna budowa według [scenariusza](scenariusze-miast.md) |
| **5. Wojsko** | Leczenie i doświadczenie |
| **6. Oferty** | Losowo zgłaszają się bohaterowie, najemnicy i kupcy; gracz tylko przyjmuje albo odrzuca ofertę. Wydarzenia z faz 2 i 6 zbiera [okno wydarzeń](interfejs.md#okno-wydarzeń-na-początku-tury) |
| **7. Część ręczna** | Decyzje gracza aż do „Next Turn” |

Dlaczego tak:

- **Ruch AI przed gospodarką.** Wróg może zająć miasto, zanim da ono dochód i ukończy obrońcę. Tak wynika z Fandomu ([Town](https://masterofmagic.fandom.com/wiki/Town)); użytkownik wycofał swoje wcześniejsze wspomnienie.
- **Czary i zdarzenia przed gospodarką.** Meteor Storm co turę daje każdemu budynkowi w cudzych miastach 1% szans na zniszczenie i niszczy cudze osady ([Meteor Storm](https://masterofmagic.fandom.com/wiki/Meteor_Storm)). Miasto musi znać straty, zanim wybierze następną budowę.
- **Czarodzieje AI grają po kolei**, każdy całą swoją turę. To poprawka błędu z 1.50, zob. [wersja-wzorcowa.md](wersja-wzorcowa.md).
- **Nowa grupa potworów** wychodzi w fazie 2, a rusza w następnej turze, jak w oryginale ([Rampaging Monster](https://masterofmagic.fandom.com/wiki/Rampaging_Monster), [Raiders](https://masterofmagic.fandom.com/wiki/Raiders)).

### Wymagania użytkownika (2026-12-27)

- Każda faza ma własną wewnętrzną kolejność, np. które miasto jest rozliczane pierwsze. Te kolejności: `OPEN`.
- Zawartość fazy 2 (potwory, plagi, zdarzenia, czary na miasta) spisano w [faza-mapa-i-zdarzenia.md](faza-mapa-i-zdarzenia.md).
- Budowa dróg należy do fazy gospodarki. Propozycja Claude'a: rozliczać ją przed miastami, żeby nowa droga od razu liczyła się do handlu.
- Kolejność kroków ma być łatwa do zmiany.
- Kolejność działania czarów globalnych różnych czarodziejów ma zależeć od priorytetu, być może ustawianego w konfiguracji. Sam priorytet: `OPEN`.
- Podgląd techniczny na ekranie pokazuje kroki w kolejności, w jakiej się wykonują. Zawartość podglądu: `OPEN`.

### Odłożone

- Kolejność złota, żywności, badań, produkcji i wzrostu w fazie 4: ustalimy, gdy będzie działało miasto.

Czar, o który chodziło użytkownikowi, to [Zombie Mastery](https://masterofmagic.fandom.com/wiki/Zombie_Mastery): zwykłe jednostki poległe w bitwie wygranej przez rzucającego wracają jako Zombies. Nie zwiększa szansy wyjścia potworów z ruin.

## Przebieg tury według źródeł

Pewność: **źródło** = kolejność podana wprost; **wniosek** = wynika z połączenia źródeł.

| Krok | Co się dzieje | Pewność | Źródło |
|---|---|---|---|
| 1 | Tura gracza: ruch, miasta, podatki, podział mocy, dyplomacja, czary. Czar, na który starcza many i niewykorzystanej umiejętności, działa od razu; droższy trafia do kolejki | źródło | [Spell Casting Skill](https://masterofmagic.fandom.com/wiki/Spell_Casting_Skill) |
| 2 | Gracz naciska „Next Turn” | źródło | [AI to Player Diplomacy](https://masterofmagic.fandom.com/wiki/AI_to_Player_Diplomacy) |
| 3 | Czarodzieje AI rzucają czary, zarządzają miastami, wydają rozkazy i ruszają wojska (różnice wersji niżej) | źródło | [AI to Player Diplomacy](https://masterofmagic.fandom.com/wiki/AI_to_Player_Diplomacy), [Unofficial Patch 1.50](https://masterofmagic.fandom.com/wiki/Unofficial_Patch_1.50) |
| 4 | Czarodzieje AI mogą odezwać się do gracza: reakcje, propozycje, wypowiedzenie wojny | źródło | [AI to Player Diplomacy](https://masterofmagic.fandom.com/wiki/AI_to_Player_Diplomacy) |
| 5 | Korekta zmiennych dyplomacji i powolny powrót relacji do poziomu wyjściowego | źródło | [AI to Player Diplomacy](https://masterofmagic.fandom.com/wiki/AI_to_Player_Diplomacy), [Starting Relation](https://masterofmagic.fandom.com/wiki/Starting_Relation) |
| 6 | Rozliczenie zasobów, miast i czarów (kolejność niżej) | wniosek: po ruchu AI, bo AI może jeszcze zmniejszyć zbiory; miejsce względem kroków 4 i 5 nieznane | [Town](https://masterofmagic.fandom.com/wiki/Town) |
| 7 | Początek nowej tury gracza: ukończone czary, zdarzenia losowe, oferty bohaterów, najemników i kupców | źródło, ale kolejność między nimi nieznana | [Spell Casting Skill](https://masterofmagic.fandom.com/wiki/Spell_Casting_Skill), [Event](https://masterofmagic.fandom.com/wiki/Event), [Merchant](https://masterofmagic.fandom.com/wiki/Merchant) |

### Różnice wersji w kroku 3

- **1.40 i starsze (także 1.31):** najpierw wszyscy AI rzucają czary, potem wszyscy ustawiają miasta i podatki, potem wszyscy wydają rozkazy, a na końcu wojska ruszają według kolejności graczy, nie reagując na zmiany na mapie. W 1.40 AI może wycofać atak, jeśli z celem łączy go pakt lub sojusz.
- **1.50:** każdy AI po kolei wykonuje całą swoją turę. Autorzy łatki uznają starsze zachowanie za błąd.

### Kolejność w kroku 6

Podana wprost dla many i czarów ([Spell Casting Skill](https://masterofmagic.fandom.com/wiki/Spell_Casting_Skill), wersja nieokreślona):

1. Do zapasu trafia mana z mocy.
2. Pobierane jest utrzymanie czarów i stworów.
3. W czar z kolejki inwestowana jest niewykorzystana umiejętność z minionej tury i połowa umiejętności bohaterów w twierdzy, najwyżej tyle, ile zostało many.
4. Rośnie umiejętność rzucania czarów.
5. Jeśli nowa umiejętność i mana wystarczą na dokończenie czaru, jest on kończony od razu, kosztem umiejętności nowej tury. Jeśli nie, czeka na kolejne „Next Turn”.

W tym samym przejściu między turami, bez podanej kolejności:

- badania, produkcja i żywność ([Town](https://masterofmagic.fandom.com/wiki/Town));
- utrzymanie w złocie i żywności; oferta bohatera sprawdza złoto dopiero po jego opłaceniu ([Upkeep Cost](https://masterofmagic.fandom.com/wiki/Upkeep_Cost), [Aerie the Illusionist](https://masterofmagic.fandom.com/wiki/Aerie_the_Illusionist));
- wzrost i kurczenie się osad ([Town](https://masterofmagic.fandom.com/wiki/Town));
- naturalne leczenie i leczenie przez kapłanów ([Damage Points](https://masterofmagic.fandom.com/wiki/Damage_Points));
- doświadczenie: +1 na końcu tury, a nowe poziomy na początku następnej ([Experience Level](https://masterofmagic.fandom.com/wiki/Experience_Level));
- efekty stałych czarów, np. Armageddon i Gaia's Blessing.

### Gdy brakuje zasobów

- **Żywność:** rozwiązywane są najnowsze zwykłe jednostki, których nie da się wyżywić. Żywności nie można magazynować ([Upkeep Cost](https://masterofmagic.fandom.com/wiki/Upkeep_Cost), [Food](https://masterofmagic.fandom.com/wiki/Food)).
- **Złoto:** nieopłacona jednostka lub bohater odchodzi. Mana nie zamienia się automatycznie w złoto ([Upkeep Cost](https://masterofmagic.fandom.com/wiki/Upkeep_Cost)).
- **Mana:** nieopłacone czary i stwory znikają; gracz nie wybiera które. Najpierw opłacane są czary rzucone najwcześniej ([Upkeep Cost](https://masterofmagic.fandom.com/wiki/Upkeep_Cost)).

## Pozostałe ustalenia z Fandomu

- **Jedna tura to jeden miesiąc:** tura 50 to luty 1404 ([Fandom: Event](https://masterofmagic.fandom.com/wiki/Event)), co pasuje do startu w styczniu 1400.
- **Zdarzenia losowe zawsze następują na początku tury gracza.** Pojawiają się od 50. tury ([Fandom: Event](https://masterofmagic.fandom.com/wiki/Event)).
- **Na początku tury** mogą zgłosić się bohater, najemnicy albo kupiec ([Fandom: Merchant](https://masterofmagic.fandom.com/wiki/Merchant), [Fandom: Mercenaries](https://masterofmagic.fandom.com/wiki/Mercenaries)). Złoto na kupca sprawdza się właśnie wtedy.
- **Na końcu tury** rosną ukryte liczniki, które tworzą najazdy z miast neutralnych i grupy potworów ([Fandom: Raiders](https://masterofmagic.fandom.com/wiki/Raiders), [Fandom: Rampaging Monster](https://masterofmagic.fandom.com/wiki/Rampaging_Monster)).
- **Na końcu tury** nadwyżka żywności zamienia się w złoto ([Fandom: Icon Glossary](https://masterofmagic.fandom.com/wiki/Icon_Glossary)).
- **Potwory i najeźdźcy mają własny ruch.** W 1.31 zaatakowana grupa nie rusza się w swojej turze; w nowszych nieoficjalnych łatkach ta sztuczka nie działa ([Fandom: Raiders](https://masterofmagic.fandom.com/wiki/Raiders)). Wynika z tego, że ruszają się po ataku gracza, ale kolejności względem AI źródło nie podaje.

## Początek tury

- Doradca (Chancellor) pokazuje komunikaty o wydarzeniach: [LP 1](https://lparchive.org/Master-of-Magic/Update%2001/), [SW Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen).
- Bohaterowie mogą zaproponować służbę: [SW Heroes](https://strategywiki.org/wiki/Master_of_Magic/Heroes).
- Losuje się nastawienie czarodziejów o osobowości Chaotic: [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/).

## Działania gracza

- Rozkazy dla jednostek. Jednostka, która skończyła ruch, jest niedostępna do następnej tury, ale można anulować jej stały rozkaz: [SW Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen).
- Zarządzanie miastami, podatkami, podziałem mocy i dyplomacją; rzucanie czarów na mapie: [SW City screen](https://strategywiki.org/wiki/Master_of_Magic/City_screen), [SW Magic screen](https://strategywiki.org/wiki/Master_of_Magic/Magic_screen).
- Zakończenie przyciskiem następnej tury: [SW Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen).

## Koniec tury

- Stream of Life leczy jednostki w mieście: [LP 24](https://lparchive.org/Master-of-Magic/Update%2024/).
- Sprawdzane jest naruszenie terytorium (jednostka do 2 pól od miasta AI): [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/).

## Co turę, ale moment nie jest podany

- Dochód, żywność, mana, badania, umiejętność i postęp czaru: [SW Magic screen](https://strategywiki.org/wiki/Master_of_Magic/Magic_screen), [LP 3](https://lparchive.org/Master-of-Magic/Update%2003/).
- Wzrost miast: [LP 2](https://lparchive.org/Master-of-Magic/Update%2002/). Rzuty na wzrost i kurczenie się osad: [LP 76](https://lparchive.org/Master-of-Magic/Update%2076/).
- Doświadczenie jednostek z premią Armsmaster: [LP 34](https://lparchive.org/Master-of-Magic/Update%2034/).
- Zmiany relacji i możliwe wypowiedzenie wojny: [LP 77](https://lparchive.org/Master-of-Magic/Update%2077/), [LP 79](https://lparchive.org/Master-of-Magic/Update%2079/).

## Do ustalenia

1. Kolejność rozliczeń innych niż mana i czary: złoto, żywność, badania, produkcja, wzrost, leczenie.
2. Kiedy względem czarodziejów AI ruszają się najeźdźcy i potwory.
3. Kolejność na początku tury gracza: czary, zdarzenia losowe, oferty.
4. Czy zdarzenia losowe zachodzą przed rozliczeniem dochodów, czy po nim.
5. Kolejność ruchu stron w walce. Limit walki to 50 tur ([Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone), [Regeneration (Item Power)](https://masterofmagic.fandom.com/wiki/Regeneration_(Item_Power))).

Punkty 1–4 można sprawdzić w uruchomionej oryginalnej grze.
