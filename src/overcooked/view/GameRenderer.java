package overcooked.view;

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
        decor.drawBackdrop(g, time);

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
}