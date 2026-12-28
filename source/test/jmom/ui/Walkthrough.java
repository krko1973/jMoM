package jmom.ui;

import java.awt.Component;
import java.awt.Container;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JTable;
import jmom.city.City;
import jmom.city.Hero;
import jmom.city.Project;
import jmom.city.Unit;
import jmom.config.Plane;
import jmom.game.Game;
import jmom.world.WorldMap.Pos;

/** Przechodzi przez grę tak jak gracz: od ekranu startowego do wyjścia. Argument: folder na obrazy. */
public final class Walkthrough {
    private static final int INFO_WIDTH = 288;

    private final Screen s;
    private Game g;
    private City capital;

    private Walkthrough(Screen s) {
        this.s = s;
    }

    public static void main(String[] args) {
        // Symulacja pojedynku trwa długo i nie zależy od reszty, więc testy.sh uruchamia ją osobno.
        Screen.run(() -> {
            if (args.length > 1) duelOnly(args[0]);
            else test(args[0]);
        });
    }

    private static void test(String folder) throws Exception {
        Walkthrough w = new Walkthrough(new Screen(folder));
        w.newGameMyrror();
        w.newGameArcanus();
        w.menu();
        w.openingCity();
        w.orders();
        w.rightButton();
        w.missingFood();
        w.settlersPreview();
        w.exploring();
        w.leavingAndReturning();
        w.wholeMap();
        w.outpost();
        w.turnReport();
        w.heroes();
        w.exit();
        Screen.finish("Przejście przez grę");
    }

    private static void duelOnly(String folder) throws Exception {
        Walkthrough w = new Walkthrough(new Screen(folder));
        w.s.press("Nowa gra", "Dalej", "Jafar", "Dalej", "High Men", "Rozpocznij grę");
        w.g = w.s.game();
        w.duel();
        Screen.finish("Symulacja pojedynku");
    }

    private void newGameMyrror() throws Exception {
        s.picture("1-start");
        s.press("Nowa gra", "Impossible");
        s.picture("2a-swiat");
        s.press("Dalej");
        Screen.check("bez wyboru czarodzieja nie ma Dalej", !s.enabled("Dalej"));
        s.press("Ariel");
        s.picture("2b-czarodziej");
        s.press("Dalej");
        Screen.check("Ariel nie ma ras Myrroru", !s.enabled("Dwarves") && !s.enabled("Wybierz rasę"));
        s.press("High Men");
        s.picture("2c-rasa-arcanus");
        s.press("Wstecz", "Własny", "Dalej");
        Screen.check("na początku jest 11 punktów", !s.enabled("Wydaj wszystkie punkty") && !s.enabled("Archmage"));
        s.press("Myrran");
        for (int i = 0; i < 8; i++) s.press("Life +");
        s.picture("2d-ksiegi");
        Screen.check("koniec punktów", !s.enabled("Life +") && !s.enabled("Death +"));
        s.press("Dalej", "Dwarves", "Zielony");
        s.picture("2e-rasa-myrror");
        s.press("Rozpocznij grę");
        Screen.check("gra na Myrrorze z 8 księgami", s.game().plane == Plane.MYRROR && s.game().wizard.bookCount() == 8);
        s.picture("3-myrror");
    }

    private void newGameArcanus() throws Exception {
        s.escape();
        s.press("Nowa gra");
        s.escape();
        Screen.check("Escape wraca do gry", s.shows("Next Turn"));
        s.escape();
        s.press("Nowa gra", "Dalej", "Jafar", "Dalej", "High Men", "Rozpocznij grę");
        s.picture("4a-gra");
        g = s.game();
        capital = g.playerCities().get(0);
        s.hover(capital.pos);
        s.picture("4b-gra-miasto-pod-kursorem");
    }

    private void menu() throws Exception {
        s.escape();
        s.go();
        Screen.check("G nie działa pod menu", !s.targeting());
        s.picture("5-menu");
        Screen.check("menu pod Escape", s.shows("Wróć do gry"));
        s.escape();
        Screen.check("Escape zamyka menu", !s.shows("Wróć do gry"));
    }

