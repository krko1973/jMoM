# Walka i doświadczenie

Zasady trafień, obrony, kolejności i cech jednostek: [symulator-walki.md](symulator-walki.md).

## Limit tur

**`ACCEPTED` (użytkownik, 2026-12-28, wcześniej 12):** walka trwa najwyżej **25 tur**, ręczna i automatyczna. To zmiana względem oryginału (50). Wartość jest w pliku zewnętrznym ([konfiguracja.md](konfiguracja.md)), a na ekranie widać licznik, np. „5 z 25”.

Po ostatniej turze jest remis: obie strony się rozchodzą i zachowują obrażenia. W oryginale atakujący wraca na pole, z którego przyszedł ([instrukcja gry](https://ftp.matrixgames.com/pub/MasterOfMagicClassic/manual.pdf), s. 91), a remis traktowano jak wygraną obrońcy, przynajmniej przy odradzaniu poległych ([Regeneration](https://masterofmagic.fandom.com/wiki/Regeneration)).

Do sprawdzenia w testach:

- czy 25 tur wystarcza wolnym jednostkom (ruch 1, np. Golem) na większym polu bitwy;
- czy obrońca nie zyskuje za dużo na tym, że wystarczy mu przetrwać.

## Doświadczenie w oryginale

Źródło: [Experience Level](https://masterofmagic.fandom.com/wiki/Experience_Level), wersja nieokreślona. W StrategyWiki i LP Archive nie znaleziono tych liczb.

- **+1 co turę** dla każdej zwykłej jednostki i bohatera, także bez walki.
- **+2 za każdą pokonaną jednostkę wroga**, także przywołaną. Dostaje je każda zwykła jednostka i bohater zwycięskiej strony obecny w bitwie. Liczba tur walki nie ma znaczenia.
- Przywołane stwory nie zdobywają doświadczenia.

| Poziom zwykłej jednostki | Punkty |
|---|---|
| Recruit | 0 |
| Regular | 20 |
| Veteran | 60 |
| Elite | 120 |

Bohaterowie mają 9 poziomów, najwyższy (Demi-God) od 1000 punktów.

## Do ustalenia

1. **Doświadczenie po remisie.** Użytkownik chce, żeby obie strony coś zdobyły. Oryginał nagradza tylko zwycięzców, więc byłaby to zmiana. Propozycja Claude'a: po remisie każda strona dostaje +2 za każdą zniszczoną jednostkę wroga, a za samo przetrwanie remisu +1.
2. Dokąd cofa się atakujący po remisie. Propozycja: na pole, z którego atakował, jak w oryginale.
