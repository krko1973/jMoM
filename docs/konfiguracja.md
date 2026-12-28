# Konfiguracja gry

**Status:** zasada `ACCEPTED` (użytkownik, 2026-12-27). Podział konkretnych wartości ustalamy w trakcie kodowania.

## Zasada

Wartości liczbowych i decyzji, które mogą się zmienić, nie wpisujemy na stałe w logice gry. Trafiają do jednego z dwóch miejsc:

| | Konfiguracja zewnętrzna | Konfiguracja wewnętrzna |
|---|---|---|
| Gdzie | Pliki tekstowe obok gry | Jedno wydzielone miejsce w kodzie Javy |
| Kto zmienia | Gracz, w edytorze tekstu, przed startem gry | Tylko przy zmianie kodu |
| Co zawiera | Wartości sterujące rozgrywką | Ograniczenia, na których opiera się logika gry |
| Przykłady użytkownika | Limit tur walki, ruch i zasięg widzenia jednostek, wielkości świata | Limit ksiąg czarodzieja |

Wzorem jest gra Colonization, w której według użytkownika cechy jednostek można było zmienić w jednym pliku TXT.

## Kandydaci na pliki zewnętrzne

Propozycja Claude'a, `OPEN`:

- **zasady:** limit tur walki, mnożniki zakupu budowy, pojemność skarbca, stawki podatku i niepokoje;
- **jednostki:** ruch, atak, obrona, koszt, utrzymanie, zasięg widzenia; w plikach `jednostki.ini` i `stwory.ini`, na razie tylko dla symulatora pojedynku i bez zasięgu widzenia;
- **walka:** szanse, kary, premie z poziomów i siła cech, w pliku `walka.ini`;
- **budynki:** koszt, utrzymanie, wymagania, premie;
- **czary:** koszt, utrzymanie, siła;
- **świat:** wymiary mapy, udział lądu, liczba węzłów;
- **tura:** kolejność faz i priorytet czarów globalnych;
- **zdarzenia:** szanse, pierwsza możliwa tura;
- **bohaterowie:** wartości, umiejętności, czary i historie w pliku `bohaterowie.ini`; szansa, ceny i mnożniki trudności w `zasady.ini`, sekcja `[bohaterowie]`; poziomy w `walka.ini`;
- **okno początku tury:** czy pokazuje rzuty kostką, w pliku `zasady.ini`;
- **scenariusze miast:** listy budowy dla ras.

## Zmiany do testów

Na polecenie użytkownika Claude zmienia wartość w pliku i uruchamia grę do testów, np. limit z 12 na 25.

## Zachowanie przy wczytywaniu

Propozycja Claude'a, `OPEN`:

- Gra sprawdza pliki przy starcie. Przy błędzie podaje plik, linię i dozwolony zakres, zamiast działać z niepoprawną wartością.
- Oryginalne wartości zawsze można przywrócić.
- Zapis gry pamięta wartości, z którymi ją rozpoczęto, żeby edycja pliku nie zepsuła trwającej rozgrywki.
- Format pliku ma pozwalać na komentarze. Wybór formatu razem z wyborem technologii.

## Wielkość świata w oryginale

- Mapa każdego świata ma zawsze **60 × 40 pól** ([LP 75](https://lparchive.org/Master-of-Magic/Update%2075/)).
- Gracz wybiera wielkość lądu, nie mapy ([StrategyWiki](https://strategywiki.org/wiki/Master_of_Magic/Starting_a_game)). Według LP 75 ląd zajmuje: Small 15%, Medium 20%, Large 30% mapy.
- Rozmiary map w jMoM: [start-gry.md](start-gry.md).

## Limit ksiąg w oryginale

Przy tworzeniu czarodziej ma 11 punktów, a w trakcie gry może mieć najwyżej 13 ksiąg i 6 zdolności ([Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone)).
