package overcooked.model;

import java.util.List;

import overcooked.model.item.Item;
import overcooked.model.station.Station;

/** Đầu bếp: vị trí (đơn vị ô), hướng nhìn và món đang cầm trên tay. */
public class Player {
    private static final double R = GameConfig.PLAYER_RADIUS;
    private static final double EPSILON = 1e-4;

    private final String name;
    private double x;
    private double y;
    private Direction facing = Direction.DOWN;
    private Item held;
    private boolean working;

    public Player(String name, double x, double y) {
        this.name = name;
        this.x = x;
        this.y = y;
    }

    void move(PlayerInput input, double dt, KitchenMap map, List<Player> others) {
        int dx = (input.right() ? 1 : 0) - (input.left() ? 1 : 0);
        int dy = (input.down() ? 1 : 0) - (input.up() ? 1 : 0);
        if (dx == 0 && dy == 0) {
            return;
        }
        turnTowards(dx, dy);

        double step = GameConfig.PLAYER_SPEED * dt;
        if (dx != 0 && dy != 0) {
            step /= Math.sqrt(2); // đi chéo không được nhanh hơn
        }
        moveX(dx * step, map, others);
        moveY(dy * step, map, others);
    }

    private void turnTowards(int dx, int dy) {
        boolean stillValid = (dx != 0 && facing.dx == dx) || (dy != 0 && facing.dy == dy);
        if (stillValid) {
            return;
        }
        if (dx != 0) {
            facing = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            facing = dy > 0 ? Direction.DOWN : Direction.UP;
        }
    }

    private void moveX(double step, KitchenMap map, List<Player> others) {
        if (step == 0) {
            return;
        }
        double next = x + step;
        if (hitsWall(map, next, y)) {
            // áp sát mép quầy thay vì dừng cách một khoảng
            next = step > 0 ? Math.floor(next + R) - R - EPSILON : Math.floor(next - R) + 1 + R + EPSILON;
        }
        if (!hitsPlayer(others, next, y)) {
            x = next;
        }
    }

    private void moveY(double step, KitchenMap map, List<Player> others) {
        if (step == 0) {
            return;
        }
        double next = y + step;
        if (hitsWall(map, x, next)) {
            next = step > 0 ? Math.floor(next + R) - R - EPSILON : Math.floor(next - R) + 1 + R + EPSILON;
        }
        if (!hitsPlayer(others, x, next)) {
            y = next;
        }
    }

    private boolean hitsWall(KitchenMap map, double cx, double cy) {
        return map.isSolid(cx - R, cy - R) || map.isSolid(cx + R, cy - R)
                || map.isSolid(cx - R, cy + R) || map.isSolid(cx + R, cy + R);
    }

    private boolean hitsPlayer(List<Player> others, double nx, double ny) {
        for (Player other : others) {
            if (other == this) {
                continue;
            }
            double after = Math.hypot(other.x - nx, other.y - ny);
            double before = Math.hypot(other.x - x, other.y - y);
            if (after < 2 * R && after < before) {
                return true;
            }
        }
        return false;
    }

    /** Quầy ngay trước mặt, hoặc null nếu đang nhìn vào khoảng trống. */
    public Station targetStation(KitchenMap map) {
        int col = (int) Math.floor(x + facing.dx * GameConfig.PLAYER_REACH);
        int row = (int) Math.floor(y + facing.dy * GameConfig.PLAYER_REACH);
        return map.stationAt(col, row);
    }

    /** Đặt thẳng người chơi vào một vị trí (dùng cho kiểm thử và chụp layout). */
    public void placeAt(double newX, double newY, Direction newFacing) {
        x = newX;
        y = newY;
        facing = newFacing;
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Direction getFacing() {
        return facing;
    }

    public Item getHeld() {
        return held;
    }

    public void setHeld(Item item) {
        held = item;
    }

    public boolean isWorking() {
        return working;
    }

    void setWorking(boolean value) {
        working = value;
    }
}
