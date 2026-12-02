package overcooked.model.order;

import java.util.Random;

/** Factory Pattern: nơi duy nhất quyết định đơn tiếp theo là món gì. */
public class OrderFactory {
    private final Random random;

    public OrderFactory(Random random) {
        this.random = random;
    }

    public Order createRandomOrder() {
        Recipe[] menu = Recipe.values();
        return new Order(menu[random.nextInt(menu.length)]);
    }
}
