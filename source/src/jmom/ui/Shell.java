package jmom.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/** Zawartość jedynego okna: bieżący ekran i, w razie potrzeby, okienko nad nim. Najwyżej 1920 × 1080. */
final class Shell extends JPanel {
    private static final long serialVersionUID = 1L;
    static final Dimension MAX = new Dimension(1920, 1080);
    /** Przy mniejszym oknie ekran nowej gry już się nie mieści. */
    static final Dimension MIN = new Dimension(1200, 720);

    record Option(String text, Runnable action) {}

    private JComponent screen;
    private JPanel overlay;
    private transient Runnable escape = () -> { };
    /** Co zrobić po zamknięciu okienka klawiszem Escape. */
    private transient Runnable afterEscape = () -> { };

    Shell() {
        setBackground(Color.BLACK);
        setLayout(new Centre());
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "escape");
        getActionMap().put("escape", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (overlay == null) {
                    escape.run();
                    return;
                }
                Runnable after = afterEscape;
                closeOverlay();
                after.run();
            }
        });
    }

    /** Okienko zasłania część ekranu, więc Swing nie może zakładać, że składniki się nie nakładają. */
    @Override
    public boolean isOptimizedDrawingEnabled() {
        return false;
    }

    /** Zmienia ekran. onEscape: co robi klawisz Escape, gdy nie ma okienka. */
    void show(JComponent next, Runnable onEscape) {
        removeAll();
        overlay = null;
        screen = next;
        escape = onEscape;
        add(next);
        revalidate();
        repaint();
        next.requestFocusInWindow();
    }

    void openOverlay(JComponent box) {
        openOverlay(box, () -> { });
    }

    /** afterEscape: co zrobić, gdy gracz zamknie okienko klawiszem Escape. */
    void openOverlay(JComponent box, Runnable afterEscape) {
        closeOverlay();
        this.afterEscape = afterEscape;
        overlay = new JPanel(new GridBagLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(8, 10, 14, 150));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlay.setOpaque(false);
        // Puste nasłuchiwanie zatrzymuje kliknięcia, żeby nie trafiały w ekran pod spodem.
        overlay.addMouseListener(new MouseAdapter() { });
        overlay.setFocusCycleRoot(true);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GOLD), Theme.pad(24, 32)));
        overlay.add(box);
        add(overlay, 0);
        revalidate();
        repaint();
        Component first = firstButton(box);
        if (first != null) first.requestFocusInWindow();
    }

    boolean overlayOpen() {
        return overlay != null;
    }

    void closeOverlay() {
        if (overlay == null) return;
        remove(overlay);
        overlay = null;
        revalidate();
        repaint();
        screen.requestFocusInWindow();
    }

    /** Pytanie albo komunikat. Każdy przycisk najpierw zamyka okienko. */
    void ask(String title, String text, Option... options) {
        JPanel box = new JPanel(new BorderLayout(0, 18));
        box.add(Theme.label(title, Theme.TITLE, Theme.GOLD), BorderLayout.NORTH);
        box.add(Theme.wrapped(text, 460), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        for (int i = 0; i < options.length; i++) {
            Option o = options[i];
            Runnable run = () -> {
                closeOverlay();
                o.action.run();
            };
            buttons.add(i == 0 ? Theme.primary(o.text, run) : Theme.button(o.text, run));
        }
        box.add(buttons, BorderLayout.SOUTH);
        openOverlay(box);
    }

    /** Menu w kolumnie. Pozycja z action == null jest widoczna, ale nieaktywna. */
    static JPanel menu(Option... options) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        for (Option o : options) {
            if (box.getComponentCount() > 0) box.add(Box.createVerticalStrut(14));
            JButton b = new MenuButton(o.text, o.action);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            box.add(b);
        }
        return box;
    }

    private static Component firstButton(Container c) {
        for (Component x : c.getComponents()) {
            if (x instanceof JButton && x.isEnabled()) return x;
            if (x instanceof Container k) {
                Component found = firstButton(k);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static final class Centre implements LayoutManager {
        @Override
        public void layoutContainer(Container p) {
            int w = Math.min(p.getWidth(), MAX.width), h = Math.min(p.getHeight(), MAX.height);
            for (Component c : p.getComponents()) c.setBounds((p.getWidth() - w) / 2, (p.getHeight() - h) / 2, w, h);
        }

        @Override
        public Dimension preferredLayoutSize(Container p) {
            return MAX;
        }

        @Override
        public Dimension minimumLayoutSize(Container p) {
            return MIN;
        }

        @Override
        public void addLayoutComponent(String name, Component c) { }

        @Override
        public void removeLayoutComponent(Component c) { }
    }
}
