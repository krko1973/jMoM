# Porównanie z oryginalną grą

**Status:** odczyt z pięciu serii zrzutów użytkownika (2026-12-27 i 2026-12-28), do przeglądu. Wersja gry: V1.31 (menu na zrzucie z drugiej serii). Pierwsza seria: Myrror, Dwarves, prawdopodobnie najwyższy poziom trudności.

Zrzuty zostają poza repozytorium.

## Miasto Asengard, 4240 mieszkańców

Odtworzone w silniku jMoM: te same budynki startowe, podatek 1, Mithril i Wild Game w obszarze miasta. Terenu nie da się odczytać co do pola (przyjęto 5–6 lasów).

| Wartość | Oryginał | jMoM |
|---|---|---|
| Żywność | 6, w tym 2 nadwyżki | 6, w tym 2 nadwyżki |
| Produkcja (2 rolników, 2 robotników) | 8 | 8 |
| Złoto brutto / utrzymanie | 8 / 2 | 8 / 2 |
| Moc z miasta poza twierdzą (Mithril, premia krasnoludów ×2) | 2 | 2 |
| Wzrost | +60 | +60 |
| Podział mocy 12 | 4 mana, 4 badania, 4 umiejętność | 4 mana, 4 badania, 4 umiejętność |

## Potwierdzone zasady

