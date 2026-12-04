package overcooked.model;

import java.util.ArrayList;
import java.util.List;

import overcooked.model.item.IngredientType;
import overcooked.model.order.OrderManager;
import overcooked.model.station.ChoppingStation;
import overcooked.model.station.CounterStation;
import overcooked.model.station.CrateStation;
import overcooked.model.station.DeliveryStation;
import overcooked.model.station.PlateStation;
import overcooked.model.station.Station;
import overcooked.model.station.StoveStation;
import overcooked.model.station.TrashStation;
import overcooked.model.station.ExtinguisherStation;

/**
 * Tile-based kitchen map parsed from a string grid:
 * <pre>
 *   .  floor             #  empty counter     C  chopping board
 *   S  stove             P  plate stack       D  delivery counter
 *   X  trash bin         L T B M K  lettuce / tomato / bread / meat / cheese crates
 *   1 2  player spawn positions
 * </pre>
 */
public class KitchenMap {

    public static final String[] SPLIT_KITCHEN = {
            "#LTBMK##SSS##",
            "#.....#.....D",
            "C.....#.....D",
            "#.1...#...2.#",
            "C.....#.....P",
            "#.....#.....E",
            "#.....#.....#",
            "##CX####PX###",
    };

    public static final String[] LEVEL_1_MAP = {
            "#LT#####P####",
            "#.....#.....D",
            "C.....#.....D",
            "#.1...#...2.#",
            "C.....#.....#",
            "#.....#.....#",
            "#.....#.....#",
            "###X#####X###",
    };

    public static final String[] LEVEL_2_MAP = {
            "#LTBM###SS###",
            "#.....#.....D",
            "C.....#.....D",
            "#.1...#...2.#",
            "#.....#.....P",
            "C.....#.....E",
            "#.....#.....#",
            "##X#####PX###",
    };

    public static final String[] LEVEL_3_MAP = SPLIT_KITCHEN;

    private final int cols;
    private final int rows;
    private final Station[][] grid;
    private final List<Station> stations = new ArrayList<>();
    private final List<double[]> spawns = new ArrayList<>();

    public KitchenMap(String[] layout, OrderManager orders) {
        rows = layout.length;
        cols = layout[0].length();
        grid = new Station[rows][cols];
        double[] first = null;
        double[] second = null;

        for (int row = 0; row < rows; row++) {
            if (layout[row].length() != cols) {
                throw new IllegalArgumentException("Row " + row + " has a different length");
            }
            for (int col = 0; col < cols; col++) {
                char symbol = layout[row].charAt(col);
                if (symbol == '1') {
                    first = new double[] {col + 0.5, row + 0.5};
                } else if (symbol == '2') {
                    second = new double[] {col + 0.5, row + 0.5};
                } else if (symbol != '.') {
                    Station station = createStation(symbol, col, row, orders);
                    grid[row][col] = station;
                    stations.add(station);
                }
            }
        }
        if (first == null || second == null) {
            throw new IllegalArgumentException("Map is missing player spawn 1 or 2");
        }
        spawns.add(first);
        spawns.add(second);
    }

    private static Station createStation(char symbol, int col, int row, OrderManager orders) {
        return switch (symbol) {
            case '#' -> new CounterStation(col, row);
            case 'C' -> new ChoppingStation(col, row);
            case 'S' -> new StoveStation(col, row);
            case 'P' -> new PlateStation(col, row);
            case 'D' -> new DeliveryStation(col, row, orders);
            case 'X' -> new TrashStation(col, row);
            case 'L' -> new CrateStation(col, row, IngredientType.LETTUCE);
            case 'T' -> new CrateStation(col, row, IngredientType.TOMATO);
            case 'B' -> new CrateStation(col, row, IngredientType.BREAD);
            case 'M' -> new CrateStation(col, row, IngredientType.MEAT);
            case 'K' -> new CrateStation(col, row, IngredientType.CHEESE);
            case 'E' -> new ExtinguisherStation(col, row);
            default -> throw new IllegalArgumentException("Invalid map symbol: " + symbol);
        };
    }

    boolean isSolid(double x, double y) {
        int col = (int) Math.floor(x);
        int row = (int) Math.floor(y);
        if (col < 0 || row < 0 || col >= cols || row >= rows) {
            return true;
        }
        return grid[row][col] != null;
    }

    public Station stationAt(int col, int row) {
        if (col < 0 || row < 0 || col >= cols || row >= rows) {
            return null;
        }
        return grid[row][col];
    }

    public int getCols() {
        return cols;
    }

    public int getRows() {
        return rows;
    }

    public List<Station> getStations() {
        return stations;
    }

    double[] spawn(int playerIndex) {
        return spawns.get(playerIndex);
    }
}