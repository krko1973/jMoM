# Interfejs: wymagania

**Status:** wymagania użytkownika (2026-12-27). Technologia i szczegóły są `OPEN`.

## Uwagi po pierwszym uruchomieniu (użytkownik, 2026-12-27)

Pierwsza wersja ekranu nie spełnia oczekiwań. Pracujemy dalej po kolei: najpierw uzgodniony wygląd ekranu, potem kod.

- **Ekran startowy** wypełnia cały ekran. W tle pusta mapa, bez belek. Przyciski: nowa gra i wczytanie gry.
- **Zapisy gry** są potrzebne. Sposób zapisu: `OPEN`.
- **Mapa jest na początku zakryta.** Odkrywają ją poruszające się jednostki.
- **Na ekranie mapy nie ma danych miasta.** Mieszkańcy, przyrost, praca i budowa są dopiero na ekranie miasta, jak w oryginale.
- **Karta techniczna z boku podsumowuje gracza.** Jej wygląd najpierw omawiamy.
- **Nazwy miast** według rasy, jak w oryginale: `source/konfiguracja/nazwy-miast.ini`.
- **Górne menu** jak w oryginale.

### Ustalenia do pierwszych ekranów (użytkownik, 2026-12-27)

- Ekran startowy: tytuł jMoM, „Nowa gra”, „Wczytaj grę”, „Wyjście”. `ACCEPTED`.
- Okno ze zwykłą ramką systemu, treść najwyżej 1920 × 1080, także na większym monitorze. Na mniejszym okno zajmuje 88% boków ekranu i można zmieniać jego rozmiar. Wcześniej było bez ramek, ale nie dało się go przenieść na drugi monitor (użytkownik, 2026-12-27).
- Escape otwiera menu podręczne: nowa gra, wczytanie gry, wyjście.
- W grze górne menu jako przyciski, docelowo także z klawiszami F. Przypisanie klawiszy: `OPEN`.
- Klawisz G („Go”): przy zaznaczonym oddziale pozwala wskazać cel, a gra wylicza drogę. Prawy przycisk na polu robi to samo. Zaakceptowane.
- Dolna belka: złoto, mana i żywność oraz ich zmiana na turę (użytkownik, 2026-12-27).
- Minimapa: użytkownik nie jest pewien, czy jest potrzebna przy pełnym oknie. Na próbę ukryta, bo cała wyspa mieści się na dużej mapie. Decyzja: `OPEN`. Wcześniejsze ustalenie: minimapa symbolicznie odpowiada dużej mapie.
- Miasto otwiera podwójny lewy przycisk. Prawy zawsze wysyła zaznaczone oddziały, także do miasta. Miasto otwiera tylko wtedy, gdy nie ma kogo wysłać (użytkownik, 2026-12-27).
- Karta techniczna to okno otwierane na życzenie. Wygląd i sposób otwierania: `OPEN`, do rozmowy.
- Konfigurator nowej gry: na razie tryb, świat, rasa. Reszta do rozmowy.
- Użytkownik spróbuje uruchomić oryginalną grę, żeby porównać ekrany.

### Uwagi po drugim uruchomieniu (użytkownik, 2026-12-27)

Zrobione:

- Przesuwanie okna przez samą grę, ciągnąc za górny pasek, nie zadziałało u użytkownika. Zastąpiła je ramka systemu.
- Nowa gra na jednym ekranie: ramki „Tryb gry”, „Świat” i „Rasa”, wszystkie aktywne od razu, mniejsze karty ras. Lista ras zależy od świata.
- Dolna belka po prawej opisuje pole pod myszką: teren, żywność, produkcja, minerał. Przy mieście nazwa i podpowiedź, jak wejść.
- Rzeki kończą się na linii brzegu i rozszerzają się przy ujściu.

Prawy panel: szkic [szkic-prawy-panel.png](szkic-prawy-panel.png) `ACCEPTED` (użytkownik, 2026-12-27) i zakodowany. Sekcje mają ramki z tytułem wpisanym w linię; ten wygląd użytkownik jeszcze ocenia. Wymagania użytkownika:

- Lista wszystkich oddziałów: osobno te, które czekają na rozkaz, osobno te, które już go mają. Po rozkazie zaznacza się następny czekający, więc drugi rozkaz nie zmienia celu temu, który już maszeruje.
- Lista kontrolna przed końcem tury, odhaczana automatycznie: oddziały ruszone, miasta produkują, badania wybrane, czar globalny.
- Podsumowanie miast: ile buduje, ile jest w trybie złota, ile w trybie przyrostu, i które trzeba sprawdzić.
- Miasto w trybie Housing ma być widoczne na liście. W oryginale nowe miasto zaczyna w tym trybie i łatwo o nim zapomnieć (użytkownik). W jMoM miasto od razu buduje według scenariusza.
- Działanie w jMoM: „Zostań” obowiązuje do następnego rozkazu. Kliknięcie na liście zaznacza jeden oddział, Ctrl dobiera kolejne z tego samego pola, a kliknięcie pola na mapie bierze wszystkie czekające. Zajrzenie do miasta odhacza je; o Housing gra przypomina co turę, o Trade Goods raz. Badania i czar globalny są na razie nieaktywne.
- Lista miast będzie pod przyciskiem Cities. Dodatkowe przyciski górnego menu: po prawej od Info i Plane.

### Uwagi po trzecim uruchomieniu (użytkownik, 2026-12-27)

