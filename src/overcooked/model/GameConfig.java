package overcooked.model;

/** Mọi con số cân bằng game gom về một chỗ để dễ chỉnh. */
public final class GameConfig {
    public static final double ROUND_SECONDS = 180;

    public static final double PLAYER_SPEED = 3.8;   // ô / giây
    public static final double PLAYER_RADIUS = 0.32; // tính theo ô
    public static final double PLAYER_REACH = 0.7;   // tầm với tới quầy phía trước

    public static final double CHOP_SECONDS = 2.0;
    public static final double COOK_SECONDS = 5.0;
    public static final double BURN_SECONDS = 6.0;

    public static final int MAX_ORDERS = 4;
    public static final double ORDER_INTERVAL_SECONDS = 14;
    public static final int EXPIRED_PENALTY = 15;
    public static final int WRONG_DISH_PENALTY = 10;

    private GameConfig() {
    }
}
