package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import overcooked.model.Direction;
import overcooked.model.GameWorld;
import overcooked.model.KitchenMap;
import overcooked.model.Player;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;
import overcooked.model.item.Stage;
import overcooked.model.station.ChoppingStation;
import overcooked.model.station.Station;
import overcooked.model.station.StationKind;
import overcooked.model.station.StoveStation;
import overcooked.view.pixel.Sprite;

/** Renders the checkered kitchen floor, stations, progress bars, items, and chefs. */
final class KitchenPainter {
    private static final Color FLOOR_LIGHT = new Color(0xF3E6D0);
    private static final Color FLOOR_DARK = new Color(0xE5D3B5);
    private static final Color COUNTER_TOP = new Color(0xC88A55);
    private static final Color COUNTER_FRONT = new Color(0x8D5832);

    private final ItemPainter itemPainter = new ItemPainter();

    void draw(Graphics2D g, GameWorld world, double time) {
        KitchenMap map = world.getMap();
        drawFloor(g, map);

        List<Player> players = world.getPlayers();
        Station p1Target = players.size() > 0 ? players.get(0).targetStation(map) : null;
        Station p2Target = players.size() > 1 ? players.get(1).targetStation(map) : null;

        for (Station station : map.getStations()) {
            drawStation(g, station, station == p1Target, station == p2Target, time);
        }

        // Depth-sort chefs by Y coordinate
        Player[] ordered = players.toArray(new Player[0]);
        if (ordered.length == 2 && ordered[0].getY() > ordered[1].getY()) {
            Player tmp = ordered[0];
            ordered[0] = ordered[1];
            ordered[1] = tmp;
        }
        for (Player player : ordered) {
            int index = players.indexOf(player);
            drawPlayer(g, player, Math.max(0, index), time);
        }
    }

    private void drawFloor(Graphics2D g, KitchenMap map) {
        for (int row = 0; row < map.getRows(); row++) {
            for (int col = 0; col < map.getCols(); col++) {
                int x = Theme.KITCHEN_X + col * Theme.TILE;
                int y = Theme.KITCHEN_Y + row * Theme.TILE;
                g.setColor(((row + col) & 1) == 0 ? FLOOR_LIGHT : FLOOR_DARK);
                g.fillRect(x, y, Theme.TILE, Theme.TILE);
            }
        }
    }

    private void drawStation(Graphics2D g, Station station, boolean p1Focus, boolean p2Focus, double time) {
        int x = Theme.KITCHEN_X + station.getCol() * Theme.TILE;
        int y = Theme.KITCHEN_Y + station.getRow() * Theme.TILE;
        int t = Theme.TILE;

        // Base counter block
        g.setColor(Theme.INK);
        g.fillRect(x, y, t, t);
        g.setColor(COUNTER_FRONT);
        g.fillRect(x + 1, y + 1, t - 2, t - 2);
        g.setColor(COUNTER_TOP);
        g.fillRect(x + 1, y + 1, t - 2, t - 6);

        StationKind kind = station.kind();
        switch (kind) {
            case CRATE -> drawCrate(g, x, y, station.supplies());
            case CHOPPING -> drawChoppingBoard(g, x, y, station);
            case STOVE -> drawStove(g, x, y, station, time);
            case PLATES -> drawPlateDispenser(g, x, y);
            case DELIVERY -> drawDeliveryBelt(g, x, y, time);
            case TRASH -> Sprites.TRASH.drawCentered(g, x + t / 2, y + t / 2 - 1);
            case EXTINGUISHER -> {
                g.setColor(new Color(0x8A3324));
                g.fillRect(x + 3, y + 3, t - 6, t - 10);
            }
            case COUNTER -> {
                g.setColor(new Color(0xD89B66));
                g.fillRect(x + 3, y + 3, t - 6, t - 10);
            }
        }

        // Target highlight outline for nearby chef(s)
        if (p1Focus || p2Focus) {
            g.setColor(p1Focus ? Theme.PLAYER_COLORS[0] : Theme.PLAYER_COLORS[1]);
            g.drawRect(x + 1, y + 1, t - 3, t - 3);
        }

        // Item resting on top of the station
        Item item = station.getItem();
        if (item != null) {
            itemPainter.draw(g, item, x + t / 2, y + t / 2 - 2);
        }

        // Fire hazard flame overlay when a stove catches fire
        if (station instanceof StoveStation stove && stove.isOnFire()) {
            int flicker = ((int) (time * 10) & 1) == 0 ? 0 : -1;
            Sprites.FIRE.drawCentered(g, x + t / 2, y + t / 2 - 4 + flicker);
        }

        // Progress bar for chopping or cooking
        drawStationProgress(g, station, x, y);
    }

