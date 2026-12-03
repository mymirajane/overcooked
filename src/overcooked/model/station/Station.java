package overcooked.model.station;

import overcooked.model.Player;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;

/**
 * Lớp cha của mọi quầy bếp. {@link #interact} mặc định là "lấy / đặt / gộp";
 * mỗi quầy đặc biệt chỉ ghi đè phần khác biệt.
 */
public abstract class Station implements Interactable {
    private final int col;
    private final int row;
    private Item item; // món đang nằm trên quầy

    protected Station(int col, int row) {
        this.col = col;
        this.row = row;
    }

    @Override
    public void interact(Player player) {
        Item held = player.getHeld();
        if (held == null) {
            player.setHeld(item); // cầm lên (null nếu quầy trống)
            item = null;
        } else if (item == null) {
            if (accepts(held)) {
                item = held;
                player.setHeld(null);
            }
        } else if (item.absorb(held)) {
            player.setHeld(null); // bỏ nguyên liệu vào đĩa trên quầy
        } else if (held.absorb(item)) {
            item = null;          // hứng nguyên liệu trên quầy bằng đĩa đang cầm
        }
    }

    /** Quầy này có cho đặt món đó xuống không. */
    protected boolean accepts(Item candidate) {
        return true;
    }

    /** Người chơi đang giữ phím làm việc. @return true nếu có việc để làm. */
    public boolean work(double dt) {
        return false;
    }

    /** Gọi mỗi khung hình cho những quầy tự chạy theo thời gian. */
    public void update(double dt) {
    }

    public abstract StationKind kind();

    /** Loại nguyên liệu mà quầy cung cấp, null nếu không phải thùng nguyên liệu. */
    public IngredientType supplies() {
        return null;
    }

    public Item getItem() {
        return item;
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }
}
