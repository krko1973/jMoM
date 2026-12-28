package jmom.ui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import javax.swing.JButton;
import jmom.city.Hero;
import jmom.core.Journal.Roll;
import jmom.game.Game;
import jmom.game.TurnEngine;
import jmom.ui.figure.Portraits;

/** Kafelek w oknie początku tury: bohater, który czeka na odpowiedź, i rzut na jego wizytę. */
final class GuestCard extends JButton {
    private static final long serialVersionUID = 1L;

    private final transient Hero hero;
    private final transient Roll roll;
    private final transient Game game;

    private GuestCard(Game game, Hero hero, Roll roll, Runnable open) {
        this.game = game;
        this.hero = hero;
        this.roll = roll;
        setName(hero == null ? "Goście" : "Gość " + hero.type.name());
        setContentAreaFilled(false);
        setBorder(null);
        setRolloverEnabled(true);
        setAlignmentX(LEFT_ALIGNMENT);
        setEnabled(hero != null);
        if (hero != null) setToolTipText("Zobacz bohatera i odpowiedz");
        addActionListener(e -> open.run());
    }

    /** null, gdy nikt nie czeka, a rzutu nie było albo gracz go ukrył. */
    static GuestCard of(Game game, boolean rolls, Runnable open) {
        Roll roll = !rolls ? null : game.journal.rolls().stream().filter(r -> r.place().equals(TurnEngine.VISIT)).findFirst().orElse(null);
        return game.offer == null && roll == null ? null : new GuestCard(game, game.offer, roll, open);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(560, hero == null ? 54 : CityList.CARD);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        Ground.smooth(g);
        int w = getWidth() - 3, h = getHeight() - 3;
        g.translate(1, 1);
        g.setColor(hero != null && getModel().isRollover() ? Theme.LINE : Theme.RAISED);
        g.fillRoundRect(0, 0, w, h, 8, 8);
        int left = 14;
        if (hero != null) {
            Shape clip = g.getClip();
            g.clip(new Rectangle2D.Double(8, 7, 68, 75));
            Portraits.paint(g, hero.type.name(), 8, 7, 68);
            g.setClip(clip);
            g.setColor(Theme.FRAME);
            g.setStroke(new BasicStroke(1.4f));
            g.drawRect(8, 7, 68, 75);
            left = 90;
            int fee = game.fee(hero);
            g.setFont(Theme.TITLE.deriveFont(16f));
            g.setColor(Theme.TEXT);
            g.drawString(hero.type.name(), left, 23);
            g.setFont(Theme.BODY.deriveFont(13f));
            g.setColor(Theme.GOLD);
            g.drawString("Bohater chce ci służyć za " + fee + " złota, masz " + game.gold + ". Kliknij, żeby go zobaczyć", left, 43);
        }
        if (roll != null) {
            String name = hero != null ? "Wizyta bohatera" : roll.happened() ? "Wizyta bohatera" : "Bohater nie przyszedł";
            DiceBar.paint(g, name, roll, left, hero == null ? 9 : 50, w - left - 14);
        }
        g.setColor(hero == null ? Theme.LINE : Theme.GOLD);
        g.setStroke(new BasicStroke(hero == null ? 1.2f : 2f));
        g.drawRoundRect(0, 0, w, h, 8, 8);
        g.dispose();
    }
}
