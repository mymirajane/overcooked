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

/**
 * Bản đồ lưới ô vuông, đọc từ chuỗi ký tự:
 * <pre>
 *   .  sàn               #  quầy trống        C  thớt
 *   S  bếp nấu           P  chồng đĩa         D  cửa giao món
 *   X  thùng rác         L T B M  thùng xà lách / cà chua / bánh mì / thịt
 *   1 2  vị trí xuất phát của người chơi
 * </pre>
 */
public class KitchenMap {

    /** Bếp chia đôi: trái sơ chế, phải nấu và giao -> buộc phải chuyền đồ qua giữa. */
    public static final String[] SPLIT_KITCHEN = {
            "#LTBMK##SSS##",
            "#.....#.....D",
            "C.....#.....D",
            "#.1...#...2.#",
            "C.....#.....P",
            "#.....#.....#",
            "#.....#.....#",
            "##CX####PX###",
    };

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
                throw new IllegalArgumentException("Hàng " + row + " dài khác các hàng còn lại");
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
            throw new IllegalArgumentException("Bản đồ thiếu vị trí xuất phát 1 hoặc 2");
        }
        spawns.add(first);
        spawns.add(second);
    }

    /** Simple Factory: mỗi ký tự trên bản đồ sinh ra một loại quầy. */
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
            default -> throw new IllegalArgumentException("Ký tự bản đồ không hợp lệ: " + symbol);
        };
    }

    /** Điểm (x, y) theo đơn vị ô có nằm trong vật cản không. */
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
