package overcooked.model.order;

import java.util.HashSet;
import java.util.List;

import overcooked.model.item.IngredientKey;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Stage;

/** Thực đơn. Thêm món mới chỉ cần thêm một hằng ở đây. */
public enum Recipe {
    SALAD("Salad", 40, 60,
            new IngredientKey(IngredientType.LETTUCE, Stage.CHOPPED),
            new IngredientKey(IngredientType.TOMATO, Stage.CHOPPED)),
    BURGER("Burger", 70, 80,
            new IngredientKey(IngredientType.BREAD, Stage.RAW),
            new IngredientKey(IngredientType.MEAT, Stage.COOKED),
            new IngredientKey(IngredientType.LETTUCE, Stage.CHOPPED)),
    DELUXE_BURGER("Burger đặc biệt", 100, 100,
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

    /** So khớp không phân biệt thứ tự bỏ vào đĩa. */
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
