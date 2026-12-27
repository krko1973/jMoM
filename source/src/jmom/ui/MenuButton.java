package jmom.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;

/** Duży przycisk menu startowego i menu pod klawiszem Escape. */
final class MenuButton extends JButton {
    private static final long serialVersionUID = 1L;

    MenuButton(String text, Runnable action) {
        super(text);
        setFont(new Font(Font.SERIF, Font.BOLD, 24));
        Dimension d = new Dimension(340, 58);
        setPreferredSize(d);
        setMaximumSize(d);
        setMinimumSize(d);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setEnabled(action != null);
        if (action != null) addActionListener(e -> action.run());
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        Ground.smooth(g);
        boolean active = isEnabled() && (getModel().isRollover() || isFocusOwner());
        g.setColor(!isEnabled() ? new Color(21, 23, 28, 170) : active ? new Color(0x4A4430) : new Color(24, 27, 34, 235));
        g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
        g.setColor(isEnabled() ? Theme.GOLD : Theme.LINE);
        g.setStroke(new BasicStroke(active ? 2.5f : 1.2f));
        g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
        g.setFont(getFont());
        g.setColor(isEnabled() ? Theme.TEXT : new Color(0x8A867C));
        var fm = g.getFontMetrics();
        g.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
    }
}
