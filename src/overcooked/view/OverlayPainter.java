package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import overcooked.model.GameWorld;
import overcooked.model.Goal;
import overcooked.model.Level;
import overcooked.model.LevelProgress;
import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

/** Renders modal screens: Title, Level Select, Pause, and Game Over summary. */
final class OverlayPainter {

    void drawTitle(Graphics2D g, double time) {
        dimBackground(g, 195);

        int cx = Theme.WIDTH / 2;
        int bob = (int) Math.round(Math.sin(time * 3.0) * 2);
        Sprites.BANANA_CHEF.drawCentered(g, cx, 66 + bob);

        PixelFont.shadowed(g, "OVERCOOKED", cx, 92, Theme.ACCENT, 2);
        PixelFont.centered(g, "JAVA PIXEL KITCHEN", cx, 112, Theme.CREAM, 1);

        Pixels.panel(g, cx - 108, 130, 216, 62, 0x362140, 0x7C538A);
        PixelFont.centered(g, "CHEF 1: WASD MOVE  -  E PICK/DROP  -  F ACT", cx, 140, Theme.CREAM, 1);
        PixelFont.centered(g, "CHEF 2: ARROWS MOVE - ENT PICK/DROP - SHF ACT", cx, 152, Theme.CREAM, 1);
        PixelFont.centered(g, "WORK TOGETHER TO SERVE ORDERS BEFORE TIME OUT!", cx, 168, Theme.MUTED, 1);

        PixelFont.centered(g, "PRESS ENTER OR SPACE TO SELECT LEVEL", cx, 208, Theme.GOOD, 1);
    }

    void drawLevelSelect(Graphics2D g, LevelProgress progress, int selectedIndex) {
        dimBackground(g, 205);

        int cx = Theme.WIDTH / 2;
        PixelFont.shadowed(g, "SELECT STAGE", cx, 26, Theme.ACCENT, 2);
        PixelFont.centered(g, "USE LEFT/RIGHT TO BROWSE - ENTER TO START", cx, 46, Theme.MUTED, 1);

        List<Level> levels = Level.ALL;
        int cardW = 94;
        int cardH = 148;
        int gap = 8;
        int totalW = levels.size() * cardW + (levels.size() - 1) * gap;
        int startX = (Theme.WIDTH - totalW) / 2;
        int cardY = 62;

        for (int i = 0; i < levels.size(); i++) {
            Level level = levels.get(i);
            boolean unlocked = progress.isUnlocked(i);
            boolean selected = (i == selectedIndex);
            int x = startX + i * (cardW + gap);

            int fill = selected ? 0x4A2E57 : 0x311D3B;
            int border = selected ? 0xFFD447 : (unlocked ? 0x7C538A : 0x4B3754);
            Pixels.panel(g, x, cardY, cardW, cardH, fill, border);

            PixelFont.centered(g, "STAGE " + level.number(), x + cardW / 2, cardY + 10,
                    unlocked ? Theme.ACCENT : Theme.MUTED, 1);
            PixelFont.centered(g, level.name().toUpperCase(), x + cardW / 2, cardY + 24,
                    unlocked ? Theme.CREAM : Theme.MUTED, 1);

            // Best star rating
            int best = progress.bestStars(i);
            for (int s = 0; s < 3; s++) {
                int sx = x + cardW / 2 - 18 + s * 18;
                if (s < best) {
                    Sprites.STAR.drawCentered(g, sx, cardY + 46);
                } else {
                    g.setColor(new Color(0x523B5C));
                    g.fillOval(sx - 4, cardY + 42, 8, 8);
                }
            }

            if (!unlocked) {
                PixelFont.centered(g, "LOCKED", x + cardW / 2, cardY + 74, Theme.BAD, 1);
                PixelFont.centered(g, "EARN 1 STAR", x + cardW / 2, cardY + 88, Theme.MUTED, 1);
                PixelFont.centered(g, "ON PREV STAGE", x + cardW / 2, cardY + 98, Theme.MUTED, 1);
            } else {
                PixelFont.centered(g, "TIME: " + (int) level.timeLimit() + "S",
                        x + cardW / 2, cardY + 68, Theme.CREAM, 1);
                int[] stars = level.starScores();
                PixelFont.centered(g, "1*:" + stars[0] + " 2*:" + stars[1],
                        x + cardW / 2, cardY + 82, Theme.MUTED, 1);
                PixelFont.centered(g, "3*:" + stars[2],
                        x + cardW / 2, cardY + 92, Theme.MUTED, 1);

                List<Goal> previewGoals = level.createGoals();
                int gy = cardY + 108;
                for (Goal goal : previewGoals) {
                    PixelFont.centered(g, "- " + goal.describe(), x + cardW / 2, gy, Theme.GOOD, 1);
                    gy += 11;
                }
            }
        }

        PixelFont.centered(g, "PRESS S FOR SANDBOX FREE PLAY  -  ESC BACK", cx, 224, Theme.CREAM, 1);
    }

    void drawPaused(Graphics2D g) {
        dimBackground(g, 175);
        int cx = Theme.WIDTH / 2;
        Pixels.panel(g, cx - 86, 92, 172, 68, 0x362140, 0xFFD447);
        PixelFont.shadowed(g, "PAUSED", cx, 104, Theme.ACCENT, 2);
        PixelFont.centered(g, "P / ENTER : RESUME", cx, 128, Theme.CREAM, 1);
        PixelFont.centered(g, "R : RESTART  -  ESC : LEVELS", cx, 142, Theme.MUTED, 1);
    }

    void drawGameOver(Graphics2D g, GameWorld world) {
        dimBackground(g, 200);
        int cx = Theme.WIDTH / 2;
        Pixels.panel(g, cx - 104, 34, 208, 176, 0x362140, 0xFFD447);

        PixelFont.shadowed(g, "SHIFT COMPLETE!", cx, 46, Theme.ACCENT, 2);
        PixelFont.centered(g, world.getLevel().name().toUpperCase(), cx, 66, Theme.CREAM, 1);

        int stars = world.getStars();
        for (int i = 0; i < 3; i++) {
            int sx = cx - 24 + i * 24;
            if (i < stars) {
                Sprites.STAR.drawCentered(g, sx, 88);
            } else {
                g.setColor(new Color(0x523B5C));
                g.fillOval(sx - 5, 83, 10, 10);
            }
        }

        int score = world.getScoreBoard().getScore();
        int completed = world.getScoreBoard().getCompleted();
        int missed = world.getScoreBoard().getMissed();
        PixelFont.centered(g, "FINAL SCORE: " + score, cx, 108, Theme.ACCENT, 1);
        PixelFont.centered(g, "DELIVERED: " + completed + "   MISSED: " + missed, cx, 122, Theme.CREAM, 1);

        int gy = 140;
        for (Goal goal : world.getGoals()) {
            boolean met = goal.isMet();
            String status = (met ? "PASS: " : "FAIL: ") + goal.describe();
            PixelFont.centered(g, status, cx, gy, met ? Theme.GOOD : Theme.BAD, 1);
            gy += 12;
        }

        PixelFont.centered(g, "ENTER: CONTINUE   -   R: RETRY", cx, 192, Theme.GOOD, 1);
    }

    private static void dimBackground(Graphics2D g, int alpha) {
        g.setColor(new Color(18, 10, 24, alpha));
        g.fillRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
    }
}