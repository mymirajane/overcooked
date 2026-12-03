package overcooked.model;

import overcooked.model.item.IngredientKey;
import overcooked.model.item.Item;
import overcooked.model.item.Stage;
import overcooked.model.station.Station;

public class NoBurnGoal implements Goal {
    private boolean failed;

    @Override
    public String describe() {
        return "Do not burn any food";
    }

    @Override
    public boolean isMet() {
        return !failed;
    }

    @Override
    public void update(GameWorld world) {
        if (failed) {
            return;
        }
        for (Station station : world.getMap().getStations()) {
            if (hasBurntItem(station.getItem())) {
                failed = true;
                return;
            }
        }
        for (Player player : world.getPlayers()) {
            if (hasBurntItem(player.getHeld())) {
                failed = true;
                return;
            }
        }
    }

    private static boolean hasBurntItem(Item item) {
        if (item == null) {
            return false;
        }
        for (IngredientKey key : item.contents()) {
            if (key.stage() == Stage.BURNT) {
                return true;
            }
        }
        return false;
    }
}