    private void drawCrate(Graphics2D g, int x, int y, IngredientType type) {
        g.setColor(new Color(0x734424));
        g.fillRect(x + 3, y + 3, Theme.TILE - 6, Theme.TILE - 8);
        if (type != null) {
            ItemPainter.spriteFor(type, Stage.RAW).drawCentered(g, x + Theme.TILE / 2, y + Theme.TILE / 2 - 1);
        }
    }

    private void drawChoppingBoard(Graphics2D g, int x, int y, Station station) {
        g.setColor(new Color(0xF5E8C8));
        g.fillRect(x + 4, y + 4, Theme.TILE - 8, Theme.TILE - 10);
        if (station.getItem() == null) {
            Sprites.KNIFE.drawCentered(g, x + Theme.TILE / 2, y + Theme.TILE / 2 - 2);
        }
    }

    private void drawStove(Graphics2D g, int x, int y, Station station, double time) {
        g.setColor(new Color(0x45414D));
        g.fillRect(x + 2, y + 2, Theme.TILE - 4, Theme.TILE - 6);
        g.setColor(new Color(0x24212B));
        g.fillOval(x + 5, y + 4, Theme.TILE - 10, Theme.TILE - 10);

        if (station.getItem() != null) {
            int pulse = ((int) (time * 8) & 1) == 0 ? 0 : 1;
            g.setColor(new Color(0xFF6B35));
            g.drawOval(x + 6 - pulse, y + 5 - pulse, Theme.TILE - 12 + pulse * 2, Theme.TILE - 12 + pulse * 2);
        }
    }

    private void drawPlateDispenser(Graphics2D g, int x, int y) {
        Sprites.PLATE.drawCentered(g, x + Theme.TILE / 2, y + Theme.TILE / 2);
    }

    private void drawDeliveryBelt(Graphics2D g, int x, int y, double time) {
        g.setColor(new Color(0x363240));
        g.fillRect(x + 2, y + 2, Theme.TILE - 4, Theme.TILE - 6);
        int shift = (int) (time * 16) % 6;
        g.setColor(Theme.ACCENT);
        for (int bx = x + 3 + shift; bx < x + Theme.TILE - 4; bx += 6) {
            g.fillRect(bx, y + 5, 2, Theme.TILE - 12);
        }
        Sprites.BELL.drawCentered(g, x + Theme.TILE - 6, y + 5);
    }
    private void drawStationProgress(Graphics2D g, Station station, int x, int y) {
        double progress = -1;
        Color barColor = Theme.GOOD;

        if (station instanceof ChoppingStation && station.getItem() != null) {
            progress = station.getItem().progress();
        } else if (station instanceof StoveStation stove) {
            if (stove.isOnFire()) {
                progress = stove.extinguishProgress();
                barColor = Theme.BAD;
            } else if (station.getItem() instanceof Ingredient ing) {
                progress = ing.progress();
                if (ing.getStage() == Stage.COOKED) {
                    barColor = Theme.WARN;
                } else if (ing.getStage() == Stage.BURNT) {
                    barColor = Theme.BAD;
                }
            }
        }

        if (progress > 0 && progress < 1.0) {
            drawBar(g, x + 3, y - 4, Theme.TILE - 6, 3, progress, barColor);
        }
    }

    private static void drawBar(Graphics2D g, int x, int y, int w, int h, double ratio, Color fill) {
        g.setColor(Theme.INK);
        g.fillRect(x, y, w, h);
        int innerW = (int) Math.round((w - 2) * Math.max(0.0, Math.min(1.0, ratio)));
        g.setColor(fill);
        g.fillRect(x + 1, y + 1, innerW, Math.max(1, h - 2));
    }

    private void drawPlayer(Graphics2D g, Player player, int index, double time) {
        int px = Theme.KITCHEN_X + (int) Math.round(player.getX() * Theme.TILE);
        int py = Theme.KITCHEN_Y + (int) Math.round(player.getY() * Theme.TILE);

        // Ground shadow & player ring
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(px - 7, py - 2, 14, 6);
        g.setColor(Theme.PLAYER_COLORS[index % Theme.PLAYER_COLORS.length]);
        g.drawOval(px - 7, py - 2, 14, 6);

        Sprites.Chef chef = Sprites.CHEFS[index % Sprites.CHEFS.length];
        Direction facing = player.getFacing();
        Sprite[] frames = switch (facing) {
            case UP -> chef.up;
            case DOWN -> chef.down;
            case LEFT -> chef.left;
            case RIGHT -> chef.right;
        };
        int frameIdx = player.isWorking() ? ((int) (time * 12) % frames.length) : 0;
        frames[frameIdx].drawCentered(g, px, py - 8);

        // Held item rendered in front of/above the chef
        Item held = player.getHeld();
        if (held != null) {
            int hx = px + facing.dx * 7;
            int hy = py - 8 + facing.dy * 4;
            itemPainter.draw(g, held, hx, hy);
        }
    }
}