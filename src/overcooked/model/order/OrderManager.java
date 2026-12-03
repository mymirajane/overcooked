package overcooked.model.order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import overcooked.model.GameConfig;
import overcooked.model.item.IngredientKey;

/** Subject của Observer Pattern: sinh đơn, đếm giờ, chấm món được giao. */
public class OrderManager {
    private final OrderFactory factory;
    private final List<Order> active = new ArrayList<>();
    private final List<OrderListener> listeners = new ArrayList<>();
    private double spawnTimer = 0;

    public OrderManager(OrderFactory factory) {
        this.factory = factory;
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
            spawnTimer = Math.min(spawnTimer, 2); // không để bếp rảnh quá lâu
        }
        if (spawnTimer <= 0 && active.size() < GameConfig.MAX_ORDERS) {
            add(factory.createRandomOrder());
            spawnTimer = GameConfig.ORDER_INTERVAL_SECONDS;
        }
    }

    /** Thêm một đơn cụ thể (dùng cho kiểm thử và dựng cảnh demo). */
    public void add(Order order) {
        active.add(order);
    }

    /** Giao một đĩa: khớp đơn cũ nhất trước. */
    public boolean deliver(List<IngredientKey> plate) {
        for (Order order : active) {
            if (order.getRecipe().matches(plate)) {
                active.remove(order);
                int tip = (int) Math.round(20 * order.timeRatio()); // giao sớm được thưởng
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
