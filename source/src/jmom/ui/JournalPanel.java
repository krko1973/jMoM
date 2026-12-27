package jmom.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import jmom.core.Journal;
import jmom.core.Journal.Entry;
import jmom.core.Journal.Kind;
import jmom.game.Game;
import jmom.game.Phase;

/** Karta techniczna: przebieg tury i rzuty kostką, z filtrami i zapisem do pliku. */
final class JournalPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"Tura", "Faza", "Miejsce", "Krok", "Szansa", "Wynik", "Nastąpiło"};
    private static final int[] WIDTHS = {50, 175, 110, 560, 70, 65, 90};
    private static final String ALL = "Wszystkie fazy";

    private final transient Game game;
    private transient List<Entry> rows = List.of();
    private final JCheckBox lastTurn = new JCheckBox("Tylko ostatnia tura", true);
    private final JCheckBox rolls = new JCheckBox("Tylko rzuty kostką");
    private final JComboBox<String> phase = new JComboBox<>();
    private final JTextField search = new JTextField(16);
    private final AbstractTableModel model = new Model();

    private final class Model extends AbstractTableModel {
        private static final long serialVersionUID = 1L;

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int c) {
            return COLUMNS[c];
        }

        @Override
        public Object getValueAt(int row, int c) {
            Entry e = rows.get(row);
            boolean roll = e.kind() == Kind.RZUT;
            return switch (c) {
                case 0 -> e.turn();
                case 1 -> phaseLabel(e.phase());
                case 2 -> e.place();
                case 3 -> e.kind() == Kind.FAZA && e.text().equals(phaseLabel(e.phase())) ? "" : e.text();
                case 4 -> e.chance();
                case 5 -> e.result();
                default -> !roll || !e.chance().endsWith("%") ? "" : e.happened() ? "tak" : "nie";
            };
        }
    }

    JournalPanel(Game game) {
        super(new BorderLayout(0, 8));
        this.game = game;
        setBorder(Theme.pad(12, 12));
        phase.addItem(ALL);
        for (Phase p : Phase.values()) phase.addItem(p.label);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.add(lastTurn);
        filters.add(rolls);
        filters.add(phase);
        filters.add(Theme.label("Szukaj", Theme.BODY, Theme.MUTED));
        filters.add(search);
        filters.add(Theme.button("Zapisz do pliku", this::save));
        add(filters, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new Renderer());
        for (int i = 0; i < WIDTHS.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(WIDTHS[i]);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(1120, 560));
        add(scroll, BorderLayout.CENTER);

        lastTurn.addActionListener(e -> refresh());
        rolls.addActionListener(e -> refresh());
        phase.addActionListener(e -> refresh());
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
        refresh();
    }

    private static String phaseLabel(String name) {
        for (Phase p : Phase.values()) if (p.name().equals(name)) return p.label;
        return name.equals("START") ? "Start" : "Część ręczna";
    }

    void refresh() {
        String text = search.getText().strip().toLowerCase();
        Object chosen = phase.getSelectedItem();
        rows = game.journal.entries().stream()
                .filter(e -> !lastTurn.isSelected() || e.turn() == game.turn)
                .filter(e -> !rolls.isSelected() || e.kind() == Kind.RZUT)
                .filter(e -> ALL.equals(chosen) || phaseLabel(e.phase()).equals(chosen))
                .filter(e -> (e.place() + " " + e.text()).toLowerCase().contains(text)).toList();
        model.fireTableDataChanged();
    }

    private void save() {
        Path file = Path.of("dziennik-" + game.seed + "-tura-" + game.turn + ".txt").toAbsolutePath();
        try {
            Files.writeString(file, game.journal.toText());
            JOptionPane.showMessageDialog(this, "Zapisano cały dziennik: " + file);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Nie udało się zapisać pliku " + file + ": " + e.getMessage());
        }
    }

    private final class Renderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            Entry e = rows.get(row);
            Kind kind = e.kind();
            Color back = kind == Kind.FAZA ? new Color(0x35311F) : kind == Kind.RZUT ? new Color(0x24303B) : Theme.PANEL;
            setBackground(sel ? t.getSelectionBackground() : back);
            boolean outcome = col == 6 && kind == Kind.RZUT;
            setForeground(kind == Kind.FAZA ? Theme.GOLD : outcome ? (e.happened() ? Theme.GOOD : Theme.BAD) : Theme.TEXT);
            setFont(kind == Kind.FAZA ? Theme.BOLD : Theme.BODY);
            setBorder(Theme.pad(0, 6));
            return this;
        }
    }
}
