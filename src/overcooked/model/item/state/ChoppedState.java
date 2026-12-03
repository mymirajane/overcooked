package overcooked.model.item.state;

import overcooked.model.GameConfig;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Stage;

public final class ChoppedState implements IngredientState {
    public static final ChoppedState INSTANCE = new ChoppedState();

    private ChoppedState() {
    }

    @Override
    public Stage stage() {
        return Stage.CHOPPED;
    }

    @Override
    public boolean canCook(IngredientType type) {
        return type.isCookable();
    }

    @Override
    public boolean canPlate(IngredientType type) {
        return !type.isCookable(); // thịt băm còn phải nướng
    }

    @Override
    public void cook(Ingredient ingredient, double dt) {
        if (canCook(ingredient.getType())) {
            ingredient.advance(dt, GameConfig.COOK_SECONDS, CookedState.INSTANCE);
        }
    }

    @Override
    public double progress(double elapsed) {
        return elapsed / GameConfig.COOK_SECONDS;
    }
}
