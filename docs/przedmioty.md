# Przedmioty: lista i grupy

**Status:** podział na grupy, siłę i magię oraz siła strażników `ACCEPTED` na początek (użytkownik, 2026-12-28), do zmiany po testach. W grze jeszcze tego nie ma. Dane oryginału dotyczą wersji 1.31, źródła: [Treasure](https://masterofmagic.fandom.com/wiki/Treasure) z trzema listami przedmiotów, [Magical Item](https://masterofmagic.fandom.com/wiki/Magical_Item), [Item Crafting](https://masterofmagic.fandom.com/wiki/Item_Crafting), [Merchant](https://masterofmagic.fandom.com/wiki/Merchant), [Encounter Zone](https://masterofmagic.fandom.com/wiki/Encounter_Zone). Zasady nagród i inspekcji: [ruiny-i-nagrody.md](ruiny-i-nagrody.md).

## Ile ich jest

Oryginał ma 250 gotowych przedmiotów, każdy może się pojawić raz na grę:

- 234 mogą leżeć w ruinach,
- 14 sprzedaje tylko kupiec,
- 2 z mocą Merging nie pojawiają się w 1.31 nigdy; łatka 1.40 to zmienia.

W 1.31 część przedmiotów z ruin wymaga ksiąg, ale przez błąd nie tego koloru co trzeba: White Flicker ma moc Chaosu, a żąda 6 ksiąg Life. Łatka 1.40 usuwa ten warunek. jMoM wprowadza poprawki błędów od razu, więc tu księgi nie są potrzebne.

## Trzy cechy przedmiotu

**Grupa** mówi, kto z niego skorzysta. **Siła** to mana potrzebna do wykonania: 1 do 900, 2 do 1750, 3 powyżej. Progi dobrano tak, żeby trzy poziomy były podobnej wielkości.

| Grupa | Dla kogo | Siła 1 | Siła 2 | Siła 3 | Razem |
|---|---|---|---|---|---|
| Broń biała | wojownik | 21 | 29 | 24 | 74 |
| Zbroje i tarcze | wojownik i łucznik | 25 | 20 | 23 | 68 |
| Łuki | łucznik | 6 | 11 | 7 | 24 |
| Różdżki i kostury | mag | 14 | 16 | 13 | 43 |
| Ozdoby | każdy | 3 | 7 | 15 | 25 |
| Razem | | 69 | 83 | 82 | 234 |

**Magia** wynika z mocy przedmiotu. Przedmiot z dwiema magiami liczy się w obu.

| Magia | Siła 1 | Siła 2 | Siła 3 |
|---|---|---|---|
| Life | 1 | 18 | 23 |
| Death | 1 | 12 | 19 |
| Chaos | 4 | 10 | 19 |
| Nature | 11 | 24 | 14 |
| Sorcery | 4 | 13 | 30 |
| bez magii | 50 | 21 | 8 |

Tabele liczą 234 przedmioty z ruin. Słabe przedmioty prawie nie mają magii, więc przy słabych strażnikach magia będzie widoczna rzadko.

## Od strażnika do przedmiotu

### Siła

Decyduje koszt głównego strażnika według łatki 1.50, bo ustawia Earth Elementals wyżej (300 zamiast 160), tak jak ocenia je użytkownik.

| Magia | Siła 1, koszt do 150 | Siła 2, do 500 | Siła 3, powyżej |
|---|---|---|---|
| Nature | War Bears, Sprites, Giant Spiders | Cockatrices, Earth Elementals, Basilisk, Stone Giant | Gorgons, Behemoth, Colossus, Great Wyrm |
| Death | Skeletons, Zombies, Ghouls, Demon | Night Stalker, Werewolves, Shadow Demons, Wraiths | Death Knights, Demon Lord |
| Chaos | Hell Hounds, Fire Elemental, Fire Giant | Gargoyles, Doom Bat, Chimeras, Chaos Spawn | Efreet, Hydra, Great Drake |
| Life | Guardian Spirit | Unicorns | Angel, Arch Angel |
| Sorcery | Phantom Warriors, Nagas | Phantom Beast, Air Elemental, Storm Giant | Djinn, Sky Drake |

Liczebność strażników działa jak w oryginale: zwiększa pulę, czyli liczbę nagród.

### Grupa

| Strażnicy | Broń biała | Zbroje i tarcze | Łuki | Różdżki i kostury | Ozdoby |
|---|---|---|---|---|---|
| Death | 45% | 25% | 5% | 10% | 15% |
| Life | 20% | 35% | 5% | 15% | 25% |
| Nature | 25% | 30% | 20% | 10% | 15% |
| Chaos | 45% | 15% | 10% | 20% | 10% |
| Sorcery | 10% | 10% | 10% | 45% | 25% |
| Wieża czarodziejów, każdy strażnik | 5% | 10% | 5% | 50% | 30% |

### Magia

W 60% losowań przedmiot pochodzi z magii strażników. Gdy w danej grupie i sile takiego nie ma, bierze się przedmiot bez magii. W pozostałych 40% losuje się z całej grupy o tej sile.

Sprawdzenie, 20 000 losowań na pole, bez wież: przedmiot z magii strażników / bez magii / z obcej magii, w procentach.

| Strażnicy | Siła 1 | Siła 2 | Siła 3 |
|---|---|---|---|
| Death | 27 / 62 / 9 | 57 / 20 / 22 | 66 / 6 / 27 |
| Life | 21 / 71 / 7 | 68 / 14 / 16 | 59 / 16 / 23 |
| Nature | 56 / 40 / 3 | 70 / 11 / 17 | 54 / 16 / 29 |
| Chaos | 30 / 60 / 8 | 50 / 25 / 23 | 57 / 17 / 24 |
| Sorcery | 42 / 49 / 7 | 50 / 27 / 22 | 75 / 4 / 19 |

Ułamki obcięto w dół.

## Kupiec

- Przychodzi z szansą 2% + chwała / 25 na turę; Famous podwaja, najwyżej 10%.
- Cena w złocie równa się wartości przedmiotu, a w skarbcu musi być trzy razy tyle, inaczej kupiec się nie pokaże. Charismatic zmniejsza obie liczby o połowę.
- Może mieć każdy przedmiot poza dwoma z Merging.

Przedmioty, które ma tylko kupiec, według ceny:

| Złoto | Przedmiot | Typ | Dla kogo |
|---|---|---|---|
| 2300 | Wand of the Grey Wizard | różdżka | mag |
| 2750 | Bird of Paradise | ozdoba | każdy |
| 3100 | Zlotakian Staff of Magic | kostur | mag |
| 3500 | Staff Of Confusion | kostur | mag |
| 3650 | Magical Crystal of Power | ozdoba | każdy |
| 3700 | Sword of Pendulum | miecz | wojownik |
| 3750 | Maul of Bathory | buława | wojownik |
| 3800 | Wand of Doom | różdżka | mag |
| 4200 | Plate of Omnipotence | zbroja płytowa | wojownik, łucznik |
| 4950 | Orc Smasher | buława | wojownik |
| 4950 | World Ender | buława | wojownik |
| 5100 | The Master Crossbow | łuk | łucznik |
| 5200 | Blade of Blood | miecz | wojownik |
| 5400 | Phantastic Axe | topór | wojownik |

## Palenie na kowadle

Na ekranie przedmiotów można upuścić przedmiot na kowadło ([Breaking Items](https://masterofmagic.fandom.com/wiki/Magical_Item), wersja nieokreślona). Oddaje zawsze połowę wartości w manie, a okno potwierdzenia pokazuje ile. Wartość to podstawa typu i koszt premii oraz mocy.

- Charismatic płaci kupcowi pół wartości i tyle samo many odzyskuje na kowadle.
- Artificer z Runemasterem wykonuje przedmiot za 25% wartości, a odzyskuje 50%, więc zarabia manę. Czy jMoM ma to zostawić: `OPEN`.
- Użytkownik pamięta, że kupiec żądał mniej więcej połowy many. Pasuje to do Charismatic albo do ozdób z samymi premiami, które kupiec sprzedaje prawie za pół kosztu wykonania. Do sprawdzenia na zrzucie.

## Jak czytać listę

- **Mana:** koszt wykonania. Gotowe ozdoby są w oryginale wycenione za nisko, bo pominięto podwójny koszt premii; cena oryginału stoi w nawiasie. Orions Belt to dokładnie pierścień użytkownika: 1050 many, u kupca 550 złota.
- Dla 239 z 250 przedmiotów wartość ze źródła zgadza się co do punktu z sumą kosztów. Pozostałe mają czary, których ceny lista mocy nie podaje; tam obowiązuje wartość ze źródła.
- **Gwiazdki** liczą tylko to, z czego dany bohater skorzysta: ★ do 900 many, ★★ do 1750, ★★★ powyżej. Mana i Spell Save liczą się tylko magowi, Giant Strength tylko wojownikowi. Kreska: nie nosi albo grupa nie dla niego.
- Reywind, Mystic X i Warrax mogą nosić broń białą, różdżki i kostury. Łucznik może wziąć broń białą zamiast łuku, ale wtedy nie korzysta z premii łuku.
- „Trafienie” to To Hit.

## Lista

### Broń biała

| Przedmiot | Typ | Mana | Siła | Magia | Premie i moce | Wojownik | Łucznik | Mag |
|---|---|---|---|---|---|---|---|---|
| Axe of Severe Pain | topór | 150 | 1 | – | atak +1 | ★ | – | – |
| Cannes Mace | buława | 200 | 1 | – | atak +1, obrona +1 | ★ | – | – |
| Sword of Cannae | miecz | 200 | 1 | – | atak +1, obrona +1 | ★ | – | – |
| Sword of Mallana | miecz | 200 | 1 | – | atak +1, obrona +1 | ★ | – | – |
| Black Asp | miecz | 250 | 1 | Nature | atak +1, Resist Elements | ★ | – | – |
| The Axe of Uncaring | topór | 300 | 1 | – | atak +3 | ★ | – | – |
| Deathbringer | buława | 500 | 1 | Death | Death | ★ | – | – |
| Dragon Slayer | miecz | 500 | 1 | Chaos | atak +2, Flaming | ★ | – | – |
| Flaming Sword of Death | miecz | 550 | 1 | Chaos | atak +1, obrona +2, Flaming | ★ | – | – |
| Pummel Mace | buława | 550 | 1 | – | atak +1, trafienie +10% | ★ | – | – |
| Axe of Stone | topór | 600 | 1 | Nature | atak +4, Stoning | ★ | – | – |
| Idspispopd | buława | 600 | 1 | – | atak +1, trafienie +10%, obrona +1 | ★ | – | – |
| Joshuas Sword | miecz | 700 | 1 | – | atak +2, trafienie +10%, obrona +2 | ★ | – | – |
| The Beheader | topór | 700 | 1 | – | atak +3, trafienie +10% | ★ | – | – |
| Flaming Axe | topór | 750 | 1 | Chaos | atak +4, Flaming | ★ | – | – |
| Sword of Medusa | miecz | 750 | 1 | Chaos, Nature | atak +2, obrona +2, Stoning, Flaming | ★ | – | – |
| Bane Blade | miecz | 800 | 1 | – | atak +1, trafienie +10%, obrona +1, mana +5 | ★ | – | – |
| Axe of Vivisection | topór | 850 | 1 | – | atak +4, trafienie +10% | ★ | – | – |
| Laik Kenegul | miecz | 850 | 1 | Sorcery, Nature | atak +3, obrona +1, Resist Magic, Giant Strength | ★ | – | – |
| Mauler | buława | 850 | 1 | – | atak +4, trafienie +10% | ★ | – | – |
| Hacker | topór | 900 | 1 | – | atak +6 | ★ | – | – |
| Knight Chopper | topór | 950 | 2 | Death | atak +1, Vampiric | ★★ | – | – |
| The Resistor | topór | 950 | 2 | Sorcery, Nature | atak +5, Resist Elements, Resist Magic | ★★ | – | – |
| Irons Mace | buława | 1000 | 2 | – | atak +1, trafienie +20%, obrona +1 | ★★ | – | – |
| Sword of Stealth | miecz | 1000 | 2 | Life | atak +3, obrona +3, True Sight | ★★ | – | – |
| Tree Tamer | topór | 1000 | 2 | Nature, Death | atak +3, Death, Giant Strength | ★★ | – | – |
| Living Sword | miecz | 1100 | 2 | Nature | atak +2, obrona +2, Elemental Armor, Giant Strength | ★★ | – | – |
| Mace of Disintegration | buława | 1100 | 2 | Chaos | Destruction | ★★ | – | – |
| Skull Smasher | buława | 1100 | 2 | – | atak +3, trafienie +20% | ★★ | – | – |
| Peppermace of Gates | buława | 1150 | 2 | – | atak +3, trafienie +20%, obrona +1 | ★★ | – | – |
| Right Hand 0f Justice | miecz | 1150 | 2 | Life | atak +2, trafienie +10%, obrona +1, Holy Avenger | ★★ | – | – |
| Mae Govannon | miecz | 1200 | 2 | Chaos | atak +1, obrona +1, mana +5, Lightning | ★★ | – | – |
| Power Axe | topór | 1200 | 2 | Nature | atak +6, Giant Strength | ★★ | – | – |
| Merlins Nails | buława | 1250 | 2 | Death | atak +3, obrona +1, mana +10, Power Drain | ★ | – | – |
| Raindancer | miecz | 1300 | 2 | Nature | atak +3, trafienie +20%, obrona +2, Resist Elements | ★★ | – | – |
| Freyas Friend | buława | 1350 | 2 | Death, Life | atak +3, obrona +1, Holy Avenger, Power Drain | ★★ | – | – |
| Edge of the Elements | topór | 1400 | 2 | Nature | atak +3, trafienie +20%, mana +5, Resist Elements | ★★ | – | – |
| Sword of Renfield | miecz | 1400 | 2 | Nature, Death | atak +2, obrona +2, Vampiric, Giant Strength | ★★ | – | – |
| Great Sword of Arkanna | miecz | 1500 | 2 | Sorcery, Nature, Death | obrona +3, Elemental Armor, Power Drain, Resist Magic | ★★ | – | – |
| Fist of Destruction | buława | 1550 | 2 | Chaos, Death | atak +1, Destruction, Death | ★★ | – | – |
| Stoning Sword | buława | 1550 | 2 | Nature | atak +2, trafienie +30%, Stoning | ★★ | – | – |
| Intimidator | buława | 1600 | 2 | – | atak +1, trafienie +30%, obrona +1, mana +5 | ★★ | – | – |
| Storm Mace | buława | 1600 | 2 | Chaos | atak +3, mana +5, Lightning, Flaming | ★★ | – | – |
| Axe of the Caster | topór | 1700 | 2 | Life | mana +10, High Prayer | ★★ | – | – |
| Executioners Friend | topór | 1700 | 2 | – | atak +6, trafienie +20% | ★★ | – | – |
| Jans Hammer | buława | 1700 | 2 | – | atak +4, trafienie +30%, obrona +1 | ★★ | – | – |
| The Inquisition | buława | 1700 | 2 | – | atak +4, trafienie +30%, obrona +1 | ★★ | – | – |
| The Revenge of Orculs | miecz | 1700 | 2 | – | atak +3, trafienie +30%, obrona +3 | ★★ | – | – |
| Double Axe of Pain | topór | 1750 | 2 | Chaos | atak +4, trafienie +20%, mana +5, Flaming | ★★ | – | – |
| Whirlwind | buława | 1750 | 2 | Nature | atak +2, trafienie +30%, obrona +1, Giant Strength | ★★ | – | – |
| Morphains Friend | buława | 1800 | 3 | Sorcery, Nature | atak +4, Elemental Armor, Magic Immunity, Stoning | ★★★ | – | – |
| Inquisitor | topór | 1900 | 3 | Life | atak +2, trafienie +20%, mana +10, Holy Avenger | ★★ | – | – |
| Ultimate Defense | miecz | 2000 | 3 | Sorcery, Nature, Life | obrona +3, Elemental Armor, Holy Avenger, Magic Immunity | ★★★ | – | – |
| Sword of Immunity | miecz | 2050 | 3 | Sorcery | atak +1, trafienie +20%, mana +10, Magic Immunity | ★★ | – | – |
| Fangs Avenger | buława | 2100 | 3 | Death | atak +4, trafienie +20%, obrona +1, Vampiric | ★★★ | – | – |
| The Peacemaker | topór | 2150 | 3 | Sorcery, Death | atak +1, trafienie +20%, Magic Immunity, Power Drain | ★★★ | – | – |
| Axe of Light | topór | 2200 | 3 | Sorcery, Nature, Life | mana +10, Elemental Armor, Holy Avenger, Magic Immunity | ★★★ | – | – |
| Axe of the Apostles | topór | 2200 | 3 | Life | atak +6, trafienie +20%, Holy Avenger | ★★★ | – | – |
| White Lightning | miecz | 2200 | 3 | Chaos | trafienie +30%, obrona +2, Lightning | ★★★ | – | – |
| Dracken Mace | buława | 2300 | 3 | Sorcery, Death | atak +3, trafienie +20%, Magic Immunity, Power Drain | ★★★ | – | – |
| Sting | miecz | 2350 | 3 | Chaos | atak +3, trafienie +30%, obrona +1, Lightning | ★★★ | – | – |
| Vlads Impaler | miecz | 2350 | 3 | Death | atak +1, trafienie +30%, mana +5, Vampiric | ★★★ | – | – |
| Golden Axe of Rath | topór | 2400 | 3 | Nature | atak +6, trafienie +20%, mana +10, Giant Strength | ★★★ | – | – |
| Monster Masher | miecz | 2400 | 3 | Sorcery, Death, Life | trafienie +20%, Vampiric, True Sight, Resist Magic | ★★★ | – | – |
| Vampiric Vanquisher | topór | 2450 | 3 | Death | atak +4, trafienie +20%, mana +10, Vampiric | ★★★ | – | – |
| Club of Chaos | buława | 2650 | 3 | Chaos | atak +2, trafienie +10%, obrona +1, Chaos | ★★★ | – | – |
| The Defender | miecz | 2700 | 3 | Chaos | atak +3, trafienie +30%, obrona +3, Destruction | ★★★ | – | – |
| Axe of Haste | topór | 2850 | 3 | Sorcery | atak +1, Haste, Magic Immunity | ★★★ | – | – |
| Sword of Mephisto | miecz | 2900 | 3 | Chaos, Life | atak +3, obrona +2, Chaos, Holy Avenger | ★★★ | – | – |
| Thors Hammer | buława | 2950 | 3 | Chaos, Life | atak +4, trafienie +30%, Lightning, Holy Avenger | ★★★ | – | – |
| Axe of Chaotic Death | topór | 3050 | 3 | Chaos, Death | atak +5, Chaos, Death | ★★★ | – | – |
| Hand of God | buława | 3050 | 3 | Sorcery, Life | obrona +1, mana +10, Haste, Holy Avenger | ★★★ | – | – |
| Gabriels Axe | topór | 3700 | 3 | Sorcery, Life | atak +6, trafienie +20%, Holy Avenger, Phantasmal | ★★★ | – | – |
| Sword of Pendulum (kupiec) | miecz | 3700 | 3 | Chaos, Sorcery, Death | Vampiric, Phantasmal, Lightning, Power Drain | ★★★ | – | – |
| Maul of Bathory (kupiec) | buława | 3750 | 3 | Sorcery, Nature, Death | atak +4, Vampiric, Haste, Elemental Armor | ★★★ | – | – |
| The Kick Axe | topór | 4000 | 3 | Sorcery, Nature | atak +6, trafienie +20%, Haste, Giant Strength | ★★★ | – | – |
| Orc Smasher (kupiec) | buława | 4950 | 3 | Chaos, Sorcery | atak +4, Destruction, Phantasmal, Chaos | ★★★ | – | – |
| World Ender (kupiec) | buława | 4950 | 3 | Chaos, Sorcery | atak +4, Destruction, Phantasmal, Chaos | ★★★ | – | – |
| Blade of Blood (kupiec) | miecz | 5200 | 3 | Chaos, Sorcery, Death | Vampiric, Haste, Lightning, Phantasmal | ★★★ | – | – |
| Phantastic Axe (kupiec) | topór | 5400 | 3 | Chaos, Sorcery | atak +6, Destruction, Phantasmal, Chaos | ★★★ | – | – |

### Zbroje i tarcze

| Przedmiot | Typ | Mana | Siła | Magia | Premie i moce | Wojownik | Łucznik | Mag |
|---|---|---|---|---|---|---|---|---|
| Zir Daun | tarcza | 150 | 1 | – | obrona +1 | ★ | ★ | – |
| Shield of Demos | tarcza | 200 | 1 | – | obrona +1, odporność +1 | ★ | ★ | – |
| Chain Mail of Defense | kolczuga | 250 | 1 | – | obrona +1, ruch +1 | ★ | ★ | – |
| Chain of Magical Health | kolczuga | 300 | 1 | – | obrona +1, ruch +1, odporność +1 | ★ | ★ | – |
| Elvish Scalemail | kolczuga | 300 | 1 | – | obrona +1, ruch +1, odporność +1 | ★ | ★ | – |
| Mail of Arcanus | kolczuga | 300 | 1 | – | obrona +1, ruch +1, odporność +1 | ★ | ★ | – |
| Shield of the Fool | tarcza | 300 | 1 | – | obrona +1, ruch +1, odporność +1 | ★ | ★ | – |
| Chain Mail of Resistance | kolczuga | 400 | 1 | – | obrona +2, odporność +3 | ★ | ★ | – |
| Plate Mail of Defense | płytowa | 400 | 1 | – | obrona +1, odporność +1 | ★ | ★ | – |
| Shield of Evasion | tarcza | 400 | 1 | – | obrona +1, ruch +2, odporność +1 | ★ | ★ | – |
| Champions Platemail | płytowa | 500 | 1 | – | obrona +1, ruch +1, odporność +1 | ★ | ★ | – |
| Light Mail Shirt | kolczuga | 500 | 1 | – | obrona +3, odporność +3 | ★ | ★ | – |
| Morthogs Chainmail | kolczuga | 500 | 1 | – | obrona +2, ruch +2, odporność +2 | ★ | ★ | – |
| Chain Mail of Movement | kolczuga | 600 | 1 | – | obrona +2, ruch +3 | ★ | ★ | – |
| Shield of Eros | tarcza | 600 | 1 | – | obrona +3, ruch +1, odporność +3 | ★ | ★ | – |
| Shield of Speed | tarcza | 600 | 1 | – | obrona +2, ruch +3 | ★ | ★ | – |
| Chain of Tyrolia | kolczuga | 650 | 1 | – | obrona +4, ruch +1, odporność +2 | ★ | ★ | – |
| Plate Mail of Resistance | płytowa | 700 | 1 | – | obrona +1, odporność +4 | ★ | ★ | – |
| Plate of Eandor | płytowa | 700 | 1 | – | obrona +3, ruch +1, odporność +2 | ★ | ★ | – |
| Shield of Thiron | tarcza | 700 | 1 | Nature | obrona +2, Elemental Armor | ★ | ★ | – |
| Lor Goth | płytowa | 800 | 1 | Nature | obrona +2, ruch +1, odporność +3, Resist Elements | ★ | ★ | – |
| Blessed Shield of Defense | tarcza | 850 | 1 | Life | obrona +3, odporność +4, Bless | ★ | ★ | – |
| Chain Mail of Balance | kolczuga | 850 | 1 | – | obrona +4, ruch +2, odporność +3 | ★ | ★ | – |
| Vans Shield | tarcza | 850 | 1 | – | obrona +3, ruch +2, odporność +4 | ★ | ★ | – |
| Mithril Chainmail | kolczuga | 900 | 1 | – | obrona +3, ruch +3, odporność +3 | ★ | ★ | – |
| Plate Mail of Movement | płytowa | 950 | 2 | – | obrona +3, ruch +3, odporność +1 | ★★ | ★★ | – |
| Giddeons Plate | płytowa | 1000 | 2 | Life | obrona +3, ruch +2, odporność +2, Endurance | ★★ | ★★ | – |
| Blessed Mail of Resistance | kolczuga | 1050 | 2 | Sorcery, Life | obrona +4, ruch +2, Resist Magic, Bless | ★★ | ★★ | – |
| Shield of Quatis | tarcza | 1050 | 2 | – | obrona +4, ruch +3, odporność +3 | ★★ | ★★ | – |
| Armor of the Warrior | płytowa | 1100 | 2 | Life | obrona +2, ruch +1, odporność +2, Righteousness | ★★ | ★★ | – |
| Shield of Elements | tarcza | 1100 | 2 | Nature | obrona +2, ruch +3, Elemental Armor | ★★ | ★★ | – |
| Plate Mail of Diversity | płytowa | 1200 | 2 | – | obrona +4, ruch +2, odporność +4 | ★★ | ★★ | – |
| Plate of the Elements | płytowa | 1200 | 2 | Nature | obrona +4, ruch +1, odporność +4, Resist Elements | ★★ | ★★ | – |
| Plate Mail of Blessed Fear | płytowa | 1250 | 2 | Death, Life | obrona +4, odporność +3, Cloak of Fear, Bless | ★★ | ★★ | – |
| Bloodmail | płytowa | 1300 | 2 | Nature | obrona +3, ruch +2, odporność +2, Elemental Armor | ★★ | ★★ | – |
| Chain Mail of Endurance | kolczuga | 1300 | 2 | Life | obrona +3, ruch +4, Endurance | ★★ | ★★ | – |
| Mail of Pobox | kolczuga | 1400 | 2 | Nature | obrona +3, ruch +3, odporność +3, Elemental Armor | ★★ | ★★ | – |
| Silvermail | płytowa | 1400 | 2 | Sorcery | obrona +3, ruch +3, odporność +2, Guardian Wind | ★★ | ★★ | – |
| Shield of Guardian Defense | tarcza | 1450 | 2 | Sorcery | obrona +6, ruch +1, odporność +1, Guardian Wind | ★★ | ★★ | – |
| Righteous Plate of Evasion | płytowa | 1500 | 2 | Life | obrona +3, ruch +3, odporność +2, Righteousness | ★★ | ★★ | – |
| Blood Plate of Lucifer | płytowa | 1550 | 2 | Life | obrona +5, ruch +3, odporność +2, Bless | ★★ | ★★ | – |
| Shield of the Wraith | tarcza | 1600 | 2 | Death | obrona +2, ruch +2, Wraithform | ★★ | ★★ | – |
| Chain Mail of Immunity | kolczuga | 1650 | 2 | Sorcery | obrona +5, ruch +1, odporność +3, Magic Immunity | ★★ | ★★ | – |
| Shield of Enduring Fear | tarcza | 1650 | 2 | Death, Life | obrona +6, odporność +4, Cloak of Fear, Endurance | ★★ | ★★ | – |
| Plate of Enduring Immunity | płytowa | 1750 | 2 | Sorcery, Life | obrona +4, ruch +2, Endurance, Magic Immunity | ★★ | ★★ | – |
| Chainmail of Speed | kolczuga | 1800 | 3 | Life | obrona +4, ruch +4, odporność +4, Endurance | ★★★ | ★★★ | – |
| Ziggmunds Armor | płytowa | 1800 | 3 | Life | odporność +6, Bless, Righteousness | ★★★ | ★★★ | – |
| Shield of Brooke | tarcza | 1850 | 3 | – | obrona +5, ruch +3, odporność +6 | ★★★ | ★★★ | – |
| Wraithe Shirt | kolczuga | 1850 | 3 | Sorcery, Death | obrona +4, Wraithform, Resist Magic | ★★★ | ★★★ | – |
| Shield of the Gods | tarcza | 1900 | 3 | Life | obrona +3, ruch +2, odporność +3, Invulnerability | ★★★ | ★★★ | – |
| The Resistor | tarcza | 1900 | 3 | – | obrona +3, ruch +4, odporność +6 | ★★★ | ★★★ | – |
| Chain Mail of Absorbtion | kolczuga | 1950 | 3 | Life | obrona +5, odporność +2, Invulnerability | ★★★ | ★★★ | – |
| Chainmail of the Elements | kolczuga | 1950 | 3 | Nature | obrona +5, ruch +3, odporność +6, Resist Elements | ★★★ | ★★★ | – |
| Chain of Super Resistance | kolczuga | 2000 | 3 | Sorcery, Nature | obrona +6, odporność +6, Resist Elements, Resist Magic | ★★★ | ★★★ | – |
| Plate of Ultimax | płytowa | 2000 | 3 | Life | obrona +3, ruch +2, odporność +2, Invulnerability | ★★★ | ★★★ | – |
| Shield of Ultimate Defense | tarcza | 2000 | 3 | Sorcery, Nature | obrona +6, odporność +6, Resist Elements, Resist Magic | ★★★ | ★★★ | – |
| Shield of Transformation | tarcza | 2050 | 3 | Sorcery, Death | obrona +1, Wraithform, Magic Immunity | ★★★ | ★★★ | – |
| Protection of Ramses | tarcza | 2100 | 3 | Death, Life | obrona +6, ruch +4, Cloak of Fear, Endurance | ★★★ | ★★★ | – |
| Elemental Transformation | płytowa | 2150 | 3 | Nature, Death | obrona +2, odporność +1, Wraithform, Elemental Armor | ★★★ | ★★★ | – |
| The Wind Shield | tarcza | 2200 | 3 | Sorcery | obrona +6, ruch +1, odporność +6, Guardian Wind | ★★★ | ★★★ | – |
| Shield of the Undead | tarcza | 2300 | 3 | Death | ruch +2, odporność +6, Wraithform | ★★★ | ★★★ | – |
| Plate of Divine Protection | płytowa | 2450 | 3 | Sorcery, Life | obrona +5, Guardian Wind, Invulnerability | ★★★ | ★★★ | – |
| Disc of Advancement | tarcza | 2500 | 3 | – | obrona +6, ruch +4, odporność +6 | ★★★ | ★★★ | – |
| Suit of Power | płytowa | 2900 | 3 | Life | obrona +6, ruch +4, odporność +6, Endurance | ★★★ | ★★★ | – |
| Holy Shield | tarcza | 3000 | 3 | Life | obrona +6, ruch +4, odporność +6, Righteousness | ★★★ | ★★★ | – |
| Mithril Mail of Talos | kolczuga | 3100 | 3 | Life | obrona +6, odporność +6, Bless, Invulnerability | ★★★ | ★★★ | – |
| Plate of Immunity | płytowa | 3150 | 3 | Sorcery | obrona +5, ruch +4, odporność +6, Magic Immunity | ★★★ | ★★★ | – |
| Supreme Shield of Death | tarcza | 4100 | 3 | Death, Life | obrona +6, ruch +4, Wraithform, Invulnerability | ★★★ | ★★★ | – |
| Plate of Omnipotence (kupiec) | płytowa | 4200 | 3 | Sorcery, Death, Life | obrona +6, Wraithform, Invulnerability, Magic Immunity | ★★★ | ★★★ | – |

### Łuki

| Przedmiot | Typ | Mana | Siła | Magia | Premie i moce | Wojownik | Łucznik | Mag |
|---|---|---|---|---|---|---|---|---|
| The Scarlet Bow | łuk | 500 | 1 | – | atak +3, obrona +3 | – | ★ | – |
| Living Bow | łuk | 650 | 1 | Nature | atak +1, Elemental Armor | – | ★ | – |
| Uhl Dover | łuk | 650 | 1 | – | atak +1, trafienie +10%, obrona +2 | – | ★ | – |
| Mithril Longbow | łuk | 750 | 1 | Sorcery | obrona +1, mana +10, Resist Magic | – | ★ | – |
| Crossbow of Power | łuk | 900 | 1 | – | atak +6 | – | ★ | – |
| The Regulator | łuk | 900 | 1 | – | atak +4, trafienie +10%, obrona +1 | – | ★ | – |
| Elvish Longbow | łuk | 1000 | 2 | Chaos, Sorcery | atak +4, obrona +1, Resist Magic, Flaming | – | ★★ | – |
| The Archer | łuk | 1050 | 2 | – | atak +2, trafienie +20%, obrona +1 | – | ★★ | – |
| The Hartshone | łuk | 1050 | 2 | Nature | atak +3, obrona +2, Elemental Armor, Stoning | – | ★★ | – |
| Bow of Magic Immunity | łuk | 1300 | 2 | Sorcery, Nature | Elemental Armor, Magic Immunity | – | ★★ | – |
| The Telecaster | łuk | 1350 | 2 | – | atak +4, trafienie +20%, obrona +2 | – | ★★ | – |
| Bow of the Golden Horde | łuk | 1400 | 2 | Nature | atak +5, trafienie +10%, mana +5, Stoning | – | ★★ | – |
| Hells Bolt | łuk | 1400 | 2 | Chaos | atak +2, trafienie +20%, obrona +2, Flaming | – | ★★ | – |
| The Deathstorm | łuk | 1400 | 2 | – | atak +1, trafienie +20%, obrona +1, mana +10 | – | ★★ | – |
| The Undertaker | łuk | 1500 | 2 | Death | trafienie +20%, mana +5, Death | – | ★★ | – |
| Gideons Harp | łuk | 1650 | 2 | Sorcery | trafienie +10%, obrona +1, mana +10, Magic Immunity | – | ★★ | – |
| Life Bow | łuk | 1750 | 2 | Nature | atak +6, obrona +3, Elemental Armor, Stoning | – | ★★ | – |
| Little Flicker | łuk | 1900 | 3 | Chaos | atak +2, mana +10, Destruction, Flaming | – | ★★ | – |
| The Devils Instrument | łuk | 1900 | 3 | Chaos, Sorcery | obrona +2, mana +5, Lightning, Magic Immunity | – | ★★ | – |
| Bow of The Dervish | łuk | 2150 | 3 | – | atak +6, trafienie +30%, obrona +1 | – | ★★★ | – |
| Ray of Light | łuk | 2400 | 3 | Sorcery | atak +1, obrona +1, Haste, Resist Magic | – | ★★★ | – |
| Silver Shortbow | łuk | 2700 | 3 | Chaos | atak +5, trafienie +30%, obrona +1, Lightning | – | ★★★ | – |
| Bow of Hazard | łuk | 2950 | 3 | Chaos | atak +4, trafienie +30%, Destruction, Flaming | – | ★★★ | – |
| White Flicker | łuk | 4300 | 3 | Chaos | atak +6, trafienie +30%, obrona +3, Chaos | – | ★★★ | – |
| The Master Crossbow (kupiec) | łuk | 5100 | 3 | Chaos, Sorcery, Death | Destruction, Phantasmal, Chaos, Power Drain | – | ★★★ | – |

### Różdżki i kostury

| Przedmiot | Typ | Mana | Siła | Magia | Premie i moce | Wojownik | Łucznik | Mag |
|---|---|---|---|---|---|---|---|---|
| The Branch of Magic | różdżka | 250 | 1 | – | atak +1 | – | – | ★ |
| The Mangler | kostur | 400 | 1 | – | atak +2 | – | – | ★ |
| Wand of Immunity | różdżka | 400 | 1 | Nature | Spell Save −1, Water Walking | – | – | ★ |
| The Conjurers Friend | różdżka | 450 | 1 | – | atak +1, mana +5 | – | – | ★ |
| Wand of Arcanus | różdżka | 750 | 1 | Nature | atak +1, trafienie +10%, Water Walking | – | – | ★ |
| Guardian Staff | kostur | 800 | 1 | Sorcery | obrona +2, Guardian Wind | – | – | ★ |
| Staff Of Magic Mastery | kostur | 800 | 1 | – | atak +3, mana +5, Spell Save −1 | – | – | ★ |
| The Enlightener | kostur | 800 | 1 | – | atak +1, obrona +1, mana +5, Spell Save −2 | – | – | ★ |
| Wand of Lesser Might | różdżka | 850 | 1 | – | atak +1, trafienie +10%, mana +5 | – | – | ★ |
| Wand of the Mind | różdżka | 850 | 1 | Sorcery | atak +1, mana +5, Psionic Blast | – | – | ★ |
| Elemental Staff of Nature | kostur | 900 | 1 | Nature | atak +1, obrona +1, Elemental Armor | – | – | ★ |
| Uhl Khakhaas | kostur | 900 | 1 | – | atak +1, trafienie +10%, obrona +1, Spell Save −1 | – | – | ★ |
| Wand of Enhancement | różdżka | 900 | 1 | Nature | atak +2, trafienie +10%, Spell Save −1, Water Walking | – | – | ★ |
| Wand of Infinite Magic | różdżka | 900 | 1 | – | atak +2, mana +10, Spell Save −2 | – | – | ★ |
| Wand of Elros | różdżka | 1000 | 2 | Nature | atak +2, mana +10, Spell Save −2, Water Walking | – | – | ★★ |
| Wand of Fiery Death | różdżka | 1050 | 2 | Chaos, Nature | atak +1, trafienie +10%, Water Walking, Flaming | – | – | ★★ |
| Kraken Wand | różdżka | 1100 | 2 | Death | atak +2, mana +10, Death | – | – | ★★ |
| The Great Wand (nigdy) | różdżka | 1150 | 2 | Nature | atak +1, trafienie +10%, mana +5, Merging | – | – | ★★ |
| Wand of the Mage | różdżka | 1200 | 2 | – | atak +2, trafienie +10%, mana +10, Spell Save −1 | – | – | ★★ |
| The Mighty Wand of Zod | różdżka | 1250 | 2 | – | atak +1, trafienie +10%, mana +10, Spell Save −2 | – | – | ★★ |
| Planar Staff | kostur | 1350 | 2 | Life | atak +2, obrona +1, mana +10, Planar Travel | – | – | ★★ |
| The Ossifier | kostur | 1350 | 2 | Nature | atak +2, mana +10, Spell Save −3, Stoning | – | – | ★★ |
| The Wand of Glenda | różdżka | 1450 | 2 | Sorcery | atak +1, trafienie +10%, mana +10, Guardian Wind | – | – | ★★ |
| White Lightning | różdżka | 1450 | 2 | Chaos | atak +1, mana +5, Spell Save −2, Lightning | – | – | ★★ |
| Stick of the Mage | kostur | 1500 | 2 | Nature | atak +1, obrona +3, mana +15, Stoning | – | – | ★★ |
| The Traveller | kostur | 1500 | 2 | Life | atak +1, obrona +1, Holy Weapon, Planar Travel | – | – | ★★ |
| Wand of Balmoth | różdżka | 1600 | 2 | Sorcery | atak +2, trafienie +10%, mana +5, Magic Immunity | – | – | ★★ |
| Flaming Staff | kostur | 1650 | 2 | Chaos | atak +5, mana +10, Spell Save −1, Flaming | – | – | ★★ |
| Word of God | kostur | 1650 | 2 | Life | atak +2, trafienie +10%, obrona +1, Holy Weapon | – | – | ★★ |
| Golden Staff of Sharee | kostur | 1750 | 2 | – | atak +5, trafienie +20%, obrona +2 | – | – | ★★ |
| The Protector | kostur | 1750 | 2 | Sorcery, Nature | atak +4, mana +5, Guardian Wind, Elemental Armor | – | – | ★★ |
| Wand of the Guardian | różdżka | 1800 | 3 | Chaos, Sorcery, Nature | atak +1, Guardian Wind, Stoning, Destruction | – | – | ★★★ |
| Purple Rain of Death | kostur | 2150 | 3 | Death | atak +5, trafienie +20%, obrona +2, Death | – | – | ★★★ |
| Staff of the Constellation | różdżka | 2300 | 3 | Chaos, Death | mana +10, Spell Save −2, Destruction, Power Drain | – | – | ★★★ |
| Tammas Staff of Negation (nigdy) | kostur | 2300 | 3 | Sorcery, Nature, Death, Life | Magic Immunity, Planar Travel, Power Drain, Merging | – | – | ★★★ |
| Wand of the Grey Wizard (kupiec) | różdżka | 2300 | 3 | Sorcery, Death, Life | Dispel True, Power Drain, Magic Immunity, Planar Travel | – | – | ★★★ |
| Wand of Ultimate Might | różdżka | 2700 | 3 | Chaos | atak +2, mana +10, Disintegrate | – | – | ★★★ |
| The Pummeler | kostur | 2750 | 3 | Chaos | atak +5, trafienie +20%, Spell Save −1, Destruction | – | – | ★★★ |
| Chaotic Staff of Fire | kostur | 3050 | 3 | Chaos | atak +4, obrona +2, Chaos, Flaming | – | – | ★★★ |
| Wand of the Beast | różdżka | 3050 | 3 | Sorcery | atak +1, Phantom Beast | – | – | ★★★ |
| Staff of Pain | kostur | 3100 | 3 | Chaos | atak +6, trafienie +30%, Lightning | – | – | ★★★ |
| Zlotakian Staff of Magic (kupiec) | kostur | 3100 | 3 | Chaos, Sorcery, Nature, Death | Invisibility, Chaos, Power Drain, Resist Elements, Resist Magic | – | – | ★★★ |
| Staff of Horus | kostur | 3200 | 3 | – | atak +2, trafienie +10%, mana +20, Spell Save −4 | – | – | ★★★ |
| Staff Of Confusion (kupiec) | kostur | 3500 | 3 | Chaos, Sorcery, Nature, Life | Confusion, Elemental Armor, Destruction, Planar Travel | – | – | ★★★ |
| Wand of Doom (kupiec) | różdżka | 3800 | 3 | Chaos, Sorcery, Death | Destruction, Magic Immunity, Death, Phantasmal | – | – | ★★★ |
| The Destructor | kostur | 3900 | 3 | Sorcery, Death | mana +20, Spell Save −4, Magic Immunity, Power Drain | – | – | ★★★ |
| Staff of Odin | kostur | 4000 | 3 | Sorcery | trafienie +30%, obrona +3, mana +20, Magic Immunity | – | – | ★★★ |
| Staff of Superiority | kostur | 8200 | 3 | Chaos, Sorcery | mana +20, Mind Storm, Phantasmal, Chaos | – | – | ★★★ |
| Theodores Liberator | kostur | 9100 | 3 | Sorcery | atak +6, mana +20, Spell Save −4, Creature Binding | – | – | ★★★ |

### Ozdoby

| Przedmiot | Typ | Mana | Siła | Magia | Premie i moce | Wojownik | Łucznik | Mag |
|---|---|---|---|---|---|---|---|---|
| Elven Ring of Health | ozdoba | 250 (150) | 1 | – | atak +1, obrona +1 | ★ | ★ | ★ |
| Amulet of Battle | ozdoba | 650 (350) | 1 | – | atak +2, obrona +2, ruch +1 | ★ | ★ | ★ |
| Amulet of Lesser Shielding | ozdoba | 750 (400) | 1 | – | obrona +1, ruch +1, odporność +2, Spell Save −1 | ★ | ★ | ★ |
| Orions Belt | ozdoba | 1050 (550) | 2 | – | atak +2, obrona +2, ruch +2, odporność +2 | ★★ | ★★ | ★★ |
| Ring of Power | ozdoba | 1050 (550) | 2 | – | obrona +2, ruch +1, odporność +2, mana +5 | ★ | ★ | ★★ |
| Jafars Orb of Sight | ozdoba | 1150 (850) | 2 | Life | atak +1, obrona +1, mana +5, True Sight | ★ | ★ | ★★ |
| Pin of Health | ozdoba | 1150 (600) | 2 | – | atak +1, trafienie +10%, obrona +1, odporność +1 | ★★ | ★★ | ★★ |
| Ehr Rhee | ozdoba | 1350 (700) | 2 | – | trafienie +10%, obrona +1, ruch +1, odporność +2 | ★★ | ★★ | ★★ |
| Bracer of Invulnerability | ozdoba | 1650 (1450) | 2 | Life | atak +2, obrona +2, Invulnerability | ★★ | ★★ | ★★ |
| Amulet of Resistance | ozdoba | 1750 (950) | 2 | Nature | atak +3, obrona +1, odporność +5, Resist Elements | ★★ | ★★ | ★★ |
| Cloak of Armor | ozdoba | 1850 (950) | 3 | – | obrona +2, ruch +2, odporność +3, Spell Save −3 | ★★ | ★★ | ★★★ |
| Gauntlet of Eastwood | ozdoba | 1950 (1000) | 3 | – | atak +2, trafienie +10%, obrona +1, mana +10 | ★★ | ★★ | ★★★ |
| Helm of Everlasting | ozdoba | 1950 (1750) | 3 | Nature | atak +2, obrona +2, Regeneration | ★★★ | ★★★ | ★★★ |
| Band of Chivalry | ozdoba | 2050 (1400) | 3 | Sorcery | obrona +4, odporność +3, Spell Save −1, Magic Immunity | ★★★ | ★★★ | ★★★ |
| Devils Eye of Fear | ozdoba | 2050 (1150) | 3 | Death | atak +1, trafienie +20%, obrona +1, Cloak of Fear | ★★★ | ★★★ | ★★★ |
| Ring of Dasmiff | ozdoba | 2450 (1350) | 3 | Sorcery | atak +3, trafienie +20%, ruch +1, Flight | ★★★ | ★★★ | ★★★ |
| Bird of Paradise (kupiec) | ozdoba | 2750 | 3 | Sorcery, Nature, Life | Magic Immunity, Righteousness, Giant Strength, Invulnerability | ★★★ | ★★★ | ★★★ |
| Orb of Fear | ozdoba | 2850 (1550) | 3 | Death | obrona +2, mana +15, Spell Save −3, Cloak of Fear | ★ | ★ | ★★★ |
| Orb of Righteous Sight | ozdoba | 2850 (1950) | 3 | Life | atak +2, trafienie +20%, True Sight, Righteousness | ★★★ | ★★★ | ★★★ |
| Trinket of Strength | ozdoba | 2850 (1600) | 3 | Nature | atak +4, obrona +4, odporność +5, Giant Strength | ★★★ | ★★★ | ★★★ |
| Gem of the Aerie | ozdoba | 2950 (1800) | 3 | Sorcery, Death | atak +4, mana +15, Guardian Wind, Cloak of Fear | ★★ | ★★ | ★★★ |
| Magical Crystal of Power (kupiec) | ozdoba | 3650 | 3 | Sorcery, Death, Life | Wraithform, True Sight, Magic Immunity, Invulnerability | ★★★ | ★★★ | ★★★ |
| Cross of Blessed Death | ozdoba | 3750 (2600) | 3 | Life | atak +4, trafienie +20%, Bless, Invulnerability | ★★★ | ★★★ | ★★★ |
| Helm of Trollish Might | ozdoba | 3750 (2650) | 3 | Nature | atak +3, trafienie +20%, ruch +1, Regeneration | ★★★ | ★★★ | ★★★ |
| Bracer of Mrad | ozdoba | 3850 (1950) | 3 | – | atak +4, obrona +4, ruch +3, odporność +6 | ★★★ | ★★★ | ★★★ |
| Helm of the Tides | ozdoba | 4050 (2100) | 3 | Nature | atak +4, trafienie +20%, mana +15, Water Walking | ★★★ | ★★★ | ★★★ |
| Ring of the Mad Mage | ozdoba | 4250 (3100) | 3 | Sorcery, Life | atak +4, mana +15, Magic Immunity, Invulnerability | ★★★ | ★★★ | ★★★ |
