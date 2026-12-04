package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;

import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

/** Draws the restaurant backdrop, dining wall with day/sunset/night windows, sign, bunting, and footer. */
final class DecorPainter {

    void drawBackdrop(Graphics2D g, double time, double dayProgress) {
        g.setColor(new Color(0x1E1324));
        g.fillRect(0, 0, Theme.WIDTH, Theme.HEIGHT);

        int wallY = Theme.HUD_HEIGHT;
        g.setColor(new Color(0x4A2E4F));
        g.fillRect(0, wallY, Theme.WIDTH, Theme.WALL_HEIGHT);
        g.setColor(new Color(0x8C583A));
        g.fillRect(0, wallY, Theme.WIDTH, 2);
        g.setColor(new Color(0x6E4229));
        g.fillRect(0, wallY + Theme.WALL_HEIGHT - 4, Theme.WIDTH, 4);

        Color[] flags = {Theme.BAD, Theme.ACCENT, Theme.GOOD, new Color(0x4BA3E3)};
        for (int fx = 6; fx < Theme.WIDTH - 8; fx += 12) {
            g.setColor(flags[(fx / 12) % flags.length]);
            g.fillPolygon(new int[]{fx, fx + 9, fx + 4}, new int[]{wallY + 2, wallY + 2, wallY + 7}, 3);
        }

        Color skyColor = interpolateSky(dayProgress);
        int[] windowX = {16, 66, 218, 268};
        for (int i = 0; i < windowX.length; i++) {
            int wx = windowX[i];
            int wy = wallY + 5;
            Pixels.panel(g, wx, wy, 32, 20, skyColor.getRGB(), 0x6E4229);
            g.setColor(new Color(0x6E4229));
            g.fillRect(wx + 15, wy + 1, 2, 18);
            g.fillRect(wx + 1, wy + 9, 30, 2);
            if (dayProgress > 0.65) {
                g.setColor(Theme.ACCENT);
                g.fillRect(wx + 5, wy + 4, 2, 2);
                g.fillRect(wx + 23, wy + 13, 2, 2);
            }
        }

        int signW = 86;
        int signH = 18;
        int signX = (Theme.WIDTH - signW) / 2;
        int signY = wallY + 6;
        Pixels.panel(g, signX, signY, signW, signH, 0x3A2116, 0xD99B38);
        boolean blink = ((int) (time * 3)) % 2 == 0;
        g.setColor(blink ? Theme.ACCENT : Theme.WARN);
        g.fillRect(signX + 3, signY + 3, 2, 2);
        g.fillRect(signX + signW - 5, signY + 3, 2, 2);
        g.fillRect(signX + 3, signY + signH - 5, 2, 2);
        g.fillRect(signX + signW - 5, signY + signH - 5, 2, 2);
        PixelFont.centered(g, "OVERCOOKING", Theme.WIDTH / 2, signY + 6, Theme.GOOD, 1);

        Sprites.PLANT.drawCentered(g, 8, wallY + 19);
        Sprites.VASE.drawCentered(g, 108, wallY + 19);
        Sprites.BANANA_BUNCH.drawCentered(g, 210, wallY + 18);
        Sprites.CAT.drawCentered(g, Theme.WIDTH - 9, wallY + 20);

        g.setColor(new Color(0x2E1D36));
        g.fillRect(0, Theme.KITCHEN_Y, Theme.SIDE, Theme.KITCHEN_HEIGHT);
        g.fillRect(Theme.WIDTH - Theme.SIDE, Theme.KITCHEN_Y, Theme.SIDE, Theme.KITCHEN_HEIGHT);
    }

    void drawFooter(Graphics2D g, boolean muted) {
        int fy = Theme.KITCHEN_Y + Theme.KITCHEN_HEIGHT;
        g.setColor(new Color(0x231529));
        g.fillRect(0, fy, Theme.WIDTH, Theme.FOOTER_HEIGHT);
        g.setColor(new Color(0x4B3256));
        g.fillRect(0, fy, Theme.WIDTH, 1);

        g.setColor(Theme.PLAYER_COLORS[0]);
        g.fillRect(4, fy + 5, 6, 6);
        PixelFont.draw(g, "P1:WASD E:PICK F:CHOP", 12, fy + 5, Theme.CREAM);

        g.setColor(Theme.PLAYER_COLORS[1]);
        g.fillRect(140, fy + 5, 6, 6);
        PixelFont.draw(g, "P2:", 148, fy + 5, Theme.CREAM);
        drawMiniArrows(g, 166, fy + 3);
        PixelFont.draw(g, "ENT/SHF", 204, fy + 5, Theme.CREAM);

        String rightHint = "P:PAUSE M:" + (muted ? "OFF" : "ON");
        PixelFont.draw(g, rightHint, Theme.WIDTH - PixelFont.width(rightHint, 1) - 4, fy + 5, Theme.ACCENT);
    }

    private static void drawMiniArrows(Graphics2D g, int x, int y) {
        int[][] dirs = {{0, -1, 0}, {9, 0, -1}, {18, 0, 1}, {27, 1, 0}};
        for (int[] d : dirs) {
            int kx = x + d[0];
            g.setColor(Theme.CREAM);
            g.fillRect(kx, y, 8, 9);
            g.setColor(Theme.INK);
            int mx = kx + 3;
            int my = y + 4;
            if (d[1] == -1) {
                g.fillPolygon(new int[]{mx - 2, mx + 2, mx + 2}, new int[]{my, my - 2, my + 2}, 3);
            } else if (d[1] == 1) {
                g.fillPolygon(new int[]{mx + 2, mx - 2, mx - 2}, new int[]{my, my - 2, my + 2}, 3);
            } else if (d[2] == -1) {
                g.fillPolygon(new int[]{mx, mx - 2, mx + 2}, new int[]{my - 2, my + 2, my + 2}, 3);
            } else {
                g.fillPolygon(new int[]{mx, mx - 2, mx + 2}, new int[]{my + 2, my - 2, my - 2}, 3);
            }
        }
    }

    private static Color interpolateSky(double p) {
        if (p < 0.5) {
            double t = p / 0.5;
            return blend(new Color(0x7EC4EB), new Color(0xF08A4B), t);
        }
        double t = (p - 0.5) / 0.5;
        return blend(new Color(0xF08A4B), new Color(0x1B2347), t);
    }

    private static Color blend(Color a, Color b, double t) {
        int r = (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl);
    }
}