- Zwykłe okno z ramką da się przesunąć: działa. Grupa oddziałów zaznaczanych z Ctrl: podoba się.
- Myrror ma być brązowy, nie zielony. Zrobione: brązowa ziemia, ciemne lasy, granatowe morze.
- **Nowa gra w krokach oryginału**, zamiast jednego ekranu: 1. świat, 2. czarodziej, 3. księgi i zdolności (tylko własny czarodziej), 4. rasa, imię i kolor. Zrobione, wygląd ocenia użytkownik.
  - Świat wynika z czarodzieja, jak w oryginale: Myrran kosztuje 3 punkty i daje start na Myrrorze. Taki czarodziej może wziąć też rasę Arcanusa ([Myrran](https://masterofmagic.fandom.com/wiki/Myrran)).
  - Wielkość lądu zmienia rozmiar wyspy. Trudność i magia są zapamiętywane, ale jeszcze nic nie zmieniają.
  - Wygląd kroków i ramek `ACCEPTED` (użytkownik, 2026-12-27). Domyślny kolor: żółty.
  - Wyboru czarów i portretów jeszcze nie ma.
- Na pole ze strażnikami albo miasto neutralne oddział ma wejść i walczyć. Walki jeszcze nie ma, więc gra to mówi zamiast „Nie ma drogi”.
- **Do zrobienia później:** raz utworzona grupa ma zostać grupą także w następnej turze. Dziś trzeba zaznaczać oddziały od nowa.

### Sekcja „Aktywna tura” (użytkownik, 2026-12-27)

- Wydarzenia i lista kontrolna to jedna sekcja, nie „Przed końcem tury”. Najpierw wydarzenia, pod nimi rzeczy do sprawdzenia: oddziały, miasta, żywność z przyciskiem bilansu, badania, czary globalne. Zrobione.
- Wydarzenia mają też mówić o osadzie, która stała się miastem (działa), i o nowym groźnym przeciwniku na mapie, np. Demon Lord, który wyszedł z ruin. To drugie powstanie razem z potworami.
- Komunikatu o takim przeciwniku nie opisuje żadna z trzech lokalnych baz wiedzy (sprawdzone 2026-12-27), więc nie wiadomo, czy był w oryginale. W jMoM będzie na życzenie użytkownika.
- Demon Lord kosztuje 900, a budżet grupy to na Impossible najwyżej tura × 2, więc z ruin może wyjść najwcześniej około tury 450 ([Rampaging Monster](https://masterofmagic.fandom.com/wiki/Rampaging_Monster), wersja 1.31).
- Wspólne pole daje każdemu z dwóch miast połowę: żywność sumuje się przed zaokrągleniem, produkcję i minerały zaokrągla się w dół osobno na każdym polu ([Town](https://masterofmagic.fandom.com/wiki/Town), [Mithril Ore](https://masterofmagic.fandom.com/wiki/Mithril_Ore)). W jMoM osada zabiera połowę od razu po założeniu. Fandom nie mówi tego o osadach wprost: `OPEN`, do sprawdzenia w oryginale.
- Nazwy na liście scenariuszy: brak scenariusza, produktywny, zrównoważony, bezpieczny, militarny (użytkownik, 2026-12-27).

### Podgląd miejsca pod miasto (użytkownik, 2026-12-27)

- Gdy zaznaczeni są osadnicy, najechanie na pole pokazuje obszar 21 pól i kartę: najwyższa liczba mieszkańców, premia produkcji, premia złota z handlu, minerały i wspólne pola. Opis samego pola zostaje na dolnej belce. Zrobione, wygląd karty do oceny.
- Odpowiednik Surveyora (F1). Jak w oryginale, nieodkryte pola się nie liczą, a za bliskie miasto jest zgłaszane, nawet gdy go nie widać ([Town](https://masterofmagic.fandom.com/wiki/Town)); jMoM nie podaje wtedy jego nazwy.
- Osadnicy widzą tylko jedno pole dookoła, więc przed zwiadem limit jest zaniżony. Karta pisze wtedy „limit 9 tys. lub więcej”. Osada od razu odkrywa cały obszar, a najechanie na nią pokazuje pełny limit. Pomijanie nieodkrytych pól opisuje Fandom ([Town](https://masterofmagic.fandom.com/wiki/Town)), a pełny limit po założeniu osady pamięta użytkownik z oryginału.
- Wild Game liczy się w pełni, jak po poprawce z 1.50.
- Pola wspólne z innym miastem mają na mapie znak ½, w oryginale jest on na ekranie miasta.

### Lista osad (użytkownik, 2026-12-27)

- Pod oddziałami jest ramka „Osady”: przy każdej liczba domków z 10, zmiana w ostatniej turze, pasek domków i szansa na wzrost. Kliknięcie otwiera osadę. Gdy osada staje się miastem, znika z listy. Zrobione, wygląd do oceny.
- Karta przy osadnikach pokazuje szansę wzrostu osady jeszcze przed jej założeniem.

### Budowa po zakończeniu scenariusza (użytkownik, 2026-12-27, do zrobienia później)

- Po ukończeniu wszystkich budynków scenariusza ma się dać wybrać inne budynki i jednostki. Użytkownik nie znalazł takiej możliwości.
- Stan kodu: lista w części „Budowa” zawiera już 2–5 budynków spoza scenariusza, zależnie od rasy (np. High Men: Parthenon, Wizards' Guild, City Walls, Stables, Armory). Nie widać na niej budynków, którym brakuje wymagań, ani powodu. Z jednostek są tylko Settlers.
- Do zaplanowania razem z ekranem miasta: czytelny wybór budowy, budynki niedostępne z powodem, jednostki, komunikat o końcu scenariusza.

## Ekrany oryginału

Źródła: [Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen), [City screen](https://strategywiki.org/wiki/Master_of_Magic/City_screen), [Starting a game](https://strategywiki.org/wiki/Master_of_Magic/Starting_a_game). Wersja nieokreślona. To opisy słowne: zrzutów ekranu nie ma w lokalnych bazach.

### Start

Animacja, potem ekran startowy: wczytanie gry, Hall of Fame, nowa gra. Nowa gra prowadzi przez: ustawienia → czarodziej → księgi i zdolności (tylko własny) → czary → rasa → kolor.

### Główny ekran

Trzy części: mapa (wycinek świata), górne menu i prawy panel.

| Górne menu | Do czego służy |
|---|---|
| Game | Zapis, wczytanie, wyjście do ekranu startowego |
| Spells | Księga czarów i rzucanie |
| Armies | Lista armii, utrzymanie, bohaterowie i przedmioty |
| Cities | Lista miast; kliknięcie otwiera miasto |
| Magic | Podział mocy, umiejętność, dyplomacja |
| Info | Rozwijana lista doradców, klawisze F1–F9 |
| Plane | Przełączenie Arcanus / Myrror |
| Symulacja pojedynku (po prawej) | Dodatek jMoM: próbna walka dwóch jednostek |

| Klawisz | Doradca | Co pokazuje |
|---|---|---|
| F1 | Surveyor | Teren, ocena miejsca pod miasto, strażnicy i nagroda w ruinach ([ruiny-i-nagrody.md](ruiny-i-nagrody.md)) |
| F2 | Cartographer | Mapa całego znanego świata |
| F3 | Apprentice | Czary znane i do zbadania |
| F4 | Historian | Wykres siły czarodziejów w czasie |
| F5 | Astrologer | Porównanie wojska, mocy i badań czarodziejów |
| F6 | Chancellor | Komunikaty z początku tury |
| F7 | Tax Collector | Stawka podatku |
| F8 | Grand Vizier | Automatyczna budowa w miastach |
| F9 | Mirror | Czarodziej: księgi, zdolności, sława, bohaterowie |

F1–F7 i F9 potwierdza Fandom. F8 wynika z kolejności na liście StrategyWiki.

**Prawy panel, od góry:** minimapa, skarbiec i zapas many, trzy pola (dochód złota, nadwyżka żywności, przyrost many), przycisk następnej tury. Po wybraniu jednostki dolną część zastępują oddziały (do 9) i ich rozkazy, np. Done, Patrol, Build.

### Ekran miasta

Otwiera go prawy przycisk na mieście albo lista Cities. Zawiera: mieszkańców z podziałem na rolników, robotników i buntowników, zasoby, widok zabudowy (kliknięcie budynku pozwala go sprzedać), wycinek mapy, garnizon i produkcję z przyciskami Change i Buy. Change otwiera osobny ekran: budynki po lewej, jednostki po prawej.

### Odkrywanie mapy

- Każda jednostka po powstaniu i po ruchu odkrywa pola w swoim zasięgu, zwykle 1 pole w każdą stronę ([Scouting](https://masterofmagic.fandom.com/wiki/Scouting)). Zasięgi są w tabeli na końcu dokumentu.
- Miasto z Oracle widzi na 4 pola, a z City Walls wykrywa wrogów na 3. Zwykłe miasto widzi 2 pola w każdą stronę bez czterech narożników, razem 21 pól (oryginalna gra, zrzut użytkownika z 2026-12-27).
- Surveyor zdradza, że w pobliżu jest nieodkryte miasto, bo zgłasza zakaz osadnictwa ([11-Book Strategy](https://masterofmagic.fandom.com/wiki/11-Book_Strategy)).

## Okno taktyczno-operacyjne

Nowość względem oryginału. Osobne okno, niezależne od okna z mapą, dostępne równocześnie z nim. Pokazuje:

- bilans żywności i bilans gospodarczy;
- wszystkie armie na mapie po kolei;
- armie, które mogą się jeszcze ruszyć w tej turze.

Propozycje Claude'a, `OPEN`:

- ostrzeżenie o głodzie, zanim gracz kliknie „Next Turn”, z uwzględnieniem jednostek w budowie;
- miasta bez obrony;
- kliknięcie armii lub miasta przesuwa mapę w to miejsce.

W oryginale istniał osobny ekran armii (Armies Screen, [Insecticide](https://masterofmagic.fandom.com/wiki/Insecticide)), ale nie jako okno obok mapy.

Wymaga to technologii frontendu, która dobrze obsługuje dwa okna.

## Bilansowanie (użytkownik, 2026-12-27)

- **Ranking miast pod względem żywności** w oknie taktycznym.
- **Automatyczny bilans żywności** (użytkownik, 2026-12-27), zawsze włączony od nowej gry: najmniej rolników, ilu wystarczy dla miast i wojska, a cała reszta produkuje. Liczy się przy każdej zmianie i przed rozliczeniem tury. Wyłącza się go w mieście, w części „Praca”; wtedy rolników ustawia gracz, a poniższy przycisk działa jak dotąd. Zrobione. Oryginał tego nie ma.
- **Przycisk „Zbilansuj żywność”** sam przestawia mieszkańców, żeby pokryć niedobór.
- **Ostrzeżenie przy „Next Turn”**, gdy brakuje żywności, z pytaniem, czy na pewno zakończyć turę. Było w oryginale ([Town](https://masterofmagic.fandom.com/wiki/Town)).
- Utrzymanie many pokazywane jest osobno od żywności i złota.

### Zasady oryginału potrzebne do bilansu

- Gracz może zamieniać robotników w rolników i odwrotnie, oprócz rolników niezbędnych do wyżywienia samego miasta ([Town](https://masterofmagic.fandom.com/wiki/Town)).
- Rolnik daje zwykle 2 żywności, u Halflingów lub z Animists' Guild 3. Powyżej żywności dostępnej z terenu nadwyżka liczy się w połowie ([Town](https://masterofmagic.fandom.com/wiki/Town)).
- Tura AI może jeszcze zmniejszyć zbiory, więc bilans równy zeru nie daje pewności ([Town](https://masterofmagic.fandom.com/wiki/Town)).

| Co utrzymujemy ([Upkeep Cost](https://masterofmagic.fandom.com/wiki/Upkeep_Cost)) | Żywność | Złoto | Mana |
|---|---|---|---|
| Zwykła jednostka | 1 | zwykle tak | – |
| Bohater | – | zwykle 2–10; Noble daje 10 | – |
| Stwór przywołany | – | – | tak |
| Czar na jednostce, np. [Holy Armor](https://masterofmagic.fandom.com/wiki/Holy_Armor) (+2 obrony) | – | – | 2 |

Koszt czaru dochodzi do zwykłego utrzymania jednostki. Gdy brakuje many, najpierw opłacane są czary rzucone najwcześniej.

### Działanie przycisków (użytkownik, 2026-12-27)

- **„Zbilansuj żywność”** najpierw pokazuje plan zmian (miasto, liczba osób, strata produkcji), a wykonuje go po zatwierdzeniu.
- **„Zbilansuj manę”** to osobny przycisk. Zwiększa udział many w podziale mocy tak, żeby pokryć utrzymanie, i pokazuje, ile badań to kosztuje. Skąd bierze się moc: [moc.md](moc.md).

Propozycja Claude'a, `OPEN`: przy żywności wybierać miasta, które na jednostkę żywności tracą najmniej produkcji, i zostawiać mały zapas.

## Walka

Licznik tur względem limitu, np. „5 z 25”.

Symulacja pojedynku (użytkownik, 2026-12-28): przycisk po prawej stronie górnej belki otwiera okienko z wyborem dwóch jednostek i walką tura po turze. Opis: [symulator-walki.md](symulator-walki.md). Wygląd czeka na ocenę użytkownika.

## Karta techniczna (użytkownik, 2026-12-27)

Osobna karta obok mapy głównej, potrzebna od pierwszej wersji. Pokazuje:

- kroki tury w kolejności wykonywania ([tura.md](tura.md));
- **każdy rzut kostką**: czego dotyczy, jakie było prawdopodobieństwo, co wypadło i czy zdarzenie nastąpiło.

Przykład: „Wyjście potworów z ruin: szansa 20%, rzut 14 na 100, trafiony, powstaje grupa”. Liczby są przykładowe.

Propozycje Claude'a, `OPEN`:

- filtr według fazy tury i zapis do pliku;
- numer początkowy losowania („ziarno”) zapisany w grze, żeby dało się dokładnie powtórzyć tę samą turę przy szukaniu błędu.

## Ekran ustawień (użytkownik, 2026-12-27)

Pola wyboru dostępne z gry, podzielone na:

- **grafikę i dźwięk:** animacje, muzyka, ruch fal; na razie się tym nie zajmujemy;
- **zasady rozgrywki:** czy są zdarzenia losowe, czy także negatywne;
- **rzuty kostką w oknie początku tury:** pokazane albo ukryte, zob. [niżej](#rzuty-kostką-w-oknie-początku-tury).

W oryginale można było wyłączyć wszystkie zdarzenia losowe ([Event](https://masterofmagic.fandom.com/wiki/Event)). Osobnego wyłącznika zdarzeń negatywnych nie znaleziono, więc to dodatek. Zdarzenia „tornado” nie ma na liście w Fandomie.

Pełnej listy ustawień z 1.31 nie ma w żadnej z trzech baz. Potrzebny jest zrzut ekranu z oryginalnej gry.

## Jednostka na postoju

- Jednostka w mieście może czekać na rozkazy bez przypisania do miasta. Użytkownik pamięta klawisz F i zmianę wyglądu na „kamienny”.
- Źródła znają rozkaz **Patrol** (pozostań na miejscu): [SW Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen). Klawisza F w źródłach nie znaleziono, do sprawdzenia w oryginalnej grze.
- Wygląd potwierdza oryginalna gra (zrzut użytkownika, 2026-12-27): na patrolu sama postać jest szara, a tło i ramka oddziału zostają w kolorze gracza. Oddział czekający na rozkazy ma pełne kolory.
- Panel zaznaczonego oddziału w oryginale: ikona, liczba ruchów („Moves: 2”) i przyciski Done, Patrol, Wait, Build. Przyciski niedostępne są przygaszone.

- Decyzja użytkownika (2026-12-27): rozkazu Patrol na razie nie dodajemy. Klawisz P w oryginale to Plane (zmiana świata) i też jeszcze nie działa.

## Grupy bojowe (użytkownik, 2026-12-27, do zrobienia później)

- Prawy panel ma pokazywać **grupy bojowe**, a nie pojedyncze oddziały.
- Wejście na to samo pole nie łączy oddziałów od razu w jedną grupę.
- Ruch grupy zależy od zdolności jej członków:
  - **Pathfinding:** cała grupa piesza płaci najwyżej 0,5 punktu ruchu za pole ([Pathfinding](https://masterofmagic.fandom.com/wiki/Pathfinding));
  - **Wind Walking:** cała grupa leci z liczbą ruchów tego, kto ją prowadzi, np. bohatera Jaer. Własny ruch pozostałych się nie liczy ([Wind Walking](https://masterofmagic.fandom.com/wiki/Wind_Walking)).
- **„Latający dywan” (użytkownik, sprawdzone w grze):** Jaer wlatuje na pole oddziału, ponowne kliknięcie „lataj” zabiera wszystkich z tego pola (razem najwyżej 9), także tych bez punktów ruchu. Oddział sam atakuje tylko tyle razy, na ile pozwala jego własny ruch: przy dwóch punktach dwa razy na turę, potem trzeba użyć innego.
- Fandom opisuje to jako znany błąd **Reactivation Glitch** ([Wind Walking](https://masterofmagic.fandom.com/wiki/Wind_Walking)) i podaje więcej: gdy lider z zapasem ruchu odleci, pozostawiony oddział odzyskuje 0,5 punktu ruchu i może znów zaatakować. W lokalnej kopii artykułu o łatce 1.50 nie znaleziono poprawki tego błędu.
- **Ruch po bitwie, `ACCEPTED` (2026-12-27), według Fandomu:** wejście w bitwę zużywa cały ruch atakującego i kończy jego turę, także po wygranej ([Roads](https://masterofmagic.fandom.com/wiki/Roads), wersja nieokreślona). Użytkownik widział to samo w wersji 1.31. Druga walka tego samego oddziału w jednej turze mogła wynikać z błędu opisanego wyżej.
- Obrońcy po bitwie zachowują pozostały ruch: to poprawka błędu z łatki 1.40 ([Insecticide](https://masterofmagic.fandom.com/wiki/Insecticide), IW089).
- Użytkownik pamięta inną wersję (może 1.11 albo 1.40), w której zwycięzca z zapasem ruchu szedł dalej. W lokalnych kopiach Fandomu, StrategyWiki i LP Archive nie znaleziono potwierdzenia.
- Nadal `OPEN`. Propozycja: przewożenie zmęczonych oddziałów zostaje jako zwykła zasada, a odzyskiwania 0,5 punktu ruchu nie ma.
- Szkic panelu do uzgodnienia przed kodem.

### Zasięg widzenia

Źródło: [Scouting](https://masterofmagic.fandom.com/wiki/Scouting).

| Kto | Zasięg w każdą stronę |
|---|---|
| Większość jednostek | 1 pole |
| Jednostki latające i Scouting II | 2 pola |
| Scouting III | 3 pola |

Premii za patrol źródła nie podają. Według Fandomu zasięg jednostki można zwiększyć tylko przez nadanie jej lotu. Decyzja użytkownika (2026-12-27): patrol nie daje premii do widoczności.

## Okno zgłoszenia bohatera

**Status:** wygląd `ACCEPTED` (użytkownik, 2026-12-28): [Serena](szkic-oferta-serena.png), [Bahgtru](szkic-oferta-bahgtru.png). Nowe pole z historią i celem bohatera (pomysł użytkownika). **Działa w grze** od 2026-12-28: [okno](okno-bohatera.png), [kafelek na początku tury](okno-bohater-na-liscie.png), [wszyscy bohaterowie](okna-bohaterow.png). Zasady: [bohaterowie.md](bohaterowie.md#zgłoszenia-w-grze).

Decyzję można odłożyć klawiszem Escape. Bohater czeka wtedy na liście „Aktywna tura”, a Next Turn pyta, czy na pewno go odprawić. Do trzech umiejętności stoi w jednej kolumnie, więcej w dwóch.

### Dziesiątki jako większe ikony

**Status:** życzenie użytkownika (2026-12-28), jak w oryginale ([Town](https://masterofmagic.fandom.com/wiki/Town)). W oknie bohatera działa dla monet, w karcie miasta wygląd `ACCEPTED` (użytkownik, 2026-12-28) według [szkicu](szkic-zasoby-miasta.png), jeszcze niezakodowany.

Pełna dziesiątka to jedna większa ikona: kopczyk monet, kowadło za młotki, snop za żywność, duży X za moc, księga za badania. Kowadło i duży X widać na zrzutach użytkownika; snop, kopczyk i księgę podał z pamięci. Przy ikonach zawsze stoi też liczba.

Oryginał 1.31 (zrzuty użytkownika z 2026-12-27) pokazuje kolejno: cenę na czerwonej wstędze, portret, imię, przydomek, ruch, utrzymanie, rzędy ikon (Melee, Range, Armor, Resist, Hits), umiejętności oraz przyciski Hire i Reject.

W jMoM kolejność jest ta sama. Dochodzą: figurka z mapy, liczby obok ikon, opis każdej umiejętności, oznaczenie wylosowanej, rodzaje przedmiotów, poziom oraz złoto i dochód po zatrudnieniu.

Zrzuty potwierdzają losowanie umiejętności: Bahgtru miał dodatkowo Might +1 (atak 7 zamiast 6), a Serena Caster 10 zamiast 7,5. Bahgtru kosztował 50 zamiast 100, bo czarodziej był Charismatic.

### Najemnicy i karta jednostki

**Status:** wygląd `ACCEPTED` (użytkownik, 2026-12-28): [najemnicy](szkic-oferta-najemnicy.png), [Great Wyrm](szkic-karta-great-wyrm.png).

- To samo okno co u bohatera; zamiast portretu duża figurka, pod nią oddziały w szyku.
- W rzędzie stoi najwyżej 15 ikon, w trzech piątkach. Gdy jest ich więcej, pełne rzędy stoją z tyłu, a reszta z przodu. Great Wyrm ma 45 serc, czyli trzy rzędy.
- Rany: serca szarzeją.

Zasady najemników ([Mercenaries](https://masterofmagic.fandom.com/wiki/Mercenaries), wersja nieokreślona):

- od 30. tury; szansa 1% na turę i 1% więcej za każde 20 chwały, podwojona z Famous, najwyżej 10%;
- 1–3 oddziały jednego rodzaju, przyjmowane albo odrzucane razem, każdej rasy z planu, na którym gracz jest obecny; nigdy Settlers ani okręty;
- liczba i doświadczenie to osobne rzuty 1–100 plus chwała: do 60 jeden oddział i Regular, 61–90 dwa i Veteran, powyżej trzy i Elite;
- cena jednego oddziału: koszt budowy × (poziom + 3) / 2, z Charismatic połowa; gdy nie stać gracza na całość, oferta się nie pokazuje;
- stają w mieście z twierdzą i mogą ruszyć od razu.

**Stwory do wynajęcia (`ACCEPTED`, użytkownik, 2026-12-28):** pierwsza własna zmiana jMoM względem oryginału. Według Fandomu stwory nigdy nie są najemnikami, ale użytkownik pamięta z poziomu Intro, że zgłosił się Great Wyrm albo inny stwór.

Zasada `ACCEPTED` (użytkownik, 2026-12-28): im wyższy poziom trudności, tym rzadziej przychodzą, ale tym silniejsze. Na Intro np. Phantom Warriors, na Normal Phantom Beast, na najwyższym Sky Drake, i to „ultra rzadko”.

Siłę dobrze oddaje rzadkość czaru, który stwora przywołuje. Liczby to propozycja Claude'a, `OPEN`:

| Poziom | Rzadkość czaru | Przykłady | Szansa na turę | Średnio na 200 tur |
|---|---|---|---|---|
| Intro | Common | Phantom Warriors, War Bears, Hell Hounds | 1% | 2 oferty |
| Easy | Common i Uncommon | Nagas, Unicorns | 0,7% | 1,4 |
| Normal | Uncommon | Phantom Beast, Gargoyles, Basilisk | 0,4% | 0,8 |
| Hard | Rare | Angel, Efreet, Storm Giant | 0,2% | 0,4 |
| Impossible | Very Rare | Sky Drake, Great Wyrm, Hydra | 0,1% | 0,2 |

Według tej tabeli Great Wyrm nie przyjdzie na Intro. Stwory, które w oryginale przywołuje się tylko na czas walki (np. Phantom Warriors, Fire Elemental), po zatrudnieniu zostają na stałe. `OPEN`: cena i utrzymanie.

### Medale doświadczenia na ikonie

**Status:** wygląd `ACCEPTED` (użytkownik, 2026-12-28): [szkic](szkic-medale.png). Działa na mapie (oddziały poza miastem) i w symulatorze pojedynku; karta miasta podaje nazwę poziomu. Warlord jest liczony, Crusade i bohaterowie jeszcze nie.

W dolnym rogu ikony jednostki albo bohatera stoją kropki, jak w oryginale ([Experience Level](https://masterofmagic.fandom.com/wiki/Experience_Level), wersja nieokreślona):

| Medale | Zwykła jednostka (doświadczenie) | Bohater |
|---|---|---|
| brak | Recruit (0) | Hero |
| 1 srebrny | Regular (20) | Myrmidon |
| 2 srebrne | Veteran (60) | Captain |
| 3 srebrne | Elite (120) | Commander |
| 1 złoty | Ultra-Elite (120 oraz Warlord albo Crusade) | Champion |
| 2 złote | Champion (120 oraz Warlord i Crusade) | Lord |
| 3 złote | – | Grand Lord |
| 1 czerwony | – | Super Hero |
| 2 czerwone | – | Demi-God |

Kolejność kolorów i medale zwykłych jednostek podaje źródło. Rozpisanie medali na poziomy bohaterów to wniosek z tej samej skali, do sprawdzenia na zrzucie.

- [Warlord](https://masterofmagic.fandom.com/wiki/Warlord), zdolność czarodzieja: zwykłe jednostki i bohaterowie poziom wyżej.
- [Crusade](https://masterofmagic.fandom.com/wiki/Crusade), czar globalny Life: poziom wyżej, dopóki trwa; sumuje się z Warlord.
- [Heroism](https://masterofmagic.fandom.com/wiki/Heroism), czar Life na jedną jednostkę: od razu Elite, u bohatera Commander.
- Stwory nie zdobywają doświadczenia i nie mają medali. [Undead](https://masterofmagic.fandom.com/wiki/Undead), czyli ożywiona zwykła jednostka, zachowuje poziom z chwili ożywienia, ale dalej nie awansuje.
- Jednostka z [Chaos Channels](https://masterofmagic.fandom.com/wiki/Chaos_Channels) w 1.31 nie dostaje doświadczenia za walkę, tylko 1 punkt na turę; od 1.40 dostaje oba.

## Okno wydarzeń na początku tury

**Status:** pomysł i wygląd `ACCEPTED` (użytkownik, 2026-12-28): [szkic](szkic-wydarzenia.png). Układ całości z polityką u góry i paskami siły na dole też `ACCEPTED` (2026-12-28): [szkic](szkic-wydarzenia-rzuty.png). Next Turn otwiera całe to okno, a Cities samą listę miast.

**W grze działa** część z miastami ([zrzut z jMoM](okno-poczatku-tury.png)): kafelki miast, gaśnięcie obejrzanych, rzuty na wzrost i spadek osad, przełącznik rzutów, wiadomości o skarbcu i rozwiązanych oddziałach. Okno można otworzyć jeszcze raz klawiszem F6 albo z menu Info, Chancellor, jak w oryginale ([Main screen](https://strategywiki.org/wiki/Master_of_Magic/Main_screen)). Bohaterowie są w części „Goście”. Najemnicy, kupiec, świat, magia i polityka dojdą razem z tymi częściami gry.

Cel użytkownika: w tym oknie załatwia się gospodarkę i rozwój, a po jego zamknięciu zostaje już tylko ruch oddziałów. Do miasta nadal można wejść z mapy.

| Część | Co się w niej pojawia |
|---|---|
| Magia | odkryty czar i wybór następnego badania; skutek czaru zleconego wcześniej: Summon Hero, Summon Champion, Enchant Item, Create Artifact |
| Goście | bohater, najemnicy, stwór do wynajęcia (zmiana jMoM), kupiec z jednym magicznym przedmiotem |
| Świat | potwory i najeźdźcy, którzy ruszyli na mapę, oraz 18 zdarzeń losowych ([lista](faza-mapa-i-zdarzenia.md)) |
| Miasta | osada stała się miastem, miasto urosło, ukończona budowa, gotowy oddział |
| Polityka (na przyszłość) | czarodzieje i ich stosunek do gracza ([polityka-i-sila.md](polityka-i-sila.md)) |
| Twoja siła (na przyszłość) | wojsko, gospodarka i wynik gry |

Miasta (życzenia użytkownika, 2026-12-28):

- miasto ma ikonę; kliknięcie otwiera kartę miasta, gdzie zleca się budowę albo scenariusz;
- po zamknięciu karty miasto gaśnie na liście;
- prawa strona okna to same miasta, lista może być długa i się przewija;
- ta sama lista będzie częścią ekranu Cities, z dodatkową częścią po prawej; ekran Cities do omówienia;
- wpływ poziomu trudności to wąski pasek na dole.

Propozycje Claude'a, `OPEN`:

- miasto występuje raz, ze wszystkimi swoimi wydarzeniami; najwyżej stoją te bez planu budowy, w złotej ramce;
- okno pokazuje się tylko wtedy, gdy coś się wydarzyło, a puste części są pomijane;
- nierozstrzygnięte sprawy zostają na liście „Aktywna tura” do końca tury;
- o potworach gra mówi tylko wtedy, gdy gracz widzi to pole.

Bohater, najemnicy i kupiec losują się niezależnie, więc mogą przyjść w tej samej turze ([Merchant](https://masterofmagic.fandom.com/wiki/Merchant), [Event](https://masterofmagic.fandom.com/wiki/Event)). Wyłączenie zdarzeń losowych ich nie dotyczy. Nowe zdarzenie losowe jest najwyżej jedno na turę.

### Rzuty kostką w oknie początku tury

**Status:** wygląd kafelków z kostką `ACCEPTED` (użytkownik, 2026-12-28): [szkic](szkic-wydarzenia-rzuty.png).

Gdy wydarzenie nie nastąpiło, jego kafelek zależy od ustawienia:

- **ukryte:** kafelka nie ma;
- **pokazane:** kafelek techniczny podaje wzór na szansę, wpływ poziomu trudności, rodzaj kostki, trafiające liczby i wynik.

Ustawienie jest w pliku `zasady.ini`, sekcja `[okno_tury]`, a później będzie także na ekranie ustawień. Domyślnie rzuty są pokazane, a przełącznik jest też w samym oknie. Przy pokazanych rzutach okno pojawi się w każdej turze, w której był rzut; dziś dotyczy to osad.

Kostka ma tyle ścianek, ile wynika z zasady, a wydarzenie następuje, gdy wypadnie jedna z pierwszych liczb:

| Wydarzenie | Kostka | Trafia | Zależy od |
|---|---|---|---|
| Najemnicy, kupiec | 100 | 1 do szansy w procentach | chwały |
| Bohater (działa) | 1000 | 1 do szansy w promilach | chwały i liczby bohaterów, od trudności: Intro × 2, Normal × ½, reszta bez zmian ([F-5](rozbieznosci.md)) |
| Osada rośnie albo maleje | 100 | 1 do szansy w procentach | miejsca, rasy i budynków |
| Stwór do wynajęcia (zmiana jMoM) | 1000 | 1 do szansy w promilach | trudności |
| Zdarzenie losowe ([Event](https://masterofmagic.fandom.com/wiki/Event)) | 512 | 1 do: tury od ostatniego × mnożnik | trudności i liczby tur |

Najeźdźcy i potwory nie mają takiego rzutu. Ich licznik rośnie co turę, a próba następuje po dojściu do progu, więc kafelek pokazuje licznik. Wartości według 1.31 ([Raiders](https://masterofmagic.fandom.com/wiki/Raiders), [Rampaging Monster](https://masterofmagic.fandom.com/wiki/Rampaging_Monster)):

| | Intro | Easy | Normal | Hard | Impossible |
|---|---|---|---|---|---|
| Zdarzenia losowe, mnożnik | 1/2 | 2/3 | 3/4 | 4/5 | 1 |
| Licznik najeźdźców na turę, próg 30 | 1 | 1–2 | 1–3 | 1–4 | 1–5 |
| Licznik potworów na turę | 1 | 1–2 | 1–3 | 1–4 | 1–5 |
| Licznik potworów, próg | 50 | 45 | 40 | 35 | 30 |

### Sceny magii

**Status:** szkic do oceny: [trzy sceny](szkic-sceny-magii.png). W grze mają być animowane.

Oryginał 1.31 według opisu użytkownika (animacji nie da się złapać na zrzucie):

- odkryty czar: niebieski płomień bije w górę, a strony księgi się przewracają; potem księga wyboru następnego badania;
- Summon Hero i Summon Champion: z niebieskiego kręgu wyłania się żółta, przezroczysta postać;
- Enchant Item i Create Artifact: z takiego samego kręgu wyłania się przedmiot w skrzyni.

Księga wyboru (zrzut użytkownika z 2026-12-28): do 8 czarów na dwóch stronach, przy każdym koszt badania, liczba tur i opis. Wybranego badania nie można zmienić do jego ukończenia ([Spell Research](https://masterofmagic.fandom.com/wiki/Spell_Research), wersja nieokreślona).

Bohater z Summon Hero nic nie kosztuje przy zatrudnieniu i nie wymaga chwały; można go odrzucić, ale mana przepada ([Summon Hero](https://masterofmagic.fandom.com/wiki/Summon_Hero), wersja nieokreślona).

Kilku bohaterów w jednej turze: losowa wizyta to jedna szansa na turę, a Summon Hero, Summon Champion i uwolnienie jeńca dają osobnych bohaterów. Użytkownik pamięta trzech w jednej turze i nie chce się tym zajmować (2026-12-28). Błąd gry nie jest do tego potrzebny: przy wysokiej umiejętności oba czary mogą się dokończyć w jednej turze ([poradnik PG](rozbieznosci.md#poradnik-pg-a-nasze-dane-2026-12-28)).

Kto zginął w służbie gracza, nie przyjdzie do niego ponownie, najwyżej przez Resurrection. Odrzucony może wrócić. Gdy nie ma już kogo wezwać, Summon Hero się nie udaje i mana przepada; gra mówi o tym dopiero po rzuceniu ([Summon Hero](https://masterofmagic.fandom.com/wiki/Summon_Hero), wersja nieokreślona). Tę zasadę zachowujemy: użytkownik celowo tracił niechcianych bohaterów, żeby doczekać się wybranego. Tak samo radzi strona [„Collecting Heroes”](bohaterowie.md#skąd-są-dane).

Grupy bohaterów, przyrost statystyk i historie: [bohaterowie.md](bohaterowie.md).

#### Losowanie bohatera i łupu

- Bohatera z Summon Hero i Summon Champion gra losuje, gdy czar się kończy, a nie przy jego rzucaniu: `ACCEPTED` (użytkownik, 2026-12-28).
- Wynika z tego, że po wczytaniu gry sprzed końca czaru losowanie odbywa się od nowa, jak w 1.31. Tak samo łup po wygranej walce: przedmiot, czar albo jeniec może być inny, ale rodzaj nagrody zostaje ten sam ([Treasure](https://masterofmagic.fandom.com/wiki/Treasure), [Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone)). Użytkownik grał w ten sposób i świadomie nazywa to oszukiwaniem.
- Przedmioty, na które użytkownik polował (+6 obrony, +4 ruchu, +6 odporności): [Disc of Advancement](https://masterofmagic.fandom.com/wiki/Shield), [The Holy Shield](https://masterofmagic.fandom.com/wiki/Shield) z Righteousness i [Suit of Power](https://masterofmagic.fandom.com/wiki/Platemail) z Endurance. Supreme Shield of Death ma Invulnerability i Wraithform, ale bez premii do odporności.

## Encyklopedia gry (użytkownik, 2026-12-28, do zrobienia później)

Życzenie użytkownika: mała „Wikipedia” w grze, otwierana przyciskiem po prawej stronie górnej belki, obok symulacji pojedynku.

- Tematy na liście rozwijanej. Na początek przedmioty.
- Przedmioty stałe jako prosta przewijana lista, od razu podzielona na grupy.
- Osobno przedmioty, które może przynieść tylko kupiec, z ceną.
- Kolejność według rosnącego kosztu. Bez filtrów.

Dane są w [przedmioty.md](przedmioty.md). Wygląd okna `OPEN`: najpierw szkic.
