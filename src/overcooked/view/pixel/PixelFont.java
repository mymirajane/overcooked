package overcooked.view.pixel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;

/** Simple 5x7 uppercase pixel bitmap font. */
public final class PixelFont {
    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    static {
        add('A', ".###.|#...#|#...#|#####|#...#|#...#|#...#");
        add('B', "####.|#...#|#...#|####.|#...#|#...#|####.");
        add('C', ".###.|#...#|#....|#....|#....|#...#|.###.");
        add('D', "####.|#...#|#...#|#...#|#...#|#...#|####.");
        add('E', "#####|#....|#....|####.|#....|#....|#####");
        add('F', "#####|#....|#....|####.|#....|#....|#....");
        add('G', ".###.|#...#|#....|#.###|#...#|#...#|.###.");
        add('H', "#...#|#...#|#...#|#####|#...#|#...#|#...#");
        add('I', "###|.#.|.#.|.#.|.#.|.#.|###");
        add('J', "..###|...#.|...#.|...#.|...#.|#..#.|.##..");
        add('K', "#...#|#..#.|#.#..|##...|#.#..|#..#.|#...#");
        add('L', "#....|#....|#....|#....|#....|#....|#####");
        add('M', "#...#|##.##|#.#.#|#.#.#|#...#|#...#|#...#");
        add('N', "#...#|##..#|##..#|#.#.#|#..##|#..##|#...#");
        add('O', ".###.|#...#|#...#|#...#|#...#|#...#|.###.");
        add('P', "####.|#...#|#...#|####.|#....|#....|#....");
        add('Q', ".###.|#...#|#...#|#...#|#.#.#|#..#.|.##.#");
        add('R', "####.|#...#|#...#|####.|#.#..|#..#.|#...#");
        add('S', ".####|#....|#....|.###.|....#|....#|####.");
        add('T', "#####|..#..|..#..|..#..|..#..|..#..|..#..");
        add('U', "#...#|#...#|#...#|#...#|#...#|#...#|.###.");
        add('V', "#...#|#...#|#...#|#...#|#...#|.#.#.|..#..");
        add('W', "#...#|#...#|#...#|#.#.#|#.#.#|#.#.#|.#.#.");
        add('X', "#...#|#...#|.#.#.|..#..|.#.#.|#...#|#...#");
        add('Y', "#...#|#...#|.#.#.|..#..|..#..|..#..|..#..");
        add('Z', "#####|....#|...#.|..#..|.#...|#....|#####");
        add('0', ".###.|#...#|#..##|#.#.#|##..#|#...#|.###.");
        add('1', "..#..|.##..|..#..|..#..|..#..|..#..|.###.");
        add('2', ".###.|#...#|....#|...#.|..#..|.#...|#####");
        add('3', "####.|....#|....#|.###.|....#|....#|####.");
        add('4', "...#.|..##.|.#.#.|#..#.|#####|...#.|...#.");
        add('5', "#####|#....|####.|....#|....#|#...#|.###.");
        add('6', ".###.|#....|#....|####.|#...#|#...#|.###.");
        add('7', "#####|....#|...#.|..#..|.#...|.#...|.#...");
        add('8', ".###.|#...#|#...#|.###.|#...#|#...#|.###.");
        add('9', ".###.|#...#|#...#|.####|....#|....#|.###.");
        add(' ', "...|...|...|...|...|...|...");
        add('.', ".|.|.|.|.|.|#");
        add(',', "..|..|..|..|..|.#|#.");
        add(':', ".|.|#|.|.|#|.");
        add('!', "#|#|#|#|#|.|#");
        add('?', ".###.|#...#|....#|...#.|..#..|.....|..#..");
        add('+', ".....|..#..|..#..|#####|..#..|..#..|.....");
        add('-', "....|....|....|####|....|....|....");
        add('/', "....#|....#|...#.|..#..|.#...|#....|#....");
        add('(', ".#|#.|#.|#.|#.|#.|.#");
        add(')', "#.|.#|.#|.#|.#|.#|#.");
        add('·', ".|.|.|#|.|.|.");
        add('←', ".....|..#..|.#...|#####|.#...|..#..|.....");
        add('→', ".....|..#..|...#.|#####|...#.|..#..|.....");
        add('↑', "..#..|.###.|#.#.#|..#..|..#..|..#..|..#..");
        add('↓', "..#..|..#..|..#..|..#..|#.#.#|.###.|..#..");
    }

    private PixelFont() {
    }

    private static void add(char ch, String pattern) {
        GLYPHS.put(ch, pattern.split("\\|"));
    }

    public static int width(String text, int scale) {
        String upper = text.toUpperCase();
        int cols = 0;
        for (int i = 0; i < upper.length(); i++) {
            String[] g = getGlyph(upper.charAt(i));
            cols += g[0].length() + 1;
        }
        return Math.max(0, cols - 1) * scale;
    }

    public static void draw(Graphics2D g, String text, int x, int y, Color color, int scale) {
        g.setColor(color);
        String upper = text.toUpperCase();
        int cursorX = x;

        for (int i = 0; i < upper.length(); i++) {
            String[] pattern = getGlyph(upper.charAt(i));
            drawGlyph(g, pattern, cursorX, y, scale);
            cursorX += (pattern[0].length() + 1) * scale;
        }
    }

    public static void draw(Graphics2D g, String text, int x, int y, Color color) {
        draw(g, text, x, y, color, 1);
    }

    public static void centered(Graphics2D g, String text, int cx, int y, Color color, int scale) {
        draw(g, text, cx - width(text, scale) / 2, y, color, scale);
    }

    public static void shadowed(Graphics2D g, String text, int cx, int y, Color color, int scale) {
        int shadowOffset = Math.max(1, scale / 2);
        centered(g, text, cx + shadowOffset, y + shadowOffset, new Color(0x2A1B2E), scale);
        centered(g, text, cx, y, color, scale);
    }

    private static String[] getGlyph(char ch) {
        if (GLYPHS.containsKey(ch)) {
            return GLYPHS.get(ch);
        }
        return GLYPHS.get('?');
    }

    private static void drawGlyph(Graphics2D g, String[] pattern, int x, int y, int scale) {
        for (int row = 0; row < pattern.length; row++) {
            String line = pattern[row];
            for (int col = 0; col < line.length(); col++) {
                if (line.charAt(col) == '#') {
                    g.fillRect(x + col * scale, y + row * scale, scale, scale);
                }
            }
        }
    }
}