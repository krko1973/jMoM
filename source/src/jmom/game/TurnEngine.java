package jmom.game;

import java.util.ArrayList;
import java.util.List;
import jmom.city.City;
import jmom.city.CityReport;
import jmom.city.Project;
import jmom.city.Unit;
import jmom.config.GameConfig;
import jmom.game.Game.NewsKind;

/** Przejście między turami: fazy z tura.ini, jedna po drugiej. Każdy krok trafia do dziennika. */
public final class TurnEngine {
    private final Game g;
    private final GameConfig config;

    public TurnEngine(Game game) {
        this.g = game;
        this.config = game.config;
    }

    public void run() {
        g.turn++;
        g.messages.clear();
        g.news.clear();
        g.halts.clear();
        g.journal.turn(g.turn);
        // Przed rozliczeniem: rozkazy gracza mogły zmienić liczbę oddziałów i garnizony.
        g.autoBalance();
        for (Phase p : Phase.order(config.phaseNames)) {
            g.journal.phase(p.name(), p.label);
            switch (p) {
                case CZARY_GLOBALNE -> power();
                case MAPA_I_ZDARZENIA -> notYet("ruch potworów i najeźdźców, zdarzenia losowe, czary na miasta");
                case RUCH_AI -> g.journal.step("", "Pominięta: na samotnej wyspie nie ma czarodziejów AI");
                case GOSPODARKA -> economy();
                case WOJSKO -> army();
                case OFERTY -> notYet("bohaterowie, najemnicy i kupcy");
            }
        }
        g.journal.phase("CZESC_RECZNA", "Część ręczna: decyzje gracza");
        for (Unit u : g.units) {
            u.moved = false;
            g.advance(u);
        }
        g.autoBalance();
    }

    private void notYet(String what) {
        g.journal.step("", "Jeszcze nie działa: " + what);
    }

    private void news(City c, NewsKind kind, String text) {
        g.news.add(new Game.News(c, kind, text));
    }

    private void message(City c, String text) {
        g.journal.step(c.name, text);
        g.messages.add(c.name + ": " + text);
    }

    private void power() {
        int power = 0;
        for (City c : g.playerCities()) {
            if (c.outpost()) continue;
            int p = g.report(c).power();
            if (p != 0) g.journal.step(c.name, "Moc: " + p);
            power += p;
        }
        power = Math.max(0, power);
        Game.PowerShare share = g.share(power);
        int mana = g.manaIncome(power);
        g.mana += mana;
        g.research += share.research();
        g.skill += share.skill();
        g.journal.step("", "Podział mocy " + power + ": mana +" + mana + ", badania +" + share.research()
                + ", umiejętność +" + share.skill());
    }

    private void economy() {
        g.journal.step("", "Drogi: jeszcze nie działają");
        // Wszystkie miasta są liczone na tym samym stanie, zanim cokolwiek się zmieni.
        // Osada, która w tej turze staje się miastem, zaczyna działać od następnej.
        List<City> cities = g.cities.stream().filter(c -> !c.outpost() && !c.neutral).toList();
        for (City c : new ArrayList<>(g.cities)) if (c.outpost()) outpost(c);
        List<CityReport> reports = cities.stream().map(g::report).toList();
        treasury(cities, reports);
        for (int i = 0; i < cities.size(); i++) {
            CityReport r = reports.get(i);
            if (r.research() > 0) {
                g.research += r.research();
                g.journal.step(cities.get(i).name, "Badania z budynków: +" + r.research());
            }
            production(cities.get(i), r);
            // Produkcja osadników mogła zabrać tysiąc mieszkańców, ale wzrost tej tury policzono wcześniej.
            grow(cities.get(i), r.growth());
            stopHousing(cities.get(i));
        }
        for (City c : g.cities) if (c.neutral) grow(c, g.report(c).growth());
    }

