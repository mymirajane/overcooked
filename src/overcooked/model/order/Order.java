package overcooked.model.order;

/** Một đơn hàng đang chờ. */
public class Order {
    private final Recipe recipe;
    private double remaining;

    public Order(Recipe recipe) {
        this.recipe = recipe;
        this.remaining = recipe.timeLimit();
    }

    void update(double dt) {
        remaining -= dt;
    }

    public boolean isExpired() {
        return remaining <= 0;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    /** Phần thời gian còn lại, 1 -> 0. */
    public double timeRatio() {
        return Math.max(0, remaining / recipe.timeLimit());
    }
}
