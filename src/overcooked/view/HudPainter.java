package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import overcooked.model.GameWorld;
import overcooked.model.item.IngredientKey;
import overcooked.model.order.Order;
import overcooked.model.order.Recipe;
import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

/** Renders the top HUD bar: order tickets with customer mascots, finished dish icons, and score/timer box. */
final class HudPainter {

    void draw(Graphics2D g, GameWorld world) {
        g.setColor(new Color(0x24162B));
        g.fillRect(0, 0, Theme.WIDTH, Theme.HUD_HEIGHT);
        g.setColor(new Color(0x52345C));
        g.fillRect(0, Theme.HUD_HEIGHT - 1, Theme.WIDTH, 1);

        drawOrders(g, world.getOrders().getActive());
        drawStatus(g, world);
    }

    private void drawOrders(Graphics2D g, List<Order> orders) {
        int cardX = 4;
        int cardY = 2;
        int cardW = 54;
        int cardH = 42;

        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            Recipe recipe = order.getRecipe();
            int x = cardX + i * (cardW + 3);
            if (x + cardW > Theme.WIDTH - 86) {
                break;
            }

            // Cream ticket card
            Pixels.panel(g, x, cardY, cardW, cardH, 0xF7EEDB, 0x5E3D28);

            // Top-left: Customer mascot badge
            int seed = i + recipe.ordinal() * 2;
            int mascotIdx = Math.floorMod(seed, Sprites.CUSTOMERS.length);
            double ratio = order.timeRatio();
            int badgeBg = ratio > 0.5 ? 0xD9F0D3 : (ratio > 0.25 ? 0xFDE4B8 : 0xF7C1C4);
            Pixels.panel(g, x + 2, cardY + 2, 16, 16, badgeBg, 0x5E3D28);
            Sprites.CUSTOMERS[mascotIdx].drawCentered(g, x + 10, cardY + 10);

            // Top-right: Finished plated dish icon matching the reference design
            drawFinishedDish(g, recipe, x + 36, cardY + 11);

            // Divider line between header and ingredients row
            g.setColor(new Color(0xDECDB2));
            g.fillRect(x + 3, cardY + 20, cardW - 6, 1);

            // Bottom row: required ingredients
            List<IngredientKey> reqs = recipe.ingredients();
            int totalW = (reqs.size() - 1) * 12;
            int iconStartX = x + (cardW - totalW) / 2;
            for (int j = 0; j < reqs.size(); j++) {
                ItemPainter.miniSpriteFor(reqs.get(j).type()).drawCentered(g, iconStartX + j * 12, cardY + 28);
            }

            // Patience progress bar at bottom
            Color barColor = ratio > 0.5 ? Theme.GOOD : (ratio > 0.25 ? Theme.WARN : Theme.BAD);
            drawBar(g, x + 2, cardY + cardH - 5, cardW - 4, 3, ratio, barColor);
        }
    }

    /** Draws a mini plated finished dish (Salad, Burger, Cheese Burger, or Deluxe Burger). */
    private static void drawFinishedDish(Graphics2D g, Recipe recipe, int cx, int cy) {
        // White ceramic plate base
        g.setColor(new Color(0x9EA7B3));
        g.fillOval(cx - 10, cy + 1, 20, 6);
        g.setColor(Theme.CREAM);
        g.fillOval(cx - 10, cy, 20, 6);

        switch (recipe) {
            case SALAD -> {
                Sprites.LETTUCE_CHOPPED.drawCentered(g, cx - 2, cy - 1);
                Sprites.TOMATO_CHOPPED.drawCentered(g, cx + 3, cy - 1);
            }
            case BURGER -> {
                // Bottom bun, patty, lettuce, top bun
                g.setColor(new Color(0xD99648));
                g.fillRect(cx - 6, cy + 1, 12, 2);
                g.setColor(new Color(0x6B3322));
                g.fillRect(cx - 6, cy - 1, 12, 2);
                g.setColor(new Color(0x5CB843));
                g.fillRect(cx - 6, cy - 2, 12, 1);
                g.setColor(new Color(0xE8A856));
                g.fillOval(cx - 6, cy - 6, 12, 5);
            }
            case CHEESE_BURGER -> {
                // Bottom bun, patty, melted cheese, top bun
                g.setColor(new Color(0xD99648));
                g.fillRect(cx - 6, cy + 1, 12, 2);
                g.setColor(new Color(0x6B3322));
                g.fillRect(cx - 6, cy - 1, 12, 2);
                g.setColor(new Color(0xFFD447));
                g.fillRect(cx - 7, cy - 2, 14, 2);
                g.setColor(new Color(0xE8A856));
                g.fillOval(cx - 6, cy - 6, 12, 5);
            }
            case DELUXE_BURGER -> {
                // Bottom bun, patty, cheese, tomato, lettuce, top bun
                g.setColor(new Color(0xD99648));
                g.fillRect(cx - 6, cy + 1, 12, 2);
                g.setColor(new Color(0x6B3322));
                g.fillRect(cx - 6, cy - 1, 12, 2);
                g.setColor(new Color(0xFFD447));
                g.fillRect(cx - 7, cy - 2, 14, 1);
                g.setColor(new Color(0xD9434E));
                g.fillRect(cx - 6, cy - 3, 12, 1);
                g.setColor(new Color(0x5CB843));
                g.fillRect(cx - 6, cy - 4, 12, 1);
                g.setColor(new Color(0xE8A856));
                g.fillOval(cx - 6, cy - 8, 12, 5);
            }
        }
    }

    private void drawStatus(Graphics2D g, GameWorld world) {
        int boxW = 82;
        int bx = Theme.WIDTH - boxW - 4;
        int by = 2;
        Pixels.panel(g, bx, by, boxW, 42, 0x2F1B38, 0xFFD447);

        Sprites.COIN.drawCentered(g, bx + 10, by + 11);
        PixelFont.draw(g, String.valueOf(world.getScoreBoard().getScore()), bx + 20, by + 5, Theme.ACCENT, 2);

        int secs = (int) Math.ceil(world.getTimeLeft());
        int mins = secs / 60;
        int rem = secs % 60;
        String timeStr = String.format("%d:%02d", mins, rem);
        Color timeColor = secs <= 20 ? Theme.BAD : Theme.CREAM;
        Sprites.CLOCK.drawCentered(g, bx + 10, by + 30);
        PixelFont.draw(g, timeStr, bx + 20, by + 24, timeColor, 2);
    }

    private static void drawBar(Graphics2D g, int x, int y, int w, int h, double ratio, Color fill) {
        g.setColor(Theme.INK);
        g.fillRect(x, y, w, h);
        int innerW = (int) Math.round((w - 2) * Math.max(0.0, Math.min(1.0, ratio)));
        g.setColor(fill);
        g.fillRect(x + 1, y + 1, innerW, Math.max(1, h - 2));
    }
}
