package overcooked.model.order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import overcooked.model.GameConfig;
import overcooked.model.item.IngredientKey;

/** Subject of Observer Pattern: spawns orders, ticks timers, validates deliveries. */
public class OrderManager {
    private final OrderFactory factory;
    private final double orderInterval;
    private final List<Order> active = new ArrayList<>();
    private final List<OrderListener> listeners = new ArrayList<>();
    private double spawnTimer = 0;

    public OrderManager(OrderFactory factory) {
        this(factory, GameConfig.ORDER_INTERVAL_SECONDS);
    }

    public OrderManager(OrderFactory factory, double orderInterval) {
        this.factory = factory;
        this.orderInterval = orderInterval;
    }

    public void addListener(OrderListener listener) {
        listeners.add(listener);
    }

    public void update(double dt) {
        for (Iterator<Order> it = active.iterator(); it.hasNext();) {
            Order order = it.next();
            order.update(dt);
            if (order.isExpired()) {
                it.remove();
                listeners.forEach(l -> l.onOrderExpired(order, GameConfig.EXPIRED_PENALTY));
            }
        }

        spawnTimer -= dt;
        if (active.isEmpty()) {
            spawnTimer = Math.min(spawnTimer, 2);
        }
        if (spawnTimer <= 0 && active.size() < GameConfig.MAX_ORDERS) {
            add(factory.createRandomOrder());
            spawnTimer = orderInterval;
        }
    }

    public void add(Order order) {
        active.add(order);
    }

    public boolean deliver(List<IngredientKey> plate) {
        for (Order order : active) {
            if (order.getRecipe().matches(plate)) {
                active.remove(order);
                int tip = (int) Math.round(20 * order.timeRatio());
                int points = order.getRecipe().points() + tip;
                listeners.forEach(l -> l.onOrderCompleted(order, points));
                return true;
            }
        }
        listeners.forEach(l -> l.onWrongDish(GameConfig.WRONG_DISH_PENALTY));
        return false;
    }

    public List<Order> getActive() {
        return Collections.unmodifiableList(active);
    }
}