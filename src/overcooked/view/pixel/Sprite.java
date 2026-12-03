package overcooked.view.pixel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Map;

/** Stores a pixel-art image built from text rows ('.' means transparent). */
public final class Sprite {
    private final BufferedImage image;

    private Sprite(BufferedImage image) {
        this.image = image;
    }

    public static Sprite of(String... rows) {
        return recolored(Collections.emptyMap(), rows);
    }

    /** Builds a sprite and replaces specific color codes if given in overrides. */
    public static Sprite recolored(Map<Character, Color> overrides, String... rows) {
        int height = rows.length;
        int width = rows[0].length();
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < height; y++) {
            String row = rows[y];
            if (row.length() != width) {
                throw new IllegalArgumentException("Invalid row length at row " + y);
            }
            for (int x = 0; x < width; x++) {
                char code = row.charAt(x);
                if (code != '.') {
                    Color c = overrides.containsKey(code) ? overrides.get(code) : Palette.get(code);
                    img.setRGB(x, y, c.getRGB());
                }
            }
        }
        return new Sprite(img);
    }

    /** Creates a horizontally flipped copy of this sprite. */
    public Sprite mirrored() {
        int w = width();
        int h = height();
        BufferedImage flipped = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                flipped.setRGB(w - 1 - x, y, image.getRGB(x, y));
            }
        }
        return new Sprite(flipped);
    }

    public void draw(Graphics2D g, int x, int y) {
        g.drawImage(image, x, y, null);
    }

    public void drawCentered(Graphics2D g, int cx, int cy) {
        draw(g, cx - width() / 2, cy - height() / 2);
    }

    public void drawScaled(Graphics2D g, int x, int y, int scale) {
        g.drawImage(image, x, y, width() * scale, height() * scale, null);
    }

    public int width() {
        return image.getWidth();
    }

    public int height() {
        return image.getHeight();
    }
}