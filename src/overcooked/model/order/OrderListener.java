package overcooked.model.order;

/** Observer Pattern: ai quan tâm tới đơn hàng thì đăng ký nghe. */
public interface OrderListener {

    default void onOrderCompleted(Order order, int points) {
    }

    default void onOrderExpired(Order order, int penalty) {
    }

    default void onWrongDish(int penalty) {
    }
}
