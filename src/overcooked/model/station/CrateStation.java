package overcooked.model.station;

import overcooked.model.Player;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;

/** Thùng nguyên liệu: lấy được vô hạn. */
public class CrateStation extends Station {
    private final IngredientType type;

    public CrateStation(int col, int row, IngredientType type) {
        super(col, row);
        this.type = type;
    }

    @Override
    public void interact(Player player) {
        Item held = player.getHeld();
        if (held == null) {
            player.setHeld(new Ingredient(type));
        } else {
            held.absorb(new Ingredient(type)); // đang cầm đĩa: bánh mì vào thẳng đĩa
        }
    }

    @Override
    public StationKind kind() {
        return StationKind.CRATE;
    }

    @Override
    public IngredientType supplies() {
        return type;
    }
}
