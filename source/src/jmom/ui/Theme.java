package jmom.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

/** Kolory i czcionki wspólne dla wszystkich okien. */
final class Theme {
    static final Color BACK = new Color(0x15171C);
    static final Color PANEL = new Color(0x1F222A);
    static final Color RAISED = new Color(0x2B2F3A);
    static final Color LINE = new Color(0x3A3F4C);
    /** Linia ramek z tytułem: przygaszone złoto. */
    static final Color FRAME = new Color(0x7D6A3C);
    static final Color TEXT = new Color(0xE8E3D6);
    static final Color MUTED = new Color(0xA39E91);
    /** Nieodkryta część mapy. */
    static final Color UNKNOWN = new Color(0x0C0E13);
    static final Color GOLD = new Color(0xE3B757);
    static final Color GOOD = new Color(0x86C98A);
    static final Color BAD = new Color(0xEB8570);
    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    static final Font BOLD = BODY.deriveFont(Font.BOLD);
    static final Font TITLE = new Font(Font.SERIF, Font.BOLD, 24);

    /** Ciemne kolory ramek, strzałek i pasków przewijania w standardowych kontrolkach. */
    private static final class Dark extends DefaultMetalTheme {
        @Override
        public String getName() {
            return "jMoM";
        }

        @Override
        protected ColorUIResource getPrimary1() {
            return new ColorUIResource(GOLD);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return new ColorUIResource(LINE);
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return new ColorUIResource(LINE);
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return new ColorUIResource(LINE);
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return new ColorUIResource(LINE);
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return new ColorUIResource(PANEL);
        }

        @Override
        protected ColorUIResource getBlack() {
            return new ColorUIResource(TEXT);
        }

        @Override
        protected ColorUIResource getWhite() {
            return new ColorUIResource(RAISED);
        }
    }

    private Theme() {}

    static void install() {
        MetalLookAndFeel.setCurrentTheme(new Dark());
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            throw new IllegalStateException(e);
        }
        UIManager.put("swing.boldMetal", false);
        for (String k : new String[] {"Panel", "OptionPane", "Viewport", "ScrollPane", "CheckBox", "Label"}) {
            UIManager.put(k + ".background", PANEL);
            UIManager.put(k + ".foreground", TEXT);
            UIManager.put(k + ".font", BODY);
        }
        for (String k : new String[] {"ComboBox", "TextField", "Table", "TableHeader", "List", "ToolTip", "PopupMenu", "MenuItem"}) {
            UIManager.put(k + ".background", RAISED);
            UIManager.put(k + ".foreground", TEXT);
            UIManager.put(k + ".font", BODY);
        }
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("TextField.caretForeground", TEXT);
        for (String k : new String[] {"ComboBox", "Table", "TextField", "List"}) {
            UIManager.put(k + ".selectionBackground", new Color(0x4A4430));
            UIManager.put(k + ".selectionForeground", TEXT);
        }
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("Button.background", RAISED);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.font", BODY);
        UIManager.put("Button.select", LINE);
        UIManager.put("ToggleButton.select", new Color(0x4A4430));
        UIManager.put("ToggleButton.gradient", null);
        UIManager.put("MenuItem.disabledForeground", new Color(0x8A867C));
        UIManager.put("Button.gradient", null);
        UIManager.put("Button.focus", GOLD);
        UIManager.put("Button.disabledText", new Color(0x77736A));
        UIManager.put("ScrollBar.background", PANEL);
        UIManager.put("ScrollBar.thumb", LINE);
        UIManager.put("ScrollBar.thumbShadow", LINE);
        UIManager.put("ScrollBar.thumbHighlight", LINE);
        UIManager.put("ScrollBar.gradient", null);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
    }

    static Border pad(int v, int h) {
        return BorderFactory.createEmptyBorder(v, h, v, h);
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), pad(6, 12)));
        b.addActionListener(e -> action.run());
        return b;
    }

    static JButton primary(String text, Runnable action) {
        JButton b = button(text, action);
        b.setBackground(GOLD);
        b.setForeground(new Color(0x241C08));
        b.setFont(BOLD);
        return b;
    }

    /** Wiersz: nazwa po lewej, wartość po prawej. */
    static JPanel row(String name, String value, Color color) {
        JPanel p = new JPanel(new java.awt.BorderLayout(12, 0));
        p.add(label(name, BODY, MUTED), java.awt.BorderLayout.WEST);
        JLabel v = label(value, BODY, color);
        v.setHorizontalAlignment(JLabel.RIGHT);
        p.add(v, java.awt.BorderLayout.CENTER);
        p.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, p.getPreferredSize().height + 4));
        return left(p);
    }

    /** Sekcja: ramka z tytułem wpisanym w górną linię. */
    static JPanel frame(String title, JComponent content) {
        JPanel p = new JPanel(new java.awt.BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Dimension getMaximumSize() {
                return new java.awt.Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        TitledBorder line = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(FRAME), " " + title + " ",
                TitledBorder.LEFT, TitledBorder.TOP, BOLD.deriveFont(15f), GOLD);
        p.setBorder(BorderFactory.createCompoundBorder(line, pad(6, 10)));
        p.add(content, java.awt.BorderLayout.CENTER);
        return left(p);
    }

    /** Tekst łamany do podanej szerokości. */
    static JLabel wrapped(String text, int width) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;");
        return label("<html><div style='width:" + width * 3 / 4 + "px'>" + safe + "</div></html>", BODY, TEXT);
    }

    static <T extends JComponent> T left(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }
}
