package overcooked.model;


public final class GameConfig {
    public static final double ROUND_SECONDS = 180;

    public static final double PLAYER_SPEED = 3.8;   
    public static final double PLAYER_RADIUS = 0.32; 
    public static final double PLAYER_REACH = 0.7;   

    public static final double CHOP_SECONDS = 2.0;
    public static final double COOK_SECONDS = 5.0;
    public static final double BURN_SECONDS = 6.0;
    public static final double FIRE_SECONDS = 4.0;
    public static final double EXTINGUISH_SECONDS = 2.0;
    public static final int MAX_ORDERS = 4;
    public static final double ORDER_INTERVAL_SECONDS = 14;
    public static final int EXPIRED_PENALTY = 15;
    public static final int WRONG_DISH_PENALTY = 10;

    private GameConfig() {
    }
}
