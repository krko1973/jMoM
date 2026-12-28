# jMoM — instrukcja projektu

**Status:** szkic do przeglądu przez właściciela projektu (2026-12-27)

Obowiązują wspólne zasady AI-Workspace: `AGENTS.md`, `README.md`, `governance/SECURITY-POLICY.md` i `governance/AI-COLLABORATION.md` w `/home/krko/AI-Workspace`. Ten plik je doprecyzowuje i niczego w nich nie osłabia.

## Cel

Gra w Javie z dopracowanym, profesjonalnie wyglądającym frontendem, odwzorowująca klasyczną grę Master of Magic (MicroProse).

## Zakres pracy

- Pracuj wyłącznie w folderze jMoM. Nie zaglądaj do innych folderów w `projects/`.
- Odpowiadaj i pisz dokumentację po polsku.

## Struktura

- `source/` — kod gry, testy i konfiguracja budowania.
- `docs/` — wymagania, opis zasad gry i decyzje projektowe.
- `assets-local/` — grafiki z zewnętrznych źródeł, także scalone. Folder jest w `.gitignore`.
- `knowledge-local/` — lokalne bazy wiedzy, osobna dla każdego serwisu. Folder jest w `.gitignore`.
- Repozytorium git obejmuje cały folder jMoM.

## Decyzje

| Decyzja | Status |
|---|---|
| Repozytorium w głównym folderze jMoM, kod w `source/` | ACCEPTED (2026-12-27) |
| Stała zgoda na dodawanie testów automatycznych logiki gry (walka, ekonomia, magia) | ACCEPTED (2026-12-27) |
| Testy ekranów gry (`source/test/jmom/ui`) są obowiązkową częścią projektu, obok testów logiki | ACCEPTED (2026-12-27) |
| Wersja Javy i narzędzie budowania | OPEN; etap 1 działa na Javie 21 bez narzędzia budowania (`docs/technologia.md`) |
| Technologia frontendu | OPEN; rekomendacja i etap 1: Swing (`docs/technologia.md`) |
| Okno gry ze zwykłą ramką systemu (zmiana z okna bez ramek, 2026-12-27), treść najwyżej 1920 × 1080; ekrany według `docs/interfejs.md`, uzgadniane po kolei | ACCEPTED (2026-12-27) |
| Rozpoczęcie implementacji | ACCEPTED (2026-12-27) |
| Na samotnej wyspie są miasta neutralne, a ich zdobycie należy do celu | ACCEPTED (2026-12-27) |
| Pierwsza wersja testowa: tryb „samotna wyspa” bez czarodziejów AI, mapa 30 × 20 (`docs/start-gry.md`) | ACCEPTED (2026-12-27), dokładny zakres funkcji OPEN |
| Rozmiary map: 30 × 20, 60 × 40, później ok. 80 × 50 | ACCEPTED (2026-12-27) |
| Początkowy okres bez ataków czarodziejów AI, długość w pliku zewnętrznym | ACCEPTED (2026-12-27), długość OPEN |
| Wzorzec: wersja 1.31. Poprawki błędów z łatki 1.50 wprowadzamy od razu, nowe funkcje z 1.50 omawiamy osobno (`docs/wersja-wzorcowa.md`) | ACCEPTED (2026-12-27) |
| Gra fanowska, wyłącznie do prywatnego użytku właściciela, bez udostępniania | ACCEPTED (2026-12-27) |
| Grafiki z wiki Fandom używane tylko lokalnie, w `assets-local/`, poza repozytorium git | ACCEPTED (2026-12-27) |
| Grafiki scalone w atlasy (PNG + indeks JSON) generowane z pojedynczych plików, osobny atlas dla każdej grupy tematycznej (np. budynki, bohaterowie, lądy Arcanusa, lądy Myrroru) | ACCEPTED (2026-12-27) |
| Robocza kolejność faz tury: czary globalne, mapa i zdarzenia, ruch AI, gospodarka, wojsko, oferty, część ręczna (`docs/tura.md`) | ACCEPTED roboczo (2026-12-27), do zmiany po testach |
| Scenariusze budowy miast dla ras, z profilem gospodarczym i militarnym, świadoma zmiana względem oryginału (`docs/scenariusze-miast.md`) | ACCEPTED (2026-12-27), szczegóły OPEN |
| Bazowy scenariusz budowy to scenariusz produktywności: 17 budynków w kolejności z `docs/scenariusz-bazowy.md` | ACCEPTED (2026-12-27) |
| Nadwyżka produkcji przechodzi na następny projekt, jak w opcji łatki 1.50 | ACCEPTED (2026-12-27) |
| Nadwyżka mieszkańców ponad pełny tysiąc przechodzi dalej, jak w łatce 1.50; testy porównawcze liczą według 1.31 | ACCEPTED (2026-12-28) |
| Miasto bez scenariusza i bez zaplanowanej budowy ustawia Housing, jak oryginał; po scenariuszu nadal Trade Goods | ACCEPTED (2026-12-28) |
| Karta techniczna: przebieg tury i wszystkie rzuty kostką, od pierwszej wersji (`docs/interfejs.md`) | ACCEPTED (2026-12-27) |
| Drugie, niezależne okno taktyczno-operacyjne obok mapy (`docs/interfejs.md`) | ACCEPTED (2026-12-27), szczegóły OPEN |
| Limit tur walki: 25 zamiast 50 (wcześniej 12), w walce ręcznej i automatycznej, w pliku zewnętrznym | ACCEPTED (2026-12-28) |
| W walce obie strony atakują w swoim ruchu, a zaatakowany kontratakuje; na kontratak nikt nie odpowiada (`docs/symulator-walki.md`) | ACCEPTED (2026-12-28) |
| Hierarchia źródeł: Fandom najbardziej wiarygodny; StrategyWiki i LP Archive służą do porównań i wykrywania różnic | ACCEPTED (2026-12-27) |
| Wartości, które mogą się zmieniać, w zewnętrznych plikach konfiguracyjnych edytowalnych przed startem gry; ograniczenia logiki w konfiguracji wewnętrznej (`docs/konfiguracja.md`) | ACCEPTED (2026-12-27), podział wartości w trakcie kodowania |
| Figurki jednostek rysowane od zera w stylu „malowana miniatura”, osobno na mapę i do walki (`docs/figurki.md`) | ACCEPTED (2026-12-28) |
| Stwory mogą zgłaszać się do wynajęcia; własna zmiana jMoM względem oryginału (`docs/interfejs.md`) | ACCEPTED (2026-12-28): im wyższa trudność, tym rzadziej, ale silniejsze; liczby i cena OPEN |
| Okno na początku tury zbiera magię, gości, świat i miasta; gospodarkę załatwia się w nim, przed ruchem oddziałów (`docs/interfejs.md`) | ACCEPTED (2026-12-28), szczegóły OPEN |
| Rzuty kostką na wydarzenia, także nieudane, widoczne w oknie początku tury; do wyłączenia w konfiguracji (`docs/interfejs.md`) | ACCEPTED (2026-12-28) |
| W przyszłości okno początku tury pokazuje też politykę i siłę gracza, osobno wojsko i gospodarkę (`docs/polityka-i-sila.md`) | ACCEPTED z wyglądem ze szkicu (2026-12-28) |
| Siła wojska i gospodarki liczona po swojemu, nie wzorem oryginału (`docs/polityka-i-sila.md`) | ACCEPTED (2026-12-28), wzór na początek, do zmiany po testach |
| Szansa na zgłoszenie bohatera: Intro × 2, Normal × ½, pozostałe poziomy bez zmian (`docs/rozbieznosci.md`, F-5) | ACCEPTED (2026-12-28) |
| Bohater z Summon Hero i Summon Champion losowany, gdy czar się kończy; wczytanie gry losuje od nowa, jak w 1.31 (`docs/interfejs.md`) | ACCEPTED (2026-12-28) |
| Bohater w oknie zgłoszenia ma własną historię i cel (`docs/bohaterowie.md`) | ACCEPTED (2026-12-28), teksty i wygląd OPEN |
| Inspekcja ruin od razu pokazuje klasę i typ przedmiotu (`docs/ruiny-i-nagrody.md`) | ACCEPTED (2026-12-28) |
| Podział przedmiotów na grupy, siłę i magię oraz siła strażników według `docs/przedmioty.md` | ACCEPTED na początek (2026-12-28) |
| Deth Stryke przychodzi jak w oryginale: 40 chwały, bez wymaganej księgi | ACCEPTED (2026-12-28) |
| Większe ikony za 10 sztuk w karcie miasta (`docs/szkic-zasoby-miasta.png`) | ACCEPTED (2026-12-28), do zakodowania |
| Dźwięki i teksty: własne, na wolnej licencji czy z oryginału | OPEN |

