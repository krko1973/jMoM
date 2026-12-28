package jmom.ui;

import java.awt.Dimension;

/** Najmniejsze okno na każdym ekranie nowej gry oraz zamykanie krzyżykiem. Argument: folder na obrazy. */
public final class SmallWindows {
    private SmallWindows() {}

    public static void main(String[] args) {
        Screen.run(() -> test(args[0]));
    }

    private static void test(String folder) throws Exception {
        Screen s = new Screen(folder);
        for (int[] d : new int[][] {{1920, 1080}, {2560, 1440}, {3840, 2160}, {1366, 768}}) {
            Dimension fit = Main.fit(new Dimension(d[0], d[1]));
            Screen.check("okno " + fit.width + "x" + fit.height + " mieści się na ekranie " + d[0] + "x" + d[1],
                    fit.width <= d[0] && fit.height <= d[1]);
        }
        s.press("Nowa gra", "Small");
        s.picture("male-1-swiat", Shell.MIN);
        s.press("Dalej");
        s.picture("male-2-czarodziej", Shell.MIN);
        s.press("Własny", "Dalej");
        s.picture("male-3-ksiegi", Shell.MIN);
        s.press("Wstecz", "Sss'ra", "Dalej");
        s.picture("male-4-rasa", Shell.MIN);
        s.press("Dwarves", "Rozpocznij grę");
        s.revealMap();
        s.press("Zostań");
        s.picture("male-5-gra-fhd", Main.fit(new Dimension(1920, 1080)));
        s.picture("male-6-gra", Shell.MIN);

        s.press("Symulacja pojedynku");
        s.choose("atakujący rasa", "Stwory: Chaos");
        s.choose("atakujący jednostka", "Chaos Spawn");
        s.choose("obrońca rasa", "Beastmen");
        s.choose("obrońca jednostka", "Beastmen Magicians");
        s.press("Następna tura", "Następna tura", "Seria 1000 walk");
        s.picture("male-7-pojedynek", Shell.MIN);
        var box = s.named(DuelPanel.class, "pojedynek");
        Screen.check("okienko pojedynku mieści się w najmniejszym oknie: " + box.getWidth() + "x" + box.getHeight(),
                box.getWidth() <= Shell.MIN.width && box.getHeight() <= Shell.MIN.height && box.getHeight() >= box.getPreferredSize().height);
        s.escape();

        s.app.close();
        Screen.check("X w trakcie gry pyta", !s.closed && s.shows("Zostań") && s.shell.overlayOpen());
        s.press("Wyjdź");
        Screen.check("Wyjdź zamyka", s.closed);
        Screen fresh = new Screen(folder);
        fresh.app.close();
        Screen.check("X na starcie zamyka od razu", fresh.closed);
        Screen.finish("Małe okna");
    }
}
