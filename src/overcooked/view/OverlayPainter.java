package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import overcooked.model.GameWorld;
import overcooked.model.Goal;
import overcooked.model.Level;
import overcooked.model.LevelProgress;
import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

/** Renders modal screens: Title ("OVERCOOKING"), Level Select, Pause, and Game Over summary. */
final class OverlayPainter {

    void drawTitle(Graphics2D g, double time) {
        dimBackground(g, 220);

        int cx = Theme.WIDTH / 2;
        int bob = (int) Math.round(Math.sin(time * 3.0) * 2);

        PixelFont.shadowed(g, "OVERCOOKING", cx, 24, Theme.ACCENT, 3);
        PixelFont.centered(g, "2 PLAYERS  -  1 KEYBOARD", cx, 52, Theme.CREAM, 1);

        int cardW = 138;
        int cardH = 68;
        int gap = 8;
        int leftX = cx - cardW - gap / 2;
        int rightX = cx + gap / 2;
        int cardY = 70;

        // Player 1 Card (Blue)
        Pixels.panel(g, leftX, cardY, cardW, cardH, 0x264B82, 0x7AB2FF);
        PixelFont.centered(g, "PLAYER 1 (LEFT)", leftX + cardW / 2, cardY + 8, Theme.ACCENT, 1);
        PixelFont.centered(g, "MOVE : W A S D", leftX + cardW / 2, cardY + 24, Theme.CREAM, 1);
        PixelFont.centered(g, "PICK / DROP : E", leftX + cardW / 2, cardY + 38, Theme.CREAM, 1);
        PixelFont.centered(g, "CHOP : HOLD F", leftX + cardW / 2, cardY + 52, Theme.CREAM, 1);

        // Player 2 Card (Red) with visual Arrow Keycaps
        Pixels.panel(g, rightX, cardY, cardW, cardH, 0x822933, 0xFF8A95);
        PixelFont.centered(g, "PLAYER 2 (RIGHT)", rightX + cardW / 2, cardY + 8, Theme.ACCENT, 1);
        PixelFont.draw(g, "MOVE :", rightX + 18, cardY + 24, Theme.CREAM);
        drawArrowKeys(g, rightX + 60, cardY + 21);
        PixelFont.centered(g, "PLACE / COOK : ENTER", rightX + cardW / 2, cardY + 38, Theme.CREAM, 1);
        PixelFont.centered(g, "PUT OUT FIRE : SHIFT", rightX + cardW / 2, cardY + 52, Theme.CREAM, 1);

        // Bottom prompt frame flanked by P1 & P2 human chefs
        Pixels.panel(g, cx - 134, 150, 268, 64, 0x362140, 0x7C538A);
        drawHumanChef(g, cx - 114, 182 + bob, Theme.PLAYER_COLORS[0]);
        drawHumanChef(g, cx + 114, 182 - bob, Theme.PLAYER_COLORS[1]);

        PixelFont.centered(g, "P1 PREPARE  -  P2 COOK AND SERVE", cx, 160, Theme.CREAM, 1);        PixelFont.centered(g, "PRESS ENTER TO COOK", cx, 178, Theme.ACCENT, 1);
        PixelFont.centered(g, "M : MUTE / UNMUTE AUDIO", cx, 196, Theme.CREAM, 1);
    }

