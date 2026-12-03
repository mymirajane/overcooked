package overcooked.model.station;

import overcooked.model.Player;

/** Thùng rác: nguyên liệu biến mất, đĩa thì được đổ sạch và giữ lại trên tay. */
public class TrashStation extends Station {

    public TrashStation(int col, int row) {
        super(col, row);
    }

    @Override
    public void interact(Player player) {
        if (player.getHeld() != null) {
            player.setHeld(player.getHeld().discard());
        }
    }

    @Override
    public StationKind kind() {
        return StationKind.TRASH;
    }
}
