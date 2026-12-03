package overcooked.model.order;

import java.util.HashSet;
import java.util.List;

import overcooked.model.item.IngredientKey;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Stage;

/** Menu recipes. Adding a new dish only requires adding a new enum constant here. */
public enum Recipe {
    SALAD("Salad", 40, 60,
            new IngredientKey(IngredientType.LETTUCE, Stage.CHOPPED),
            new IngredientKey(IngredientType.TOMATO, Stage.CHOPPED)),
    BURGER("Burger", 70, 80,
            new IngredientKey(IngredientType.BREAD, Stage.RAW),
            new IngredientKey(IngredientType.MEAT, Stage.COOKED),
            new IngredientKey(IngredientType.LETTUCE, Stage.CHOPPED)),
    CHEESE_BURGER("Cheese Burger", 85, 90,
            new IngredientKey(IngredientType.BREAD, Stage.RAW),
            new IngredientKey(IngredientType.MEAT, Stage.COOKED),
            new IngredientKey(IngredientType.CHEESE, Stage.CHOPPED)),
    DELUXE_BURGER("Deluxe Burger", 100, 100,
            new IngredientKey(IngredientType.BREAD, Stage.RAW),
            new IngredientKey(IngredientType.MEAT, Stage.COOKED),
            new IngredientKey(IngredientType.LETTUCE, Stage.CHOPPED),
            new IngredientKey(IngredientType.TOMATO, Stage.CHOPPED));

    private final String label;
    private final int points;
    private final double timeLimit;
    private final List<IngredientKey> ingredients;

    Recipe(String label, int points, double timeLimit, IngredientKey... ingredients) {
        this.label = label;
        this.points = points;
        this.timeLimit = timeLimit;
        this.ingredients = List.of(ingredients);
    }

    /** Matches ingredients regardless of the order they were placed onto the plate. */
    public boolean matches(List<IngredientKey> plate) {
        return plate.size() == ingredients.size()
                && new HashSet<>(plate).equals(new HashSet<>(ingredients));
    }

    public String label() {
        return label;
    }

    public int points() {
        return points;
    }

    public double timeLimit() {
        return timeLimit;
    }

    public List<IngredientKey> ingredients() {
        return ingredients;
    }
}