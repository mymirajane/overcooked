package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;

import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

/** Draws the restaurant backdrop, top dining wall, animated customers, and footer bar. */
final class DecorPainter {

    void drawBackdrop(Graphics2D g, double time) {
        g.setColor(new Color(0x1E1324));
        g.fillRect(0, 0, Theme.WIDTH, Theme.HEIGHT);

        // Dining room wall above the kitchen
        int wallY = Theme.HUD_HEIGHT;
        g.setColor(new Color(0x3D2645));
        g.fillRect(0, wallY, Theme.WIDTH, Theme.WALL_HEIGHT);
        g.setColor(new Color(0x52345C));
        g.fillRect(0, wallY + Theme.WALL_HEIGHT - 4, Theme.WIDTH, 4);

        // Decorative windows & customers along the top wall
        int[] windowX = {24, 96, 176, 248};
        for (int i = 0; i < windowX.length; i++) {
            int wx = windowX[i];
            int wy = wallY + 4;
            Pixels.panel(g, wx, wy, 40, 22, 0x78A8D8, 0x2A1B2E);
            int bob = (int) Math.round(Math.sin(time * 2.5 + i * 1.4));
            Sprites.CUSTOMERS[i % Sprites.CUSTOMERS.length].drawCentered(g, wx + 20, wy + 13 + bob);
        }

        // Side walls framing the kitchen
        g.setColor(new Color(0x2E1D36));
        g.fillRect(0, Theme.KITCHEN_Y, Theme.SIDE, Theme.KITCHEN_HEIGHT);
        g.fillRect(Theme.WIDTH - Theme.SIDE, Theme.KITCHEN_Y, Theme.SIDE, Theme.KITCHEN_HEIGHT);

        // Props on the wall ledges
        Sprites.PLANT.drawCentered(g, 12, wallY + 18);
        Sprites.VASE.drawCentered(g, 148, wallY + 18);
        Sprites.BANANA_BUNCH.drawCentered(g, 224, wallY + 17);
        Sprites.CAT.drawCentered(g, Theme.WIDTH - 14, wallY + 20);
    }

    void drawFooter(Graphics2D g, boolean muted) {
        int fy = Theme.KITCHEN_Y + Theme.KITCHEN_HEIGHT;
        g.setColor(new Color(0x231529));
        g.fillRect(0, fy, Theme.WIDTH, Theme.FOOTER_HEIGHT);
        g.setColor(new Color(0x4B3256));
        g.fillRect(0, fy, Theme.WIDTH, 1);

        String controls = "P1:WASD+E/F   P2:ARROWS+ENT/SHF   P:PAUSE   M:" + (muted ? "UNMUTE" : "MUTE");
        PixelFont.centered(g, controls, Theme.WIDTH / 2, fy + 5, Theme.MUTED, 1);
    }
}