    void drawLevelSelect(Graphics2D g, LevelProgress progress, int selectedIndex) {
        dimBackground(g, 215);

        int cx = Theme.WIDTH / 2;
        PixelFont.shadowed(g, "SELECT STAGE", cx, 10, Theme.ACCENT, 2);

        Pixels.panel(g, cx - 134, 30, 268, 15, 0x352040, 0x6E497A);
        PixelFont.centered(g, "LEFT / RIGHT : CHOOSE   -   ENTER : PLAY", cx, 34, Theme.CREAM, 1);

        List<Level> levels = Level.ALL;
        int cardW = 98;
        int cardH = 166;
        int gap = 7;
        int totalW = levels.size() * cardW + (levels.size() - 1) * gap;
        int startX = (Theme.WIDTH - totalW) / 2;
        int cardY = 51;

        for (int i = 0; i < levels.size(); i++) {
            Level level = levels.get(i);
            boolean unlocked = progress.isUnlocked(i);
            boolean selected = (i == selectedIndex);
            int x = startX + i * (cardW + gap);

            int fill = selected ? 0x4A2D59 : 0x2F1B3A;
            int border = selected ? 0xFFD447 : (unlocked ? 0x7C538A : 0x4B3754);
            Pixels.panel(g, x, cardY, cardW, cardH, fill, border);

            int ribbonBg = selected ? 0xD98A2B : (unlocked ? 0x5A3869 : 0x3C2847);
            g.setColor(new Color(ribbonBg));
            g.fillRect(x + 2, cardY + 2, cardW - 4, 15);
            PixelFont.centered(g, "STAGE " + level.number(), x + cardW / 2, cardY + 6,
                    selected ? Theme.INK : Theme.CREAM, 1);

            int nameY = cardY + 22;
            for (String line : wrapText(level.name().toUpperCase(), cardW - 10)) {
                PixelFont.centered(g, line, x + cardW / 2, nameY, unlocked ? Theme.ACCENT : Theme.MUTED, 1);
                nameY += 9;
            }

            int badgeY = cardY + 53;
            g.setColor(new Color(unlocked ? 0xF7EEDB : 0x4A3357));
            g.fillOval(x + cardW / 2 - 16, badgeY - 11, 32, 22);
            g.setColor(new Color(unlocked ? 0xD99B38 : 0x6E4D80));
            g.drawOval(x + cardW / 2 - 16, badgeY - 11, 32, 22);
            drawStageDishPreview(g, i, x + cardW / 2, badgeY + 1);

            int best = progress.bestStars(i);
            int starY = cardY + 73;
            for (int s = 0; s < 3; s++) {
                int sx = x + cardW / 2 - 18 + s * 18;
                if (s < best) {
                    Sprites.STAR.drawCentered(g, sx, starY);
                } else {
                    g.setColor(new Color(0x523B5C));
                    g.fillOval(sx - 4, starY - 4, 8, 8);
                }
            }

            g.setColor(new Color(0x5A3A68));
            g.fillRect(x + 8, cardY + 83, cardW - 16, 1);

            if (!unlocked) {
                PixelFont.centered(g, "LOCKED", x + cardW / 2, cardY + 95, Theme.BAD, 1);
                PixelFont.centered(g, "GET 1 STAR IN", x + cardW / 2, cardY + 112, Theme.MUTED, 1);
                PixelFont.centered(g, "STAGE " + (level.number() - 1), x + cardW / 2, cardY + 123, Theme.CREAM, 1);
            } else {
                PixelFont.centered(g, "TIME : " + (int) level.timeLimit() + "S",
                        x + cardW / 2, cardY + 89, Theme.CREAM, 1);
                int[] stars = level.starScores();
                PixelFont.centered(g, stars[0] + "/" + stars[1] + "/" + stars[2] + " PTS",
                        x + cardW / 2, cardY + 101, Theme.MUTED, 1);

                List<Goal> previewGoals = level.createGoals();
                int gy = cardY + 116;
                for (Goal goal : previewGoals) {
                    for (String line : wrapText("- " + goal.describe().toUpperCase(), cardW - 10)) {
                        if (gy > cardY + cardH - 11) {
                            break;
                        }
                        PixelFont.centered(g, line, x + cardW / 2, gy, Theme.GOOD, 1);
                        gy += 9;
                    }
                    gy += 2;
                }
            }
        }

        Pixels.panel(g, cx - 134, 223, 268, 16, 0x352040, 0x6E497A);
        PixelFont.centered(g, "S : SANDBOX MODE   -   ESC : HOME", cx, 228, Theme.ACCENT, 1);
    }

    void drawPaused(Graphics2D g) {
        dimBackground(g, 185);
        int cx = Theme.WIDTH / 2;
        Pixels.panel(g, cx - 104, 86, 208, 88, 0x362140, 0xFFD447);
        PixelFont.shadowed(g, "PAUSED", cx, 100, Theme.ACCENT, 2);
        PixelFont.centered(g, "P / ENTER : RESUME", cx, 128, Theme.CREAM, 1);
        PixelFont.centered(g, "R : RESTART  -  ESC : LEVELS", cx, 146, Theme.MUTED, 1);
    }

    void drawGameOver(Graphics2D g, GameWorld world) {
        dimBackground(g, 205);
        int cx = Theme.WIDTH / 2;
        Pixels.panel(g, cx - 118, 26, 236, 198, 0x362140, 0xFFD447);

        PixelFont.shadowed(g, "TIME UP!", cx, 40, Theme.ACCENT, 2);
        PixelFont.centered(g, world.getLevel().name().toUpperCase(), cx, 62, Theme.CREAM, 1);

        int stars = world.getStars();
        for (int i = 0; i < 3; i++) {
            int sx = cx - 26 + i * 26;
            if (i < stars) {
                Sprites.STAR.drawCentered(g, sx, 86);
            } else {
                g.setColor(new Color(0x523B5C));
                g.fillOval(sx - 5, 81, 10, 10);
            }
        }

        int score = world.getScoreBoard().getScore();
        int completed = world.getScoreBoard().getCompleted();
        int missed = world.getScoreBoard().getMissed();
        PixelFont.centered(g, score + " PTS", cx, 106, Theme.ACCENT, 2);
        PixelFont.centered(g, "DELIVERED: " + completed + "   MISSED: " + missed, cx, 130, Theme.CREAM, 1);

        int gy = 148;
        for (Goal goal : world.getGoals()) {
            boolean met = goal.isMet();
            String status = (met ? "PASS: " : "FAIL: ") + goal.describe().toUpperCase();
            PixelFont.centered(g, status, cx, gy, met ? Theme.GOOD : Theme.BAD, 1);
            gy += 14;
        }

        PixelFont.centered(g, "ENTER : CONTINUE   -   R : RETRY", cx, 204, Theme.GOOD, 1);
    }