Status `ACCEPTED` nadaje tylko użytkownik. Nie traktuj pozycji `OPEN` jako rozstrzygniętych.

## Zasady pracy

- Nie zaczynaj implementacji ani nie instaluj zależności bez wyraźnego polecenia użytkownika.
- Po każdej zmianie w grze uruchom `source/testy.sh` (logika i ekrany). Nowe ekrany i funkcje dopisuj do testów.
- Commit wykonuj na prośbę użytkownika. Push i publikacja zawsze wymagają wyraźnej zgody.
- Nie dodawaj do repozytorium plików ani zasobów z oryginalnej gry, także w postaci scalonej. Prawa do nich nadal obowiązują.
- Zasady gry opisuj w `docs/` własnymi słowami, z linkiem do źródła.
- Przed jakimkolwiek udostępnieniem gry wróć z użytkownikiem do kwestii praw do zasobów i nazwy.
- Przy każdej regule zapisuj wersję gry, której dotyczy według źródła (np. 1.31). Gdy źródło jej nie podaje, wpisz „wersja nieokreślona”.
- Sprzeczności i luki w źródłach pokazuj użytkownikowi. To on wybiera obowiązującą wersję.
- Nie pobieraj automatycznie stron z serwisów, które tego zabraniają (sprawdź `robots.txt`). StrategyWiki i LP Archive zabraniają: strony zapisuje użytkownik, agent czyta pliki z `knowledge-local/`. Fandom odrzuca automatyczne zapytania (403), a regulamin ogranicza scraping: korzystamy z oficjalnego zrzutu lub eksportu pobranego przez użytkownika.
- Opisując zasady oryginału, podawaj źródło. Wartości odtworzone z pamięci oznaczaj jako niezweryfikowane.