    private void outpost(City c) {
        var rules = config.outpost;
        int chance = g.economy.outpostGrowthChance(c), before = c.houses;
        if (g.dice.percent(c.name, "Czy osada rośnie", chance)) {
            c.houses += g.dice.oneTo(c.name, "O ile domków rośnie", rules.maxGrowth());
        }
        if (g.dice.percent(c.name, "Czy osada maleje", rules.shrinkChance())) {
            c.houses -= g.dice.oneTo(c.name, "O ile domków maleje", rules.maxShrink());
        }
        c.housesChange = c.houses - before;
        if (c.houses <= 0) {
            c.houses = 0;
            g.cities.remove(c);
            message(c, "osada wymarła");
            news(null, NewsKind.KLOPOT, "Osada " + c.name + " wymarła");
        } else if (c.houses >= rules.cityHouses()) {
            // Nowe miasto ma 1000 mieszkańców i od razu rośnie, a wzrost liczy się jeszcze dla wielkości 0.
            // Tak wychodzi na zrzutach z 1.31: Norport 1100, Tiamut 1110.
            c.houses = 0;
            c.persons = 1000 + Math.max(0, g.report(c).growth());
            c.project = g.chooseNext(c);
            message(c, "osada stała się miastem, buduje " + c.project);
            news(c, NewsKind.ROZWOJ, "Osada stała się miastem");
        } else {
            if (c.housesChange != 0) {
                news(c, c.housesChange > 0 ? NewsKind.ROZWOJ : NewsKind.KLOPOT, "Domki: " + (c.housesChange > 0 ? "+" : "") + c.housesChange);
            }
            g.journal.step(c.name, "Domki: " + c.houses + " z " + rules.cityHouses());
        }
    }

    private void treasury(List<City> cities, List<CityReport> reports) {
        int food = 0;
        for (int i = 0; i < cities.size(); i++) {
            CityReport r = reports.get(i);
            // Miasto nie może wyżywić innego miasta, więc niedobór zostaje w nim samym.
            food += Math.max(0, r.foodSurplus());
            g.gold += r.netGold();
            g.journal.step(cities.get(i).name, "Złoto: dochód " + r.goldIncome() + ", utrzymanie " + r.upkeep()
                    + "; żywność: " + (r.foodSurplus() >= 0 ? "+" : "") + r.foodSurplus());
        }
        List<Unit> units = new ArrayList<>(g.units);
        while (units.size() > food) dismiss(units, units.size() - 1, "brak żywności");
        food -= units.size();
        for (int i = units.size() - 1; i >= 0; i--) {
            int upkeep = units.stream().mapToInt(u -> u.goldUpkeep).sum();
            if (g.gold >= upkeep) break;
            if (units.get(i).goldUpkeep > 0) {
                dismiss(units, i, "brak złota");
                food++;
            }
        }
        int upkeep = units.stream().mapToInt(u -> u.goldUpkeep).sum();
        int sold = food / config.city.foodPerGold();
        g.gold += sold - upkeep;
        g.journal.step("", "Wojsko: utrzymanie " + upkeep + " złota i " + units.size() + " żywności; nadwyżka żywności "
                + food + " daje " + sold + " złota");
        if (g.gold < 0) {
            g.journal.step("", "Brakuje " + -g.gold + " złota na utrzymanie budynków; budynki zostają, skarbiec jest pusty");
            g.messages.add("Skarbiec jest pusty, a utrzymanie przewyższa dochód");
            news(null, NewsKind.KLOPOT, "Skarbiec jest pusty, a utrzymanie przewyższa dochód");
            g.gold = 0;
        }
        g.journal.step("", "Skarbiec: " + g.gold);
    }

    private void dismiss(List<Unit> units, int index, String why) {
        Unit u = units.remove(index);
        g.removeUnit(u);
        g.journal.step("", "Rozwiązano oddział " + u.name + ": " + why);
        g.messages.add("Rozwiązano oddział " + u.name + ": " + why);
        news(null, NewsKind.KLOPOT, "Rozwiązano oddział " + u.name + ": " + why);
    }

