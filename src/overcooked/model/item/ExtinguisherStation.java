package overcooked.model.station;

import overcooked.model.item.Extinguisher;
import overcooked.model.item.Item;

public class ExtinguisherStation extends Station {

    public ExtinguisherStation(int col, int row) {
        super(col, row);
        setItem(new Extinguisher());
    }

    @Override
    protected boolean accepts(Item candidate) {
        return candidate instanceof Extinguisher;
    }

    @Override
    public StationKind kind() {
        return StationKind.EXTINGUISHER;
    }
}