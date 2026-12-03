package overcooked.model.station;

import overcooked.model.Player;
import overcooked.model.item.Item;
import overcooked.model.item.Plate;

/** Chồng đĩa sạch (bản demo chưa có rửa chén nên đĩa là vô hạn). */
public class PlateStation extends Station {

    public PlateStation(int col, int row) {
        super(col, row);
    }

    @Override
    public void interact(Player player) {
        Item held = player.getHeld();
        if (held == null) {
            player.setHeld(new Plate());
        } else if (held.canReturnToStack()) {
            player.setHeld(null);
        } else {
            Plate plate = new Plate();
            if (plate.absorb(held)) {
                player.setHeld(plate); // cầm nguyên liệu tới: lên đĩa luôn
            }
        }
    }

    @Override
    public StationKind kind() {
        return StationKind.PLATES;
    }
}
