package overcooked.model.item.state;

import overcooked.model.item.Stage;

/** Cháy: không thái, không nấu, không lên đĩa được - chỉ còn cách bỏ thùng rác. */
public final class BurntState implements IngredientState {
    public static final BurntState INSTANCE = new BurntState();

    private BurntState() {
    }

    @Override
    public Stage stage() {
        return Stage.BURNT;
    }
}