    private void openingCity() throws Exception {
        s.leftClick(capital.pos);
        Screen.check("jedno kliknięcie nie otwiera miasta", !s.shows("Wróć do mapy"));
        s.doubleClick(capital.pos);
        Screen.check("dwuklik otwiera miasto", s.shows("Wróć do mapy"));
        s.escape();
        s.rightClick(capital.pos);
        Screen.check("prawy przycisk otwiera miasto", s.shows("Wróć do mapy"));
        s.picture("6-miasto");
        s.press("Wróć do mapy");
        Screen.check("powrót do mapy", !s.shows("Wróć do mapy"));
    }

    private void duel() throws Exception {
        int turn = g.turn, rolls = g.journal.entries().size();
        s.press("Symulacja pojedynku");
        s.picture("6a-pojedynek-wybor");
        s.choose("atakujący rasa", "Barbarians");
        s.choose("atakujący jednostka", "Barbarian Cavalry");
        s.choose("obrońca rasa", "Trolls");
        s.choose("obrońca jednostka", "Troll Swordsmen");
        JTable course = s.named(JTable.class, "przebieg");
        Screen.check("przed walką widać stan początkowy", course.getRowCount() == 1 && course.getValueAt(0, 1).equals(5));
        s.press("Następna tura");
        Screen.check("po turze przybywa wiersz, a jazda podchodzi o 2 pola", course.getRowCount() == 2 && course.getValueAt(1, 1).equals(3));
        s.press("Następna tura", "Następna tura");
        // Walka bywa rozstrzygnięta już w trzeciej turze, a dalej potrzebna jest trwająca.
        for (int i = 0; i < 100 && !s.enabled("Do końca"); i++) s.press("Nowe rzuty", "Następna tura", "Następna tura", "Następna tura");
        JCheckBox dice = box("Pokaż kości");
        String brief = log();
        dice.doClick();
        Screen.check("Pokaż kości rozwija opis", log().length() > brief.length() && log().contains("figura 1: atak"));
        s.picture("6b-pojedynek-trzy-tury");
        dice.doClick();
        s.press("Do końca");
        String result = log();
        Screen.check("po końcu walki nie ma następnej tury", !s.enabled("Następna tura") && !s.enabled("Do końca"));
        s.press("Powtórz te same rzuty");
        Screen.check("powtórka zaczyna od początku", course.getRowCount() == 1 && s.enabled("Następna tura"));
        s.press("Do końca");
        Screen.check("powtórka daje tę samą walkę", log().equals(result));
        s.press("Seria 1000 walk");
        Screen.check("seria podaje wynik", log().contains("Seria 1000 walk"));
        s.picture("6c-pojedynek-koniec");
        box("Haste").doClick();
        Screen.check("zmiana ustawień zaczyna walkę od nowa", course.getRowCount() == 1);
        int pairs = 0;
        for (String side : new String[] {"atakujący", "obrońca"}) {
            JComboBox<?> group = s.named(JComboBox.class, side + " rasa"), unit = s.named(JComboBox.class, side + " jednostka");
            for (int r = 0; r < group.getItemCount(); r++) {
                group.setSelectedIndex(r);
                for (int u = 0; u < unit.getItemCount(); u++) {
                    unit.setSelectedIndex(u);
                    if (s.enabled("Następna tura") && course.getRowCount() == 1) pairs++;
                }
            }
        }
        Screen.check("każdą jednostkę da się wybrać po obu stronach: " + pairs, pairs == 2 * (144 + 44));
        s.choose("atakujący rasa", "High Men");
        s.choose("atakujący jednostka", "Paladins");
        s.choose("obrońca rasa", "High Men");
        s.choose("obrońca jednostka", "High Men Magicians");
        s.press("Do końca");
        s.picture("6d-pojedynek-paladyni");
        s.escape();
        Screen.check("Escape zamyka symulację, a gra się nie zmienia", !s.shows("Następna tura") && g.turn == turn && g.journal.entries().size() == rolls);
    }

    private String log() {
        return s.named(JEditorPane.class, "dziennik").getText();
    }

    private JCheckBox box(String text) {
        return find(s.shell, text);
    }

