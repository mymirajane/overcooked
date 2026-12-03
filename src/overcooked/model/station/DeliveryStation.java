package overcooked.model.station;

import overcooked.model.Player;
import overcooked.model.item.Item;
import overcooked.model.order.OrderManager;

/** Cửa giao món: chỉ nhận đĩa có thức ăn, đúng hay sai đều mất đĩa. */
public class DeliveryStation extends Station {
    private final OrderManager orders;

    public DeliveryStation(int col, int row, OrderManager orders) {
        super(col, row);
        this.orders = orders;
    }

    @Override
    public void interact(Player player) {
        Item held = player.getHeld();
        if (held != null && held.isServable()) {
            orders.deliver(held.contents());
            player.setHeld(null);
        }
    }

    @Override
    public StationKind kind() {
        return StationKind.DELIVERY;
    }
}
