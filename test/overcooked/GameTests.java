package overcooked;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import overcooked.model.Goal;
import overcooked.model.Level;
import overcooked.model.LevelProgress;
import overcooked.model.Direction;
import overcooked.model.GameConfig;
import overcooked.model.GameWorld;
import overcooked.model.KitchenMap;
import overcooked.model.Player;
import overcooked.model.PlayerInput;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Plate;
import overcooked.model.item.Stage;
import overcooked.model.order.Order;
import overcooked.model.order.Recipe;
import overcooked.model.station.Station;
import overcooked.model.station.StationKind;
import overcooked.model.item.Extinguisher;
import overcooked.model.station.StoveStation;

public class GameTests {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        ingredientStates();
        plateRules();
        stationRules();
        plateAndStationEdgeCases();
        movement();
        kitchenIsSplit();
        saladAndBurgerPlaythrough();
        ordersAndPenalties();
        levelsAndGoals();
        fireAndExtinguisher();

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(boolean condition, String what) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAILED: " + what);
        }
    }

    private static void ingredientStates() {
        Ingredient meat = new Ingredient(IngredientType.MEAT);
        meat.cook(100);
        check(meat.getStage() == Stage.RAW, "uncut meat cannot be cooked");
        meat.chop(GameConfig.CHOP_SECONDS / 2);
        check(meat.getStage() == Stage.RAW && meat.progress() == 0.5, "partial chopping preserves progress");
        meat.chop(GameConfig.CHOP_SECONDS / 2);
        check(meat.getStage() == Stage.CHOPPED, "chopping full duration -> chopped");
        meat.cook(GameConfig.COOK_SECONDS);
        check(meat.getStage() == Stage.COOKED, "cooking full duration -> cooked");
        meat.cook(GameConfig.BURN_SECONDS);
        check(meat.getStage() == Stage.BURNT, "overcooking -> burnt");
        check(!meat.isCookable() && !meat.isChoppable() && !meat.isPlateable(), "burnt food can only be discarded");

        Ingredient bread = new Ingredient(IngredientType.BREAD);
        check(!bread.isChoppable() && bread.isPlateable(), "bread is ready to plate immediately");
    }

    private static void plateRules() {
        Plate plate = new Plate();
        Ingredient lettuce = new Ingredient(IngredientType.LETTUCE);
        check(!plate.absorb(lettuce), "unchopped lettuce cannot be plated");
        lettuce.chop(10);
        check(plate.absorb(lettuce), "chopped lettuce can be plated");
        Ingredient again = new Ingredient(IngredientType.LETTUCE);
        again.chop(10);
        check(!plate.absorb(again), "cannot add duplicate ingredient type");
        check(!plate.absorb(new Plate()), "cannot place a plate onto another plate");
        check(plate.contents().size() == 1, "composite lists contents accurately");
        check(plate.discard() == plate && plate.isEmpty(), "discarding food keeps the clean plate");
    }

    private static void stationRules() {
        GameWorld world = new GameWorld(new Random(1));
        Station stove = world.getMap().stationAt(8, 0);
        Player p = new Player("T", 0, 0);

        p.setHeld(new Ingredient(IngredientType.MEAT));
        stove.interact(p);
        check(stove.getItem() == null && p.getHeld() != null, "stove rejects raw meat");

        p.getHeld().chop(10);
        stove.interact(p);
        check(stove.getItem() != null && p.getHeld() == null, "stove accepts chopped meat");

        p.setHeld(new Plate());
        stove.interact(p);
        check(stove.getItem() != null && p.getHeld().contents().isEmpty(), "uncooked meat cannot be scooped onto plate");

        stove.update(GameConfig.COOK_SECONDS);
        stove.interact(p);
        check(stove.getItem() == null && p.getHeld().contents().size() == 1, "cooked meat scoops directly onto plate");

        world.getMap().stationAt(9, 7).interact(p); // trash station
        check(p.getHeld() != null && p.getHeld().contents().isEmpty(), "trash station empties plate");
        world.getMap().stationAt(12, 4).interact(p); // plate stack
        check(p.getHeld() == null, "empty plate can be returned to plate stack");
    }

    private static void movement() {
        GameWorld world = new GameWorld(new Random(1));
        Player p1 = world.getPlayers().get(0);
        PlayerInput left = new PlayerInput(false, false, true, false, false, false);
        PlayerInput right = new PlayerInput(false, false, false, true, false, false);

        for (int i = 0; i < 120; i++) {
            world.update(1.0 / 60, left);
        }
        check(Math.abs(p1.getX() - (1 + GameConfig.PLAYER_RADIUS)) < 0.01, "stops flush against left counter");
        check(p1.targetStation(world.getMap()).getCol() == 0, "targets station directly in front");

        for (int i = 0; i < 240; i++) {
            world.update(1.0 / 60, right);
        }
        check(p1.getX() < 6, "cannot walk through middle divider counters");
    }

    private static void kitchenIsSplit() {
        KitchenMap map = new GameWorld(new Random(1)).getMap();
        Set<Integer> left = floorFrom(map, 2, 3);
        Set<Integer> right = floorFrom(map, 10, 3);
        check(left.stream().noneMatch(right::contains), "kitchen must be split into two regions");

        for (Station s : map.getStations()) {
            if (s.kind() == StationKind.COUNTER) {
                continue;
            }
            boolean reachable = false;
            for (Direction d : Direction.values()) {
                int key = (s.getRow() + d.dy) * 100 + s.getCol() + d.dx;
                reachable |= left.contains(key) || right.contains(key);
            }
            check(reachable, "cannot reach " + s.kind() + " at " + s.getCol() + "," + s.getRow());
        }
    }

    private static Set<Integer> floorFrom(KitchenMap map, int col, int row) {
        Set<Integer> seen = new HashSet<>();
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] {col, row});
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            boolean outside = c[0] < 0 || c[1] < 0 || c[0] >= map.getCols() || c[1] >= map.getRows();
            if (outside || map.stationAt(c[0], c[1]) != null || !seen.add(c[1] * 100 + c[0])) {
                continue;
            }
            for (Direction d : Direction.values()) {
                queue.add(new int[] {c[0] + d.dx, c[1] + d.dy});
            }
        }
        return seen;
    }

    private static void saladAndBurgerPlaythrough() {
        GameWorld w = new GameWorld(new Random(1));
        w.getOrders().add(new Order(Recipe.SALAD));
        w.getOrders().add(new Order(Recipe.BURGER));

        press(w, 0, 1, 0);
        press(w, 0, 0, 2);
        hold(w, 0, 0, 2);
        press(w, 0, 0, 2);
        press(w, 0, 6, 2);
        press(w, 0, 2, 0);
        press(w, 0, 0, 4);
        hold(w, 0, 0, 4);
        press(w, 0, 0, 4);
        press(w, 0, 6, 3);

        press(w, 1, 12, 4);
        press(w, 1, 6, 2);
        press(w, 1, 6, 3);
        check(held(w, 1) == 2, "salad plate has 2 ingredients");
        press(w, 1, 12, 1);
        check(w.getScoreBoard().getCompleted() >= 1, "delivering salad increments completed count");
        check(w.getPlayers().get(1).getHeld() == null, "plate is cleared from hand after delivery");

        press(w, 0, 4, 0);
        press(w, 0, 0, 2);
        hold(w, 0, 0, 2);
        press(w, 0, 0, 2);
        press(w, 0, 6, 2);
        press(w, 1, 6, 2);
        press(w, 1, 9, 0);
        wait(w, GameConfig.COOK_SECONDS + 0.2);

        press(w, 0, 1, 0);
        press(w, 0, 0, 2);
        hold(w, 0, 0, 2);
        press(w, 0, 0, 2);
        press(w, 0, 6, 4);
        press(w, 1, 12, 4);
        press(w, 1, 9, 0);
        press(w, 1, 6, 4);
        press(w, 0, 3, 0);
        press(w, 0, 6, 5);
        press(w, 1, 6, 5);
        check(held(w, 1) == 3, "burger plate has 3 ingredients");
        int before = w.getScoreBoard().getScore();
        press(w, 1, 12, 2);
        check(w.getScoreBoard().getScore() >= before + Recipe.BURGER.points(), "delivering burger awards points");
    }

    private static void ordersAndPenalties() {
        GameWorld w = new GameWorld(new Random(1));
        wait(w, 0.1);
        check(w.getOrders().getActive().size() == 1, "first order appears right at start");
        wait(w, GameConfig.ORDER_INTERVAL_SECONDS * 3);
        check(w.getOrders().getActive().size() == GameConfig.MAX_ORDERS, "orders spawn over time up to max");
        wait(w, 120);
        check(w.getScoreBoard().getMissed() > 0, "expired order counts as missed");
        check(w.getScoreBoard().getScore() == 0, "score cannot become negative");
        wait(w, GameConfig.ROUND_SECONDS);
        check(w.isOver() && w.getTimeLeft() == 0, "round ends when timer reaches zero");

        check(Recipe.SALAD.matches(java.util.List.of(
                Recipe.SALAD.ingredients().get(1), Recipe.SALAD.ingredients().get(0))), "recipe matching ignores order");
        check(!Recipe.BURGER.matches(Recipe.DELUXE_BURGER.ingredients()), "extra ingredients do not match recipe");
    }

    private static void plateAndStationEdgeCases() {
        Plate plate = new Plate();
        check(!plate.isServable() && plate.canReturnToStack(), "empty plate is not servable but can return to stack");

        Ingredient burntMeat = new Ingredient(IngredientType.MEAT);
        burntMeat.chop(GameConfig.CHOP_SECONDS);
        check(!plate.absorb(burntMeat), "uncooked chopped meat cannot be plated");

        burntMeat.cook(GameConfig.COOK_SECONDS);
        burntMeat.cook(GameConfig.BURN_SECONDS);
        check(burntMeat.getStage() == Stage.BURNT && !plate.absorb(burntMeat), "burnt food cannot be plated");

        Ingredient bread = new Ingredient(IngredientType.BREAD);
        check(plate.absorb(bread) && plate.isServable() && !plate.canReturnToStack(), "bread plates cleanly and makes plate servable");

        GameWorld world = new GameWorld(new Random(1));
        Player p = new Player("T", 0, 0);

        Station counter = world.getMap().stationAt(6, 2);
        Ingredient choppedLettuce = new Ingredient(IngredientType.LETTUCE);
        choppedLettuce.chop(GameConfig.CHOP_SECONDS);
        p.setHeld(new Plate());
        counter.interact(p);
        p.setHeld(choppedLettuce);
        counter.interact(p);
        check(p.getHeld() == null && counter.getItem().contents().size() == 1, "ingredient merges into plate resting on counter");
        counter.interact(new Player("Clear", 0, 0));

        Station board1 = world.getMap().stationAt(0, 2);
        Station board2 = world.getMap().stationAt(0, 4);
        Ingredient tomato = new Ingredient(IngredientType.TOMATO);
        p.setHeld(tomato);
        board1.interact(p);
        board1.work(GameConfig.CHOP_SECONDS / 2);
        board1.interact(p);
        board2.interact(p);
        board2.work(GameConfig.CHOP_SECONDS / 2);
        check(tomato.getStage() == Stage.CHOPPED, "partial chop progress persists across chopping boards");

        Station cheeseCrate = world.getMap().stationAt(5, 0);
        p.setHeld(null);
        cheeseCrate.interact(p);
        check(p.getHeld() != null && p.getHeld().contents().get(0).type() == IngredientType.CHEESE, "cheese crate K dispenses cheese");
        p.getHeld().chop(GameConfig.CHOP_SECONDS);
        Ingredient cookedMeat = new Ingredient(IngredientType.MEAT);
        cookedMeat.chop(GameConfig.CHOP_SECONDS);
        cookedMeat.cook(GameConfig.COOK_SECONDS);
        Plate cheeseBurger = new Plate();
        cheeseBurger.absorb(new Ingredient(IngredientType.BREAD));
        cheeseBurger.absorb(cookedMeat);
        cheeseBurger.absorb(p.getHeld());
        check(Recipe.CHEESE_BURGER.matches(cheeseBurger.contents()), "assembles valid Cheese Burger");
    }

    private static int held(GameWorld w, int player) {
        return w.getPlayers().get(player).getHeld().contents().size();
    }

    private static void stand(GameWorld w, int player, int col, int row) {
        for (Direction d : Direction.values()) {
            int fx = col - d.dx;
            int fy = row - d.dy;
            boolean mySide = player == 0 ? fx >= 1 && fx <= 5 : fx >= 7 && fx <= 11;
            if (mySide && fy >= 1 && fy <= 6) {
                Player p = w.getPlayers().get(player);
                p.placeAt(fx + 0.5, fy + 0.5, d);
                check(p.targetStation(w.getMap()) == w.getMap().stationAt(col, row), "player faces target station");
                return;
            }
        }
        throw new IllegalStateException("Cannot stand next to station " + col + "," + row);
    }

    private static void press(GameWorld w, int player, int col, int row) {
        stand(w, player, col, row);
        step(w, player, new PlayerInput(false, false, false, false, true, false), 0.02);
    }

    private static void hold(GameWorld w, int player, int col, int row) {
        stand(w, player, col, row);
        for (double t = 0; t < GameConfig.CHOP_SECONDS + 0.1; t += 0.05) {
            step(w, player, new PlayerInput(false, false, false, false, false, true), 0.05);
        }
    }

    private static void step(GameWorld w, int player, PlayerInput input, double dt) {
        w.update(dt, player == 0 ? input : PlayerInput.NONE, player == 1 ? input : PlayerInput.NONE);
    }

    private static void wait(GameWorld w, double seconds) {
        for (double t = 0; t < seconds; t += 0.05) {
            w.update(0.05);
        }
    }
    private static void levelsAndGoals() {
       
        for (Level level : Level.ALL) {
            GameWorld w = new GameWorld(level, new Random(1));
            Set<Integer> left = floorFrom(w.getMap(), 2, 3);
            Set<Integer> right = floorFrom(w.getMap(), 10, 3);
            check(left.stream().noneMatch(right::contains), "level " + level.number() + " kitchen must be split");
            wait(w, 0.1);
            check(w.getOrders().getActive().size() == 1, "level " + level.number() + " spawns opening order");
            check(level.menu().contains(w.getOrders().getActive().get(0).getRecipe()),
                    "level " + level.number() + " order comes from level menu");
        }

        GameWorld l1 = new GameWorld(Level.LEVEL_1, new Random(1));
        Goal deliverGoal = l1.getGoals().get(0);
        Goal noMissGoal = l1.getGoals().get(1);
        check(!deliverGoal.isMet() && noMissGoal.isMet(), "initial Level 1 goals state");
        for (int i = 0; i < 3; i++) {
            l1.getOrders().add(new Order(Recipe.SALAD));
            l1.getOrders().deliver(Recipe.SALAD.ingredients());
        }
        l1.update(0.01);
        check(deliverGoal.isMet(), "DeliverCountGoal met after 3 deliveries");

        wait(l1, 70);
        check(!noMissGoal.isMet(), "NoMissedOrderGoal fails when an order expires");

        GameWorld l2 = new GameWorld(Level.LEVEL_2, new Random(1));
        Goal noBurnGoal = l2.getGoals().get(1);
        check(noBurnGoal.isMet(), "NoBurnGoal starts satisfied");
        Ingredient meat = new Ingredient(IngredientType.MEAT);
        meat.chop(GameConfig.CHOP_SECONDS);
        l2.getPlayers().get(1).setHeld(meat);
        l2.getMap().stationAt(8, 0).interact(l2.getPlayers().get(1));
        wait(l2, GameConfig.COOK_SECONDS + GameConfig.BURN_SECONDS + 0.5);
        check(!noBurnGoal.isMet(), "NoBurnGoal fails when food burns");

        LevelProgress progress = new LevelProgress();
        check(progress.isUnlocked(0) && !progress.isUnlocked(1), "only Level 1 unlocked initially");
        progress.recordCompletion(0, 0);
        check(!progress.isUnlocked(1), "0 stars does not unlock Level 2");
        progress.recordCompletion(0, 1);
        check(progress.isUnlocked(1) && progress.bestStars(0) == 1, "1 star unlocks Level 2");
    }
    private static void fireAndExtinguisher() {
        GameWorld w = new GameWorld(new Random(1));
        StoveStation stove = (StoveStation) w.getMap().stationAt(8, 0);
        Station extRack = w.getMap().stationAt(12, 5);
        Player p2 = w.getPlayers().get(1);

        check(extRack.getItem() instanceof Extinguisher, "extinguisher rack starts with an extinguisher");

        press(w, 1, 12, 5);
        check(p2.getHeld() instanceof Extinguisher, "player picks up extinguisher");
        press(w, 1, 9, 7);
        check(p2.getHeld() instanceof Extinguisher, "trash station does not delete extinguisher");
        press(w, 1, 12, 5);
        check(p2.getHeld() == null && extRack.getItem() instanceof Extinguisher, "extinguisher returns to rack");

        p2.setHeld(new Ingredient(IngredientType.BREAD));
        extRack.interact(p2);
        check(p2.getHeld() != null, "extinguisher rack rejects bread");
        p2.setHeld(null);

        Ingredient meat = new Ingredient(IngredientType.MEAT);
        meat.chop(GameConfig.CHOP_SECONDS);
        p2.setHeld(meat);
        stove.interact(p2);
        wait(w, GameConfig.COOK_SECONDS + GameConfig.BURN_SECONDS + GameConfig.FIRE_SECONDS + 0.5);
        check(stove.isOnFire(), "stove catches fire when burnt food is left unattended");

        press(w, 1, 8, 0);
        check(p2.getHeld() == null && stove.isOnFire(), "cannot pick up item while stove is on fire");
        hold(w, 1, 8, 0);
        check(stove.isOnFire(), "empty-handed work cannot extinguish fire");

        press(w, 1, 12, 5);
        hold(w, 1, 8, 0);
        check(!stove.isOnFire(), "extinguisher puts out stove fire");
        wait(w, GameConfig.FIRE_SECONDS + 2.0);
        check(!stove.isOnFire(), "extinguished stove does not reignite with the same burnt food");
        press(w, 1, 12, 5); // return extinguisher
        press(w, 1, 8, 0);  // now burnt meat can be removed
        check(p2.getHeld() != null && stove.getItem() == null, "burnt meat can be removed after fire is out");
    }
}