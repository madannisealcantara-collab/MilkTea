 package Dannise;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.border.AbstractBorder;

/**
 * RoundedBorder — a lightweight Swing border with rounded corners.
 *
 * Usage: component.setBorder(new RoundedBorder(radius));
 * The border draws a 1px line in a soft warm tone that matches the
 * Boba Bliss palette; override the color field if you need a different shade.
 */
public class RoundedBorder extends AbstractBorder {

    private static final long serialVersionUID = 1L;

    private final int   radius;
    private final Color color;

    public RoundedBorder(int radius) {
        this(radius, new Color(200, 175, 145));   // default: warm sand
    }

    public RoundedBorder(int radius, Color color) {
        this.radius = radius;
        this.color  = color;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.draw(new RoundRectangle2D.Float(x, y, w - 1, h - 1, radius, radius));
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(4, 8, 4, 8);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(4, 8, 4, 8);
        return insets;
    }

    @Override
    public boolean isBorderOpaque() { return false; }
}