    private static void drawStageDishPreview(Graphics2D g, int stageIdx, int cx, int cy) {
        // White ceramic plate
        g.setColor(new Color(0x9EA7B3));
        g.fillOval(cx - 11, cy + 2, 22, 6);
        g.setColor(Theme.CREAM);
        g.fillOval(cx - 11, cy + 1, 22, 6);

        if (stageIdx == 0) {
            // Fresh Salad
            g.setColor(new Color(0x49A835));
            g.fillOval(cx - 8, cy - 3, 10, 6);
            g.fillOval(cx - 2, cy - 4, 10, 6);
            g.setColor(new Color(0xE03C4B));
            g.fillOval(cx - 5, cy - 2, 4, 4);
            g.fillOval(cx + 2, cy - 1, 4, 4);
        } else if (stageIdx == 1) {
            // Burger
            g.setColor(new Color(0xD99648));
            g.fillRect(cx - 7, cy + 1, 14, 2);
            g.setColor(new Color(0x6B3322));
            g.fillRect(cx - 7, cy - 1, 14, 2);
            g.setColor(new Color(0xE03C4B));
            g.fillRect(cx - 6, cy - 2, 12, 1);
            g.setColor(new Color(0x5CB843));
            g.fillRect(cx - 7, cy - 3, 14, 1);
            g.setColor(new Color(0xEDA851));
            g.fillOval(cx - 7, cy - 8, 14, 6);
        } else {
            // Cheese Burger with melted golden cheddar
            g.setColor(new Color(0xD99648));
            g.fillRect(cx - 7, cy + 1, 14, 2);
            g.setColor(new Color(0x6B3322));
            g.fillRect(cx - 7, cy - 1, 14, 2);
            g.setColor(new Color(0xFFD447));
            g.fillRect(cx - 8, cy - 3, 16, 2);
            g.fillPolygon(new int[]{cx - 5, cx - 2, cx - 3}, new int[]{cy - 1, cy - 1, cy + 2}, 3);
            g.fillPolygon(new int[]{cx + 2, cx + 5, cx + 4}, new int[]{cy - 1, cy - 1, cy + 2}, 3);
            g.setColor(new Color(0xEDA851));
            g.fillOval(cx - 7, cy - 8, 14, 6);
        }
    }

    private static void drawArrowKeys(Graphics2D g, int x, int y) {
        int[][] dirs = {
            {0, 0, -1, 0},
            {13, 0, 0, -1},
            {26, 0, 0, 1},
            {39, 0, 1, 0}
        };
        for (int[] d : dirs) {
            int kx = x + d[0];
            int ky = y + d[1];
            Pixels.panel(g, kx, ky, 11, 11, 0xFFFAF0, 0x2A1B2E);
            g.setColor(Theme.INK);
            int mx = kx + 5;
            int my = ky + 5;
            if (d[2] == -1) {
                g.fillPolygon(new int[]{mx - 2, mx + 2, mx + 2}, new int[]{my, my - 3, my + 3}, 3);
            } else if (d[2] == 1) {
                g.fillPolygon(new int[]{mx + 2, mx - 2, mx - 2}, new int[]{my, my - 3, my + 3}, 3);
            } else if (d[3] == -1) {
                g.fillPolygon(new int[]{mx, mx - 3, mx + 3}, new int[]{my - 2, my + 2, my + 2}, 3);
            } else {
                g.fillPolygon(new int[]{mx, mx - 3, mx + 3}, new int[]{my + 2, my - 2, my - 2}, 3);
            }
        }
    }

    private static void drawHumanChef(Graphics2D g, int cx, int cy, Color shirt) {
        g.setColor(Theme.CREAM);
        g.fillOval(cx - 6, cy - 12, 12, 7);
        g.fillRect(cx - 5, cy - 7, 10, 3);
        g.setColor(new Color(0xF6C39B));
        g.fillRect(cx - 4, cy - 4, 8, 6);
        g.setColor(Theme.INK);
        g.fillRect(cx - 2, cy - 2, 1, 2);
        g.fillRect(cx + 1, cy - 2, 1, 2);
        g.setColor(shirt);
        g.fillRect(cx - 5, cy + 2, 10, 7);
        g.setColor(Theme.CREAM);
        g.fillRect(cx - 4, cy + 5, 8, 4);
    }

    private static List<String> wrapText(String text, int maxPx) {
        List<String> lines = new ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String w : words) {
            String candidate = current.length() == 0 ? w : current + " " + w;
            if (PixelFont.width(candidate, 1) <= maxPx || current.length() == 0) {
                current.setLength(0);
                current.append(candidate);
            } else {
                lines.add(current.toString());
                current.setLength(0);
                current.append(w);
            }
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        return lines;
    }

    private static void dimBackground(Graphics2D g, int alpha) {
        g.setColor(new Color(18, 10, 24, alpha));
        g.fillRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
    }
}
