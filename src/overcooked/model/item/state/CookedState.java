package overcooked.model.item.state;

import overcooked.model.GameConfig;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Stage;

public final class CookedState implements IngredientState {
    public static final CookedState INSTANCE = new CookedState();

    private CookedState() {
    }

    @Override
    public Stage stage() {
        return Stage.COOKED;
    }

    @Override
    public boolean canCook(IngredientType type) {
        return true; // để quên trên bếp thì sẽ cháy
    }

    @Override
    public boolean canPlate(IngredientType type) {
        return true;
    }

    @Override
    public void cook(Ingredient ingredient, double dt) {
        ingredient.advance(dt, GameConfig.BURN_SECONDS, BurntState.INSTANCE);
    }

    @Override
    public double progress(double elapsed) {
        return elapsed / GameConfig.BURN_SECONDS;
    }
}
