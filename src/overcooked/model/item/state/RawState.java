package overcooked.model.item.state;

import overcooked.model.GameConfig;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Stage;

public final class RawState implements IngredientState {
    public static final RawState INSTANCE = new RawState();

    private RawState() {
    }

    @Override
    public Stage stage() {
        return Stage.RAW;
    }

    @Override
    public boolean canChop(IngredientType type) {
        return type.isChoppable();
    }

    @Override
    public boolean canPlate(IngredientType type) {
        return !type.isChoppable(); // ví dụ bánh mì dùng được ngay
    }

    @Override
    public void chop(Ingredient ingredient, double dt) {
        if (canChop(ingredient.getType())) {
            ingredient.advance(dt, GameConfig.CHOP_SECONDS, ChoppedState.INSTANCE);
        }
    }

    @Override
    public double progress(double elapsed) {
        return elapsed / GameConfig.CHOP_SECONDS;
    }
}
