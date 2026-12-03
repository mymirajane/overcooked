package overcooked.view.pixel;

import java.awt.Color;
import java.awt.Graphics2D;

/** Basic drawing helper methods on the pixel grid. */
public final class Pixels {

    private Pixels() {
    }

    public static void fill(Graphics2D g, int rgb, int x, int y, int w, int h) {
        fill(g, new Color(rgb), x, y, w, h);
    }

    public static void fill(Graphics2D g, Color color, int x, int y, int w, int h) {
        g.setColor(color);
        g.fillRect(x, y, w, h);
    }

    /** Draws a rectangle box with a 1-pixel border and cut corners. */
    public static void panel(Graphics2D g, int x, int y, int w, int h, int fillRgb, int borderRgb) {
        fill(g, borderRgb, x + 1, y, w - 2, h);
        fill(g, borderRgb, x, y + 1, w, h - 2);
        fill(g, fillRgb, x + 1, y + 1, w - 2, h - 2);
    }

    /** Draws a filled pixel oval row by row. */
    public static void oval(Graphics2D g, Color color, int cx, int cy, int rx, int ry) {
        g.setColor(color);
        for (int dy = -ry; dy <= ry; dy++) {
            double ratio = (double) dy / (ry + 0.5);
            int halfWidth = (int) Math.round(rx * Math.sqrt(Math.max(0.0, 1.0 - ratio * ratio)));
            g.fillRect(cx - halfWidth, cy + dy, halfWidth * 2 + 1, 1);
        }
    }
}