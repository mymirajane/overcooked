package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import overcooked.model.GameWorld;
import overcooked.model.Goal;
import overcooked.model.item.IngredientKey;
import overcooked.model.order.Order;
import overcooked.model.order.Recipe;
import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

/** Renders the top HUD bar: active order tickets, goals, score, and remaining time. */
final class HudPainter {

    void draw(Graphics2D g, GameWorld world) {
        g.setColor(new Color(0x24162B));
        g.fillRect(0, 0, Theme.WIDTH, Theme.HUD_HEIGHT);
        g.setColor(new Color(0x52345C));
        g.fillRect(0, Theme.HUD_HEIGHT - 1, Theme.WIDTH, 1);

        drawOrders(g, world.getOrders().getActive());
        drawGoals(g, world.getGoals());
        drawStatus(g, world);
    }

    private void drawOrders(Graphics2D g, List<Order> orders) {
        int cardX = 4;
        int cardY = 3;
        int cardW = 46;
        int cardH = 32;

        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            Recipe recipe = order.getRecipe();
            int x = cardX + i * (cardW + 3);

            Pixels.panel(g, x, cardY, cardW, cardH, 0x3B2544, 0x6E497A);
            PixelFont.draw(g, shortRecipeName(recipe), x + 3, cardY + 3, Theme.CREAM);

            List<IngredientKey> reqs = recipe.ingredients();
            int iconStartX = x + 6;
            int step = reqs.size() > 3 ? 9 : 11;
            for (int j = 0; j < reqs.size(); j++) {
                ItemPainter.miniSpriteFor(reqs.get(j).type()).drawCentered(g, iconStartX + j * step, cardY + 17);
            }

            double ratio = order.timeRatio();
            Color barColor = ratio > 0.5 ? Theme.GOOD : (ratio > 0.25 ? Theme.WARN : Theme.BAD);
            drawBar(g, x + 3, cardY + cardH - 6, cardW - 6, 3, ratio, barColor);
        }
    }

    private void drawGoals(Graphics2D g, List<Goal> goals) {
        if (goals.isEmpty()) {
            return;
        }
        int gy = Theme.HUD_HEIGHT - 10;
        int gx = 4;
        for (Goal goal : goals) {
            boolean met = goal.isMet();
            Color c = met ? Theme.GOOD : Theme.MUTED;
            String label = (met ? "OK " : "- ") + goal.describe();
            PixelFont.draw(g, label, gx, gy, c);
            gx += PixelFont.width(label, 1) + 8;
            if (gx > Theme.WIDTH - 90) {
                break;
            }
        }
    }

    private void drawStatus(Graphics2D g, GameWorld world) {
        int boxW = 72;
        int bx = Theme.WIDTH - boxW - 4;
        int by = 3;
        Pixels.panel(g, bx, by, boxW, 32, 0x35203E, 0x6E497A);

        // Score
        Sprites.COIN.drawCentered(g, bx + 9, by + 9);
        PixelFont.draw(g, String.valueOf(world.getScoreBoard().getScore()), bx + 17, by + 6, Theme.ACCENT);

        // Timer
        int secs = (int) Math.ceil(world.getTimeLeft());
        int mins = secs / 60;
        int rem = secs % 60;
        String timeStr = String.format("%d:%02d", mins, rem);
        Color timeColor = secs <= 15 ? Theme.BAD : Theme.CREAM;
        Sprites.CLOCK.drawCentered(g, bx + 9, by + 22);
        PixelFont.draw(g, timeStr, bx + 17, by + 19, timeColor);
    }

    private static void drawBar(Graphics2D g, int x, int y, int w, int h, double ratio, Color fill) {
        g.setColor(Theme.INK);
        g.fillRect(x, y, w, h);
        int innerW = (int) Math.round((w - 2) * Math.max(0.0, Math.min(1.0, ratio)));
        g.setColor(fill);
        g.fillRect(x + 1, y + 1, innerW, Math.max(1, h - 2));
    }

    private static String shortRecipeName(Recipe recipe) {
        return switch (recipe) {
            case SALAD -> "SALAD";
            case BURGER -> "BURGER";
            case CHEESE_BURGER -> "CHZ BRG";
            case DELUXE_BURGER -> "DELUXE";
        };
    }
}