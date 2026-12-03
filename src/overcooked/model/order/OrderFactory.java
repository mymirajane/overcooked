package overcooked.model.order;

import java.util.List;
import java.util.Random;

/** Factory Pattern: selects the next random order from the active level menu. */
public class OrderFactory {
    private final Random random;
    private final List<Recipe> menu;

    public OrderFactory(Random random) {
        this(random, List.of(Recipe.values()));
    }

    public OrderFactory(Random random, List<Recipe> menu) {
        if (menu.isEmpty()) {
            throw new IllegalArgumentException("Menu cannot be empty");
        }
        this.random = random;
        this.menu = List.copyOf(menu);
    }

    public Order createRandomOrder() {
        return new Order(menu.get(random.nextInt(menu.size())));
    }
}