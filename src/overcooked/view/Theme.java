package overcooked.view;

import java.awt.Color;

/** Defines base pixel grid dimensions (before scaling) and shared UI color palette. */
final class Theme {
    static final int TILE = 24;
    static final int HUD_HEIGHT = 48;
    static final int WALL_HEIGHT = 30;
    static final int SIDE = 4;
    static final int FOOTER_HEIGHT = 16;

    static final int KITCHEN_WIDTH = 13 * TILE;
    static final int KITCHEN_HEIGHT = 8 * TILE;
    static final int KITCHEN_X = SIDE;
    static final int KITCHEN_Y = HUD_HEIGHT + WALL_HEIGHT;

    static final int WIDTH = KITCHEN_WIDTH + 2 * SIDE;
    static final int HEIGHT = KITCHEN_Y + KITCHEN_HEIGHT + FOOTER_HEIGHT;

    static final Color INK = new Color(0x2A1B2E);
    static final Color CREAM = new Color(0xFFFAF0);
    static final Color MUTED = new Color(0xC7B8D6);
    static final Color ACCENT = new Color(0xFFD447);
    static final Color GOOD = new Color(0x5CB843);
    static final Color WARN = new Color(0xF28C38);
    static final Color BAD = new Color(0xD9434E);
    static final Color[] PLAYER_COLORS = {
            new Color(0x3D7FD9),
            new Color(0xD9434E)
    };

    private Theme() {
    }
}