package overcooked.model;

import java.util.List;
import java.util.Random;

import overcooked.model.order.OrderFactory;
import overcooked.model.order.OrderManager;
import overcooked.model.order.ScoreBoard;
import overcooked.model.station.Station;

/** Toàn bộ trạng thái của một ván chơi; mỗi khung hình gọi {@link #update}. */
public class GameWorld {
    private final OrderManager orders;
    private final ScoreBoard scoreBoard = new ScoreBoard();
    private final KitchenMap map;
    private final List<Player> players;
    private double timeLeft = GameConfig.ROUND_SECONDS;

    public GameWorld(Random random) {
        orders = new OrderManager(new OrderFactory(random));
        orders.addListener(scoreBoard);
        map = new KitchenMap(KitchenMap.SPLIT_KITCHEN, orders);
        players = List.of(
                new Player("P1", map.spawn(0)[0], map.spawn(0)[1]),
                new Player("P2", map.spawn(1)[0], map.spawn(1)[1]));
    }

    /**
     * @param dt     số giây trôi qua kể từ khung hình trước
     * @param inputs lệnh của từng người chơi, theo đúng thứ tự P1, P2
     */
    public void update(double dt, PlayerInput... inputs) {
        if (isOver()) {
            return;
        }
        timeLeft = Math.max(0, timeLeft - dt);

        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            PlayerInput input = i < inputs.length ? inputs[i] : PlayerInput.NONE;
            control(player, input, dt);
        }
        for (Station station : map.getStations()) {
            station.update(dt); // đa hình: chỉ bếp nấu thực sự làm gì đó
        }
        orders.update(dt);
    }

    private void control(Player player, PlayerInput input, double dt) {
        player.move(input, dt, map, players);
        player.setWorking(false);

        Station target = player.targetStation(map);
        if (target == null) {
            return;
        }
        if (input.interact()) {
            target.interact(player);
        }
        if (input.work() && player.getHeld() == null) {
            player.setWorking(target.work(dt));
        }
    }

    public boolean isOver() {
        return timeLeft <= 0;
    }

    public double getTimeLeft() {
        return timeLeft;
    }

    public KitchenMap getMap() {
        return map;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public OrderManager getOrders() {
        return orders;
    }

    public ScoreBoard getScoreBoard() {
        return scoreBoard;
    }
}
