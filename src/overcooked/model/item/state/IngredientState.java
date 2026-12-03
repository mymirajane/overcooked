package overcooked.model.item.state;

import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Stage;

/** State Pattern: Sống -> Đã thái -> Chín -> Cháy. */
public interface IngredientState {

    Stage stage();

    default boolean canChop(IngredientType type) {
        return false;
    }

    default boolean canCook(IngredientType type) {
        return false;
    }

    default boolean canPlate(IngredientType type) {
        return false;
    }

    default void chop(Ingredient ingredient, double dt) {
    }

    default void cook(Ingredient ingredient, double dt) {
    }

    default double progress(double elapsed) {
        return 0;
    }
}
