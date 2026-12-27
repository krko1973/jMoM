# Scenariusze budowy miast

**Status:** pomysł użytkownika (2026-12-27), pierwsza świadoma zmiana względem oryginału. Zasady z pierwszej części ustalił użytkownik. Pozycje „Do ustalenia” są `OPEN`.

## Zasady

1. Każda rasa ma scenariusz bazowy: uporządkowaną listę budynków i jednostek.
2. Przy zakładaniu miasta można wybrać lub zmienić jego scenariusz.
3. Dopóki gracz nie ingeruje, miasto buduje według scenariusza.
4. Gdy gracz doda coś własnego, może porzucić scenariusz albo wznowić go od wybranego miejsca.
5. Element, który już istnieje, jest pomijany i miasto bierze następny z listy.
6. Budynek, na który nie pozwala teren, nie powstaje. Scenariusz to uwzględnia.
7. Po ukończeniu budowy gracz może wybrać następną ręcznie, zostawić automat albo przerwać listę.
8. Gdy brakuje budynku wymaganego przez element listy, także zniszczonego czarem, miasto samo go dobudowuje.
9. Element pominięty z powodu terenu wraca, gdy teren na niego pozwoli. Przykład: po Raise Volcano w zasięgu miasta można budować Miners' Guild, bo wystarcza do tego sam wulkan.
10. Po zakończeniu listy miasto przechodzi na Trade Goods (złoto = połowa produkcji, [Trade Goods](https://masterofmagic.fandom.com/wiki/Trade_Goods)), chyba że scenariusz mówi inaczej.
11. Czarodzieje AI korzystają z tych samych scenariuszy.
12. Dla miasta można wybrać jeden z kilku scenariuszy. Przykłady użytkownika:
    - **Słaba produkcja:** tylko potrzebne budynki, bez drogich w utrzymaniu, i wcześnie Trade Goods.
    - **Duża produkcja:** pełna rozbudowa, a potem ciągła budowa najmocniejszych jednostek.

Zasady 8–12 użytkownik przyjął 2026-12-27.

## Punkt wyjścia: Grand Vizier

Scenariusze rozwijają pomysł Grand Viziera z oryginału, który podejmował za gracza decyzje budowlane ([Personality](https://masterofmagic.fandom.com/wiki/Personality)). Użytkownik pamięta jego wadę: zamiast rozwijać produkcję, budował najtańszą dostępną jednostkę. Scenariusz ma tego unikać.

## Niszczenie budynków w oryginale

- Nie można zniszczyć budynku, od którego zależy inny stojący budynek ([Town](https://masterofmagic.fandom.com/wiki/Town)). Tartak może więc zniknąć tylko wtedy, gdy nie stoi nic, co go wymaga.
- Meteor Storm: 1% szans na turę dla każdego budynku w cudzych miastach ([Meteor Storm](https://masterofmagic.fandom.com/wiki/Meteor_Storm)).
- Raise Volcano rzucony na samo miasto: 15% szans dla każdego budynku ([Raise Volcano](https://masterofmagic.fandom.com/wiki/Raise_Volcano)).
- Nowy wulkan usuwa minerały z pola. Od wersji 1.31 ma co turę 2% szans na zamianę w górę ([Volcano](https://masterofmagic.fandom.com/wiki/Volcano)).

## Wymagania terenowe z oryginału

Źródło: [Town](https://masterofmagic.fandom.com/wiki/Town), wersja nieokreślona. Teren musi leżeć w zasięgu miasta.

| Budynek | Potrzebny teren |
|---|---|
| Miners' Guild | Wzgórze, góra, wulkan lub węzeł Chaosu |
| Sawmill | Las lub węzeł Natury |
| Shipwrights' Guild | Brzeg bezpośrednio przy mieście |

- Budynki zależne od tych trzech też odpadają, np. bez lasu nie będzie Foresters' Guild ani Ship Yard.
- Skażone pole się nie liczy, dopóki nie zostanie oczyszczone.
- Utrata terenu w trakcie budowy jej nie przerywa.

## Przykład: krasnoludy

Hammerhands wymagają Fighters' Guild, a nie kopalni ([Hammerhands](https://masterofmagic.fandom.com/wiki/Hammerhands)). Miners' Guild zwiększa za to produkcję, więc warto postawić ją wcześniej. Propozycja Claude'a, `OPEN`:

1. Builders' Hall
2. Miners' Guild (pomijana, gdy w zasięgu nie ma odpowiedniego terenu)
3. Smithy i Barracks
4. Armory
5. Fighters' Guild
6. Hammerhands jako obrona miasta

Do czasu ukończenia Hammerhands miasto broni się tym, co już ma. O wcześniejszej, tańszej obronie decyduje profil militarny.

## Profile miasta

Zasady użytkownika (2026-12-27). Scenariusz to profil miasta złożony z dwóch części:

- **Profil gospodarczy:** co miasto buduje i na co przechodzi na końcu, np. złoto, żywność albo najmocniejsze jednostki.
- **Profil militarny:** czy miasto ma mieć obronę i jaką. Obrońca liczy się do ogólnego bilansu żywności. Gracz może zdecydować, że miasto nie ma obrony, np. gdy chroni je jedna armia przemieszczająca się po zaczarowanych drogach.

Dalsze zasady:

- Profil wybiera gracz, na podstawie terenu i podglądu pod F1.
- Sprzedaż budynku to ingerencja w scenariusz: miasto go nie odbudowuje, dopóki gracz nie przywróci scenariusza.
- Miasto bez obrony jest wyraźnie oznaczone.

### Uzupełnianie obrony (użytkownik, 2026-12-27)

- Profil militarny uzupełnia obrońców, którzy zginęli albo zostali wyprowadzeni.
- Nowy obrońca **nie przerywa trwającej budowy**. Trafia do kolejki zaraz po niej.
- Automat nie zaczyna budowy jednostki, na której utrzymanie nie starczy żywności lub złota, i zgłasza to graczowi.
- Miasto bez scenariusza i bez zaplanowanej budowy ustawia Housing, jak oryginał (`ACCEPTED`, 2026-12-28). Na maksimum ludności przechodzi na Trade Goods. Trade Goods wybrane przez gracza zostaje.
- Nadwyżka produkcji przechodzi na następny projekt, jak w opcji łatki 1.50 (`ACCEPTED`).

Dlaczego nie przerywać: w oryginale postęp przechodzi na nowy projekt, ale nadwyżka ponad jego koszt przepada ([Production](https://masterofmagic.fandom.com/wiki/Production)). Przykład: 280 z 300 na Miners' Guild i zmiana na Golem za 200 to strata 80 produkcji i kopalnia od zera. W jMoM nadwyżka nie przepadnie, ale przerwanie nadal opóźniłoby kopalnię.

Dane do oceny miejsca: [teren-i-drogi.md](teren-i-drogi.md).

## Do ustalenia

1. Jakie warianty profilu militarnego przygotować, np. bez obrony, jedna jednostka, silny garnizon?
2. Czy obrońca stojący w mieście na patrolu, ale przeznaczony do innych zadań, liczy się jako obrona?
3. Co się dzieje ze scenariuszem, gdy miasto przejmie inny gracz?
4. Według czego AI wybiera profile swoich miast?
5. Listy dla pozostałych 13 ras.
