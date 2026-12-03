package overcooked.model.station;

import overcooked.model.item.Item;

/** Bếp: tự nấu theo thời gian, chín xong không lấy ra thì cháy. */
public class StoveStation extends Station {

    public StoveStation(int col, int row) {
        super(col, row);
    }

    @Override
    protected boolean accepts(Item candidate) {
        return candidate.isCookable();
    }

    @Override
    public void update(double dt) {
        if (getItem() != null) {
            getItem().cook(dt);
        }
    }

    @Override
    public StationKind kind() {
        return StationKind.STOVE;
    }
}
