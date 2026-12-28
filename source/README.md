# jMoM: kod gry

Działa: ekran startowy, menu pod Escape, konfigurator samotnej wyspy, zakryta mapa, dolna belka z zasobami, ruch oddziałów, osady, gospodarka miast i symulacja pojedynku dwóch jednostek.

Ekrany powstają po kolei, każdy po uzgodnieniu z użytkownikiem (`docs/interfejs.md`). Ekran miasta jest tymczasowy. `JournalPanel` (dawna karta techniczna) czeka na uzgodnienie wyglądu i nie jest nigdzie podłączony.

## Sterowanie

| Czynność | Jak |
|---|---|
| Zaznaczenie pola i oddziałów | Lewy przycisk na mapie albo na liście po prawej; Ctrl dobiera kolejny oddział z tego samego pola |
| Oddział ma stać | „Zostań” |
| Otwarcie miasta | Podwójny lewy, a gdy żaden oddział nie jest zaznaczony, także prawy |
| Marsz zaznaczonych oddziałów | Prawy przycisk na dowolnym polu, także na mieście, albo klawisz G („Idź”) i wskazanie celu lewym |
| Podgląd miasta, które można założyć | Zaznacz osadników i najedź myszką na pole |
| Próbna walka dwóch jednostek | „Symulacja pojedynku” po prawej na górnej belce |
| Menu gry | Escape albo Game |
| Zamknięcie okienka, wyjście z ekranu nowej gry | Escape |
| Przesunięcie okna | Pasek tytułu, jak w każdym oknie |

## Uruchomienie

W zwykłym terminalu systemu (nie w terminalu VS Code, bo jego piaskownica nie ma dostępu do ekranu):

```
cd /home/krko/AI-Workspace/projects/own-products/jMoM/source
./uruchom.sh
```

Ikona w menu aplikacji: `./skrot.sh` (raz, oraz po przeniesieniu folderu). Zapisuje `jmom.desktop` w `~/.local/share/applications` i `jmom.png` w `~/.local/share/icons/hicolor`.

Testy: `./testy.sh`, około 15 sekund. Sprawdzają logikę, walkę, figurki, przejście przez całą grę (przyciski, mysz, klawisze) i najmniejsze okno. Nie otwierają okna, a obrazy ekranów zapisują w `build/zrzuty`. Na końcu pojawia się „RAZEM: wszystko działa” albo „RAZEM: SĄ BŁĘDY”. Oba skrypty kompilują kod i korzystają tylko z zainstalowanej Javy 21.

## Układ

| Miejsce | Zawartość |
|---|---|
| `konfiguracja/` | Wartości do zmiany w edytorze tekstu. Gra czyta je przy każdej nowej grze i odrzuca błędne, podając plik, linię i zakres |
| `src/jmom/config` | Wczytywanie i sprawdzanie konfiguracji; konfiguracja wewnętrzna w `GameConfig` |
| `src/jmom/core` | Kostka i dziennik karty technicznej |
| `src/jmom/world` | Mapa i generator wyspy |
| `src/jmom/city` | Wzory gospodarki miasta i wybór następnej budowy |
| `src/jmom/combat` | Pojedynek: kolejność kroków, trafienia, obrona, cechy (`docs/symulator-walki.md`) |
| `src/jmom/game` | Stan gry, działania gracza, fazy tury |
| `src/jmom/ui` | Ekran. Reszta kodu od niego nie zależy |
| `src/jmom/ui/figure` | Figurki jednostek rysowane kodem (`docs/figurki.md`) |
| `test/jmom/Tests.java` | Testy logiki, w tym gry odtworzone z oryginału |
| `test/jmom/combat/CombatTests.java` | Testy walki; `test/jmom/Check.java` to obsługa wspólna z testami logiki |
| `test/jmom/ui` | Testy ekranów: `Walkthrough` (przejście przez grę), `SmallWindows` (małe okna), `Screen` (wspólna obsługa) |
| `test/jmom/ui/figure/Sheets.java` | Sprawdza figurki i zapisuje arkusze PNG; `./figurki.sh` odświeża te w `docs/figurki` |

Losowość w rozgrywce przechodzi przez `Dice`, dzięki czemu każdy rzut trafia do dziennika. Budowa mapy ma osobny generator i nie jest zapisywana rzut po rzucie.

## Czego jeszcze nie ma

- Walki na mapie (jest tylko symulacja pojedynku), potworów, zdobywania ruin, węzłów i miast neutralnych.
- Szkolenia jednostek innych niż osadnicy, leczenia, dróg, sprzedaży budynków.
- Czarów: mana, badania i umiejętność tylko się gromadzą. Nie ma też wyboru czarów na starcie.
- Większości zdolności czarodzieja: działają Myrran, Divine Power, Infernal Power i Mana Focusing.
- Wpływu trudności i magii na grę. Są na ekranie nowej gry i trafiają do dziennika.
- Zdarzeń losowych i ofert.
- Zapisu i wczytywania gry, karty technicznej, zmiany podatku, menu Spells, Armies, Cities, Magic, Plane i doradców z Info, ekranu ustawień, okna taktyczno-operacyjnego.
- Ogłoszenia końca scenariusza.

## Uproszczenia i wartości bez źródła

- Zasięg widzenia zwykłego miasta (2 pola): źródła go nie podają.
- Wszystkie oddziały idą jedno pole na turę, bo takie są na razie jedyne dostępne jednostki. Lizardmen jeszcze nie pływają.
- Raz odkryte pole pozostaje widoczne na stałe.
- Początkowy podatek: źródła go nie podają. Złoto na start (75) pochodzi ze zrzutu użytkownika. Inne zrzuty pokazują 125 na Intro i 25 na Impossible, więc zależy najpewniej od trudności (`docs/porownanie-z-oryginalem.md`).
- Udział lądu, rzeźba terenu, liczba pustyń, bagien i rzek na mapie 30 × 20: propozycje jMoM w `swiat.ini`. Tundry na wyspie nie ma.
- Węzły, ruiny i miasta neutralne: liczby z mapy 60 × 40 przeliczone według liczby pól.
- Położenie stolicy: pole z największą ilością żywności.
- Przy braku złota na budynki skarbiec zatrzymuje się na zerze, a budynki zostają.
- Miasta neutralne tylko rosną; ich garnizonów jeszcze nie ma.
- Scenariusze miasta: produktywny (domyślny, ustawiony przez użytkownika), zrównoważony, bezpieczny i militarny. Listę militarną i listy krasnoludów użytkownik ma jeszcze zatwierdzić.
