package overcooked.model;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import overcooked.model.order.OrderFactory;
import overcooked.model.order.OrderManager;
import overcooked.model.order.ScoreBoard;
import overcooked.model.station.Station;

/** Holds the complete state of a match; updated every frame via {@link #update}. */
public class GameWorld {
    private final Level level;
    private final OrderManager orders;
    private final ScoreBoard scoreBoard = new ScoreBoard();
    private final KitchenMap map;
    private final List<Player> players;
    private final List<Goal> goals;
    private double timeLeft;

    public GameWorld(Random random) {
        this(Level.DEFAULT_SANDBOX, random);
    }

    public GameWorld(Level level, Random random) {
        this.level = level;
        this.orders = new OrderManager(new OrderFactory(random, level.menu()), level.orderInterval());
        this.orders.addListener(scoreBoard);
        this.map = new KitchenMap(level.layout(), orders);
        this.players = List.of(
                new Player("P1", map.spawn(0)[0], map.spawn(0)[1]),
                new Player("P2", map.spawn(1)[0], map.spawn(1)[1]));
        this.goals = level.createGoals();
        this.timeLeft = level.timeLimit();
    }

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
            station.update(dt);
        }
        orders.update(dt);
        for (Goal goal : goals) {
            goal.update(this);
        }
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

    public Level getLevel() {
        return level;
    }

    public List<Goal> getGoals() {
        return Collections.unmodifiableList(goals);
    }

    public int getStars() {
        return scoreBoard.stars(level.starScores());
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