package overcooked.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import overcooked.model.order.Recipe;

public class Level {
    public static final Level LEVEL_1 = new Level(
            1,
            "Salad Rush",
            KitchenMap.LEVEL_1_MAP,
            List.of(Recipe.SALAD),
            120,
            14,
            new int[] {80, 160, 240},
            List.<Supplier<Goal>>of(() -> new DeliverCountGoal(3), NoMissedOrderGoal::new));
   
            public static final Level LEVEL_2 = new Level(
            2,
            "Burger Bistro",
            KitchenMap.LEVEL_2_MAP,
            List.of(Recipe.SALAD, Recipe.BURGER),
            150,
            13,
            new int[] {140, 240, 340},
            List.<Supplier<Goal>>of(() -> new DeliverCountGoal(4), NoBurnGoal::new));

    public static final Level LEVEL_3 = new Level(
            3,
            "Grand Cheese Kitchen",
            KitchenMap.LEVEL_3_MAP,
            List.of(Recipe.SALAD, Recipe.BURGER, Recipe.CHEESE_BURGER, Recipe.DELUXE_BURGER),
            180,
            12,
            new int[] {180, 300, 420},
            List.<Supplier<Goal>>of(() -> new DeliverCountGoal(5), NoMissedOrderGoal::new, NoBurnGoal::new));

    public static final List<Level> ALL = List.of(LEVEL_1, LEVEL_2, LEVEL_3);

    public static final Level DEFAULT_SANDBOX = new Level(
            0,
            "Free Play",
            KitchenMap.SPLIT_KITCHEN,
            List.of(Recipe.values()),
            GameConfig.ROUND_SECONDS,
            GameConfig.ORDER_INTERVAL_SECONDS,
            new int[] {80, 180, 300},
            List.of());

    private final int number;
    private final String name;
    private final String[] layout;
    private final List<Recipe> menu;
    private final double timeLimit;
    private final double orderInterval;
    private final int[] starScores;
    private final List<Supplier<Goal>> goalFactories;

    public Level(int number, String name, String[] layout, List<Recipe> menu,
                 double timeLimit, double orderInterval, int[] starScores,
                 List<Supplier<Goal>> goalFactories) {
        this.number = number;
        this.name = name;
        this.layout = layout;
        this.menu = List.copyOf(menu);
        this.timeLimit = timeLimit;
        this.orderInterval = orderInterval;
        this.starScores = starScores.clone();
        this.goalFactories = List.copyOf(goalFactories);
    }

    public List<Goal> createGoals() {
        List<Goal> list = new ArrayList<>();
        for (Supplier<Goal> factory : goalFactories) {
            list.add(factory.get());
        }
        return list;
    }

    public int starsFor(int score) {
        if (score >= starScores[2]) {
            return 3;
        }
        if (score >= starScores[1]) {
            return 2;
        }
        return score >= starScores[0] ? 1 : 0;
    }

    public int number() {
        return number;
    }

    public String name() {
        return name;
    }

    public String[] layout() {
        return layout;
    }

    public List<Recipe> menu() {
        return menu;
    }

    public double timeLimit() {
        return timeLimit;
    }

    public double orderInterval() {
        return orderInterval;
    }

    public int[] starScores() {
        return starScores.clone();
    }
}