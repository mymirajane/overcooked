package overcooked.view.pixel;

import java.awt.Color;

/** Maps single-character codes to colors for pixel-art sprites. */
public final class Palette {

    private Palette() {
    }

    public static Color get(char key) {
        switch (key) {
            case 'k': return new Color(0x2A1B2E); // dark outline
            case 'w': return new Color(0xFFFAF0); // cream white
            case 'g': return new Color(0xC8CCD8); // light gray
            case 'G': return new Color(0x6E7488); // dark gray
            case 'r': return new Color(0xD9434E); // bright red
            case 'R': return new Color(0x9C2A3F); // deep red
            case 'p': return new Color(0xF59AA5); // soft pink
            case 'o': return new Color(0xF28C38); // orange
            case 'y': return new Color(0xFFD447); // bright yellow
            case 'Y': return new Color(0xD9A032); // golden yellow
            case 'b': return new Color(0xA9643A); // medium brown
            case 'B': return new Color(0x6B3B28); // dark brown
            case 't': return new Color(0xE8A75C); // toasted bun tan
            case 'T': return new Color(0xFFDCA8); // light cream
            case 'l': return new Color(0xA8E05F); // lime green
            case 'e': return new Color(0x5CB843); // medium green
            case 'E': return new Color(0x2F7D46); // forest green
            case 'c': return new Color(0x8FD8F0); // sky blue
            case 'u': return new Color(0x3D7FD9); // royal blue
            case 'U': return new Color(0x34406B); // navy blue
            case 's': return new Color(0xFFD0A8); // light skin tone
            case 'S': return new Color(0xDC9A74); // shaded skin tone
            case 'm': return new Color(0x8E5BB5); // purple
            case 'x': return new Color(0x45394A); // charred ash gray
            case 'X': return new Color(0x1F1A22); // charcoal black
            case '1': return new Color(0x3D7FD9); // default shirt color
            case '2': return new Color(0xFFD447); // default scarf color
            default:
                throw new IllegalArgumentException("Unknown color code: " + key);
        }
    }
}