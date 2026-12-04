package overcooked.model.station;

import overcooked.model.GameConfig;
import overcooked.model.Player;
import overcooked.model.item.Extinguisher;
import overcooked.model.item.IngredientKey;
import overcooked.model.item.Item;
import overcooked.model.item.Stage;

/** Stove: cooks over time, burns if left too long, and catches fire if burnt food remains unattended. */
public class StoveStation extends Station {
    private boolean onFire;
    private boolean cooledAfterFire;
    private double fireTimer;
    private double extinguishTimer;

    public StoveStation(int col, int row) {
        super(col, row);
    }

    @Override
    protected boolean accepts(Item candidate) {
        return !onFire && candidate.isCookable();
    }

    @Override
    public void interact(Player player) {
        if (onFire) {
            return; // Must extinguish the fire before removing or placing items
        }
        super.interact(player);
        if (getItem() == null) {
            cooledAfterFire = false;
        }
    }

    @Override
    public void update(double dt) {
        if (onFire || cooledAfterFire || getItem() == null) {
            return;
        }
        getItem().cook(dt);
        if (hasBurntFood()) {
            fireTimer += dt;
            if (fireTimer >= GameConfig.FIRE_SECONDS) {
                onFire = true;
                fireTimer = 0;
                extinguishTimer = 0;
            }
        } else {
            fireTimer = 0;
        }
    }

    @Override
    public boolean work(Player player, double dt) {
        if (!onFire || !(player.getHeld() instanceof Extinguisher)) {
            return false;
        }
        extinguishTimer += dt;
        if (extinguishTimer >= GameConfig.EXTINGUISH_SECONDS) {
            onFire = false;
            cooledAfterFire = true;
            fireTimer = 0;
            extinguishTimer = 0;
        }
        return true;
    }

    private boolean hasBurntFood() {
        for (IngredientKey key : getItem().contents()) {
            if (key.stage() == Stage.BURNT) {
                return true;
            }
        }
        return false;
    }

    public boolean isOnFire() {
        return onFire;
    }

    public double extinguishProgress() {
        return onFire ? extinguishTimer / GameConfig.EXTINGUISH_SECONDS : 0;
    }

    @Override
    public StationKind kind() {
        return StationKind.STOVE;
    }
}