package overcooked.model.item;

import java.util.ArrayList;
import java.util.List;

/**
 * Mọi thứ người chơi cầm được. Các hành vi mặc định là "không làm gì";
 * lớp con ghi đè phần của mình, nên quầy bếp không cần dùng instanceof.
 */
public abstract class Item implements FoodComponent {

    /** Thử gộp {@code other} vào món này; true nghĩa là other đã được nhận. */
    public boolean absorb(Item other) {
        return false;
    }

    /** Double dispatch: "hãy bỏ tôi vào đĩa này". */
    boolean addTo(Plate plate) {
        return false;
    }

    public boolean isChoppable() {
        return false;
    }

    public boolean isCookable() {
        return false;
    }

    public void chop(double dt) {
    }

    public void cook(double dt) {
    }

    /** Tiến độ thái / nấu / cháy trong khoảng 0..1. */
    public double progress() {
        return 0;
    }

    /** Vứt vào thùng rác. @return món còn lại trên tay (null nếu mất hẳn). */
    public Item discard() {
        return null;
    }

    public boolean isServable() {
        return false;
    }

    public boolean canReturnToStack() {
        return false;
    }

    public List<IngredientKey> contents() {
        List<IngredientKey> keys = new ArrayList<>();
        collectKeys(keys);
        return keys;
    }

    public abstract void accept(ItemVisitor visitor);
}