- Tabela podatków: 0–3 złota i 0–75% niepokojów, jak w `zasady.ini`. Zaznaczona stawka to 1.
- Granary: koszt 40, utrzymanie 1, +2 żywności, +20 mieszkańców na turę, otwiera Farmers' Market.
- Na początku można budować Armory, Library, Shrine, Marketplace, Granary, Miners' Guild i City Walls. Zgadza się to z trzema budynkami startowymi. Krasnoludy nie mają na liście Stables.
- Wojsko zjada nadwyżkę żywności, a 2 niewykorzystane żywności dają 1 złota: przy nadwyżce 2 dochód wynosi 7, przy 0 wynosi 6.
- Oddział odkrywa 1 pole w każdą stronę, razem z narożnikami. Miasto odkrywa 2 pola bez narożników.
- Początkowa umiejętność rzucania czarów: 10.
- Shore w Surveyorze: 1/2 żywności i +10% złota. Premia do złota nie zależy od liczby pól ([Shore](https://masterofmagic.fandom.com/wiki/Shore)). Przy 8 złota to 0,8, więc na ekranie jej nie widać.

## Druga seria: 15 zrzutów, start nowej gry (2026-12-27, 20:45–20:49)

Ustawienia: Impossible, czterech przeciwników, Large, Powerful. Czarodziej Ariel, Myrran, 8 ksiąg Life, rasa Draconian, miasto Straatus.

| Co widać | Oryginał | Wniosek dla jMoM |
|---|---|---|
| Złoto na start | 25 | W pierwszej serii było 75, w trzeciej (Intro) 125. Zależy najpewniej od trudności: `OPEN`, brakuje Easy, Normal i Hard |
| Punkty czarodzieja | 11, Myrran kosztuje 3, zostaje 8 ksiąg | Poprawione: liczba ksiąg zależy od wybranego czarodzieja |
| Moc twierdzy z miastem | 15 | 8 ksiąg + 5 za Myrran + 2 od mieszkańców (4 × 0,5). Wzór jMoM się zgadza |
| Umiejętność czarowania w walce | 16 | 2 punkty za księgę (w pierwszej serii 10) |
| Wild Game przy mieście, 3 rolników | 8 żywności | 3 × 2 + 2, wzór się zgadza |
| Granary, koszt 40 | 8 tur przy produkcji 5, 7 tur przy 6 | Zaokrąglenie w górę |
| Pierwsze badania | Do wyboru 8 czarów z kosztem i liczbą tur, np. Bless 20 (4 tury) | Wzór dla punktu „Badania” na liście kontrolnej |
| Nazwa pierwszego miasta | Gra proponuje, gracz może zmienić | W jMoM nie ma zmiany nazwy: `OPEN` |
| Wejście do jaskini | Pytanie z nazwą zauważonych potworów (War Bears), Yes / No | Wzór okna przed walką o ruinę |
| Rozkazy oddziału | Done, Patrol, Wait, Build | „Zostań” w jMoM odpowiada Patrol |
| Ekran walki | Spell, Wait, Info, Auto, Flee, Done; obok Skill, Mana, Range | Do projektu walki |
| Ustawienia | Dźwięk, komunikaty, walka, wyświetlanie | Do projektu ekranu ustawień |

## Trzecia seria: 15 zrzutów, tury 1–9 (2026-12-27, 22:36–22:40)

Ustawienia: Intro, jeden przeciwnik, Small, Weak. Freya, 10 ksiąg Nature, Nature Mastery. Klackons, miasto Shen-khi. Cała gra jest testem `shenKhi` w `Tests.java`.

Teren odczytany ze zrzutu miasta (`~` Shore, G łąka, F las, H wzgórze, M góra; miasto w środku). Miasto stoi na górze: tylko wtedy zgadza się produkcja we wszystkich trzech stanach.

```
 ~~F
GGHHH
GFMMF
~~GFG
 ~~~
```

| Wartość | Oryginał | jMoM |
|---|---|---|
| Tura 1, 2 rolników i 2 robotników: żywność / produkcja | 4 / 9 | 4 / 9 |
| Tura 1, 3 rolników i 1 robotnik: żywność / produkcja | 6 / 6 | 6 / 6 |
| Wzrost w turze 1 | +40 | +40 |
| Złoto brutto / utrzymanie budynków | 4 / 2 | 4 / 2 |
| Złoto na turę z dwoma oddziałami | +1 | +1 |
| Moc 10: mana / badania / umiejętność | 3 / 4 / 3 | było 4 / 3 / 3, poprawione |
| Złoto w turze 7 | 131 | 131 |
| Granary przy produkcji 6 | gotowe w turze 8 | gotowe w turze 8 |
| Mieszkańcy w turze 8 i wzrost z Granary | 4280, +70 | 4280, +70 |
| Tura 8, 1 rolnik i 3 robotników: żywność / produkcja | 4 / 13 | 4 / 13 |

Nowe obserwacje:

- Sawmill po Granary wybrał w turze 8 sam użytkownik. To nie jest automatyczny wybór gry ani scenariusz.
- Złoto na start na Intro: 125.
- Badania: 4 na turę wynika z liczby tur przy czarach (Dispel Magic 100 punktów, 25 tur). Umiejętność czarowania w walce: 20, czyli 2 za księgę. jMoM nie ma jeszcze umiejętności początkowej.
- Bez strażników: „You have found an ancient temple”, potem od razu skarb (50 many). Loch ze strażnikami: pytanie z nazwą potworów (Giant Spiders).
- Bohater do wynajęcia w turze 9: Serena, 100 złota, utrzymanie 2. Bohater nie zjada żywności, zgodnie z [Food](https://masterofmagic.fandom.com/wiki/Food).
- W turze 7 oba oddziały zginęły w walce z Giant Spiders (Web unieruchomił je), a użytkownik od razu cofnął trzeciego rolnika. Po uwzględnieniu tego jMoM daje 133 złota w turze 8 i 134 w turze 9, jak w oryginale.
- „2 Food” w turze 8 to dwóch rolników razem z Granary. Zbędnego rolnika cofnął potem sam użytkownik. Oryginał nie bilansuje żywności; użytkownik zawsze pilnuje tego ręcznie, żeby nadwyżka była równa 0, a reszta mieszkańców produkowała. Przy porównaniach trzeba więc wyłączać automatyczny bilans jMoM.

## Czwarta seria: 71 zrzutów, tury 1–42 (2026-12-27, 23:20–23:33)

Ustawienia: Intro, jeden przeciwnik, Small, Weak. Merlin, 5 ksiąg Life, 5 Nature, Sage Master. Barbarians, miasto Hannover, druga osada Norport. Cała gra jest testem `hannover` w `Tests.java`.

Teren z map na ekranach miast (oznaczenia jak wyżej). Hannover stoi na wzgórzu: tylko wtedy zgadza się wzrost. Norport leży 4 pola na północ i 1 na zachód; dwa pola są wspólne.

```
Norport    Hannover
 ~G~        GFG
FFG~~      ~~HFH
FFG~G      GFHGH
~~~GF      ~MF~F
 ~GF        ~~~
```

| Wartość | Oryginał | jMoM |
|---|---|---|
| Tura 1, 3 rolników: żywność / produkcja / wzrost | 6 / 5 / +70 | 6 / 5 / +70 |
| Tura 9: złoto, mieszkańcy, wzrost z Granary | 133, 4560, +100 | 133, 4560, +100 |
| Tura 19: mieszkańcy, złoto, cena Sawmill | 5500, 143, 90 | 5500, 143, 90 |
| Tura 20: złoto, wzrost bez Housing i z Housing | 53, +100 / +140 | 53, +100 / +140 |
| Tura 28: osadnicy gotowi, mieszkańcy, złoto | 5360, 41 | 5360, 41 |
| Tury 31 i 32: złoto | 29, 25 | 29, 25 |
| Surveyor dla Norport: limit, produkcja, złoto | 15, +16%, +10% | 15, +16%, +10% |
| Tura 38: mieszkańcy, złoto, produkcja | 6270, 16, 9 | 6270, 16, 9 |
| Norport (1 rolnik): wzrost z Housing | +130 | było +90, poprawione |
| Norport: mieszkańcy zaraz po przemianie w miasto | 1100 | było 1090, poprawione |
| Tura 42, po Shrine: mieszkańcy, produkcja, buntownicy | 6630, 12, 0 | 6630, 12, 0 |

Test odtwarza ręcznie to, co jMoM robi inaczej lub losowo: skarby, domki osady, liczbę mieszkańców Norport po przemianie (1100) i utratę nadwyżki produkcji.

Potwierdzone lub nowe:

- Nadwyżka mieszkańców ponad pełny tysiąc przepada (5000 w turze 14, 6000 w turze 24). Łatka 1.50 przenosi ją dalej (punkt 213) i tak działa jMoM (`ACCEPTED`, 2026-12-28); testy porównawcze liczą według 1.31.
- Surveyor liczy wspólne pola od razu po połowie, a nieodkrytych nie liczy wcale: przed odkryciem terenu pokazywał dla tego samego miejsca 13, +10%, +10%.
- Miasto z jednym mieszkańcem ma z Housing stałe +50% ([Housing](https://masterofmagic.fandom.com/wiki/Housing)).
- Domki Norport od tury 32: 3, 3, 3, 5, 8, 8, w turze 38 miasto. 8 domków + 3 = 11, a mieszkańców było 1100. Pierwszy wniosek (domek to 100 osób) obaliła piąta seria: miasto zaczyna od 1000 i od razu rośnie.
- Oryginał ustawia Housing na starcie, po ukończeniu budynku i w nowym mieście. jMoM bez scenariusza też ustawia Housing (`ACCEPTED`, 2026-12-28).
- Podatek 1 jest ustawiony na starcie.
- Sage Master: badania 5 zamiast 4 na turę. W jMoM jeszcze nie działa.
- Bez strażników: 50 many (dwa razy) i 10 złota.
- Brak żywności dla wojska: gra pyta przed końcem tury, czy pozwolić oddziałom umrzeć (No / Yes).
- Czy osada od razu zabiera połowę wspólnych pól, z tej gry nie wiadomo: w turach 32–38 oba warianty dają tę samą liczbę mieszkańców. Rozstrzygnęła to piąta seria.

Przy okazji poprawione: koszt i utrzymanie osadników zależą od rasy (`rasy.ini`), od 60 produkcji i 2 złota do 180 i 4 u trolli (Fandom, strony osadników). Wcześniej wszystkie rasy płaciły 60 i 2.

## Piąta seria: 66 zrzutów, tury 1–45 (2026-12-27, 23:49 – 2026-12-28, 00:00)

Ustawienia: Easy, jeden przeciwnik, Medium, Normal. Sss'ra, Myrran, 4 księgi Life, 4 Chaos. Gnolls na Myrrorze, miasto Creymona, druga osada Tiamut. Cała gra jest testem `creymona` w `Tests.java`.

Teren z map na ekranach miast (oznaczenia jak wyżej, `R` rzeka). Tiamut leży 4 pola na południe; trzy pola są wspólne. Rodzaju terenu pod minerałami i pod stolicą nie widać: podany układ jest dobrany tak, żeby zgadzały się wzrost, produkcja i Surveyor.

```
Creymona   Tiamut
 ~FH        FMF
~FGF~      FFRH~
~HHHG      RRRH~
FMMHF      GRMR~
 FMF        RRR
```

Minerały: Mithril na północny wschód od Creymony (H w pierwszym rzędzie), Gold Ore na wspólnym polu (M), Mithril na wschód od Tiamut (H), Silver Ore na południe (M).

| Wartość | Oryginał | jMoM |
|---|---|---|
| Tura 1, 3 rolników: żywność / produkcja / wzrost / moc | 6 / 6 / +30 / 14 | 6 / 6 / +30 / 14 |
| Wzrost z Housing w turze 1 | +40 | +40 |
| Tura 8, po Granary: mieszkańcy, wzrost, złoto | 4210, +60, 128 | 4210, +60, 128 |
| Tura 17: osadnicy gotowi, mieszkańcy, złoto | 3750, 155 | 3750, 155 |
| Surveyor dla Tiamut: limit, produkcja, złoto | 23, +21%, +20% | 23, +21%, +20% |
| Tura 25: mieszkańcy stolicy, złoto, cena Sawmill | 4150, 158, 118 | 4150, 158, 118 |
| Tiamut zaraz po przemianie: mieszkańcy, wzrost, z Housing | 1110, +100, +150 | było 1100–1200, poprawione |
| Tura 33: Tiamut, stolica, złoto | 1910, 4550, 66 | 1910, 4550, 66 |
| Tura 42: mieszkańcy, złoto, buntownicy bez garnizonu i z dwoma oddziałami | 5000, 104, 1 / 0 | 5000, 104, 1 / 0 |
| Tura 44: złoto, cena Farmers' Market | 118, 112 | 118, 112 |
| Tura 45, 1 rolnik i 4 robotników: wzrost, żywność, produkcja | +90, 7, 15 | +90, 7, 15 |

Test ustawia ręcznie domki osady i turę przemiany, pomija 50 many z jaskini i liczy według 1.31: nadwyżka produkcji i mieszkańców przepada.

Potwierdzone lub nowe:

- **Osada od razu zabiera miastu połowę wspólnych pól.** Osada stanęła w turze 21. Stolica rosła od tury 22 po 50 na turę zamiast po 60 i miała w turze 25 dokładnie 4150 mieszkańców i 158 złota. jMoM już tak działał.
- **Nowe miasto ma 1000 mieszkańców i w tej samej turze rośnie, a wzrost liczy się dla wielkości 0.** Tiamut: 1000 + 110 = 1110. Norport: 1000 + 100 = 1100. Zgadza się to z 1000 mieszkańców na Fandomie i z oboma zrzutami. Wniosek z dwóch przypadków. jMoM poprawiony.
- Złoto na start na Easy: 100. Razem z Intro (125) i Impossible (25) pasuje to do kroku co 25, czyli Normal 75 i Hard 50. To hipoteza. Pierwsza seria (75 złota) byłaby wtedy na poziomie Normal, a nie na najwyższym.
- Domki Tiamut od tury 21: 3, 4, 7, 9, w turze 25 miasto. Pasuje do wzrostu o 1–3 domki.
- Sss'ra ma Myrran, a mimo to może wybrać rasę Arcanusa. jMoM też na to pozwala.
- Rasa zgadza się z `rasy.ini`: wzrost −10, osadnicy za 60 produkcji i 2 złota, Swordsmen za 1 złoto. Mithril daje 1 mocy, Gold Ore 3 złota (wspólne 1), Silver Ore 2.
- Bez strażników: jaskinia z 50 many.

## Plan: baza startowa dla każdej rasy (użytkownik, 2026-12-27)

- Użytkownik gra w oryginał każdą z 14 ras po 25–30 tur i robi zrzuty. Kolejne serie w następnych dniach.
- W mieście buduje osadników, idzie nimi odkryć teren i zakłada drugie miasto tak, żeby obszary obu miast się nakładały.
- Jeśli się uda, do tego Engineers i droga między miastami, w linii prostej. Dróg w jMoM jeszcze nie ma, więc zrzuty posłużą za wzór premii handlowej.
- Sprawdzamy: start (złoto, jednostki, produkcja, wzrost), koszt i czas budowy osadników, podział wspólnych pól przed założeniem osady i po nim, domki osady tura po turze i turę, w której staje się miastem.
- Wzrost osady jest losowy, więc jedna gra na rasę nie potwierdzi procentów. Wszystkie razem pokażą, czy średnia się zgadza.
- Kolejne gry są wyłącznie ekonomiczne: bez zrzutów ze zdobywania skarbów (użytkownik, 2026-12-27).
- Numer tury wyliczamy z daty albo z many. Po Shrine moc rośnie z 10 do 11, a mana z +3 do +4 na turę (zauważył użytkownik).
- Każda gra trafia do testów, tak jak `shenKhi`.

## Różnice poprawione 2026-12-27

1. **Podwójny podatek krasnoludów.** Każdy mieszkaniec poza buntownikami płaci dwa razy tyle, ile wynosi stawka, bez dodatkowych niepokojów ([Town](https://masterofmagic.fandom.com/wiki/Town), [Dwarves](https://masterofmagic.fandom.com/wiki/Dwarves), StrategyWiki: Dwarven; wersja nieokreślona). Zrzut to potwierdza: 4 mieszkańców × 1 × 2 = 8. Wcześniej jMoM podwajał tylko minerały.
2. **Podział mocy.** Procenty 34/33/33 z zaokrągleniem w dół dawały przy małej mocy za dużo many (6 / 3 / 3). Teraz punkty z zaokrągleń dostają części z największą resztą. Po trzeciej serii 34% mają badania, a nie mana, bo moc 10 dzieli się na 3 / 4 / 3.
