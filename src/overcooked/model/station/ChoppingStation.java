package overcooked.model.station;

/** Thớt: giữ phím làm việc để thái. Tiến độ được giữ lại nếu bỏ dở. */
public class ChoppingStation extends Station {

    public ChoppingStation(int col, int row) {
        super(col, row);
    }

    @Override
    public boolean work(double dt) {
        if (getItem() == null || !getItem().isChoppable()) {
            return false;
        }
        getItem().chop(dt);
        return true;
    }

    @Override
    public StationKind kind() {
        return StationKind.CHOPPING;
    }
}
