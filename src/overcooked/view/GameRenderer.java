package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;

import overcooked.model.GameWorld;
import overcooked.model.LevelProgress;

/** Coordinates all view painters for a single logical pixel frame. */
public final class GameRenderer {
    private final DecorPainter decor = new DecorPainter();
    private final KitchenPainter kitchen = new KitchenPainter();
    private final HudPainter hud = new HudPainter();
    private final OverlayPainter overlay = new OverlayPainter();

    public void render(
            Graphics2D g,
            Screen screen,
            GameWorld world,
            LevelProgress progress,
            int selectedLevelIndex,
            Effects effects,
            PopupFeed popups,
            boolean muted,
            double time
    ) {
        double dayProgress = computeDayProgress(world);
        decor.drawBackdrop(g, time, dayProgress);

        if (world != null) {
            hud.draw(g, world);
            kitchen.draw(g, world, time);
        }

        if (effects != null) {
            effects.draw(g);
        }
        if (popups != null) {
            popups.draw(g);
        }

        // Subtle warm twilight/night tint over the kitchen when time runs low
        if (world != null && screen == Screen.PLAYING && dayProgress > 0.55) {
            int alpha = (int) Math.min(72, Math.round((dayProgress - 0.55) * 160));
            g.setColor(new Color(18, 12, 42, alpha));
            g.fillRect(Theme.KITCHEN_X, Theme.KITCHEN_Y, Theme.KITCHEN_WIDTH, Theme.KITCHEN_HEIGHT);
        }

        decor.drawFooter(g, muted);

        switch (screen) {
            case TITLE -> overlay.drawTitle(g, time);
            case LEVEL_SELECT -> overlay.drawLevelSelect(g, progress, selectedLevelIndex);
            case PAUSED -> overlay.drawPaused(g);
            case OVER -> {
                if (world != null) {
                    overlay.drawGameOver(g, world);
                }
            }
            case PLAYING -> {
            }
        }
    }

    private static double computeDayProgress(GameWorld world) {
        if (world == null || world.getLevel() == null || world.getLevel().timeLimit() <= 0) {
            return 0.0;
        }
        double ratio = 1.0 - (world.getTimeLeft() / world.getLevel().timeLimit());
        return Math.max(0.0, Math.min(1.0, ratio));
    }
}
