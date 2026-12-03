package overcooked.model.station;

/** Quầy trống: để tạm đồ và chuyền đồ cho nhau. */
public class CounterStation extends Station {

    public CounterStation(int col, int row) {
        super(col, row);
    }

    @Override
    public StationKind kind() {
        return StationKind.COUNTER;
    }
}
