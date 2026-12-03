package overcooked.model.item;

import java.util.ArrayList;
import java.util.List;

/** Composite: đĩa chứa nhiều thành phần và gộp câu trả lời của chúng. */
public class Plate extends Item {
    private final List<FoodComponent> parts = new ArrayList<>();

    @Override
    public boolean absorb(Item other) {
        return other.addTo(this);
    }

    /** Chỉ nhận nguyên liệu đã sơ chế xong và mỗi loại tối đa một phần. */
    boolean add(Ingredient ingredient) {
        if (!ingredient.isPlateable()) {
            return false;
        }
        for (IngredientKey key : contents()) {
            if (key.type() == ingredient.getType()) {
                return false;
            }
        }
        parts.add(ingredient);
        return true;
    }

    @Override
    public void collectKeys(List<IngredientKey> out) {
        for (FoodComponent part : parts) {
            part.collectKeys(out);
        }
    }

    public boolean isEmpty() {
        return parts.isEmpty();
    }

    /** Vứt thức ăn nhưng giữ lại đĩa. */
    @Override
    public Item discard() {
        parts.clear();
        return this;
    }

    @Override
    public boolean isServable() {
        return !isEmpty();
    }

    @Override
    public boolean canReturnToStack() {
        return isEmpty();
    }

    @Override
    public void accept(ItemVisitor visitor) {
        visitor.visit(this);
    }
}
