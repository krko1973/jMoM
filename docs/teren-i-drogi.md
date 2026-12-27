# Teren, drogi i premie miasta

**Status:** zasady oryginału zebrane z Fandomu (2026-12-27), do przeglądu przez użytkownika. Wersja nieokreślona, chyba że podano inaczej. Premie handlowe z dróg, rzek i brzegu podaje tak samo [LP 6](https://lparchive.org/Master-of-Magic/Update%2006/); StrategyWiki mówi tylko, że drogi budują Engineers.

## Drogi

Źródło: [Roads](https://masterofmagic.fandom.com/wiki/Roads).

- Budują je Engineers. Czas zależy od terenu i liczby oddziałów: od 3 tur na Grassland do 8 na Mountain i Swamp dla jednego oddziału. Krasnoludy budują dwa razy szybciej, a pozostałe rasy jednakowo szybko.
- Engineers mają tylko: Beastmen, Draconians, Dwarves, High Men, Klackons i Orcs ([Engineers](https://masterofmagic.fandom.com/wiki/Engineers)).
- **Zwykła droga:** wejście na pole kosztuje 0,5 ruchu.
- **Zaczarowana droga** (użytkownik: „złota droga”): ruch jest darmowy i bez limitu dla jednostek cielesnych. Na Myrrorze każda droga jest taka od razu, na Arcanusie potrzebny jest czar [Enchant Road](https://masterofmagic.fandom.com/wiki/Enchant_Road).
- Wejście w bitwę zużywa cały ruch atakującego, także po wygranej. Obrońcy zachowują pozostały ruch (poprawka z łatki 1.40, [Insecticide](https://masterofmagic.fandom.com/wiki/Insecticide)). `ACCEPTED` (2026-12-27), szczegóły w [interfejs.md](interfejs.md).
- **Jednostki latające:** zwykle 1 punkt ruchu za każde pole. Stos z choć jedną jednostką pieszą porusza się jak pieszy i korzysta z dróg jak ona ([Movement Type](https://masterofmagic.fandom.com/wiki/Movement_Type)).

### Latanie po drogach: sprzeczne opisy (`OPEN`, 2026-12-27)

| Sytuacja | Fandom | Użytkownik |
|---|---|---|
| Sam lotnik, zwykła droga | [Roads](https://masterofmagic.fandom.com/wiki/Roads): 1, a 0,5 tylko z pieszym. [Flight](https://masterofmagic.fandom.com/wiki/Flight): 0,5 | 0,5 |
| Sam lotnik, złota droga | [Flight](https://masterofmagic.fandom.com/wiki/Flight): 0 | płaci normalnie, za darmo dopiero z pieszym |
| Droga pod miastem utworzonym razem ze światem, Myrror | Lotnik i Wind Walking płacą 1, piesi 0 ([Myrror](https://masterofmagic.fandom.com/wiki/Myrror)) | – |

Ostatni wiersz może tłumaczyć pamięć użytkownika. Test w oryginale: sam lotnik na zwykłej drodze, na złotej drodze w polu i na polu miasta, które stało od początku gry.

### Wpływ na handel

Premia działa w miastach połączonych ciągłą drogą. Rodzaj drogi nie ma znaczenia.

| Źródło premii do złota | Wartość |
|---|---|
| Każda jednostka ludności w połączonych miastach tej samej rasy | +0,5% |
| Każda jednostka ludności w połączonych miastach innej rasy | +1% |
| Miasto przy brzegu | +10% |
| Miasto na rzece | +20% |
| Miasto Nomads | +50 punktów procentowych, niezależnie od dróg |

Premie się sumują i powiększają złoto miasta z podatków i złóż. Nomads dostają więc +50% tego złota, a nie +50% premii z dróg. Przykład: 20% z rzeki i 50% rasowe to 70%, o ile pozwala limit.

Suma nie może przekroczyć 3% na każdą jednostkę ludności danego miasta, czyli 75% przy 25.

## Podgląd terenu (Surveyor, F1)

Źródło: [Town](https://masterofmagic.fandom.com/wiki/Town). Pokazuje, czy na polu można założyć miasto, oraz przewidywane:

- **maksymalną ludność**, wynikającą z żywności w okolicy, najwyżej 25;
- **premię do produkcji:** Mountain i Chaos Node po +5%; Desert, Forest, Hill i Nature Node po +3%;
- **premię do złota** z rzeki i brzegu;
- złoża na polu.

W ostatniej oficjalnej wersji Surveyor bywa niedokładny, np. liczy Wild Game jako +½ zamiast +2 do maksymalnej ludności.

## Broń z Alchemists' Guild

Źródło: [Alchemists' Guild](https://masterofmagic.fandom.com/wiki/Alchemists'_Guild). Nowe zwykłe jednostki z miasta z tym budynkiem dostają broń zależną od złóż w zasięgu miasta:

| Złoże | Broń |
|---|---|
| Brak | Magical |
| [Mithril Ore](https://masterofmagic.fandom.com/wiki/Mithril_Ore) | Mithril |
| [Adamantium Ore](https://masterofmagic.fandom.com/wiki/Adamantium_Ore) (tylko Myrror) | Adamantium, także gdy jest też mithril |

| Premia jednostki | Magical | Mithril | Adamantium |
|---|---|---|---|
| Szansa trafienia wręcz i z niemagicznego dystansu | +10% | +10% | +10% |
| Siła ataku wręcz, miotanego i niemagicznego dystansowego | – | +1 | +2 |
| Obrona | – | +1 | +2 |
| Omija Weapon Immunity | tak | tak | tak |

- Premia dotyczy tylko jednostek wyprodukowanych w tym mieście po zbudowaniu Alchemists' Guild. Nie da się jej dodać później.
- Złoża dają też moc: Mithril +1, Adamantium +2 za pole. Miners' Guild to zwiększa.

## Zmiana terenu czarami Nature (do etapu czarów, sprawdzone 2026-12-27)

Wersja nieokreślona, wartości z Fandomu.

- **[Change Terrain](https://masterofmagic.fandom.com/wiki/Change_Terrain)** (Uncommon, 50 many, bez utrzymania) zmienia na stałe jedno pole: pustynia, bagno i wzgórze stają się łąką, góra wzgórzem, wulkan górą, łąka lasem, a las łąką. Nie działa na ocean, rzekę, tundrę ani węzły. Minerał zostaje na polu.
- **[Gaia's Blessing](https://masterofmagic.fandom.com/wiki/Gaia's_Blessing)** (3 many na turę) działa na miasto: każda pustynia w obszarze ma co turę 10% szans na zamianę w łąkę, a wulkan we wzgórze. Do tego +50% do limitu mieszkańców, −2 niepokoje, dodatkowe +3% produkcji za każdy las i +20% do szansy wzrostu osady.