    private static JCheckBox find(Container c, String text) {
        for (Component x : c.getComponents()) {
            if (x instanceof JCheckBox b && text.equals(b.getText())) return b;
            if (x instanceof Container inner) {
                JCheckBox found = find(inner, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void orders() throws Exception {
        Unit first = g.units.get(0), second = g.units.get(1);
        Screen.check("kliknięcie w miasto bierze cały stos", s.chosen().size() == 2);
        s.press(second.name);
        Screen.check("kliknięcie na liście bierze jeden", s.chosen().equals(Set.of(second)));
        s.press(first.name);
        Screen.check("kliknięcie w drugi przełącza", s.chosen().equals(Set.of(first)));
        s.picture("7a-panel");

        List<Pos> free = g.map.positions().stream().filter(p -> p.distance(capital.pos) == 2 && g.explored(p) && !g.guarded(p)
                && g.cityAt(p) == null && g.path(capital.pos, p) != null && g.path(capital.pos, p).size() == 2).toList();
        s.go();
        s.leftClick(free.get(0));
        s.picture("7b-po-rozkazie");
        s.closeMessages();
        Screen.check("po rozkazie zaznaczony jest drugi oddział", s.chosen().equals(Set.of(second)));
        Pos target = first.target;
        s.go();
        s.leftClick(free.get(free.size() - 1));
        s.closeMessages();
        Screen.check("drugi rozkaz nie zmienia celu pierwszego oddziału",
                Objects.equals(target, first.target) && !Objects.equals(first.target, second.target));
        s.picture("7c-wszystko-gotowe");

        capital.project = Project.HOUSING;
        s.leftClick(capital.pos);
        s.picture("7d-housing");
        s.press(capital.name + ": Housing");
        Screen.check("wiersz listy otwiera miasto i odhacza je", s.shows("Wróć do mapy") && g.idleCities().isEmpty());
        s.press("Wróć do mapy");
        capital.project = Project.of("Builders' Hall");
    }

    private void rightButton() {
        Unit u = g.units.get(0);
        for (int i = 0; i < 3 && u.pos.equals(capital.pos); i++) {
            nextTurn("Mimo to zakończ turę");
            s.closeMessages();
        }
        u.moved = false;
        u.target = null;
        u.staying = false;
        s.leftClick(u.pos);
        Pos before = u.pos;
        s.hover(capital.pos);
        Screen.check("podpowiedź mówi o wysłaniu oddziału", info("details").getText().contains("wyślij"));
        s.rightClick(capital.pos);
        Screen.check("prawy przycisk na mieście wysyła oddział", !s.shows("Wróć do mapy") && !u.pos.equals(before)
                && (u.pos.equals(capital.pos) || capital.pos.equals(u.target)));
        s.chosen().clear();
        s.rightClick(capital.pos);
        Screen.check("prawy przycisk bez oddziału otwiera miasto", s.shows("Wróć do mapy"));
        s.press("Wróć do mapy");
    }

    private void missingFood() throws Exception {
        for (int i = 0; i < 9; i++) g.messages.add("Testowe wydarzenie numer " + i + ", na tyle długie, że się łamie");
        g.autoFood = false;
        capital.extraFarmers = 0;
        for (int i = 0; i < 4; i++) g.addUnit(new Unit("Spearmen", 1, capital.race, capital.pos));
        s.leftClick(capital.pos);
        s.picture("8a-brak-zywnosci");
        Screen.check("brak żywności widać", s.shows("Zbilansuj żywność"));
        s.press("Zbilansuj żywność");
        s.picture("8b-plan");
        s.escape();
        for (int i = 0; i < 4; i++) remove(g.units.get(g.units.size() - 1));
        g.messages.clear();
        g.autoFood = true;
        s.leftClick(capital.pos);
    }

    private void settlersPreview() throws Exception {
        Unit settlers = new Unit(Unit.SETTLERS, 1, capital.race, capital.pos);
        g.addUnit(settlers);
        s.leftClick(capital.pos);
        s.select(settlers);
        Screen.check("osadnicy są zaznaczeni", s.chosen().contains(settlers));
        s.hover(new Pos(capital.pos.x() + 2, capital.pos.y()));
        s.picture("9a-za-blisko");
        Pos site = g.map.positions().stream().filter(p -> g.explored(p) && g.economy.settleObstacle(p) == null).findFirst().orElse(null);
        if (site == null) {
            site = g.map.positions().stream().filter(p -> g.economy.settleObstacle(p) == null)
                    .min(Comparator.comparingInt(p -> p.distance(capital.pos))).orElseThrow();
            Unit scout = new Unit("Zwiadowca", 0, capital.race, site);
            g.addUnit(scout);
            remove(scout);
        }
        s.hover(site);
        s.picture("9b-podglad-miasta");
        remove(settlers);
        s.leftClick(capital.pos);
    }

    /** Jeden oddział przez 60 tur chodzi do najbliższego nieodkrytego pola. */
    private void exploring() throws Exception {
        long before = known();
        Unit u = g.units.get(0);
        int turn = 0;
        for (; turn < 60; turn++) {
            s.closeMessages();
            var unknown = g.map.positions().stream()
                    .filter(p -> !g.explored(p) && p.x() > 2 && p.y() > 2 && p.x() < g.map.width - 3 && p.y() < g.map.height - 3
                            && g.path(u.pos, p) != null)
                    .min(Comparator.comparingInt(p -> p.distance(u.pos)));
            if (unknown.isEmpty()) break;
            if (u.target == null && !u.moved) {
                if (!s.chosen().contains(u)) s.leftClick(u.pos);
                if (!s.chosen().contains(u)) s.select(u);
                s.go();
                if (!s.targeting()) throw new IllegalStateException("Klawisz G nie działa");
                s.leftClick(unknown.get());
            }
            s.closeMessages();
            nextTurn("Zbilansuj żywność");
            if (turn == 25) {
                s.closeMessages();
                s.picture("10-odkrywanie");
            }
        }
        Screen.check("odkryto nowe pola: " + before + " -> " + known() + " w turach: " + turn, known() > before);
        s.closeMessages();
        if (s.shows("Wróć")) s.press("Wróć");
    }

    private void leavingAndReturning() throws Exception {
        s.escape();
        s.press("Wyjście");
        s.picture("11-wyjscie");
        s.press("Zostań");
        Screen.check("Zostań nie zamyka gry", !s.closed);
        s.escape();
        s.press("Nowa gra");
        s.escape();
        Screen.check("anulowanie nowej gry wraca do gry", s.shows("Next Turn"));
    }

    private void wholeMap() throws Exception {
        s.revealMap();
        int widest = 0;
        for (Pos p : g.map.positions()) {
            s.hover(p);
            widest = Math.max(widest, Math.max(info("title").getPreferredSize().width, info("details").getPreferredSize().width));
        }
        Screen.check("opis każdego pola mieści się w panelu: " + widest + " z " + INFO_WIDTH, widest <= INFO_WIDTH);
        s.picture("12-cala-mapa");
    }

    private void outpost() throws Exception {
        Unit settlers = new Unit(Unit.SETTLERS, 1, capital.race, capital.pos);
        g.addUnit(settlers);
        s.select(settlers);
        // Miejsce z możliwie wieloma wspólnymi polami i minerałami, żeby podgląd miał co pokazać.
        Pos site = g.map.positions().stream().filter(p -> g.economy.settleObstacle(p) == null).max(Comparator.comparingInt(p -> {
            var e = g.economy.site(p, capital.race, g::explored);
            return e.shared().size() * 3 + e.minerals().size() * 4;
        })).orElseThrow();
        s.hover(site);
        s.picture("13a-wspolne-pola");
        s.hover(new Pos(capital.pos.x() + 1, capital.pos.y() + 1));
        s.picture("13b-za-blisko");
        settlers.pos = site;
        City outpost = g.settle(settlers);
        s.chosen().clear();
        s.refresh();
        Screen.check("osada powstała", outpost.outpost() && g.playerCities().contains(outpost));
        s.leftClick(capital.pos);
        s.hover(site);
        s.picture("13c-osada");
        for (int i = 0; i < 2; i++) {
            nextTurn("Mimo to zakończ turę");
            s.closeMessages();
        }
        s.picture("13d-osada-po-dwoch-turach");
    }

    /** Okno początku tury: miasta z planem i bez, osada z rzutami, wejście do miasta i powrót na listę. */
    private void turnReport() throws Exception {
        while (g.cities.stream().filter(c -> !c.neutral).count() < 9) {
            Pos site = g.map.positions().stream().filter(p -> g.economy.settleObstacle(p) == null).findFirst().orElse(null);
            if (site == null) break;
            Unit settlers = new Unit(Unit.SETTLERS, 1, capital.race, site);
            g.addUnit(settlers);
            City c = g.settle(settlers);
            if (g.playerCities().size() % 3 == 0) continue;
            c.houses = 0;
            c.persons = 2990;
            c.project = Project.of("Builders' Hall");
            c.progress = g.playerCities().size() % 2 == 0 ? 10000 : 0;
        }
        capital.project = Project.HOUSING;
        g.gold = 5000;
        s.refresh();
        nextTurn("Mimo to zakończ turę");
        String card = "Kafelek " + capital.name;
        Screen.check("okno początku tury z miastem bez planu", s.shows("Do mapy") && s.shows(card));
        s.picture("14a-poczatek-tury");
        var box = s.named(TurnPanel.class, "początek tury");
        s.picture("14b-poczatek-tury-male-okno", Shell.MIN);
        Screen.check("okno początku tury mieści się w najmniejszym oknie: " + box.getHeight(), box.getHeight() <= Shell.MIN.height && box.getHeight() >= box.getPreferredSize().height && box.getHeight() > 500);
        City outpost = g.playerCities().stream().filter(City::outpost).findFirst().orElse(null);
        Screen.check("są rzuty dla osad", outpost != null && g.journal.rolls().stream().anyMatch(r -> r.place().equals(outpost.name)));
        s.press(card);
        Screen.check("kafelek otwiera miasto", s.shows("Wróć do listy") && !s.shows("Do mapy"));
        s.press("Wróć do listy");
        s.picture("14c-miasto-obejrzane");
        Screen.check("po obejrzeniu wraca lista, a miasto nie czeka", s.shows("Do mapy") && !g.idleCities().contains(capital));
        s.press(card);
        s.escape();
        Screen.check("Escape w mieście też wraca do listy", s.shows("Do mapy"));
        box("Pokaż rzuty kostką").doClick();
        Screen.check("bez rzutów osady bez zmian znikają", s.shows("Kafelek " + outpost.name) == (outpost.housesChange != null && outpost.housesChange != 0));
        s.picture("14d-bez-rzutow");
        box("Pokaż rzuty kostką").doClick();
        s.escape();
        Screen.check("Escape przechodzi do mapy", !s.shows("Do mapy"));
        s.closeMessages();
        s.gameScreen().getActionMap().get("chancellor").actionPerformed(null);
        Screen.check("F6 pokazuje okno jeszcze raz", s.shows("Do mapy"));
        s.press("Do mapy");
    }

    /** Zgłoszenie bohatera: kafelek, okno, Escape, brak złota, zatrudnienie i odmowa. */
    private void heroes() throws Exception {
        for (Unit u : List.copyOf(g.hired())) remove(u);
        s.closeMessages();
        g.gold = 340;
        g.offer = hero("Serena");
        s.refresh();
        s.picture("15a-bohater-prawy-panel");
        s.gameScreen().getActionMap().get("chancellor").actionPerformed(null);
        String card = "Gość Serena the Healer";
        Screen.check("bohater jest w oknie początku tury", s.shows(card) && s.enabled(card));
        s.picture("15b-bohater-na-liscie");
        s.press(card);
        s.picture("15c-bohater-okno");
        s.picture("15d-bohater-male-okno", Shell.MIN);
        var box = s.named(HeroPanel.class, "zgłoszenie bohatera");
        Screen.check("okno bohatera mieści się w najmniejszym oknie: " + box.getWidth() + "x" + box.getHeight(),
                box.getHeight() <= Shell.MIN.height && box.getWidth() <= Shell.MIN.width && box.getHeight() == box.getPreferredSize().height);
        s.escape();
        Screen.check("Escape odkłada decyzję i wraca do listy", s.shows("Do mapy") && g.offer != null);
        s.press("Do mapy", "Next Turn");
        Screen.check("koniec tury pyta o bohatera", s.shows("Zobacz bohatera") && s.shows("Odmów i zakończ turę"));
        s.press("Zobacz bohatera", "Zatrudnij");
        Unit serena = g.hired().get(0);
        Screen.check("zatrudniona stoi w stolicy i jest zaznaczona", serena.pos.equals(capital.pos) && s.chosen().equals(Set.of(serena)) && g.offer == null);
        s.picture("15e-bohater-w-sluzbie");
        serena.pos = g.map.positions().stream().filter(p -> p.distance(capital.pos) == 1 && !g.guarded(p) && g.path(capital.pos, p) != null).findFirst().orElseThrow();
        capital.garrison.remove(serena);
        serena.experience = 130;
        s.refresh();
        s.picture("15f-bohater-na-mapie");
        g.gold = 90;
        g.offer = hero("Gunther");
        s.refresh();
        s.press("Gunther the Barbarian");
        Screen.check("bez złota nie można zatrudnić", !s.enabled("Zatrudnij") && s.enabled("Odmów"));
        s.picture("15g-bohater-za-drogi");
        s.press("Odmów");
        Screen.check("po odmowie nikt nie czeka", g.offer == null && !s.shows("Gunther the Barbarian"));
        g.gold = 9000;
        int most = 0, place = 0, w = HeroPanel.W / 2, h2 = HeroPanel.H / 2;
        var sheet = new java.awt.image.BufferedImage(5 * w, 7 * h2, java.awt.image.BufferedImage.TYPE_INT_RGB);
        var paper = sheet.createGraphics();
        paper.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        for (Hero h : g.heroes) {
            if (h.state != Hero.State.WOLNY) continue;
            g.offer = h;
            for (var line : HeroTexts.lines(g, h)) {
                if (!jmom.ui.figure.HeroIcons.has(line.icon()) || line.text().isEmpty()) Screen.check(h.type.name() + ": brak ikony albo opisu " + line.name(), false);
            }
            var pen = new java.awt.image.BufferedImage(1, 1, 1).createGraphics();
            if (HeroPanel.wrap(pen, h.type.story(), HeroPanel.STORY, HeroPanel.STORY_WIDTH).size() > 3) Screen.check(h.type.name() + ": historia nie mieści się w trzech wierszach", false);
            most = Math.max(most, HeroTexts.lines(g, h).size());
            HeroPanel panel = new HeroPanel(g, () -> Shell.MAX, () -> { }, () -> { });
            panel.setSize(panel.getPreferredSize());
            panel.doLayout();
            var one = new java.awt.image.BufferedImage(HeroPanel.W, HeroPanel.H, java.awt.image.BufferedImage.TYPE_INT_RGB);
            panel.printAll(one.createGraphics());
            paper.drawImage(one, place % 5 * w, place / 5 * h2, w, h2, null);
            place++;
        }
        s.save("15h-wszyscy-bohaterowie", sheet);
        g.offer = null;
        Screen.check("okno dla każdego bohatera, najwięcej umiejętności: " + most, most >= 7);
        s.refresh();
    }

    private Hero hero(String name) {
        return g.heroes.stream().filter(h -> h.type.shortName().equals(name)).findFirst().orElseThrow();
    }

    /** Kończy turę. Bohatera, który przyszedł po drodze, odprawia. hungry: co nacisnąć, gdy brakuje żywności. */
    private void nextTurn(String hungry) {
        s.press("Next Turn");
        if (s.shows("Odmów i zakończ turę")) s.press("Odmów i zakończ turę");
        if (s.shows("Mimo to zakończ turę")) s.press(hungry);
    }

    private void exit() {
        s.escape();
        s.press("Wyjście", "Wyjdź");
        Screen.check("Wyjdź zamyka grę", s.closed);
    }

    private JLabel info(String name) {
        return Screen.field(Screen.field(s.gameScreen(), "info"), name);
    }

    private long known() {
        return g.map.positions().stream().filter(g::explored).count();
    }

    private void remove(Unit u) {
        g.units.remove(u);
        for (City c : g.cities) c.garrison.remove(u);
    }
}