    private void production(City c, CityReport r) {
        if (c.project.kind() == Project.Kind.TRADE_GOODS) {
            // Trade Goods wybrane przez gracza zostaje, dopóki nie ma nic zaplanowanego.
            Project next = g.planned(c);
            g.journal.step(c.name, "Trade Goods: +" + r.tradeGoods() + " złota");
            if (next != null && !next.equals(c.project)) {
                c.project = next;
                g.journal.step(c.name, "Od następnej tury buduje " + next);
            }
            return;
        }
        if (c.project.kind() == Project.Kind.HOUSING) {
            g.journal.step(c.name, "Housing: produkcja wspiera wzrost");
            return;
        }
        // Zniszczone wymaganie albo zmiana terenu mogły unieważnić budowę.
        String why = g.cannotBuild(c, c.project);
        if (why != null) {
            message(c, "przerwano " + c.project + ": " + why);
            news(c, NewsKind.KLOPOT, "Przerwano " + c.project + ": " + why);
            c.project = g.chooseNext(c);
            return;
        }
        int cost = g.cost(c, c.project);
        c.progress += r.production();
        if (c.progress < cost) {
            g.journal.step(c.name, c.project + ": " + c.progress + " z " + cost + " (+" + r.production() + ")");
            return;
        }
        int rest = c.progress - cost;
        c.progress = config.city.carryOver() ? rest : 0;
        Project done = c.project;
        if (done.kind() == Project.Kind.BUILDING) {
            c.buildings.add(done.building());
            if (done.building().equals("Oracle")) g.reveal(c.pos, config.sight.oracle());
        } else {
            c.persons -= 1000;
            g.addUnit(new Unit(Unit.SETTLERS, c.race.settlersUpkeep(), c.race, c.pos));
        }
        c.project = g.chooseNext(c);
        if (done.kind() == Project.Kind.BUILDING) news(c, NewsKind.BUDOWA, "Ukończono " + done);
        else news(c, NewsKind.ODDZIAL, "Gotowy oddział: " + done);
        message(c, "ukończono " + done + ", następnie " + c.project
                + (c.progress > 0 ? " (przechodzi " + c.progress + " produkcji)" : ""));
    }

    /** Jak w łatce 1.50 (512): na maksimum ludności Housing zmienia się na Trade Goods. */
    private void stopHousing(City c) {
        if (c.project.kind() != Project.Kind.HOUSING || !g.full(c)) return;
        c.project = Project.TRADE_GOODS;
        news(c, NewsKind.BUDOWA, "Maksimum ludności, teraz Trade Goods");
        message(c, "maksimum ludności, zamiast Housing teraz Trade Goods");
    }

    private void grow(City c, int growth) {
        if (growth == 0) return;
        int before = c.size();
        int persons = c.persons + growth;
        // W 1.31 po przekroczeniu pełnego tysiąca reszta wzrostu z tej tury przepada (Housing na Fandomie).
        if (!config.city.growthCarryOver() && persons / 1000 > before) persons = (before + 1) * 1000;
        c.persons = Math.max(config.city.minPersons(), Math.min(persons, config.city.maxPopulation() * 1000));
        g.journal.step(c.name, "Mieszkańcy: " + c.persons + " (" + (growth > 0 ? "+" : "") + growth + ")");
        if (c.neutral) return;
        if (growth < 0) news(c, NewsKind.KLOPOT, "Ubyło mieszkańców: " + -growth);
        else if (c.size() > before) news(c, NewsKind.ROZWOJ, "Urosło do " + c.size() + " tys.");
        if (growth < 0) g.messages.add(c.name + ": głód lub spadek liczby mieszkańców (" + growth + ")");
        else if (c.size() > before) g.messages.add(c.name + ": liczba mieszkańców wzrosła do " + c.persons);
    }

    private void army() {
        int xp = config.army.experiencePerTurn();
        for (Unit u : g.units) u.experience += xp;
        g.journal.step("", "Doświadczenie +" + xp + " dla oddziałów: " + g.units.size() + ". Leczenie: jeszcze nie działa");
    }
}
